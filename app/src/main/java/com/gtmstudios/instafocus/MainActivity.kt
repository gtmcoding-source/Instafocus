package com.gtmstudios.instafocus

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Process
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.time.LocalDate
import java.time.ZoneId

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { InstaFocusApp() }
    }
}

@Composable
private fun InstaFocusApp() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var accessibilityEnabled by remember { mutableStateOf(FocusSettings.isAccessibilityEnabled(context)) }
    var usageAccessEnabled by remember { mutableStateOf(hasUsageAccess(context)) }
    var blockingEnabled by remember { mutableStateOf(FocusSettings.isBlockingEnabled(context)) }
    var usageMillis by remember { mutableLongStateOf(readInstagramUsage(context)) }

    fun refresh() {
        accessibilityEnabled = FocusSettings.isAccessibilityEnabled(context)
        usageAccessEnabled = hasUsageAccess(context)
        blockingEnabled = FocusSettings.isBlockingEnabled(context)
        usageMillis = readInstagramUsage(context)
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refresh()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val openAccessibility = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { refresh() }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFF7DD3FC),
            background = Color(0xFF0F172A),
            surface = Color(0xFF1E293B),
            onSurface = Color(0xFFF8FAFC)
        )
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF0F172A)
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("InstaFocus", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Text("Use Instagram with intention.", color = Color(0xFF94A3B8), fontSize = 15.sp)

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
                ) {
                    Column(Modifier.padding(18.dp)) {
                        Text("TODAY'S INSTAGRAM TIME", color = Color(0xFF7DD3FC), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(formatDuration(usageMillis), color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                        Text("Usage data requires Usage Access permission.", color = Color(0xFF94A3B8), fontSize = 12.sp)
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.weight(1f)) {
                                Text("Distraction blocking", color = Color.White, fontWeight = FontWeight.SemiBold)
                                Text("Block Feed, Reels and Explore", color = Color(0xFF94A3B8), fontSize = 12.sp)
                            }
                            Switch(
                                checked = blockingEnabled,
                                onCheckedChange = {
                                    blockingEnabled = it
                                    FocusSettings.setBlockingEnabled(context, it)
                                }
                            )
                        }
                        Text(
                            if (accessibilityEnabled) "Accessibility service connected" else "Accessibility service not enabled",
                            color = if (accessibilityEnabled) Color(0xFF86EFAC) else Color(0xFFFCA5A5),
                            fontSize = 13.sp
                        )
                        Button(
                            onClick = {
                                openAccessibility.launch(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (accessibilityEnabled) "Accessibility settings" else "Enable screen detection")
                        }
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
                ) {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("What stays available", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("✓ Direct Messages", color = Color(0xFF86EFAC))
                        Text("✓ Profile", color = Color(0xFF86EFAC))
                        Text("✕ Home feed, Reels and Explore", color = Color(0xFFFCA5A5))
                    }
                }

                Button(
                    onClick = { context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (usageAccessEnabled) "Manage Usage Access" else "Allow Usage Access")
                }

                Text(
                    "InstaFocus uses Android Accessibility to recognize Instagram screens. Screen detection is best-effort and may need updates when Instagram changes.",
                    color = Color(0xFF64748B),
                    fontSize = 11.sp
                )
            }
        }
    }
}

private fun hasUsageAccess(context: Context): Boolean {
    val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
    val mode = appOps.checkOpNoThrow(
        AppOpsManager.OPSTR_GET_USAGE_STATS,
        Process.myUid(),
        context.packageName
    )
    return mode == AppOpsManager.MODE_ALLOWED
}

private fun readInstagramUsage(context: Context): Long {
    if (!hasUsageAccess(context)) return 0L
    val start = LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    val end = System.currentTimeMillis()
    val manager = context.getSystemService(Context.USAGE_STATS_SERVICE) as android.app.usage.UsageStatsManager
    return try {
        manager.queryUsageStats(android.app.usage.UsageStatsManager.INTERVAL_DAILY, start, end)
            .filter { it.packageName == "com.instagram.android" }
            .sumOf { it.totalTimeInForeground }
    } catch (_: Exception) {
        0L
    }
}

private fun formatDuration(milliseconds: Long): String {
    val totalMinutes = milliseconds / 60_000
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
}
