# InstaFocus — Android starter project

InstaFocus is an Android app that works alongside the official Instagram app.
It aims to allow Direct Messages and Profile while placing a motivational
blocking overlay over other Instagram screens.

## Requirements
- Android Studio (or another Gradle-compatible Android build environment)
- JDK 17
- Android SDK 35
- Android 8.0 (API 26) or newer

## Build
1. Open this folder in Android Studio.
2. Allow Gradle sync to complete.
3. Connect an Android phone or start an emulator.
4. Build and install the `app` configuration.

The project uses Android Gradle Plugin 8.7.3, Kotlin 2.0.21 and Compose.

## First-run setup
1. Open InstaFocus.
2. Tap **Enable screen detection**.
3. In Android Accessibility settings, enable **InstaFocus screen blocker**.
4. Return to InstaFocus.
5. Optionally grant Usage Access to show today's Instagram foreground time.
6. Open Instagram and test the allowed and blocked sections.

## Important limitations
- Instagram does not expose an official API for selectively disabling Reels,
  Explore or feed posts.
- This prototype uses Android Accessibility events and selected-node labels.
  Instagram's UI labels and accessibility tree vary by app version, language,
  device and experiment. Screen detection is best-effort, not guaranteed.
- Unknown Instagram screens are blocked by default; only positively identified
  Messages and Profile screens are allowed. If Instagram does not expose a
  selected tab label, the blocker may cover a screen that should be allowed.
- The service reads on-screen accessibility metadata only to identify the
  current Instagram section. It does not collect message contents or send data
  to a server.
- Accessibility access is powerful. The user must enable it manually in Android
  settings. Explain this clearly before distributing the app.
- Usage Access is optional and is only used for the local usage-time display.
- Android manufacturers may apply battery/background restrictions.

## Next engineering milestone
Test on the exact Instagram version and phone model. Capture the selected
accessibility labels for Home, Reels, Explore, Messages and Profile, then tune
`findSelectedSection()` to match the actual tree. Do not assume labels are
stable across languages or Instagram releases.


## Build an APK with GitHub Actions (no local Android Studio required)
1. Create a new GitHub repository named `InstaFocus`.
2. Upload the contents of this project folder to the repository root.
3. Open the repository's **Actions** tab.
4. Run **Build InstaFocus APK** (or push to the `main` branch).
5. When the workflow finishes, open its run and download the
   `instafocus-debug-apk` artifact.
6. Extract the artifact and install `app-debug.apk` on your Android phone.

The workflow builds a debug APK. A release build for public distribution will
need a signing key and a separate release configuration.
"# Instafocus" 
