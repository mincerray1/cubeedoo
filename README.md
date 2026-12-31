# cubeedoo

Cubeedoo is an offline-first Wear OS 3x3 speedcubing app. This repository is in
Phase 1: a minimal launchable Wear OS project and an independent 3x3 notation
parser. Scramble generation and cube-state execution are not yet implemented.

## Prerequisites

- JDK 17 or newer
- Android SDK with Wear OS emulator support
- `ANDROID_HOME` or `ANDROID_SDK_ROOT`
- An emulator image explicitly labeled for Wear OS

## Build and test

On Windows:

```text
gradlew.bat :core:cube-notation:check assembleDebug assembleDebugAndroidTest testDebugUnitTest lintDebug
gradlew.bat connectedDebugAndroidTest
```

The notation module's unit tests run on the JVM. The Compose launch-screen test
runs on a connected Wear OS emulator or device; the app's unit-test task
currently has no test sources.

The wrapper distribution is Gradle 8.10.2.

The debug APK and instrumentation APK build, lint passes, and the launch-screen
test has passed on a Wear OS 4 emulator. No physical watch has been tested.

See `docs/EMULATOR.md` for the Galaxy Watch 6-class baseline.

## Notation parser

The pure Kotlin parser accepts whitespace-separated `U`, `R`, `F`, `D`, `L`,
and `B` face turns with an optional ASCII `'` or `2` suffix. It reports the
invalid token and its zero-based index rather than returning a partial sequence.
Empty input produces an empty move list; it is not a generated scramble.
Rotations, wide turns, and cube-state validation are not implemented.
