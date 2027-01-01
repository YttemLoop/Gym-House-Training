---
name: android-quality-engineering
description: Create and execute risk-based Android tests covering domain rules, Room, migrations, Compose UI, timer, offline, accessibility and release validation.
---

# Android Quality Engineering

1. Convert every acceptance criterion into observable tests.
2. Prioritize data loss, workout integrity, safety decisions, timer correctness and session recovery.
3. Use pure unit tests and fake clocks for time-dependent logic.
4. Test Room DAOs, transactions and migrations.
5. Test Compose navigation and critical journeys; prefer semantics/test tags over brittle coordinates.
6. Test process recreation, background/foreground, app restart and device restart where relevant.
7. Test offline, denied permissions, empty data and invalid input.
8. Keep tests deterministic; never use real sleeps for timer logic.
9. Record run ID, commit SHA, job conclusion, skipped tests and environment failures.
10. Never equate build success with UI test success or manual verification.

Release evidence: package/version, source commit, SHA-256, CI run, test matrix, known limitations and download URL.
