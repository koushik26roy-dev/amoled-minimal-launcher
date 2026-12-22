# Minimal AMOLED

A minimalist Android home launcher built with Kotlin and Jetpack Compose. It uses a pure `#000000` background and a searchable, alphabetically sorted text-only list of launchable apps.

## Build

Requirements: JDK 17 and an Android SDK with platform 35.

```bash
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

The checked-in Gradle bootstrap JAR reads `gradle/wrapper/gradle-wrapper.properties`, downloads the pinned Gradle 8.9 distribution on first use, caches it under `GRADLE_USER_HOME`, and forwards all arguments to Gradle. The GitHub Actions workflow provisions Java 17 and Android SDK 35 and uploads the debug APK.

## Set as your home app

Install the APK, press the device's Home button, and select **Minimal AMOLED** when Android asks which launcher to use. You can also choose it in Android Settings → Apps → Default apps → Home app (wording varies by device).

## Project configuration

- Android Gradle Plugin: 8.7.3
- Gradle: 8.9
- Kotlin: 2.0.21
- Compose BOM: 2024.12.01
- compileSdk / targetSdk: 35
- minSdk: 23
