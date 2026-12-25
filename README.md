# Quick Share Fire TV starter project

## Build an APK
1. Install Android Studio (with Android SDK Platform 35) on a computer.
2. Open this folder in Android Studio.
3. Let Gradle sync finish. Use JDK 17.
4. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
5. The debug APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

## Install on Fire TV
Enable ADB debugging on the Fire TV, connect from a computer with Android platform-tools,
then run `adb install -r app/build/outputs/apk/debug/app-debug.apk`.

## Important limitations
This is a cleaned-up starter implementation based on the uploaded Kotlin file.
It provides a Fire TV-friendly interface, file picker, and Android share-sheet handoff.
It does **not** implement Google's Quick Share protocol, Wi-Fi Direct transfer,
automatic nearby-device discovery, QR pairing, or a complete incoming transfer server.
The original uploaded file contained incomplete/invalid Kotlin and missing project files;
this project replaces those parts with a minimal buildable Android app structure.
