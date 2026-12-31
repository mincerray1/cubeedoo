# ADR 001: Start with one standalone Wear OS module

## Status

Accepted for Phase 0.

## Context

The repository begins with no application source or build. Cubeedoo is specified
as a standalone Wear OS application, with no phone module required for the
initial watch workflows.

## Decision

- Create `app-wear` as the first application module.
- Keep Android and Compose code inside `app-wear` until a concrete domain or
  platform boundary exists.
- Do not add `core`, `data`, `device`, feature, or `app-mobile` modules until a
  later phase has code that needs those boundaries.
- Use Gradle Kotlin DSL and AndroidX dependencies.

## Consequences

This keeps Phase 0 small and avoids speculative module boundaries. Phase 2 and
later work may introduce pure Kotlin modules for timer and cube behavior; their
dependency direction must remain independent of Android and Compose.

## Phase 1 update

The notation parser is the first concrete domain boundary, so it lives in the
pure Kotlin/JVM `core/cube-notation` module with JVM unit tests. It has no
Android, Compose, persistence, or BLE dependencies. The watch UI does not yet
consume it; integration follows the scramble and cube-state work.
