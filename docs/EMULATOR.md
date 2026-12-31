# Wear OS emulator baseline

## Galaxy Watch 6 class

The repository baseline is a round Wear OS watch with a 432 x 432 viewport,
matching a Galaxy Watch 6-class form factor.

- Wear OS baseline: Wear OS 4-class / API 33 or nearest available SDK image
- Screen: round, 432 x 432
- Architecture: x86_64
- Google APIs: use the Play-enabled or Google APIs Wear OS image if available
- Phone pairing: not required for launch validation

The exact SDK package identifier varies by Android SDK release. Discover local
Wear OS images with:

```text
sdkmanager --list_installed
sdkmanager --list
```

Create an AVD only from an image that is explicitly labeled as a Wear OS system
image:

```text
avdmanager create avd --name galaxy-watch6-class --package "<wear-os-system-image-package>"
```

Then launch and install:

```text
emulator -avd galaxy-watch6-class
gradlew.bat installDebug
adb shell am start -n com.cubeedoo.wear/.MainActivity
```

## Validation

On 2026-12-31, a round 432 x 432 Wear OS 4 / API 33 x86_64 AVD booted and
passed `gradlew.bat connectedDebugAndroidTest` (one launch-screen test). The
debug app and test APKs also built and `lintDebug` passed. This is emulator
evidence only; no physical watch or GAN cube was tested.
