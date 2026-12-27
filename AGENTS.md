# Agent Instructions — Cube Timer Project

These instructions apply to the entire repository unless a more specific `AGENTS.md` overrides them.

## 1. Start here

1. Read `PROJECT_SPEC.md` before planning or changing the application.
2. Treat `PROJECT_SPEC.md` as the product requirements and architecture baseline. This file defines how to work; it does not replace the specification.
3. Inspect the existing repository, build configuration, and current milestone before proposing or implementing changes.
4. If the specification and existing implementation disagree, identify the discrepancy. Do not silently rewrite requirements or discard working behavior.

## 2. Product priorities

- Build an offline-first, standalone-first 3×3 speedcubing app for Wear OS. Normal practice must work without internet or a phone, including in airplane mode; using a supported GAN cube in airplane mode requires Bluetooth to be enabled manually.
- Keep timing, local scramble generation and diagrams, supported direct GAN BLE communication, scramble recovery, solve replay, method splits, statistics, history, sessions, settings, and custom methods usable on the watch offline as their milestones are delivered. The phone companion is optional and may provide richer views, not required functionality.
- Bundle scramble generation and the recovery solver locally, subject to the specification's licensing and performance gates. Never require an online API, remote solver, phone, account, or downloaded-at-runtime resource for these workflows.
- Persist solves, moves, scrambles, sessions, and settings locally; calculate statistics and personal bests locally. Use the Android monotonic clock for elapsed timing, not network or wall-clock time.
- Keep any future cloud backup, online leaderboards, and internet-based updates optional and separate from offline practice. Do not add a backend or account without explicit approval.
- Prioritize timing accuracy, cube-state correctness, BLE reliability, and data integrity over visual polish or feature breadth.
- Keep the interface cute, friendly, and pastel where appropriate, but make the active timer high-contrast, legible, and distraction-free.
- Use csTimer as a functional reference only. Do not copy its source code, assets, branding, or distinctive presentation. Review licensing before considering any code reuse.

## 3. Architecture and code quality

- Follow the modular, layered architecture in `PROJECT_SPEC.md`.
- Keep domain logic independent of Compose UI, Android lifecycle APIs, BLE implementation details, and persistence frameworks wherever practical.
- Keep cube mathematics, notation parsing, scramble handling, timing, statistics, and method analysis deterministic and independently testable.
- Keep each smart-cube protocol behind a clearly defined adapter. Normalize device events before passing them into domain logic.
- Do not let UI code become the source of truth for cube state, solve timing, or statistics.
- Prefer simple, established platform APIs and a small dependency footprint. Add a dependency only when it provides clear value; explain the reason and license implications.
- Use clear names, small cohesive components, explicit types, and error states. Avoid speculative abstractions and premature generalization.
- Do not add unrelated features, broad refactors, or cosmetic churn to a task.

## 4. Correctness and smart-cube rules

- Maintain one authoritative cube model for scramble display, physical-cube synchronization, scramble recovery, move playback, and analysis.
- Never mark a scramble complete based only on elapsed time, a gesture, or an assumed move count. Validate the actual cube state against the expected target state.
- Distinguish scramble-prefix tracking from recovery: if the user deviates from the scramble, calculate and display a correction path from the observed state to the target.
- Do not confuse whole-cube rotations with face turns. Handle orientation explicitly and consistently.
- A successful BLE connection is not proof that a cube protocol works. Verify valid decryption/parsing, a coherent cube state, and at least one valid move event before declaring a device operational.
- Do not assume Android's exposed Bluetooth address is always the GAN MAC/identity value required for protocol decryption. Request or store additional identity information only when the specific protocol requires it.
- Treat device identifiers, MAC addresses, encryption material, and raw protocol payloads as sensitive local data. Never log secrets or include them in ordinary solve exports.
- Preserve raw move events, sequence information, and timestamps where available. Detect gaps, duplicates, clock drift, and suspicious state discontinuities; do not silently fabricate missing moves.
- Do not claim support for a GAN model or firmware revision until its protocol compatibility has been verified. Record unknown or untested cases clearly.

## 5. Timing, statistics, and method analysis

- Use monotonic time sources for elapsed-time measurement. Wall-clock changes must not alter solve durations.
- Keep raw solve data immutable where practical; derive averages, personal bests, splits, and charts from stored source data.
- Implement and test WCA-style average rules, including trimming best and worst results where applicable. Represent DNF and +2 explicitly rather than encoding them as magic numbers.
- Do not present estimated or heuristic method splits as verified automatic splits. Label confidence/limitations and provide manual correction where needed.
- Start with the method analyzers and stages described in `PROJECT_SPEC.md`. Do not invent unsupported Roux, ZZ, or custom-method recognition rules.

## 6. Implementation workflow

- Use concise commit messages in lowercase with a usual prefix such as `docs`, `feat`, `fix`, `chore`, or `refactor`. Do not add AI attribution or co-author lines.
- Never commit code unless the relevant build, automated tests, and lint checks pass. If an environment or hardware constraint prevents a check, report that clearly and do not commit the change; an unverified or failing check is not a successful build.
- Work in the milestone order defined by `PROJECT_SPEC.md`, unless the user explicitly changes priorities.
- Before coding, state the intended scope briefly and identify assumptions or specification gaps that could change the implementation.
- Implement the smallest complete vertical slice that satisfies the current task. Avoid scaffolding large future features without a concrete need.
- Do not mark a milestone or feature complete until its acceptance criteria are met and relevant tests pass.
- After each meaningful change, run the narrowest relevant tests, then the broader build/test checks available in the repository.
- If a build or test cannot be run because of missing hardware, SDKs, credentials, or environment setup, say exactly what was not verified. Never imply it passed.
- Verify relevant workflows without internet and without a phone, including airplane mode with Bluetooth manually enabled for supported GAN devices. Separate automated results from real-hardware verification.
- For BLE work, use captured protocol fixtures and automated tests where possible; clearly separate fixture validation from real-hardware validation.
- Update documentation, compatibility notes, and decision records when behavior or architecture changes.
- Keep changes focused and reviewable. Do not reformat or rewrite unrelated files.

## 7. Decisions and communication

- Ask the user before making major architectural changes, removing a specified feature, introducing a backend/account requirement, adding a significant dependency, or changing the standalone-first product direction.
- When a requirement is ambiguous but low-risk, choose the simplest reversible implementation and document the assumption. Ask a concise question when the ambiguity affects architecture, data compatibility, hardware support, or user-visible behavior.
- Do not invent device capabilities, protocol details, test results, performance measurements, or licensing permissions. Verify them or mark them as unknown.
- Summarize completed work, files changed, tests run, and remaining risks at the end of each task.

## 8. Definition of done

A change is done only when:

1. It satisfies the relevant requirements and acceptance criteria in `PROJECT_SPEC.md`.
2. Relevant automated tests pass, or unrun tests and reasons are explicitly reported.
3. Error, disconnect, lifecycle, and invalid-data paths are considered where applicable.
4. No secrets or sensitive device identifiers are exposed in logs or exports.
5. Documentation is updated when the change affects setup, architecture, supported hardware, or user workflows.
6. The final summary accurately distinguishes implemented, tested, hardware-verified, and still-pending work.

## 9. Agent skills

- The shared Agent Skills live in `.agents/skills/` and are the canonical source for all agents.
- For focused implementation work in this repository, follow `.agents/skills/cubeedoo-developer/SKILL.md`.
- For cube mathematics, orientation, scramble progress, GAN state mapping, or recovery changes, follow `.agents/skills/cube-state-integrity/SKILL.md`.
- For module boundaries, dependency direction, or other architectural decisions, follow `.agents/skills/wear-app-architecture/SKILL.md`.
- When adding or changing tests, follow `.agents/skills/focused-testing/SKILL.md`.
