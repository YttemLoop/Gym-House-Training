---
name: android-architecture
description: Design and review maintainable native Android features using Kotlin, Jetpack Compose, repositories, ViewModels, Room, DataStore, coroutines and offline-first patterns.
---

# Android Architecture

1. Inspect Gradle versions, packages, manifest, CI and tests before changing dependencies.
2. Keep clear UI and data layers; add domain layer when logic is reusable or complex.
3. Use unidirectional data flow. ViewModels expose immutable StateFlow and accept explicit actions.
4. UI observes state; composables never call DAOs or DataStore directly.
5. Put data access behind repositories. Keep business rules in pure Kotlin where practical.
6. Use Room as local source of truth for structured records and DataStore for small preferences.
7. Use transactions for multi-record writes, stable IDs and explicit units.
8. Treat historical workout and routine versions as immutable snapshots.
9. Use coroutines/Flow; keep blocking work off the main thread.
10. Write and test migrations before schema changes. Never use destructive production migration.
11. Keep network optional; core reads and writes work offline.
12. Run unit, DAO, migration and Compose tests before claiming success.

Avoid state in Activity as source of truth, direct UI data access, silent data loss, unbounded background work and libraries without concrete need.
