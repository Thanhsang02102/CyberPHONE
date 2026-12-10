# CODE0082 · Sprint 6 build evidence

## Build results

| Layer | Command / environment | Result | Raw evidence |
|---|---|---|---|
| Backend compile | `mvn.cmd -DskipTests clean compile`, JDK 21 (`C:\Program Files\Java\jdk-21`) | PASS; 269 Java sources compiled with release 21 | [`backend-compile.log`](../../../../EVIDENCE/0082/QA_LOGS/backend-compile.log) |
| Frontend production build | `npm.cmd ci --no-audit --no-fund`, then `npm.cmd run build`; Vite 7.3.7 from package lock | PASS; 147 modules transformed | [`frontend-build.log`](../../../../EVIDENCE/0082/QA_LOGS/frontend-build.log) |
| Backend test suite | `mvn.cmd test`, JDK 21 | PASS; 253 tests, 0 failures/errors/skips | [`backend-tests.log`](../../../../EVIDENCE/0082/QA_LOGS/backend-tests.log) |
| Frontend test suite | `npm.cmd test` | PASS; 117 tests, 0 failures/skips | [`frontend-tests.log`](../../../../EVIDENCE/0082/QA_LOGS/frontend-tests.log) |

The shell default was Java 17, which cannot compile this Java 21 project. The successful backend command explicitly selected the installed JDK 21. The initial Java 17 attempt failed with `release version 21 not supported` and is not counted as a backend source failure.

## Scope and limits

- Compile/build and existing repository test suites passed. The tests are unit/policy/controller-slice coverage; dedicated candidate S4–S5 HTTP flows, SQL Server behavior/concurrency, browser flows and team UAT remain `NOT_RUN`.
- No database connection or migration was performed.
- Default-off flags remain: `sprint4.order-cancel-enabled`, `sprint4.payment-report-enabled`, `sprint4.fulfillment-writes-enabled`, `sprint4.qr-expiry-enabled`, `sprint4.pickup-escalation-enabled`, `sprint4.refund-read-enabled`, `sprint5.community-writes-enabled`, `sprint5.return-writes-enabled`, `sprint5.tier-read-enabled`, and `sprint5.customer-search-enabled`.
- The fulfillment action controls also require `VITE_S4_FULFILLMENT_WRITES_ENABLED=true` at frontend build time; undefined/false hides all mutation controls.
- The QR expiry scheduler candidate uses `sprint4.qr-expiry-enabled=false`; see [`CODE0082_SPRINT4_QR_EXPIRY_STATUS.md`](CODE0082_SPRINT4_QR_EXPIRY_STATUS.md).
- Paid overdue pickup escalation candidate uses `sprint4.pickup-escalation-enabled=false`; see [`CODE0082_SPRINT4_PICKUP_ESCALATION_STATUS.md`](CODE0082_SPRINT4_PICKUP_ESCALATION_STATUS.md).
- The read-only refund queue/detail candidate uses `sprint4.refund-read-enabled=false`; see [`CODE0082_SPRINT4_REFUND_READ_STATUS.md`](CODE0082_SPRINT4_REFUND_READ_STATUS.md).
- Sprint 6 handoff is not complete until the remaining WBS/API trace, risk-based TEST runs, reviewer signoff and group UAT are recorded. G3/G4 decisions remain with the project team.
