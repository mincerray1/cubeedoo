---
name: wear-app-architecture
description: Use when establishing modules, choosing dependency direction, adding app layers, or making a change that affects Cubeedoo's architecture.
---

# Wear app architecture

Read `PROJECT_SPEC.md` sections 5 and 11 and the active phase in `DEVELOPMENT_PLAN.md` before making architectural decisions.

- Match the architecture to the current milestone. The repository currently starts at Phase 0; do not build future feature modules before a concrete feature needs them.
- Keep core domain logic independent of Compose, Android lifecycle APIs, BLE, and Room where practical. Follow the dependency direction in the spec.
- Prefer the smallest structure that protects a real boundary. Do not add generic frameworks, layers, interfaces, modules, or dependencies without a present use case.
- Preserve offline-first, watch-standalone behavior. Do not make a phone, network service, account, or backend a prerequisite.
- Before adding a dependency, establish that platform or existing project code is insufficient, and check its maintenance, license, size, and offline/runtime implications.
- When a request would change product direction or require a significant architectural tradeoff, ask before implementing. Record only decisions that affect later work; do not create speculative ADRs.
