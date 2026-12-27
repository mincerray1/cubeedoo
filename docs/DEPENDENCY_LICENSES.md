# Dependency and license inventory

This inventory covers direct dependencies present in Phase 0. It is not a
substitute for a Gradle dependency report or final release notice.

| Dependency | Role | Declared version | License |
|---|---|---|---|
| Android Gradle Plugin | Android build | 8.7.3 | Apache License 2.0 |
| Kotlin Gradle plugins | Kotlin compilation | 2.0.21 | Apache License 2.0 |
| AndroidX Activity Compose | Wear activity Compose integration | 1.9.3 | Apache License 2.0 |
| AndroidX Compose BOM | Align Compose UI library versions | 2024.12.01 | Apache License 2.0 |
| Wear Compose Foundation | Wear layout primitives | 1.4.0 | Apache License 2.0 |
| Wear Compose Material | Wear UI components | 1.4.0 | Apache License 2.0 |
| AndroidX Test Runner | Instrumentation test execution | 1.6.2 | Apache License 2.0 |
| AndroidX Test JUnit | JUnit 4 integration for Android instrumentation tests | 1.2.1 | Apache License 2.0 |
| Compose UI Test | Verifies the launch screen is rendered | Compose BOM | Apache License 2.0 |
| Gradle | Build wrapper distribution | 8.10.2 | Apache License 2.0 |

No TNoodle, cube-state, smart-cube protocol, BLE, Room, DataStore, Coroutines,
network, analytics, phone, or companion dependency is included in Phase 0.

Before distribution, generate resolved dependency reports and verify transitive
licenses against the actual Android SDK and Gradle dependency graph.
