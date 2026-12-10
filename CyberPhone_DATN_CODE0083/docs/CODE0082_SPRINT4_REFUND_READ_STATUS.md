# CODE0082 · Sprint 4 · Refund read candidate

## Source added

- `GET /api/v1/staff/refunds` (#76) and `GET /api/v1/staff/refunds/{id}` (#78) are read-only candidates for SALES/MANAGER behind `cyberphone.sprint4.refund-read-enabled=false`.
- A closed JPQL projection selects only refund/order/payment transaction identifiers, reason, status, requested/approved/executed amounts and timestamps. BIGINTs and DECIMAL values are serialized as strings; evidence and transfer-reference columns are not loaded by these read queries.
- `transfer_reference` and `evidence_reference`, actor IDs and underlying JPA entities are not serialized. The UI states that proof references are hidden and offers no refund action.
- The staff page clears list/detail state on auth-session changes and ignores stale reads. It does not expose approve/reject, processing, reconciliation or money-transfer controls.

## Gate and remaining work

- API #76/#78 remain `NOT_AUTHORIZED` with unsigned contracts in the current API gate; the flag remains OFF. This source does not establish OPS-REF-01 or verify bank evidence.
- Refund create/approve/reject and completion/reconciliation transitions (#64–65, #77, #79–82) are not implemented in this slice. In particular, no external transfer is initiated or inferred.
- Backend suite PASS (253 tests) and frontend suite PASS (117 tests), in addition to compile/build; see [`CODE0082_SPRINT6_BUILD_STATUS.md`](CODE0082_SPRINT6_BUILD_STATUS.md). Refund-specific HTTP, SQL Server, browser and UAT checks remain `NOT_RUN`.
