---
name: cubeedoo-developer
description: Use for focused Cubeedoo feature implementation aligned with the product specification and active milestone.
---

# Cubeedoo developer

Before changing the application, read the root `AGENTS.md`, `PROJECT_SPEC.md`, and `DEVELOPMENT_PLAN.md`.

- Confirm the current milestone and implement only the smallest complete slice needed for the request. Do not scaffold later milestones.
- Preserve the standalone watch experience, modular boundaries, and existing behavior. Ask before changing product direction or making a major architectural choice.
- Follow `.agents/skills/focused-testing/SKILL.md` and `.agents/skills/wear-app-architecture/SKILL.md` when those concerns are part of the task. For cube mathematics or recovery work, also follow `.agents/skills/cube-state-integrity/SKILL.md`.
- Add focused tests for changed behavior and run the narrowest relevant checks available. If hardware or environment prevents validation, state exactly what remains unverified.
- Never present an unverified GAN model, protocol, hardware result, or performance claim as supported or tested.
