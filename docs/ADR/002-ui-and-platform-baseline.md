# ADR 002: Compose for Wear OS with a Galaxy Watch 6-class baseline

## Status

Accepted for Phase 0.

## Context

The product requires a native Wear OS app and identifies Samsung Galaxy Watch 6
and newer as the primary baseline. Phase 0 needs a target and emulator profile
before feature work.

## Decision

- Use Jetpack Compose for Wear OS and Wear Compose Material/Foundation.
- Set `compileSdk` and `targetSdk` to 35.
- Set `minSdk` to 30.
- Use a round 432 x 432, Galaxy Watch 6-class Wear OS 4/Android 13-class
  emulator baseline where an SDK-provided Wear OS system image is available.
- Keep manual workflows compatible with no phone or network dependency.

## Validation status

This decision is source configuration, not proof of device behavior. The emulator
profile and launch still require a local Android SDK, Wear OS system image,
Java 17, and Gradle. Those tools were unavailable in the initial environment.
