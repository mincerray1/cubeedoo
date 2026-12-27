---
name: focused-testing
description: Use when selecting, adding, or updating tests for Cubeedoo behavior or app milestones.
---

# Focused testing

Read the relevant acceptance criteria in `PROJECT_SPEC.md` and the exit checks for the active phase in `DEVELOPMENT_PLAN.md`.

- Test behavior and invariants, not implementation details. Add only a few focused cases that would fail if the change regressed.
- Keep deterministic domain tests independent of Android and hardware when possible. Use fakes for clocks and other external inputs rather than sleeps or wall-clock timing.
- Cover invalid input and important edge cases alongside the main behavior. For cube-state changes, also follow `.github/skills/cube-state-integrity/SKILL.md`.
- Run the narrowest existing test command that exercises the change, then broader checks only when needed. Do not add test frameworks or infrastructure unless the project has a concrete need.
- Report exactly what ran and passed. Treat emulator, fixture, and real-device checks as distinct evidence; never infer hardware support from unit tests.
- Since no app source or test suite exists yet, introduce test setup only as part of the relevant Phase 0 work, not as standalone speculative scaffolding.
