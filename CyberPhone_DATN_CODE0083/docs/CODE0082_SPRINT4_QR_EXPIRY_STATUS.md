# CODE0082 · Sprint 4 · QR expiry worker candidate

## Candidate behavior

- A scheduled worker finds bounded batches of ONLINE `BANK_TRANSFER` orders that are still `UNPAID`, `PENDING`, `NOT_STARTED`, and have no verified payment.
- An unreported order expires at its stored `payment_due_at`, falling back to `created_at + 30 minutes`. A customer-reported order remains open through `verification_due_at` (the report service sets the one extension to `T0 + 45 minutes`).
- Each candidate is reloaded under the order row lock and all state/deadline predicates are checked again. Eligible orders move to `CANCELLED` / payment review `EXPIRED`; reservation movements and a held voucher release occur in the same transaction.
- Work is keyset-paged by order ID, 100 rows per page, at most 500 candidates per scheduled run. The in-process cursor resumes after that batch and resets after reaching the end, so a repeatedly failing row does not starve later IDs; failed rows remain eligible for retry after wraparound or process restart.
- COD, paid/partially-paid orders, pickup escalation and external bank operations are not handled by this worker.

## Gate and verification

- `cyberphone.sprint4.qr-expiry-enabled=false`; scheduling infrastructure is registered only if this flag or `cyberphone.sprint4.pickup-escalation-enabled` is explicitly enabled. The QR job itself remains individually disabled unless its own flag is true.
- This source does not verify bank receipt. If late money is later found after expiry, handling it as `NEEDS_REVIEW` still requires the separate payment reconciliation workflow; no order is automatically revived.
- Confirmation and expiry must continue to lock the order first so only one state transition wins. Real SQL Server race/rollback verification remains pending.
- Backend compile PASS (JDK 21, 269 Java sources), frontend build PASS (147 modules), backend suite PASS (253 tests), and frontend suite PASS (117 tests); see [`CODE0082_SPRINT6_BUILD_STATUS.md`](CODE0082_SPRINT6_BUILD_STATUS.md). QR worker SQL Server scheduling/concurrency, HTTP, browser and UAT checks remain `NOT_RUN`.
