# CODE0082 · Sprint 4 pickup escalation candidate

## Implemented

- The first `PREPARING → READY_FOR_PICKUP` transition records `pickup_due_at` as seven days after readiness. Repeated requests preserve the original timestamp.
- A default-off scheduled candidate pages eligible paid ONLINE pickup orders by ID, locks and rechecks each order, and records `pickup_escalated_at` for MANAGER attention.
- The worker does not cancel orders, release stock, alter payment, or contact customers. COD, unpaid, completed, and non-pickup orders are excluded.
- The fulfillment queue returns deadline and escalation timestamps for staff display.
- Scheduling infrastructure is registered only when either the QR expiry or pickup escalation flag is explicitly enabled. Both flags default to false.

## Data and operational gates

The entity maps nullable `pickup_due_at` and `pickup_escalated_at` columns. The target database must supply those columns before runtime use; Hibernate remains `validate`, and no migration was created. Legacy rows without a stored deadline use `ready_for_pickup_at + 7 days` for candidate selection.

The repository suites pass (backend 253 tests, frontend 117 tests), but do not prove SQL Server query behavior, lock/concurrency or runtime scheduling. HTTP, browser and UAT checks also remain `NOT_RUN`. Keep `cyberphone.sprint4.pickup-escalation-enabled=false` until schema and operational review are complete.
