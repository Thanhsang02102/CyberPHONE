# CODE0082 · Sprint 5 · Return intake and warehouse inspection candidate

## Source added

- SALES creates a whole-order return request only for a PAID, COMPLETED order with `customer_received_at` inside the 14-day window. It rejects a second active/completed request for that order.
- SALES, WAREHOUSE and MANAGER can read the paged queue and request details. WAREHOUSE records an inspection per OrderItem and finishes inspection only after every line has a record.
- Phone inspection is tied to the sold IMEI. Only `NEW_SEALED` quantity may be resalable; other conditions require zero resalable quantity. Received devices move to `RETURN_PENDING_CHECK`; this slice does not restore on-hand stock.
- Partial receipt/inspection is recorded as EXCEPTION and routed to NEEDS_REVIEW. An inspection cannot withdraw goods already recorded as received. Re-inspection of the same IMEI accepts its pending-check state.
- Added staff UI for SALES intake and WAREHOUSE inspection, with role-aware entry points, list/detail, per-line inspection form and finish-inspection action. On auth-session changes, it clears loaded Return data and form input, reloads only for allowed roles, and ignores responses from requests started under an earlier session.
- Write methods are controlled by `cyberphone.sprint5.return-writes-enabled`, default false. Routes use the existing signed JWT/session/current-role gate and CSRF remains enabled.
- Request and inspection IDs use SQL Server `UPDLOCK,HOLDLOCK` key-range allocation because V3.6 has no sequence; SQL Server concurrency behavior remains unverified.

## Policy and remaining Sprint 5 work

- The management approval/rejection API (#90–91) is marked `NO_NEW_POLICY_APPROVAL` and the candidate contract is unsigned. It is not exposed here. Manager must differ from the inspector; approval, restock and refund orchestration need reviewed transaction/ledger rules first.
- Expired-window manager exception is not implemented; overdue requests return conflict until the exception flow is authorized.
- No customer self-return UI/API is added. The source use case assigns intake to SALES.
- VIP/tier, audit-log API and management reports are also unreviewed source proposals and remain out of this candidate.

## Evidence

- Source candidate: present.
- Backend suite PASS (253 tests) and frontend suite PASS (117 tests), plus compile/build; see [`CODE0082_SPRINT6_BUILD_STATUS.md`](CODE0082_SPRINT6_BUILD_STATUS.md). Return-specific HTTP, SQL Server concurrency, browser and UAT checks remain NOT_RUN.
- Keep return writes disabled until contract review and SQL Server TEST verification. No schema migration was added.
