# VolCo

Local-first Android utility for controlling, locking, scheduling, and restoring device volume levels.

## Features

- Control media, ring, notification, alarm, call, system, and Bluetooth volume streams
- Lock selected volume levels so external changes are automatically reverted
- Save and apply reusable volume profiles
- Schedule volume locks with active days, start times, and end times
- Restore configured volume levels after schedules finish
- Full-charge alarm and low-battery spoken alerts
- Light, dark, and system themes
- Local Room/DataStore persistence with no enabled analytics or cloud dependency

## Requirements

- Android 8.0 (API 26) or newer
- Do Not Disturb access for ring and notification volume control
- Notification permission for alerts and foreground-service notifications

## Technology

Kotlin · Jetpack Compose · Material 3 · Hilt · Room · DataStore · WorkManager

## Build

1. Open the project in Android Studio with JDK 21.
2. Allow Gradle to sync dependencies.
3. Run `./gradlew assembleDebug` (or `.\gradlew.bat assembleDebug` on Windows).

Release signing is intentionally not configured in the repository. Provide signing credentials through your secure local or CI environment before producing a distributable release build.

## Privacy

VolCo stores app data locally. Firebase dependencies are present only as commented future configuration and are not enabled in the current source.
