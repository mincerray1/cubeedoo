---
name: cube-state-integrity
description: Use when changing cube moves or notation, canonical state validation, orientation, scramble parsing or progress, GAN state mapping, or scramble recovery.
---

# Cube state integrity

Before changing cube-state behavior, read the applicable requirements in `PROJECT_SPEC.md`, especially sections 4.2, 4.4, 5.5, 5.7, and 7, plus the active milestone in `DEVELOPMENT_PLAN.md`.

- Keep one canonical cube state as the source for scramble diagrams, GAN synchronization, recovery, replay, and analysis. UI and protocol adapters must not create competing state models.
- Keep whole-cube orientation distinct from face turns. Normalize orientation explicitly before state comparisons.
- Reject invalid notation or impossible states with explicit errors; do not silently repair state or fabricate missing moves.
- For scramble progress, compare against expected states for scramble prefixes. If the observed state diverges, compute guidance from that state to the scramble target; do not treat elapsed time or move count as proof of completion.
- Mark a scramble complete only when the observed state equals the target after orientation normalization.
- Add deterministic tests for the changed behavior, including relevant inverse/move invariants and invalid-state or divergence cases. Follow the active milestone rather than prematurely implementing the full cube engine.
- Keep solver and GAN protocol choices behind the specified boundaries. Do not add a solver dependency or claim hardware compatibility without the specification's licensing, performance, fixture, and hardware evidence.
