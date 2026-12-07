# iPhone Experience

An Android launcher prototype inspired by the translucent, layered visual language of modern iOS. It does not install iOS or replace Android.

## Features in this starter
- Android HOME launcher entry so it can be selected as the default home app.
- Arabic-first home screen with a glass-like dock, gradient wallpaper, app grid and clock.
- In-app Control Center visual prototype with Wi-Fi/Bluetooth/airplane/dark-mode demo toggles and sliders.
- App shortcuts for common apps and Android system activities.
- Lightweight Compose UI intended for Android 12+ devices.

## Important limitations
- The Control Center toggles and brightness/volume sliders are visual prototypes; they do not change protected system settings.
- App shortcuts try to open installed apps (Facebook, YouTube, WhatsApp, Instagram, Maps and Play Store) and use Android intents for common system apps. An app that is not installed will show a message.
- This is a launcher, not a replacement operating system. Android status/navigation bars and system permission boundaries remain Android's.

## Build
Open this folder in Android Studio (Hedgehog or newer), allow Gradle sync, then choose **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
Minimum Android version: Android 6.0 (API 23). Target SDK: 35.

## Install and select
Install the debug APK, press Home, and choose **iPhone Experience** as the Home app. You can switch back from Android Settings > Apps > Default apps > Home app.
