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
gradlew.bat assembleDebug assembleDebugAndroidTest testDebugUnitTest lintDebug
gradlew.bat connectedDebugAndroidTest
```

The Compose launch-screen test runs on a connected Wear OS emulator or device;
the unit-test task currently has no test sources.

The wrapper distribution is Gradle 8.10.2.

The debug APK and instrumentation APK build, lint passes, and the launch-screen
test has passed on a Wear OS 4 emulator. No physical watch has been tested.

See `docs/EMULATOR.md` for the Galaxy Watch 6-class baseline.
