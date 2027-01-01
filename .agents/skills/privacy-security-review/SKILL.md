---
name: privacy-security-review
description: Review privacy, security, Android permissions, local storage, backup, export, deletion, logs and future synchronization.
---

# Privacy and Security Review

1. Inventory data, purpose, storage location and retention.
2. Classify workout, health-context, identity and diagnostic data as sensitive.
3. Keep MVP local-first; avoid mandatory accounts, telemetry and third-party transfer.
4. Review manifest permissions, backup behavior, exported components and logging.
5. Design user-controlled export, restore and deletion with clear confirmation.
6. Never log discomfort notes, workout details or identifiers.
7. For future sync, define encryption, key management, authentication, conflict resolution and deletion propagation first.
8. Test offline behavior and ensure denied permissions do not block core use.
9. Document residual risks and user-visible privacy behavior.

Block unnecessary network/health permissions, silent cloud backup that contradicts local-only claims, sensitive logs, missing deletion and sync without a threat model.
