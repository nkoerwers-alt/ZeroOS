# FemboyOS

FemboyOS is an experimental fictional operating-system experience built as an Android application. It has its own interactive shell, app drawer, quick controls, settings, and simulated built-in apps.

> This is an app-based OS simulation. It does not replace Android, boot the device, or flash firmware.

## Preview features
- Custom home screen and live clock
- App drawer and app navigation
- Simulated control center (Wi-Fi, Bluetooth, airplane mode, brightness)
- Notification shade
- Accent colours and wallpaper atmospheres
- GitHub Actions build that attaches an installable APK to a GitHub Release

## Download
Open **Releases** and download `FemboyOS.apk` from the preview release.

## Build locally
Requires JDK 17, Android SDK 34, and Gradle 8.7.

```bash
cd android/ZeroOSApp
gradle wrapper --gradle-version 8.7
./gradlew :app:assembleDebug
```

APK: `android/ZeroOSApp/app/build/outputs/apk/debug/app-debug.apk`

## Project status
Early preview. Several built-in apps are interface prototypes and will gain functionality incrementally.
