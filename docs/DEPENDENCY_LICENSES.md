# Dependency and license inventory

This inventory covers direct dependencies present in Phase 0. It is not a
substitute for a Gradle dependency report or final release notice.

| Dependency | Role | Declared version | License |
|---|---|---|---|
| Android Gradle Plugin | Android build | 8.7.3 | Apache License 2.0 |
| Kotlin Gradle plugins | Kotlin compilation | 2.0.21 | Apache License 2.0 |
| JUnit | JVM unit tests only | 4.13.2 | Eclipse Public License 1.0 |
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
JUnit is used for the Phase 1 notation module's tests and is not an app runtime
dependency; its [published POM](https://repo.maven.apache.org/maven2/junit/junit/4.13.2/junit-4.13.2.pom)
declares the license above.

Before distribution, generate resolved dependency reports and verify transitive
licenses against the actual Android SDK and Gradle dependency graph.

## TNoodle candidate (not integrated)

The candidate for an offline 3x3 proof is
`org.worldcubeassociation.tnoodle:lib-scrambles:0.20.2`, published on
[Maven Central](https://repo.maven.apache.org/maven2/org/worldcubeassociation/tnoodle/lib-scrambles/0.20.2/).
The [published POM](https://repo.maven.apache.org/maven2/org/worldcubeassociation/tnoodle/lib-scrambles/0.20.2/lib-scrambles-0.20.2.pom)
declares GPL v3.0, as does the
[repository license](https://github.com/thewca/tnoodle-lib/blob/v0.20.2/LICENSE).
The [official Android sample](https://github.com/thewca/tnoodle-samples/blob/master/tnoodle-android/build.gradle.kts)
uses the same artifact, but its
[build configuration](https://github.com/thewca/tnoodle-samples/blob/master/buildSrc/src/main/kotlin/dependencies/Versions.kt)
uses version 0.17.0 and an older Android toolchain. It does not establish
compatibility of 0.20.2 with this project's Wear OS configuration.

The candidate's POM lists `lib-svglite` and `gwtexporter` as compile
dependencies, and `scrambler-min2phase`, `scrambler-threephase`,
`scrambler-sq12phase`, and `scrambler-fto3phase` as runtime dependencies.
Gradle may use the richer published module metadata instead of the POM;
the complete resolved graph, each transitive license, packaged resources, and
Android compatibility remain unverified. The
[upstream build configuration](https://github.com/thewca/tnoodle-lib/blob/v0.20.2/buildSrc/src/main/kotlin/configurations/Languages.kt)
targets Java 8 bytecode; this is not a substitute for an Android build.

GPL distribution obligations and the intended distribution model require
review before release; this inventory is not legal advice. No dependency has
been added. An offline on-watch generation proof, performance measurement,
and release license review remain open.
