# cubeedoo

Cubeedoo is an offline-first Wear OS 3x3 speedcubing app. This repository is in
Phase 0: a minimal launchable Wear OS project and test setup only.

## Prerequisites

- JDK 17 or newer
- Android SDK with Wear OS emulator support
- `ANDROID_HOME` or `ANDROID_SDK_ROOT`
- An emulator image explicitly labeled for Wear OS

## Build and test

On Windows:

```text
gradlew.bat connectedDebugAndroidTest
gradlew.bat assembleDebug
```

The Compose launch-screen test runs on a connected Wear OS emulator or device.

The wrapper distribution is Gradle 8.10.2.

The initial environment in this repository has no `java`, `gradle`, `adb`,
`ANDROID_HOME`, or `ANDROID_SDK_ROOT`, so these commands cannot be validated
until the Android toolchain is installed.

See `docs/EMULATOR.md` for the Galaxy Watch 6-class baseline.
