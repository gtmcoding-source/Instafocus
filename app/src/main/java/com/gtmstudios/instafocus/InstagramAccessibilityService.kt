package com.gtmstudios.instafocus

import android.accessibilityservice.AccessibilityService
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class InstagramAccessibilityService : AccessibilityService() {
    private var blockerView: LinearLayout? = null
    private var windowManager: WindowManager? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.packageName?.toString() != INSTAGRAM_PACKAGE) {
            hideBlocker()
            return
        }

        if (!FocusSettings.isBlockingEnabled(this)) {
            hideBlocker()
            return
        }

        val root = rootInActiveWindow
        val activeSection = findSelectedSection(root)

        // Only the two explicitly permitted sections are allowed.
        // Unknown or unrecognized Instagram screens are blocked by default.
        if (activeSection == Section.MESSAGES || activeSection == Section.PROFILE) {
            hideBlocker()
        } else {
            showBlocker()
        }
    }

    private enum class Section { MESSAGES, PROFILE, BLOCKED_OR_UNKNOWN }

    private fun findSelectedSection(root: AccessibilityNodeInfo?): Section {
        if (root == null) return Section.BLOCKED_OR_UNKNOWN

        val selectedLabels = mutableListOf<String>()
        collectSelectedLabels(root, selectedLabels, 0)

        val labels = selectedLabels.joinToString(" ").lowercase()
        if (labels.contains("message") || labels.contains("inbox") ||
            labels.contains("direct") || labels.contains("chat")) {
            return Section.MESSAGES
        }
        if (labels.contains("profile") || labels.contains("your profile")) {
            return Section.PROFILE
        }
        return Section.BLOCKED_OR_UNKNOWN
    }

    private fun collectSelectedLabels(
        node: AccessibilityNodeInfo,
        output: MutableList<String>,
        depth: Int
    ) {
        if (depth > 24) return

        if (node.isSelected || node.isAccessibilityFocused) {
            node.text?.toString()?.takeIf { it.isNotBlank() }?.let(output::add)
            node.contentDescription?.toString()?.takeIf { it.isNotBlank() }?.let(output::add)
        }

        for (i in 0 until node.childCount) {
            val child = node.getChild(i) ?: continue
            try {
                collectSelectedLabels(child, output, depth + 1)
            } finally {
                child.recycle()
            }
        }
    }

    private fun showBlocker() {
        if (blockerView != null) return
        val wm = windowManager ?: return

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(36, 48, 36, 48)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(15, 23, 42), Color.rgb(30, 41, 59))
            ).apply { cornerRadius = 0f }
        }

        val eyebrow = TextView(this).apply {
            text = "INST A FOCUS".replace(" ", "")
            setTextColor(Color.rgb(125, 211, 252))
            textSize = 14f
            letterSpacing = 0.18f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        val title = TextView(this).apply {
            text = "Your time matters."
            setTextColor(Color.WHITE)
            textSize = 30f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, 22, 0, 12)
        }

        val message = TextView(this).apply {
            text = "You opened Instagram for a reason. Stay focused on what you came to do."
            setTextColor(Color.rgb(203, 213, 225))
            textSize = 17f
            gravity = Gravity.CENTER
            setLineSpacing(5f, 1f)
        }

        val hint = TextView(this).apply {
            text = "DMs and your Profile are still available."
            setTextColor(Color.rgb(148, 163, 184))
            textSize = 13f
            gravity = Gravity.CENTER
            setPadding(0, 24, 0, 28)
        }

        val closeButton = Button(this).apply {
            text = "Close Instagram"
            isAllCaps = false
            setOnClickListener {
                performGlobalAction(GLOBAL_ACTION_HOME)
            }
        }

        container.addView(eyebrow)
        container.addView(title)
        container.addView(message)
        container.addView(hint)
        container.addView(closeButton)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            android.graphics.PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
        }

        try {
            wm.addView(container, params)
            blockerView = container
        } catch (_: Exception) {
            blockerView = null
        }
    }

    private fun hideBlocker() {
        val view = blockerView ?: return
        try {
            windowManager?.removeView(view)
        } catch (_: Exception) {
            // The system may already have removed the overlay.
        } finally {
            blockerView = null
        }
    }

    override fun onInterrupt() {
        hideBlocker()
    }

    override fun onDestroy() {
        hideBlocker()
        super.onDestroy()
    }

    companion object {
        private const val INSTAGRAM_PACKAGE = "com.instagram.android"
    }
}
