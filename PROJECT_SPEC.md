# cubeedoo — PROJECT_SPEC.md

> **Status:** Draft for implementation  
> **Product:** Offline-first, standalone-first 3×3 speedcubing timer for Wear OS  
> **Primary device:** Samsung Galaxy Watch 6 and newer  
> **Companion:** Optional Android phone application  
> **Working name:** cubeedoo  
> **Last updated:** 2026-12-28 (offline-first requirements)

---

## 1. Product summary

cubeedoo is a watch-first speedcubing application for 3×3×3 solving. It combines a fast manual timer, GAN smart-cube connectivity, official-style scramble generation, cube-state visualization, csTimer-inspired scramble progress/correction, solve reconstruction, automatic method-aware splits, and useful practice statistics.

The watch must support normal practice without a phone or internet connection, including in airplane mode. Supported GAN cubes connect directly to the watch over Bluetooth, which the user must enable when using a cube in airplane mode. The phone companion is optional and provides a more comfortable surface for detailed solve review, charts, settings, export/import, and backup.

### 1.1 Product principles

1. **Watch-first, standalone-capable.** Core timer, scramble, local history, statistics, and supported GAN connectivity must work on the watch.
2. **Timing reliability before decoration.** The timer must be responsive, resilient to screen changes, and based on monotonic clocks.
3. **One cube-state source of truth.** Scramble visualization, smart-cube synchronization, recovery, playback, and method analysis must use the same tested cube model.
4. **Raw data is valuable.** Preserve original move events and timestamps so analysis can be improved later.
5. **Offline-first and privacy-friendly.** No account, cloud backend, analytics, internet connection, or phone is required for normal practice and locally supported workflows.
6. **Cute, not cluttered.** Use a friendly pastel visual identity for navigation and summaries, but keep the active timer high-contrast and distraction-free.
7. **Modular and testable.** Core logic must not depend on Compose UI, Android lifecycle classes, BLE, or Room.

### 1.2 Target users

- Speedcubers practicing 3×3.
- Users who prefer a wrist-worn timer.
- GAN smart-cube owners who want move-level solve analysis.
- Users practicing CFOP, Roux, ZZ, or a custom method.

### 1.3 Reference product: csTimer

Use [csTimer](https://cstimer.net/) as a primary functional reference for speedcubing workflows, especially its smart-cube behavior. cubeedoo should reproduce the *user value and interaction concepts* in a native Wear OS design, not copy csTimer source code, assets, or branding. Review the live application and its [smart-cube connection guide](https://github.com/cs0x7f/cstimer/wiki/Use-csTimer-to-connect-to-smart-cubes---%E4%BD%BF%E7%94%A8csTimer-to-connect-to-smart-cubes) (use the canonical repository wiki URL in implementation notes) as part of product discovery.

Benchmark capabilities to consider:
- Bluetooth smart-cube pairing, remembered device selection, and MAC-address-assisted setup/decryption where required by a device protocol.
- Live virtual cube state synchronized with the physical cube.
- Scramble progress indication, showing which scramble moves have been completed and which remain.
- Wrong-turn detection and a dynamically calculated correction sequence to reach the intended scramble state.
- Automatic multi-phase timing for supported methods, including CFOP and Roux.
- Move-level solve review with high-resolution timestamps and reconstruction.
- Smart-cube operating modes for normal physical scrambling, virtual/training workflows, and continuous training where suitable.
- Configurable scramble-finished detection (manual confirmation, stable-state timeout, or a deliberate move gesture), plus cube-state validation on connection.
- Detection and warning for suspected missed/duplicated move events or hardware/state inconsistencies.
- Session management, customizable statistics, and method-specific solve analysis.

These are product benchmarks, not a promise that every csTimer feature belongs on the watch. Prioritize the features that are practical on a small screen; put detailed configuration and review in the optional phone companion.

### 1.4 Out of scope for initial product

- 2×2, 4×4, megaminx, and other puzzles.
- Official competition management or WCA result submission.
- Online leaderboards, social network, accounts, and cloud sync.
- Camera-based cube recognition.
- Algorithm trainer and AI coaching.
- Non-GAN smart cube protocols.
- Guaranteed support for every GAN hardware revision without physical verification.

---

## 2. Product decisions

| Area | Decision |
|---|---|
| Primary app | Native Wear OS app |
| Supported watch baseline | Galaxy Watch 6 and newer; verify each supported Wear OS version/device |
| Phone app | Optional companion, not required for core features |
| Language | Kotlin |
| UI | Jetpack Compose for Wear OS; Compose for phone |
| Architecture | Modular, layered, offline-first |
| Storage | Room / SQLite |
| Scrambles | TNoodle 3×3 scrambler, subject to license review |
| Smart cube | Direct BLE connection from watch; GAN protocol adapters |
| GAN coverage | Gen2, Gen3, Gen4 protocol families, with model/firmware compatibility matrix |
| Methods | CFOP, Roux, ZZ, and custom stage definitions |
| Puzzle scope | 3×3×3 only |
| Visual style | Cute pastel/kawaii, with restrained competition timer |
| Backend | None for initial releases |
| Phone-watch communication | Wear OS Data Layer API, optional |

### 2.1 Definition of “all GAN support”

“All GAN support” means implementing protocol adapters for the known GAN Gen2, Gen3, and Gen4 protocol families and maintaining a tested device compatibility matrix. It does **not** mean promising every GAN-branded cube, firmware revision, regional variant, or future model without testing.

The first hardware acceptance list should include representative devices from each protocol family. Expand the list as hardware becomes available.

### 2.2 Offline and standalone behavior

As their milestones are delivered, the watch must support these workflows without internet or a phone:

| Workflow | Offline watch requirement |
|---|---|
| Manual timing | Timer, inspection, and penalties use the local monotonic clock. |
| Scrambles | Generate scrambles locally and display notation and six-face diagrams. |
| GAN smart cubes | Connect directly over BLE to supported devices, record moves, and time solves; Bluetooth must be enabled. |
| Scramble recovery | Calculate and display correction paths locally using the observed cube state and target state. |
| Solve review | Store, reconstruct, and replay solves and moves locally. |
| Methods | Provide CFOP, Roux, ZZ, and custom stages and splits locally; retain the manual fallback and analyzer validation requirements in section 4.6. |
| Statistics | Calculate personal bests, Ao5, Ao12, Ao100, and other supported statistics locally. |
| Data and settings | Store and manage solve history, sessions, settings, and custom methods locally. |

These are product requirements, not claims that a feature or GAN model is already implemented or verified. The phone may offer richer visualizations and editing, but must not be a prerequisite for these workflows. Local persistence uses Room/SQLite for structured data and DataStore for simple preferences.

Cloud backup/synchronization and online leaderboards are out of scope for initial releases; if added later, they require internet and must remain optional. Internet-based app updates also require connectivity. Optional local watch-phone synchronization and user-initiated local export/import do not require a cloud service, although watch-phone synchronization requires the devices to communicate.

---

## 3. User experience and navigation

### 3.1 Watch information architecture

Keep the watch navigation shallow. The primary timer should be one interaction away from launch.

Primary destinations:

1. **Timer** — current scramble, timer, inspection, result.
2. **Stats** — session and all-time highlights.
3. **Cube** — GAN connection, battery, device status, scramble recovery.
4. **Settings** — timing mode, inspection, method, haptics, theme.

Solve detail and scramble details should be reachable from the timer result and recent history.

### 3.2 Main timer states

The timer is a state machine, not a collection of loosely coupled button handlers.

Required states:

- `IDLE`
- `INSPECTION`
- `READYING`
- `RUNNING`
- `STOPPED`
- `RESULT_REVIEW`
- `SMART_CUBE_WAITING`
- `SMART_CUBE_SOLVING`
- `ERROR_RECOVERY`

Valid transitions must be explicit and tested. Invalid input must not silently alter a solve.

### 3.3 Manual timing interaction

Support two user-selectable interaction modes:

**Hold-to-start (recommended default)**
1. User presses and holds the timer area.
2. A configurable ready threshold is reached (default 500 ms).
3. Ready feedback is shown using color and haptic feedback.
4. Releasing starts the timer.
5. A tap stops the timer.

**Tap-to-start**
1. Tap starts immediately.
2. Tap again stops.

Additional behavior:
- Optional WCA-style 15-second inspection.
- Configurable inspection duration and enable/disable.
- Inspection warning feedback at configurable remaining time.
- +2 and DNF penalties.
- Undo last stop/penalty action.
- Accidental stop confirmation or short undo window, configurable.
- Haptic feedback can be disabled.
- Screen-off, ambient mode, app pause, and process recreation must not corrupt elapsed time.
- Timer calculations use a monotonic time source, never wall-clock time.

### 3.4 Smart cube timing

Smart cube mode listens to validated cube-state and move events.

Minimum behavior:
- Detect the transition from scrambled state to first solve move.
- Start solve timing from a calibrated timestamp estimate.
- Detect solved state after the solve has begun.
- Stop timing automatically.
- Save raw events and final state.
- Avoid false starts from cube handling before the solve.
- Handle cube rotations separately from face turns where the protocol exposes orientation.
- Recover from brief notification gaps using protocol sequence counters / recent move history when available.
- If move history is incomplete or state is inconsistent, mark the solve as incomplete or require user review instead of inventing moves.

A setting may allow “start on first move” and another may allow “start after inspection.” Exact smart-cube semantics must be validated on physical devices.

Provide three conceptual smart-cube workflows, inspired by csTimer:
- **Normal mode:** user physically scrambles the cube until it matches the displayed scramble; solving begins only after the scramble is verified/marked complete.
- **Training mode:** for supported virtual or guided drills, initialize the virtual cube to the target training state and analyze only the requested subset of the solve. Do not imply that a physical cube has been scrambled when it has not.
- **Continuous training:** after a recognized target state is reached, prepare the next drill/solve with minimal interaction. This is optional and must be explicitly enabled.

### 3.5 Cute visual identity

Visual direction:
- Pastel lavender, mint, peach, cream, and sky blue.
- Rounded surfaces and friendly iconography.
- Small cube mascot / expressive cube illustrations.
- PB celebration animation, used only after a solve.
- Optional light and dark themes.
- Readable numeric timer with tabular digits.
- No distracting movement while the timer is running.

Accessibility requirements:
- Strong timer contrast.
- Dynamic type / scalable text where supported.
- Do not rely on color alone for status.
- Haptics and sound are optional.
- Touch targets appropriate for small round displays.
- Respect system reduced-motion settings where possible.

---

## 4. Functional requirements

Priority labels:
- **P0:** Required for first useful release.
- **P1:** Required for smart-cube and advanced analysis release.
- **P2:** Later enhancement.

### 4.1 Timer and solve management

| ID | Priority | Requirement | Acceptance criteria |
|---|---:|---|---|
| TIM-001 | P0 | Manual tap-to-start/stop timer | Start and stop produce a solve with millisecond precision in stored data; displayed precision is configurable. |
| TIM-002 | P0 | Hold-to-ready timer | Hold threshold is configurable; release starts only after ready state. |
| TIM-003 | P0 | Inspection | Inspection can be enabled/disabled; countdown and configured warnings are correct. |
| TIM-004 | P0 | Penalties | +2 and DNF can be applied, edited, and undone; raw time is retained. |
| TIM-005 | P0 | Persistent timing | Screen changes, ambient mode, and activity recreation do not reset or materially distort an active timer. |
| TIM-006 | P0 | Solve history | Every completed solve is persisted locally and survives app restart. |
| TIM-007 | P0 | Sessions | Users can create, rename, select, and finish practice sessions. |
| TIM-008 | P1 | Smart cube auto-timing | Supported GAN cube starts/stops a solve according to configured rules. |
| TIM-009 | P1 | Solve correction | User can edit time, penalty, method, notes, and splits. |
| TIM-010 | P1 | Recovery from interruptions | BLE disconnect or app interruption is recorded; app offers a safe recovery/review path. |

### 4.2 Scramble generation and display

| ID | Priority | Requirement | Acceptance criteria |
|---|---:|---|---|
| SCR-001 | P0 | Generate 3×3 scrambles with TNoodle | Scramble generation works offline on watch; generation version is stored. |
| SCR-002 | P0 | Parse standard notation | Parser supports U/D/L/R/F/B, prime, 2, whitespace, and rejects invalid tokens. |
| SCR-003 | P0 | Six-face diagram | Diagram is derived from applying scramble to solved state, not a separately randomized illustration. |
| SCR-004 | P0 | Scramble lifecycle | Current scramble remains associated with the solve; next/previous behavior is predictable. |
| SCR-005 | P1 | Scramble verification | For a smart cube, compare observed cube state with target scramble state, accounting for whole-cube orientation. |
| SCR-006 | P1 | Scramble recovery | Compute a legal move sequence from current state to target state and update guidance as moves occur. |
| SCR-007 | P1 | Scramble history | Users can revisit previous scrambles and their related solves. |
| SCR-008 | P2 | Share scramble | Phone app can share scramble notation and diagram. |

Scramble correctness requirements:
- Use the same internal cube-state model used by smart cube integration.
- Document face ordering and color scheme.
- Support whole-cube rotations as orientation transforms, not as face turns.
- Include deterministic unit tests using known move sequences.
- Never label a scramble “verified” unless the observed state matches the expected target state after orientation normalization.

### 4.3 GAN smart cube

| ID | Priority | Requirement | Acceptance criteria |
|---|---:|---|---|
| GAN-001 | P1 | Scan and connect | User can scan, select, connect, disconnect, and reconnect to a supported GAN cube. |
| GAN-001a | P1 | Remembered devices | Save a local device record and allow reconnecting to a previously used cube without repeating setup where Android and the device permit it. |
| GAN-001b | P1 | MAC-assisted setup | Where a GAN protocol requires a MAC address for key derivation/decryption, provide a clearly explained manual entry path and store it locally; automatically obtain the address only when the OS/device exposes the correct stable address. |
| GAN-002 | P1 | Protocol adapters | Gen2, Gen3, and Gen4 are separate adapters behind a common interface. |
| GAN-003 | P1 | Device information | Show model/name where available, protocol family, connection state, and battery when available. |
| GAN-004 | P1 | Move stream | Receive and normalize face-turn events with sequence/order information where available. |
| GAN-005 | P1 | Facelet/cube state | Read or derive current cube state and compare against move-derived state. |
| GAN-006 | P1 | Clock calibration | Store host and cube timestamps; estimate offset/drift and derive corrected event times. |
| GAN-007 | P1 | Gap detection | Detect missing, duplicated, or out-of-order events; request state/history refresh if protocol supports it. |
| GAN-008 | P1 | Reconnection | A reconnect must reconcile state before resuming a solve; never silently append uncertain moves. |
| GAN-009 | P1 | Compatibility matrix | Each tested model/firmware/protocol combination has a recorded pass/fail status. |

The common adapter must not expose vendor-specific byte formats to the rest of the application.

### 4.4 Scramble progress and correction (csTimer-inspired)

This is distinct from general scramble recovery. The app should track the physical cube while the user performs the generated scramble and visually indicate progress through the original scramble sequence.

Requirements:
- Show completed scramble moves separately from remaining moves (e.g. dim/underline/check completed tokens; keep the exact notation visible).
- Maintain the expected cube state after every prefix of the scramble.
- When the observed physical cube state matches a later prefix, advance progress accordingly, including when the user performs a sequence quickly and notifications arrive in a burst.
- If the cube state no longer matches the expected prefix, show that the scramble has diverged and calculate a correction sequence from the current state to the intended target state.
- Update the correction sequence after each confirmed move; do not assume the user will follow the original scramble backwards.
- Provide a clear “scramble complete” confirmation only when the live cube state matches the target after orientation normalization.
- Provide a manual “mark scrambled” action as a fallback.
- Support configurable scramble-finished policies: explicit user confirmation, a stable/no-move interval, and an optional deliberate move gesture if the protocol and hardware make it reliable.
- Do not mistake normal cube rotations for scramble turns.

Acceptance criteria:
- Correctly highlight progress when the user follows the scramble exactly.
- Detect a wrong turn and provide a valid correction path to the intended target state.
- Recover if the user performs several scramble moves before the app updates its display.
- Never mark the cube scrambled solely because a timeout elapsed if the actual state does not match the target.
- If the current state is uncertain because of a BLE event gap, request/reconcile a fresh cube snapshot before giving guidance.

### 4.5 Solve reconstruction and replay

| ID | Priority | Requirement | Acceptance criteria |
|---|---:|---|---|
| REP-001 | P1 | Raw move event capture | Store normalized move, sequence number, host timestamp, cube timestamp, and source metadata. |
| REP-002 | P1 | Reconstruct solve | Applying recorded moves to the scramble state produces the recorded final state. |
| REP-003 | P1 | Playback | User can play, pause, step forward/backward, and change playback speed. |
| REP-004 | P1 | Timeline | Show move sequence and time position; tap a move to seek. |
| REP-005 | P1 | TPS | Calculate move count and TPS using documented definitions. |
| REP-006 | P1 | Pause analysis | Identify time gaps between moves; thresholds are configurable and raw data remains unchanged. |
| REP-007 | P1 | Data integrity | If moves do not reconstruct the final cube state, flag the solve for review. |

Playback should initially be implemented using a 2D cube renderer. A 3D renderer is optional and must not block the first reconstruction release.
The watch must provide offline reconstruction and playback controls; the phone may provide a larger, more detailed view.

### 4.6 Solving methods and stage splits

Initial method templates:
- CFOP: Cross, F2L Pair 1–4, OLL, PLL.
- Roux: First Block, Second Block, CMLL, LSE. Optional finer-grained LSE stages can be configured later.
- ZZ: EOLine, F2L, LL.
- Custom: user-defined ordered stages and detection mode.

Requirements:
- Method definitions and stages are data-driven.
- Users can select a default method and override it per solve.
- Every stage has a name, order, color/icon, and detection strategy.
- A stage boundary stores an absolute timestamp relative to the solve, not just a duration.
- Stage duration is calculated from adjacent boundaries.
- Manual correction is always available.
- Analyzer confidence and detection source are stored.
- No analyzer may fabricate a split when it cannot confidently identify the transition.
- Method selection, custom method/stage management, and available manual split correction must be usable on the watch offline.

**CFOP analysis details**
- Cross complete: all four cross edges are correctly solved relative to the chosen cross color and center orientation.
- F2L pair complete: each target corner-edge pair is correctly paired and inserted into its corresponding slot.
- Track four pair completion events independently, even if the user solves pairs in a different order.
- OLL complete: last-layer pieces have the required orientation.
- PLL complete: all pieces are permuted into solved state.
- Account for cube rotations and color-neutral solving configuration.
- Allow the user to choose cross color policy: fixed white by default, or color-neutral/selected color.

**Important limitation:** Stage recognition is not equivalent to detecting a fixed move count. It requires cubie-level state analysis and method-specific rules. For the first method-analysis release, CFOP is the required fully implemented analyzer. Roux and ZZ may initially use manually editable split markers until their analyzers pass the same correctness standard.

### 4.7 Statistics

| ID | Priority | Requirement | Acceptance criteria |
|---|---:|---|---|
| STA-001 | P0 | Single, best, worst, mean | Values match unit-tested reference calculations. |
| STA-002 | P0 | Ao5 and Ao12 | WCA-style trimmed average: remove one fastest and one slowest result, average remaining results. |
| STA-003 | P0 | DNF and +2 | Penalties follow documented average rules; DNF handling is tested. |
| STA-004 | P1 | Ao50 and Ao100 | Rolling and best windows are calculated correctly. |
| STA-005 | P1 | Mo3 and custom averages | User can choose supported window and aggregation type. |
| STA-006 | P1 | Session and all-time stats | Session values are isolated; all-time values aggregate eligible solves. |
| STA-007 | P1 | Progress graphs | Plot solve times and rolling averages over time. |
| STA-008 | P1 | Method stage stats | Cross/F2L/OLL/PLL and other method stages have averages and trends. |
| STA-009 | P1 | Practice volume | Show solves per day/week/month. |
| STA-010 | P2 | Advanced consistency metrics | Standard deviation, distribution, percentile, and trend metrics are clearly defined. |

Statistics definitions:
- **Single:** one solve's final time after penalty.
- **Mean:** arithmetic mean of eligible final times; define and document DNF handling.
- **AoN:** for WCA-style trimmed averages, remove one fastest and one slowest result. If a DNF is present, it is treated as the slowest result unless multiple DNFs make the average DNF according to the applicable rule.
- **MoN:** arithmetic mean of the selected N solves, with documented DNF handling.
- **PB:** personal best single and personal best rolling average are separate records.
- **TPS:** define whether rotations are excluded and whether pauses are included in elapsed time. Default: count face turns only; calculate using solve elapsed time.

The app must clearly distinguish current rolling average from best average.

### 4.8 Phone companion

Phone app is optional and must not be required for watch operation.

P1 companion features:
- Detailed solve history and search/filter.
- Full-size 2D/3D playback and move timeline.
- Detailed statistics and charts.
- Session management.
- Method and stage configuration.
- GAN device compatibility/help information.
- Export/import and local backup.
- Watch settings management where practical.

Watch-phone communication:
- Use Wear OS Data Layer API for supported watch/phone synchronization.
- Treat each device database as local storage; synchronize explicit records/events rather than attempting to share a SQLite database file.
- Define conflict handling and stable UUIDs.
- The phone app must gracefully indicate when the watch is unavailable.
- No account or remote server is required.

---

## 5. Technical architecture

### 5.1 Architecture overview

Use a modular, layered architecture. Core modules are Kotlin/JVM where possible; Android-specific functionality lives in platform modules.

```text
cubeedoo
│
├── app-wear
│   ├── Wear OS navigation and screens
│   ├── app lifecycle / foreground behavior
│   └── dependency wiring
│
├── app-mobile (optional)
│   ├── phone UI
│   ├── charts and detailed review
│   └── companion synchronization
│
├── core
│   ├── cube-model
│   ├── cube-notation
│   ├── cube-render
│   ├── cube-solver
│   ├── scramble
│   ├── timer
│   ├── solve-analysis
│   ├── statistics
│   └── domain
│
├── data
│   ├── database
│   ├── repository
│   ├── export
│   └── sync
│
├── device
│   ├── bluetooth-core
│   └── gan
│       ├── protocol-common
│       ├── gen2
│       ├── gen3
│       └── gen4
│
└── feature (or app-wear feature packages)
    ├── timer
    ├── scramble
    ├── statistics
    ├── solve-review
    ├── cube-connection
    └── settings
```

### 5.2 Dependency direction

Allowed:
- UI → domain/use cases.
- Domain → core models/interfaces.
- Data → domain interfaces and database implementation.
- GAN adapters → Bluetooth abstractions and cube-domain types.
- App modules → feature, data, and platform implementations.

Not allowed:
- Cube engine importing Android classes.
- Statistics importing Compose.
- Domain logic accessing Room DAOs directly.
- UI implementing GAN protocol parsing.
- Method analyzers depending on BLE event packet structures.

### 5.3 Recommended stack

| Concern | Choice |
|---|---|
| Language | Kotlin |
| Build | Gradle Kotlin DSL |
| UI | Jetpack Compose for Wear OS |
| Phone UI | Jetpack Compose |
| Async/event streams | Kotlin Coroutines and Flow |
| Dependency injection | Prefer manual constructor injection initially; add DI only if complexity warrants it |
| Persistence | Room / SQLite |
| Settings | DataStore |
| BLE | Android Bluetooth LE GATT APIs |
| Watch-phone sync | Wear OS Data Layer API |
| Unit tests | JUnit |
| Assertions/property tests | Kotlin test libraries; property-based library only if justified |
| UI tests | Compose UI testing |
| Static analysis | Android/Kotlin lint and formatting |
| Charts | Compose Canvas or a small maintained library |
| 2D cube | Custom Compose Canvas renderer |
| 3D cube | Later; evaluate a maintained renderer only when required |

Avoid adding a backend, analytics SDK, account system, or heavy game engine for the initial product.

### 5.4 Clock and timing model

Use monotonic clocks for all elapsed-time calculations.

- On Android, use `SystemClock.elapsedRealtimeNanos()` or an equivalent monotonic source.
- Never calculate solve duration by subtracting wall-clock `Date` values.
- Persist wall-clock timestamps separately for history display.
- Store raw monotonic event timestamps for the active boot/session where meaningful.
- On process/device restart, recover an active solve as interrupted; do not assume monotonic timestamps remain comparable across reboot.
- For smart cubes, store both cube-provided and host-received timestamps.
- Fit a clock mapping from cube time to host monotonic time using multiple paired samples.
- Store calibration parameters and quality/residual information.
- Recompute corrected event times from raw timestamps; never overwrite the raw values.

### 5.5 Cube-state model

Use a cubie representation as the canonical state:
- Corner permutation (8 entries).
- Corner orientation (8 entries).
- Edge permutation (12 entries).
- Edge orientation (12 entries).
- Optional orientation transform / reference frame.

A facelet representation may be derived for rendering and protocol interchange.

Requirements:
- Define a canonical face order (e.g. U, R, F, D, L, B).
- Define canonical color mapping.
- Define move direction and notation semantics.
- Support face turns and whole-cube rotations distinctly.
- Validate legal-state constraints (permutation parity, orientation sums, piece uniqueness).
- Normalize orientation before comparing cube states.
- Include a documented mapping from each GAN protocol's state representation into the canonical model.

### 5.6 Scramble engine

Create a `ScrambleProvider` interface:

```kotlin
interface ScrambleProvider {
    suspend fun generateThreeByThree(): GeneratedScramble
    val generatorId: String
    val generatorVersion: String
}
```

`GeneratedScramble` should include:
- UUID.
- Puzzle type (`333`).
- Notation string.
- Generator ID and version.
- Generated-at wall-clock timestamp.
- Optional seed only if the underlying generator exposes a meaningful reproducible seed.
- Parsed move list.
- Resulting target cube state or a reproducible way to derive it.

Bundle TNoodle's 3×3 scrambler implementation and any required runtime resources with the watch app so generation works without a network API, phone, or runtime download. Before distribution:
1. Inspect the exact repository/module and dependency licenses.
2. Identify transitive dependencies and their licenses.
3. Determine whether the intended distribution model can comply with the applicable license.
4. Keep license notices and source-offer obligations where applicable.
5. If proprietary distribution is intended and the license is incompatible with the business model, stop and obtain legal guidance or choose a compatible alternative. Do not silently substitute a different generator while claiming TNoodle.

Do not use an arbitrary random move sequence as a substitute for TNoodle's 3×3 random-state scrambles.

### 5.7 GAN BLE abstraction

Common interface:

```kotlin
interface SmartCubeAdapter {
    val protocolFamily: GanProtocolFamily
    val deviceInfo: Flow<SmartCubeInfo>
    val connectionState: StateFlow<ConnectionState>
    val events: Flow<SmartCubeEvent>

    suspend fun connect(device: BluetoothDeviceHandle)
    suspend fun disconnect()
    suspend fun requestCurrentState(): CubeState?
    suspend fun readBatteryLevel(): Int?
}
```

Suggested event model:

```kotlin
sealed interface SmartCubeEvent {
    data class Move(
        val move: CubeMove,
        val cubeTimestamp: Long?,
        val hostReceivedElapsedNanos: Long,
        val sequence: Long?
    ) : SmartCubeEvent

    data class StateSnapshot(
        val state: CubeState,
        val cubeTimestamp: Long?,
        val hostReceivedElapsedNanos: Long
    ) : SmartCubeEvent

    data class OrientationChanged(
        val orientation: CubeOrientation,
        val hostReceivedElapsedNanos: Long
    ) : SmartCubeEvent

    data class BatteryChanged(val percent: Int?) : SmartCubeEvent
    data class Disconnected(val reason: String?) : SmartCubeEvent
    data class ProtocolWarning(val message: String) : SmartCubeEvent
}
```

Protocol adapter responsibilities:
- BLE service/characteristic discovery.
- Authentication/decryption if required by the protocol.
- Accept protocol-specific identity/key material, including a user-supplied MAC address when required for decryption. Do not assume the BLE address exposed by Android is always the exact public MAC used by a vendor key-derivation scheme.
- Packet parsing.
- Move decoding.
- Cube timestamp decoding.
- Sequence counter handling.
- State snapshot decoding.
- Battery reading where supported.
- Protocol-specific recovery behavior.

The domain layer receives normalized events only.

### 5.8 GAN pairing and identity flow

Pairing UX should follow a csTimer-like discover/select/connect flow, adapted to Wear OS:
1. User opens Cube settings and chooses “Connect a cube”.
2. App scans for nearby BLE devices with a short, bounded scan window.
3. Show candidate name, signal strength, and protocol/model guess where available.
4. User selects a device.
5. Adapter performs service discovery and protocol identification.
6. If that protocol requires a MAC address or other identity material for decryption, explain why and request the value. Include formatting/validation and a help link/instructions for finding it in the manufacturer's app.
7. Verify successful decryption by reading a valid state snapshot and receiving a valid move event; do not treat GATT connection alone as successful pairing.
8. Save a local remembered-device profile and provide rename, forget, reconnect, and test-connection actions.

Security/privacy rules:
- Treat the MAC address as device-identifying data. Store it only locally and do not include it in normal solve exports.
- Do not assume Android always exposes a stable hardware MAC; BLE privacy addresses and OS permission behavior vary.
- Keep protocol key derivation inside the relevant GAN adapter. Never log MAC addresses, keys, or decrypted secrets.
- If manual MAC entry is not required for a protocol, do not ask for it.

### 5.9 Solve lifecycle service

A single domain coordinator should own smart solve lifecycle:
- Bind the selected scramble and session.
- Track expected scramble state.
- Track live cube state.
- Detect first solve move according to selected timing policy.
- Record raw move events.
- Detect solved state.
- Close solve and calculate derived information.
- Flag gaps, mismatches, or invalid state.
- Persist the solve and events transactionally.

A state transition must be idempotent. Duplicate BLE notifications must not create duplicate solves or duplicate moves.

---

## 6. Database schema

Use Room with UUID primary keys. Use integer milliseconds/nanoseconds for durations and timestamps where appropriate. Store notation and structured data in normalized tables; avoid relying on opaque JSON blobs for core queryable data.

### 6.1 `sessions`

| Column | Type | Notes |
|---|---|---|
| id | TEXT | UUID primary key |
| name | TEXT | User-visible session name |
| method_id | TEXT nullable | Default method for session |
| created_at_epoch_ms | INTEGER | Wall-clock timestamp |
| ended_at_epoch_ms | INTEGER nullable | Null while active |
| is_archived | INTEGER | Boolean |
| notes | TEXT nullable | Optional |

### 6.2 `scrambles`

| Column | Type | Notes |
|---|---|---|
| id | TEXT | UUID primary key |
| puzzle_type | TEXT | Initially `333` |
| notation | TEXT | TNoodle notation |
| generator_id | TEXT | e.g. `tnoodle` |
| generator_version | TEXT | Exact version/build |
| generated_at_epoch_ms | INTEGER | Wall-clock timestamp |
| target_state_encoding | TEXT nullable | Versioned canonical state encoding |
| verification_status | TEXT | `not_checked`, `matched`, `mismatch`, `invalid` |

### 6.3 `solves`

| Column | Type | Notes |
|---|---|---|
| id | TEXT | UUID primary key |
| session_id | TEXT nullable | FK sessions |
| scramble_id | TEXT nullable | FK scrambles |
| method_id | TEXT nullable | FK methods |
| cube_device_id | TEXT nullable | FK cube_devices |
| timing_mode | TEXT | `manual` / `smart_cube` |
| started_at_epoch_ms | INTEGER nullable | Wall-clock start |
| completed_at_epoch_ms | INTEGER nullable | Wall-clock completion |
| raw_time_ms | INTEGER nullable | Before penalty |
| penalty | TEXT | `none`, `plus_two`, `dnf` |
| final_time_ms | INTEGER nullable | Null for DNF |
| status | TEXT | `complete`, `interrupted`, `needs_review`, `deleted` |
| move_count | INTEGER nullable | Derived |
| face_turn_count | INTEGER nullable | Derived |
| tps | REAL nullable | Derived |
| is_personal_best_single | INTEGER | Cached flag; recomputable |
| notes | TEXT nullable | User notes |
| created_at_epoch_ms | INTEGER | Record creation |

### 6.4 `solve_moves`

| Column | Type | Notes |
|---|---|---|
| id | TEXT | UUID primary key |
| solve_id | TEXT | FK solves |
| sequence_number | INTEGER | Unique within solve |
| move_notation | TEXT | Normalized move |
| cube_timestamp_raw | INTEGER nullable | Original cube clock value |
| host_elapsed_realtime_ns | INTEGER | Host monotonic receive time |
| corrected_elapsed_ns | INTEGER nullable | Calibrated time |
| event_source | TEXT | `gan`, `manual`, `import` |
| protocol_sequence | INTEGER nullable | Vendor sequence/counter |
| is_rotation | INTEGER | Whole-cube rotation marker |
| validation_status | TEXT | `valid`, `duplicate`, `gap_suspected`, `invalid` |

Unique index: `(solve_id, sequence_number)`.

### 6.5 `solve_splits`

| Column | Type | Notes |
|---|---|---|
| id | TEXT | UUID primary key |
| solve_id | TEXT | FK solves |
| stage_id | TEXT nullable | FK method_stages |
| stage_key | TEXT | Stable stage key snapshot |
| stage_name | TEXT | Snapshot for historical stability |
| stage_order | INTEGER | Order |
| start_offset_ms | INTEGER | Relative to solve start |
| end_offset_ms | INTEGER | Relative to solve start |
| duration_ms | INTEGER | Derived/cached |
| detection_source | TEXT | `automatic`, `manual`, `imported` |
| confidence | REAL nullable | 0.0–1.0 if available |
| is_user_corrected | INTEGER | Boolean |

A solve may have multiple events for independently completed F2L pairs. Use a stable stage key such as `f2l_pair_1` through `f2l_pair_4`.

### 6.6 `methods`

| Column | Type | Notes |
|---|---|---|
| id | TEXT | Stable ID (`cfop`, `roux`, `zz`, UUID for custom) |
| name | TEXT | Display name |
| is_builtin | INTEGER | Boolean |
| is_enabled | INTEGER | Boolean |
| created_at_epoch_ms | INTEGER | Timestamp |

### 6.7 `method_stages`

| Column | Type | Notes |
|---|---|---|
| id | TEXT | UUID primary key |
| method_id | TEXT | FK methods |
| stage_key | TEXT | Stable key |
| name | TEXT | Display name |
| stage_order | INTEGER | Sort order |
| detection_strategy | TEXT | `cfop_cross`, `cfop_f2l_pair`, `cfop_oll`, `cfop_pll`, `manual`, etc. |
| config_json | TEXT | Versioned stage configuration |
| is_enabled | INTEGER | Boolean |

### 6.8 `cube_devices`

| Column | Type | Notes |
|---|---|---|
| id | TEXT | UUID primary key |
| display_name | TEXT | User-defined/display name |
| manufacturer | TEXT | `GAN` |
| model_identifier | TEXT nullable | Advertised or detected model |
| protocol_family | TEXT | `gen2`, `gen3`, `gen4`, `unknown` |
| device_identifier | TEXT | Local identifier; avoid exposing unnecessarily |
| firmware_version | TEXT nullable | If readable |
| last_connected_at_epoch_ms | INTEGER nullable | Timestamp |
| is_favorite | INTEGER | Boolean |

Do not store Bluetooth addresses in exported files unless explicitly needed and user-approved.

### 6.9 `clock_calibrations`

| Column | Type | Notes |
|---|---|---|
| id | TEXT | UUID primary key |
| solve_id | TEXT nullable | FK solves |
| cube_device_id | TEXT | FK cube_devices |
| slope | REAL | Cube-to-host clock scale |
| intercept_ns | REAL | Offset |
| sample_count | INTEGER | Number of calibration pairs |
| residual_ns | REAL nullable | Fit quality |
| created_at_epoch_ms | INTEGER | Timestamp |

### 6.10 `app_settings`

Use DataStore for simple preferences such as:
- Default method.
- Timing mode.
- Inspection enabled/duration.
- Hold threshold.
- Haptics.
- Theme.
- Timer precision.
- Default cross color.
- Smart-cube start policy.
- Scramble display preference.

### 6.11 Data integrity and migrations

- Use Room migrations; do not use destructive migration in production.
- Version the cube-state encoding and method-stage configuration.
- Keep raw move events immutable after capture; user corrections should be represented as corrections/derived data or an explicit edited event history.
- Use transactions when saving a solve and its moves/splits.
- Add indexes for solve date, session, method, scramble, and solve-move ordering.
- Provide export/import with schema version and validation.
- Deleting a session must not unexpectedly delete solves unless the user confirms the intended cascade behavior.

---

## 7. Scramble recovery design

### 7.1 Goal

When a user loses track of a scramble, the app reads the current GAN cube state and guides the user from that state to the exact target state for the active scramble.

### 7.2 Algorithm

1. Generate target state by applying the TNoodle scramble to the canonical solved state.
2. Read current cube state from GAN.
3. Normalize current and target states to a consistent orientation.
4. Validate both states.
5. Compute a solution for the transformation from current state to target state.
6. Display the next move and a remaining sequence.
7. Listen for cube events and apply them to the current state.
8. Recompute or advance guidance after each confirmed move.
9. Finish only when the live cube state matches the target state.

Bundle a proven 3×3 solver (e.g. a Kociemba two-phase implementation) and its required runtime resources with the watch app behind a `CubeSolver` interface. Recovery must not depend on a remote solver, phone, or runtime download. Confirm license, on-watch storage, and performance before selecting a library.

### 7.3 Recovery acceptance criteria

- Correctly recover from a cube that is partway through the scramble.
- Correctly recover when extra moves have been made.
- Correctly handle a cube rotated in the user's hands.
- Detect an impossible/invalid state and explain that recovery cannot proceed.
- Do not mark complete based solely on executing the originally generated inverse scramble.
- Reconcile against a fresh cube state after a disconnect.
- Provide a “restart scramble” option if state confidence is low.

### 7.4 Guidance UX

Show:
- Target six-face diagram.
- Current six-face diagram.
- Next recommended move.
- Remaining move sequence.
- Progress indicator.
- “Cube aligned” confirmation.

The recovery sequence is a valid solution, not necessarily a mathematically shortest sequence unless the selected solver guarantees optimality. UI wording must not promise “shortest” without proof.

---

## 8. Method analysis design

### 8.1 General analyzer interface

```kotlin
interface MethodAnalyzer {
    val methodId: String

    fun analyze(
        scrambleState: CubeState,
        events: List<NormalizedMoveEvent>,
        finalState: CubeState
    ): MethodAnalysisResult
}
```

Analysis result should include:
- Stage boundary events.
- Stage completion timestamps.
- Detection source.
- Confidence.
- Warnings.
- Analyzer version.

### 8.2 CFOP

Required first automatic analyzer.

Cross:
- Support fixed white cross by default.
- Allow user-selected cross color.
- Determine whether all four cross edges are correctly solved relative to centers.
- Detect the first timestamp where cross becomes complete.

F2L:
- Identify four corner-edge pairs and their target slots.
- Track each pair independently.
- Record first completion time for each pair.
- Do not require pairs to be completed in a fixed order.
- Define behavior if a pair is temporarily solved and later disturbed. Default: record first completion and flag later disturbance in advanced analysis; do not silently rewrite the milestone.

OLL:
- Determine whether all last-layer pieces are oriented.
- Use the selected last-layer face and cube orientation.
- Detect transition from not-oriented to oriented.

PLL:
- Determine whether the cube reaches solved state after OLL.
- The final PLL boundary should align with solve completion unless the user edits it.

### 8.3 Roux and ZZ

Implement stage templates immediately, but gate automatic analysis behind explicit acceptance tests.

Roux:
- First block.
- Second block.
- CMLL.
- LSE.

ZZ:
- EOLine.
- F2L.
- Last layer.

If automatic stage recognition is not ready, provide manual split markers with the same stage names. Do not advertise automatic recognition until validated.

### 8.4 Custom methods

Users can:
- Create a method.
- Add, rename, reorder, and disable stages.
- Choose manual or supported automatic detection.
- Assign a display color.
- Set a default method for a session.

---

## 9. Statistics rules

### 9.1 Average engine

Create a pure Kotlin `AverageCalculator` module. It must be independent of Room and UI.

Input should be an ordered list of solve results containing raw time and penalty. Output should include:
- Value or DNF.
- Number of solves considered.
- Which solves were excluded from trimmed average.
- Rule/version used.

Test:
- Ao5 with all valid solves.
- Ao5 with one +2.
- Ao5 with one DNF.
- Ao5 with multiple DNFs.
- Tied fastest/slowest times.
- Incomplete windows.
- Custom window sizes.
- Session boundary behavior.

Do not silently mix DNF, interrupted, deleted, or incomplete solves into averages.

### 9.2 Performance dashboards

Watch:
- Current Ao5/Ao12.
- Best Ao5/Ao12.
- Current and best Ao100 once advanced statistics are delivered.
- Best single.
- Session mean.
- Last 5 solves.

Phone:
- Ao5/Ao12/Ao50/Ao100.
- Best and current rolling averages.
- Solve-time graph.
- Stage average graphs.
- TPS graph.
- Session comparisons.
- Practice frequency.
- Distribution and consistency.

All charts must be based on the same domain statistics engine.

---

## 10. Permissions, lifecycle, and reliability

### 10.1 BLE permissions

Implement the correct Bluetooth permissions for each supported Android/Wear OS API level. On newer Android versions, request the applicable nearby-device permissions (including scan/connect as required). Handle older API behavior separately.

Permission UX:
- Explain why Bluetooth access is required.
- Request only permissions needed for the feature.
- Provide a recoverable path if denied.
- Do not request location permission unless a specific OS version/API requirement makes it unavoidable; document the exact reason if so.

### 10.2 Lifecycle

- Active timing must use a reliable monotonic clock.
- Keep the screen awake only when required and within platform guidance.
- Use a suitable foreground execution strategy for ongoing BLE/timing where required by Wear OS policies.
- Handle app backgrounding, screen-off, ambient mode, watch restart, Bluetooth toggle, and permission revocation.
- Do not rely on an Activity staying alive for a solve.
- Persist enough state to recover gracefully after process death.
- Never fabricate missing move events after reconnection.

### 10.3 Battery

- Avoid continuous high-frequency polling when notifications are available.
- Use protocol-supported event notifications and sensible state refresh intervals.
- Stop scans after connection or timeout.
- Avoid unnecessary screen redraws.
- Measure battery use during a 30-minute practice session.

---

## 11. Milestones and delivery plan

Milestones are ordered by risk. The GAN and TNoodle proof-of-concept work should begin early, even while the first timer UI is being developed.
For a task-sized, dependency-ordered breakdown of these milestones, see
[`DEVELOPMENT_PLAN.md`](./DEVELOPMENT_PLAN.md). This roadmap clarifies sequencing
without changing the requirements or acceptance criteria below.

### M0 — Project setup and technical risk spike

Deliverables:
- Android Studio/Gradle project.
- Wear OS target configuration.
- Watch emulator build.
- TNoodle integration proof.
- GAN BLE protocol proof on at least one physical device, if hardware is available.
- License inventory.
- Cube-state model decision.

Acceptance criteria:
- Debug build installs and launches on a Galaxy Watch 6-class emulator/device.
- TNoodle generates a 3×3 scramble offline.
- Scramble parses and produces a valid internal cube state.
- A physical GAN device can be discovered and at least one supported protocol can be connected/read, or a documented blocker is produced.
- Exact dependency licenses are documented before distribution planning.
- Architecture decisions are recorded in `docs/ADR/`.

### M1 — Standalone manual timer MVP

Deliverables:
- Cute theme and timer screen.
- Manual tap and hold-to-ready modes.
- Inspection and penalties.
- Scramble generation and display.
- Local Room database.
- Sessions and solve history.
- Basic stats: single, PB, mean, Ao5, Ao12.

Acceptance criteria:
- User can complete 100 consecutive manual solves without losing a recorded result.
- Timer does not reset during screen-off/ambient transitions.
- App restart does not corrupt completed solves.
- Ao5/Ao12 match reference test cases.
- All core functions work in airplane mode.
- Six-face diagram matches the cube state generated by the scramble.

### M2 — Cube engine and scramble validation

Deliverables:
- Cubie model.
- Move parser/executor.
- Facelet conversion.
- Cube validator.
- 2D six-face renderer.
- Orientation normalization.
- Cube solver abstraction and initial solver integration.

Acceptance criteria:
- All 18 basic face turns pass known-state tests.
- Move followed by inverse returns solved state.
- Four quarter turns return solved state.
- Random legal move sequences round-trip through cubie and facelet representations.
- Scramble state diagram is generated from notation.
- Known legal states validate; impossible test states are rejected.
- Orientation normalization makes equivalent rotated views compare equal.

### M3 — GAN smart cube integration

Deliverables:
- BLE manager.
- Gen2/Gen3/Gen4 protocol adapter structure.
- Device selection and connection UI.
- Move stream.
- State snapshot.
- Battery information where supported.
- Clock calibration.
- Reconnect and gap detection.

Acceptance criteria:
- Each supported test device connects reliably in repeated test runs.
- 500+ face-turn events are received in a continuous test without unexplained loss or duplication.
- Move-derived state agrees with device state snapshots.
- Cube rotations do not become face turns.
- Clock fit is measured and documented; corrected solve time is compared with a reference timer.
- Disconnect produces a visible recoverable state.
- Compatibility matrix is updated for every tested model and firmware.
- On supported physical hardware, direct watch-to-cube operation is verified without a phone or internet, including airplane mode with Bluetooth manually enabled.

### M4 — Smart timing and solve reconstruction

Deliverables:
- Smart solve lifecycle.
- Automatic start/stop.
- Raw move capture.
- Move timeline.
- 2D playback.
- TPS and pause metrics.
- Solve review and correction.

Acceptance criteria:
- A complete smart-cube solve is stored with its scramble, move list, and timestamps.
- Replaying the moves from the scramble reproduces the final solved state.
- Move order is stable and duplicate notifications are ignored.
- Incomplete event streams are flagged.
- Playback can seek to any recorded move.
- Timing is compared against a trusted reference across multiple solves.
- Smart timing, local move recording, reconstruction, and watch playback work without a phone or internet on supported hardware.

### M5 — Method analysis

Deliverables:
- Data-driven method/stage definitions.
- Automatic CFOP cross recognition.
- Four independent F2L pair milestones.
- OLL and PLL recognition.
- Manual split correction.
- Roux/ZZ stage templates and manual splits.
- Analyzer diagnostics/confidence.

Acceptance criteria:
- Unit fixtures cover multiple solving orders and cube orientations.
- CFOP stage milestones match independently verified reference solutions.
- Each F2L pair is tracked independently.
- Ambiguous or unsupported cases are marked for review rather than guessed.
- Manual split edits persist and recalculate stage durations.
- Roux and ZZ are clearly labeled as manual until their automatic analyzers pass.
- Watch-side method selection, custom stage management, and supported split review/correction work without a phone or internet.

### M6 — Scramble recovery assistant

Deliverables:
- Current-vs-target state comparison.
- Recovery solution generation.
- Move-by-move instructions.
- Live progress.
- State reconciliation after reconnect.

Acceptance criteria:
- Recovery works from partial scramble, extra moves, and arbitrary legal cube states.
- Recovery handles whole-cube rotations.
- App only declares success when the actual state equals the target state.
- Invalid states and unreliable connections are explained clearly.
- A disconnect triggers a fresh state read before continuing.
- Correction paths are generated locally on the watch without a phone, internet, or runtime download.

### M7 — Advanced statistics and phone companion

Deliverables:
- Ao50/Ao100 and custom windows.
- Graphs and method analytics.
- Phone companion.
- Watch-phone data sync.
- Export/import and backup.
- Detailed solve review.

Acceptance criteria:
- Watch remains fully usable when phone is disconnected.
- Sync is idempotent; repeating a sync does not duplicate solves.
- Conflicts are surfaced or resolved deterministically.
- Exported data can be imported into a clean install with equivalent solve/move/split data.
- Statistics agree between phone and watch.
- Large solve histories remain responsive.
- Watch-side Ao100 and other delivered statistics are calculated locally and remain available without a phone or internet.

### M8 — Release hardening

Deliverables:
- Accessibility review.
- Battery/performance profiling.
- Crash and lifecycle testing.
- Privacy and permission review.
- Store listing assets and documentation.
- Release build and license notices.

Acceptance criteria:
- No known data-loss issue in the release test suite.
- No critical/high-severity defects open.
- BLE and timer behavior validated on actual supported watch hardware.
- Delivered watch workflows in section 2.2 work without a phone or internet; airplane-mode GAN checks use Bluetooth manually enabled and supported, verified hardware.
- Privacy disclosure accurately reflects local data handling.
- Third-party license obligations are fulfilled.

---

## 12. Testing strategy

### 12.1 Unit tests

Pure logic modules must have comprehensive unit tests.

**Cube model**
- Every basic face move and inverse.
- Double turns.
- Move commutation/non-commutation fixtures.
- Random sequence application.
- Inverse sequence returns initial state.
- Cubie/facelet round trips.
- Legal-state validation.
- Orientation normalization.

**Notation parser**
- Standard notation.
- Whitespace.
- Prime and double-turn suffixes.
- Invalid symbols.
- Empty input.
- Long scramble input.

**Timer**
- State transition matrix.
- Hold threshold.
- Tap start/stop.
- Inspection countdown.
- +2/DNF behavior.
- Undo behavior.
- Monotonic elapsed time.
- Process interruption recovery.

**Statistics**
- Ao5/Ao12/Ao50/Ao100.
- DNF and +2 cases.
- Ties.
- Partial windows.
- Session isolation.
- PB calculations.

**Method analyzer**
- Cross solved/not solved.
- Each F2L pair.
- Different pair order.
- OLL/PLL.
- Rotated cube frames.
- Interrupted and ambiguous cases.

### 12.2 Property-based tests

Where practical, generate random legal move sequences and verify invariants:
- Applying a sequence and its inverse returns the original state.
- Applying a move four times returns the original state.
- State serialization/deserialization preserves state.
- Applying normalized smart-cube moves and device snapshots converge.
- Cube-state equality is invariant under equivalent orientation normalization.

A deterministic seed must be printed when a randomized test fails.

### 12.3 BLE protocol tests

Use recorded packet fixtures for each protocol generation:
- Valid packet decoding.
- Invalid packet rejection.
- Encrypted/decrypted payload fixtures where legally appropriate.
- Sequence counter wraparound.
- Missing events.
- Duplicate events.
- Out-of-order notifications.
- Battery packet parsing.
- State snapshot parsing.

Do not rely exclusively on emulator tests. Real hardware tests are mandatory for protocol acceptance.

### 12.4 Integration tests

- TNoodle generation → parser → cube state → diagram.
- GAN events → normalized events → cube state.
- Scramble + recorded moves → solved state.
- Solve lifecycle → Room persistence.
- Room persistence → statistics.
- Method analyzer → splits → solve review.
- Watch-phone sync → duplicate-free imported records.
- Offline watch workflows → local persistence → restart and offline review, without a phone or network service.

### 12.5 Device and lifecycle matrix

Test at minimum:
- Galaxy Watch 6 emulator profile.
- Galaxy Watch 6 physical device.
- At least one newer supported Galaxy Watch model.
- Supported Wear OS/API versions.
- Phone paired and unpaired.
- Airplane mode with Bluetooth off for manual workflows, and with Bluetooth manually enabled for supported GAN workflows.
- Bluetooth on/off.
- Permission granted/denied/revoked.
- Screen on/off and ambient mode.
- App backgrounded and restored.
- Watch reboot during idle and during active solve.
- Cube disconnect/reconnect during scramble and solve.

### 12.6 Manual QA scenarios

1. Generate 20 scrambles and compare diagrams against independently computed states.
2. Complete 100 manual solves and verify history/statistics.
3. Perform a smart-cube solve while recording a reference timer.
4. Rotate the cube between moves and verify orientation.
5. Disconnect the cube during a solve and verify the app flags uncertainty.
6. Lose scramble progress and use recovery.
7. Complete CFOP solves with different F2L pair orders.
8. Edit a split and verify all derived values update.
9. Export, reinstall, and import data.
10. Practice for 30 minutes and measure battery impact.
11. Without a phone, use airplane mode to generate a scramble, time and save a manual solve, restart the app, and review its history and statistics.
12. On supported physical hardware, manually enable Bluetooth in airplane mode and verify direct GAN connection, smart timing, recovery, reconstruction, and replay without internet or a phone; report any unavailable milestone separately.

### 12.7 Performance targets

Targets to validate on physical hardware:
- Timer interaction feedback feels immediate; target under 100 ms.
- UI remains responsive during BLE event ingestion.
- No dropped UI frames during ordinary timer interaction.
- Cube-state update and 2D render should complete comfortably within one display frame for normal event volume.
- Statistics for 10,000 solves should not block the UI thread.
- App should not continuously scan BLE when disconnected from the cube and not on the connection screen.
- No unbounded in-memory accumulation of move events; persist or batch safely.

These are engineering targets, not claims about measured performance.

---

## 13. Error handling and edge cases

Required cases:
- Bluetooth disabled.
- Permission denied.
- Cube not found.
- Unsupported GAN protocol/model.
- Authentication/decryption failure.
- Cube battery low.
- Cube sends invalid state.
- Event gap or sequence discontinuity.
- Duplicate event.
- Clock calibration has poor fit.
- Cube disconnected during solve.
- App process killed.
- Watch reboot.
- Solve ends in a non-solved state.
- Scramble is not verified.
- User changes method after solve.
- User deletes a solve that contributed to a PB.
- Database migration failure.
- Phone sync conflict.

Rules:
- Never silently convert uncertain data into a valid solve.
- Preserve raw data when possible.
- Mark incomplete records as `needs_review` or `interrupted`.
- Explain recovery options in concise language.
- Recalculate cached statistics after edits/deletions, or use a reliable invalidation strategy.

---

## 14. Privacy, security, and distribution

- Core app requires no account.
- Delivered watch practice workflows require no internet, phone, account, or remote service.
- Do not collect analytics by default.
- Keep cube identifiers local.
- Export should be user-initiated.
- Provide a clear delete-all-data action.
- Document any permissions and why they are needed.
- Do not include personal Bluetooth identifiers in shared solve exports by default.

### 14.1 Open-source and license review

Before the first public or commercial distribution:
- Review TNoodle repository and the exact library artifact/module being integrated.
- Distinguish repository-level license from library-level license.
- Review all transitive dependencies.
- Review GAN protocol reference implementations and their individual licenses.
- Preserve required copyright and license notices.
- Decide whether the application will be open source, source-available, or proprietary before selecting dependencies with copyleft obligations.
- Obtain legal advice for distribution questions where needed.

TNoodle is the requested scramble source and must not be replaced without an explicit product decision. License compatibility is a release gate.

### 14.2 Store readiness

- App name and icon.
- Watch screenshots on round displays.
- Phone screenshots if companion is released.
- Privacy policy appropriate to actual data practices.
- Permission disclosures.
- Third-party notices.
- Tested release signing and versioning.
- Clear supported-device and GAN compatibility statement.

---

## 15. Repository and documentation conventions

Suggested repository:

```text
cubeedoo/
├── app-wear/
├── app-mobile/
├── core/
│   ├── cube-model/
│   ├── cube-notation/
│   ├── cube-render/
│   ├── cube-solver/
│   ├── scramble/
│   ├── timer/
│   ├── solve-analysis/
│   ├── statistics/
│   └── domain/
├── data/
│   ├── database/
│   ├── repository/
│   ├── export/
│   └── sync/
├── device/
│   ├── bluetooth-core/
│   └── gan/
│       ├── protocol-common/
│       ├── gen2/
│       ├── gen3/
│       └── gen4/
├── docs/
│   ├── ARCHITECTURE.md
│   ├── DATABASE.md
│   ├── CUBE_ENGINE.md
│   ├── GAN_INTEGRATION.md
│   ├── SCRAMBLE_RECOVERY.md
│   ├── METHOD_ANALYSIS.md
│   ├── TEST_PLAN.md
│   ├── RELEASE_CHECKLIST.md
│   └── ADR/
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── README.md
├── AGENTS.md
└── PROJECT_SPEC.md
```

### 15.1 Coding-agent instructions

The repository should include `AGENTS.md` with these rules:

1. Read `PROJECT_SPEC.md` and relevant module documentation before coding.
2. Implement one milestone or small vertical slice at a time.
3. Do not create placeholder functionality that reports success.
4. Do not invent GAN protocol details; use verified protocol documentation, fixtures, and hardware tests.
5. Keep core logic free of Android and Compose dependencies.
6. Add unit tests for every non-trivial cube, timing, statistics, and analyzer change.
7. Never use wall-clock time for elapsed solve timing.
8. Preserve raw smart-cube events and timestamps.
9. Do not silently discard invalid or uncertain move events.
10. Do not change TNoodle or GAN dependencies without updating the license inventory.
11. Do not add a backend, analytics, ads, or account system without explicit approval.
12. Keep watch interaction simple and accessible.
13. Run relevant tests and report exact commands/results.
14. Update documentation and acceptance criteria as implementation changes.
15. Do not claim a feature is complete until its acceptance criteria pass.
16. Use csTimer as a behavioral reference for smart-cube workflows (pairing, MAC-assisted decryption where needed, scramble progress/correction, automatic method splits, reconstruction, and training modes); implement native UX and independently written code.
17. Do not copy csTimer source code, assets, or branding. Review its GPL-3.0 license before considering any code reuse; behavioral inspiration alone does not authorize copying implementation.
18. Keep delivered watch practice workflows usable offline and without a phone; bundle scramble and recovery logic and required resources locally, subject to license review.
19. Verify airplane-mode behavior for relevant workflows; enable Bluetooth manually for supported GAN hardware tests and report unverified hardware separately.

### 15.2 Definition of done

A task is done only when:
- Implementation is complete.
- Relevant unit/integration tests pass.
- Error states are handled.
- UI behavior is checked on a round watch layout when applicable.
- Documentation is updated.
- No fake data or placeholder success paths remain.
- Known limitations are recorded.

---

## 16. Initial implementation backlog

Start with the following small tasks:

### Sprint 0 — Setup and spikes
- [ ] Create Gradle multi-module project.
- [ ] Configure Wear OS app and emulator.
- [ ] Create minimal Compose watch screen.
- [ ] Add license inventory.
- [ ] Evaluate exact TNoodle library artifact and integrate a proof.
- [ ] Define canonical cube-state representation.
- [ ] Create BLE scan/connect proof.
- [ ] Test at least one physical GAN cube if available.

### Sprint 1 — Manual timer vertical slice
- [ ] Implement timer state machine.
- [ ] Implement monotonic timer source.
- [ ] Build timer screen.
- [ ] Add tap-to-start/stop.
- [ ] Add hold-to-ready.
- [ ] Add inspection and penalties.
- [ ] Add Room schema for sessions and solves.
- [ ] Add persistence and recovery tests.

### Sprint 2 — Scramble and stats
- [ ] Integrate TNoodle 3×3.
- [ ] Implement move parser.
- [ ] Implement cube model and move executor.
- [ ] Render six-face diagram.
- [ ] Add Ao5/Ao12 calculator.
- [ ] Add solve history and session summary.

### Sprint 3 — GAN foundation
- [ ] Define common smart cube interfaces.
- [ ] Implement BLE permissions and scanning.
- [ ] Implement first verified GAN adapter.
- [ ] Normalize move events.
- [ ] Read cube state and battery where supported.
- [ ] Add packet fixtures and hardware test notes.

### Sprint 4 — Smart solve
- [ ] Implement clock calibration.
- [ ] Implement smart solve lifecycle.
- [ ] Persist raw move events.
- [ ] Validate reconstructed final state.
- [ ] Implement move timeline and playback.

Further sprints should follow M5–M8 above. Do not start advanced method analysis before the canonical cube model and smart move stream are stable.

---

## 17. Risks and open technical decisions

| Risk / decision | Impact | Mitigation / exit condition |
|---|---|---|
| TNoodle copyleft licensing | Potentially affects distribution model | Verify exact artifact and obtain legal review before public release. |
| GAN protocol differences | Device compatibility varies | Separate adapters and test matrix; do not promise untested models. |
| Direct BLE on watch | Lifecycle and battery complexity | Early hardware spike on target Galaxy Watch. |
| Cube orientation mapping | Incorrect state, splits, and recovery | Canonical orientation model and extensive fixtures. |
| Automatic CFOP recognition | Complex edge cases | Implement independently and validate against curated solve fixtures; manual correction fallback. |
| Clock drift | Inaccurate splits/TPS | Dual timestamps and calibration fit with quality metrics. |
| Recovery solver | Performance and license uncertainty | Abstract solver interface; benchmark and review license. |
| Wear OS background constraints | Interrupted BLE/timing | Validate lifecycle strategy against current platform rules on real hardware. |
| Phone sync | Duplicate/conflicting records | UUIDs, idempotent sync, explicit conflict policy. |

### Open decisions that do not block the first timer milestone

- Exact minimum supported Wear OS version.
- Exact first GAN hardware models available for testing.
- Whether phone companion ships in the first public release or later.
- Whether distribution is open source or proprietary.
- Whether a 3D renderer is worth its complexity.
- Whether user-defined cross color should be per solve, session, or global default.

---

## 18. Reference material

Use these as starting points; verify current APIs, source code, compatibility, and licenses before implementation.

### Scrambles
- TNoodle repository: https://github.com/thewca/tnoodle
- TNoodle sample projects, including Android sample: https://github.com/thewca/tnoodle-samples
- TNoodle library: https://github.com/thewca/tnoodle-lib
- TNoodle CLI (useful reference for licensing and generator behavior): https://github.com/SpeedcuberOSS/tnoodle-cli

### csTimer benchmark
- csTimer live application and feature overview: https://cstimer.net/
- csTimer smart-cube connection guide: https://github.com/cs0x7f/cstimer/wiki/Use-csTimer-to-connect-to-smart-cubes---%E4%BD%BF%E7%94%A8csTimer-to-connect-to-smart-cubes
- csTimer source repository: https://github.com/cs0x7f/cstimer

### Smart cubes
- cubing.js Bluetooth documentation: https://js.cubing.net/cubing/bluetooth/
- cubing.js GAN adapter source: https://github.com/cubing/cubing.js/blob/main/src/cubing/bluetooth/smart-puzzle/gan.ts
- GAN web Bluetooth implementation: https://github.com/afedotov/gan-web-bluetooth
- GAN sample application: https://github.com/afedotov/gan-cube-sample

### Android / Wear OS
- Bluetooth Low Energy overview: https://developer.android.com/develop/connectivity/bluetooth/ble/ble-overview
- Bluetooth permissions: https://developer.android.com/develop/connectivity/bluetooth/bt-permissions
- Wear OS Data Layer: https://developer.android.com/training/wearables/data/overview
- Wear OS development: https://developer.android.com/training/wearables

---

## 19. First coding-agent instruction

After creating the repository and placing this file at its root, give the coding agent this initial task:

> Read `PROJECT_SPEC.md` and `AGENTS.md` completely. Do not implement the entire application. Begin with Sprint 0 only. Inspect the current TNoodle repository and the exact Android-compatible library artifacts, report license implications, create the Gradle multi-module Wear OS project, and implement a minimal proof that generates one 3×3 scramble offline. In parallel, create a documented cube-state design proposal and a GAN BLE feasibility report. Do not invent hardware compatibility. Run the build and tests, report exact commands and results, and update the relevant documentation. Stop after Sprint 0 and wait for review.

**End of specification.**
