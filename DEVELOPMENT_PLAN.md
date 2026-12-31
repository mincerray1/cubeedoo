# cubeedoo Incremental Development Plan

This plan turns the product requirements and M0–M8 milestones in
[`PROJECT_SPEC.md`](./PROJECT_SPEC.md) into smaller implementation phases. It is
a sequencing guide, not a replacement for the specification: each phase must
still satisfy the applicable requirements and acceptance criteria there.

## Current starting point

The repository contains a minimal Wear OS application, build configuration, and
a pure Kotlin notation parser. Phase 0 has emulator build and launch-test
evidence; no product milestone is complete yet.

## How to use this plan

- Complete phases in order unless a listed independent spike can run in
  parallel.
- Keep each phase as a reviewable vertical slice; update its checklist as work
  is completed.
- A phase is not done until its exit checks pass. Record unavailable hardware
  checks as pending rather than treating emulator or fixture results as proof.
- Keep the watch useful offline and without a phone throughout delivery. The
  phone companion is optional and comes after watch-side workflows.
- Stop for review at each phase boundary before starting a dependent feature.

## Phase 0 — Establish the project

**Maps to:** M0  
**Depends on:** None

- [x] Create the Gradle project and module skeleton following the architecture
  in `PROJECT_SPEC.md`.
- [x] Configure the Wear OS app, supported baseline, and Galaxy Watch 6-class
  emulator build.
- [x] Add a minimal launchable Compose watch screen and a basic automated test
  setup.
- [x] Record initial architecture decisions in `docs/ADR/`.
- [x] Create a dependency/license inventory.

### Phase 0 evidence

- Source skeleton: `app-wear` is present with Gradle Kotlin DSL configuration.
- Architecture decisions: `docs/ADR/001-project-structure.md` and
  `docs/ADR/002-ui-and-platform-baseline.md`.
- Emulator baseline: `docs/EMULATOR.md`.
- Dependency inventory: `docs/DEPENDENCY_LICENSES.md`.
- Automated UI test source:
  `app-wear/src/androidTest/.../CubeedooWatchScreenTest.kt`.

On 2026-12-31, the debug and instrumentation APKs built and Android lint
passed. The instrumentation launch test passed on a 432 x 432 Wear OS 4 / API
33 emulator. The unit-test task had no test sources. Physical watch behavior
remains unverified.

**Exit checks**

- Debug app builds, installs, and launches on the target emulator profile.
- Project modules respect the specified dependency direction.
- Build and test commands are documented; no feature is represented by a
  success-shaped placeholder.

## Phase 1 — Close early technical risks

**Maps to:** M0; continue these spikes while Phase 2–5 work proceeds  
**Depends on:** Phase 0

- [ ] Evaluate the exact Android-compatible TNoodle artifact, generate a 3×3
  scramble offline, and document its license implications.
- [ ] Select and document the canonical cube-state representation and face /
  orientation conventions.
- [ ] Prototype parsing a generated scramble into that state representation.
- [ ] Investigate direct watch BLE feasibility and attempt discovery/read on an
  available GAN device; record hardware, model, firmware, result, or blocker.
- [ ] Identify a candidate recovery solver and defer adoption until license,
  storage, and on-watch performance gates are evaluated.

### Phase 1 preliminary evidence

- A pure Kotlin notation parser accepts the six face turns and their prime and
  double suffixes, and rejects invalid tokens. Its JVM tests pass; it does not
  generate scrambles or apply moves to a cube state.
- TNoodle artifact and license research is recorded in
  `docs/DEPENDENCY_LICENSES.md`. The candidate has not been integrated or
  tested on Android; the offline generation and license exit checks remain open.
- Android documents BLE central scanning and GATT client APIs in its
  [BLE overview](https://developer.android.com/develop/connectivity/bluetooth/ble/ble-overview).
  Its [permissions guidance](https://developer.android.com/develop/connectivity/bluetooth/bt-permissions)
  distinguishes Android 12+ nearby-device runtime permissions from older
  location-related scanning requirements, and notes that `neverForLocation`
  can filter some BLE beacons. The appropriate permission flow and discovery
  behavior must be verified on the supported watch and cube.
- No physical watch or GAN cube was accessible for discovery, connection, or
  protocol testing in this session. No hardware compatibility is claimed.
  The current app has no BLE implementation or Bluetooth permissions.
- Initially `gradlew.bat --version` failed because Java was unavailable. The
  subsequent Phase 0 evidence above records the toolchain and emulator checks
  performed after setup; offline product workflows and physical-device checks
  remain pending.

**Exit checks**

- TNoodle proof works without network access and its exact artifact/license is
  recorded.
- Scramble parsing produces a valid state in a deterministic test.
- BLE feasibility is supported by observed evidence or a clear blocker; no
  unverified model is called supported.
- Initial architecture decisions and unresolved risks are recorded.

## Phase 2 — Build deterministic domain foundations

**Maps to:** Foundation for M1–M6  
**Depends on:** Phase 1 cube-state decision

- [ ] Implement the pure Kotlin timer state machine and monotonic clock
  abstraction.
- [ ] Implement the minimum cube move, notation, and state operations needed to
  apply and validate a scramble.
- [ ] Keep domain modules independent of Compose, Android lifecycle, BLE, and
  Room.
- [ ] Add focused unit tests for legal transitions, invalid notation, move
  application, and inverse moves.

**Exit checks**

- Timer transitions and elapsed-time calculations are deterministic under a
  fake monotonic clock.
- Scramble notation parses or returns an explicit validation error.
- Applying moves and their inverse restores the initial cube state.

## Phase 3 — Deliver the manual timer interaction

**Maps to:** M1  
**Depends on:** Phase 0 and Phase 2

- [ ] Build the high-contrast timer screen for the watch form factor.
- [ ] Implement tap-to-start/stop and configurable hold-to-ready.
- [ ] Add inspection, warnings, +2 / DNF penalties, and undo.
- [ ] Preserve active timing through screen-off, ambient mode, and lifecycle
  changes using monotonic time.
- [ ] Add explicit error/recovery states for invalid actions and interruptions.

**Exit checks**

- Timer state-machine tests cover valid and invalid transitions.
- UI interaction tests or repeatable manual checks confirm both start modes,
  inspection, penalties, and undo.
- Screen/lifecycle transitions do not reset or distort the measured duration.

## Phase 4 — Persist solves and sessions locally

**Maps to:** M1  
**Depends on:** Phase 3

- [ ] Add Room entities, DAOs, migrations, and repositories for sessions and
  solves.
- [ ] Save completed manual solves transactionally and restore history after
  app restart.
- [ ] Add create, rename, select, and finish session workflows.
- [ ] Add recovery handling for an interrupted or partially saved solve.

**Exit checks**

- Integration tests verify persistence, restart retrieval, and transaction
  behavior.
- No production destructive migration is used.
- A repeated manual-solve test finds no lost completed result.

## Phase 5 — Complete the offline scramble and manual MVP

**Maps to:** M1; initial cube/rendering work from M2  
**Depends on:** Phases 1, 2, and 4

- [ ] Integrate local TNoodle generation and retain generator/version metadata.
- [ ] Implement the supported 3×3 notation parser and derive the six-face
  diagram from the same cube state used by domain logic.
- [ ] Associate each solve with its scramble and make next/previous behavior
  predictable.
- [ ] Add local single, PB, mean, Ao5, and Ao12 calculations, including DNF and
  +2 rules.
- [ ] Add timer, current scramble, recent history, and basic session summary
  navigation.

**Exit checks**

- Scramble generation, notation, diagram, persistence, timer, and basic
  statistics work without internet or a phone.
- Known scramble fixtures produce the expected state and diagram.
- Ao5/Ao12 reference cases pass, including DNF and tie cases.
- Complete the M1 100-consecutive-solve and app-restart acceptance checks.

## Phase 6 — Harden the cube engine

**Maps to:** M2  
**Depends on:** Phase 5's minimum cube support

- [ ] Implement the full cubie model, all 18 face turns, facelet conversion,
  and legal-state validation.
- [ ] Add orientation representation and normalization for equivalent cube
  poses.
- [ ] Add the 2D cube renderer as a view of canonical state, not independent
  UI state.
- [ ] Define a `CubeSolver` boundary and evaluate the initial local solver
  against licensing and watch performance gates.
- [ ] Add deterministic and randomized invariant tests.

**Exit checks**

- All M2 move, inverse, four-quarter-turn, round-trip, illegal-state, diagram,
  and orientation acceptance tests pass.
- Solver dependency and bundled resources satisfy the documented license and
  offline requirements before use.

## Phase 7 — Establish the GAN BLE foundation

**Maps to:** M3  
**Depends on:** Phase 1 BLE spike and Phase 6 cube-state contract

- [ ] Implement BLE permissions, bounded scanning, device selection, connect,
  disconnect, and remembered-device UX.
- [ ] Define normalized device events and a shared adapter contract.
- [ ] Implement the first GAN adapter only after its protocol is verified with
  references, fixtures, and hardware where available.
- [ ] Decode state snapshots and moves; add battery support only where
  available.
- [ ] Add protocol fixtures, sequence / duplicate / gap handling, and a
  compatibility matrix.
- [ ] Add Gen2, Gen3, and Gen4 adapters incrementally as each is verified;
  unsupported combinations remain explicitly unsupported.

**Exit checks**

- A connected device is considered operational only after valid state data and
  a valid move event are observed.
- Fixture tests cover parsing failures and event ordering cases.
- Hardware acceptance includes repeated connections and 500+ events per
  supported test device, with no unexplained loss or duplication.
- Direct watch-to-cube use without phone/internet, including airplane mode
  with Bluetooth manually enabled, is verified on supported hardware or
  recorded as pending.

## Phase 8 — Capture and replay smart solves

**Maps to:** M4  
**Depends on:** Phases 6 and 7

- [ ] Calibrate cube and host clocks; preserve raw timestamps and sequence
  metadata.
- [ ] Implement the domain solve-lifecycle coordinator, auto-start/stop rules,
  and reconnect / uncertainty handling.
- [ ] Persist raw move events with solve data transactionally.
- [ ] Reconstruct the final cube state and flag mismatches or incomplete
  streams.
- [ ] Add move timeline, seek, 2D playback, TPS, pause metrics, and solve
  correction.

**Exit checks**

- Replaying recorded moves from the scramble reproduces the recorded final
  state; mismatches are reviewable, not silently accepted.
- Duplicate notifications do not duplicate events or solves.
- Timing is compared to a trusted reference across multiple physical solves.
- Smart timing, recording, and playback work offline on the watch without a
  phone.

## Phase 9 — Add method definitions and manual splits

**Maps to:** M5  
**Depends on:** Phase 8's stable move stream; method definitions may be
implemented earlier if they do not depend on automatic detection

- [ ] Add data-driven CFOP, Roux, and ZZ templates plus custom ordered stages.
- [ ] Support method selection per session and per solve.
- [ ] Store split boundaries as solve-relative timestamps with detection source
  and confidence.
- [ ] Add watch-side manual split entry, correction, and review.
- [ ] Label Roux and ZZ splits as manual until their automatic analyzers meet
  acceptance criteria.

**Exit checks**

- Stage edits persist, recalculate durations, and do not rewrite raw move data.
- Custom stages and manual splits work locally on the watch.
- No estimated split is presented as verified automatic analysis.

## Phase 10 — Validate automatic CFOP analysis

**Maps to:** M5  
**Depends on:** Phases 6, 8, and 9

- [ ] Implement cross, four independent F2L pair, OLL, and PLL recognition.
- [ ] Account for cube orientation and selected cross color.
- [ ] Store analyzer version, detection source, confidence, and warnings.
- [ ] Build independently checked fixtures covering different solve orders,
  rotations, and ambiguous cases.

**Exit checks**

- CFOP milestones match independently verified fixtures.
- Ambiguous/unsupported cases produce warnings or manual review, never guessed
  splits.
- Roux/ZZ remain clearly marked manual unless separately verified.

## Phase 11 — Deliver scramble progress and recovery

**Maps to:** M6; scramble progress/correction requirements in section 4.4  
**Depends on:** Phases 6 and 7; requires a verified local solver for correction
paths

- [ ] Track expected cube states for every prefix of the displayed scramble.
- [ ] Show completed and remaining notation; handle burst-delivered move
  events.
- [ ] Detect divergence and compute correction from observed state to target.
- [ ] Normalize orientation and reconcile a fresh snapshot after disconnect.
- [ ] Add explicit, timeout, or gesture completion policies only as allowed by
  the specification; actual state match remains mandatory.

**Exit checks**

- Correct-prefix, skipped-prefix, wrong-turn, arbitrary legal state, rotation,
  and reconnect scenarios pass tests.
- Scramble completion is declared only when the observed state matches the
  target after orientation normalization.
- Recovery runs locally without a phone, internet, or runtime download.

## Phase 12 — Expand local statistics and history

**Maps to:** M7 watch-side requirements  
**Depends on:** Phases 4, 5, and 8; stage analytics depend on Phases 9–10

- [ ] Add Ao50, Ao100, custom windows, and explicitly documented DNF handling.
- [ ] Add current/best rolling averages and advanced session views.
- [ ] Add method-stage statistics and graphs only for supported split data.
- [ ] Validate responsiveness with large local solve histories.

**Exit checks**

- Statistics remain locally available when the phone and network are absent.
- Results match shared reference fixtures; incomplete, deleted, and interrupted
  solves are excluded according to documented rules.
- The 10,000-solve performance target is measured rather than assumed.

## Phase 13 — Add the optional phone companion and data exchange

**Maps to:** M7  
**Depends on:** Stable watch data model and local statistics

- [ ] Build phone history, detailed review, charts, and method/settings views.
- [ ] Define stable IDs, sync records, and deterministic conflict handling.
- [ ] Add optional Wear OS Data Layer sync; never make watch features depend on
  the phone.
- [ ] Add validated user-initiated export/import and local backup.
- [ ] Exclude sensitive cube identity data from normal exports.

**Exit checks**

- Repeated sync is idempotent and conflicts are surfaced or resolved by a
  documented rule.
- Export/import preserves equivalent solve, move, scramble, and split data.
- Watch operation remains complete with the phone disconnected.

## Phase 14 — Release hardening

**Maps to:** M8  
**Depends on:** All features selected for the release

- [ ] Run lifecycle, permission, privacy, accessibility, battery, and
  performance reviews.
- [ ] Complete the device/API and offline/manual QA matrix in `PROJECT_SPEC.md`.
- [ ] Resolve data-loss and critical/high-severity defects.
- [ ] Prepare release build, supported-device/GAN compatibility notes, store
  materials, and third-party license notices.

**Exit checks**

- Every delivered watch workflow meets its offline acceptance criteria.
- Timer and BLE behavior are validated on actual supported hardware.
- Privacy disclosures, permissions, and license obligations match the shipped
  implementation.
- Any hardware or performance checks not performed are listed as release
  blockers or explicit limitations, never reported as passed.

## Work that can proceed in parallel

- During Phases 2–5, continue the bounded TNoodle and GAN feasibility work from
  Phase 1; do not let an unverified protocol block the manual timer.
- BLE fixture preparation can proceed alongside cube-engine hardening, but
  adapter acceptance waits for the canonical state/event contracts.
- Phone UI exploration can begin after watch data contracts stabilize, but
  phone delivery and sync must not block offline watch milestones.
