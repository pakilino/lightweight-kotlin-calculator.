# Lightweight Kotlin Calculator

A small, offline Android calculator built with native Kotlin views and no third-party runtime dependencies.

## Features
- Addition, subtraction, multiplication and division
- Decimal numbers, parentheses and percentage
- Clear and backspace controls
- Calculation history for the current session
- Release build with R8 code shrinking and resource shrinking

## Build
Requires JDK 17, Android SDK 35 and Gradle 8.11.1.

```bash
gradle assembleDebug
gradle assembleRelease
```

The release APK is created at `app/build/outputs/apk/release/app-release-unsigned.apk`.

## GitHub Actions
Every push to `main`, or a manual run from the Actions tab, builds the release APK and uploads it as the `calculator-release-apk` artifact.
