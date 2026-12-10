# CODE0082 · Sprint 4 · B12 payment report and queue candidate

## Scope delivered in this slice

- Integrated the reference CODE0080/CODE0081 order-cancellation and SELF order-history deltas into the isolated CODE0082 working copy, after verifying each manifest SHA-256.
- Added `POST /api/v1/me/orders/{orderId}/report-bank-transfer` and `GET /api/v1/payments/reconciliation-queue`.
- Added read projections for `GET /api/v1/orders/{orderId}/payments` and `GET /api/v1/payments/{paymentId}` for SALES/MANAGER.
- Added the role-gated, paged `GET /api/v1/fulfillment/queues` read endpoint for WAREHOUSE/SALES/MANAGER as the first B11 backend slice.
- Added opt-in fulfillment transitions for prepare, pickup readiness/handover, delivery handover/confirmation/failure and failed-shipment receipt. They use order→items→balance→devices locks; stock is consumed at physical handover, and receipt of failed goods creates pending ReturnInspection records without restoring stock.
- Customer report is SELF-scoped using the JWT principal, locks the order row, allows only a first report on an unpaid `BANK_TRANSFER` order before the initial 30-minute due time, records `CUSTOMER_REPORTED`, and extends verification only to `createdAt + 45 minutes`.
- The report path does not create a PaymentTransaction, set PAID, accept customer-provided evidence, or call an external bank. Its feature flag defaults to false.
- The SALES queue is read-only and returns only reported, unpaid ONLINE bank-transfer orders in stable pages. BIGINT identifiers are serialized as strings.
- Payment-history projections omit controlled evidence references and serialize identifiers and money as strings.
- Fulfillment queue exposes open workflow states and the payment method needed to avoid presenting prepaid/COD handover actions against the wrong payment state; it does not mutate stock or order state.
- Frontend routes provide paged SALES payment queue and WAREHOUSE/SALES/MANAGER fulfillment queue views. Candidate actions cover pickup readiness/handover, delivery handover, delivery confirmation/failure, and failed-shipment receipt; they require `VITE_S4_FULFILLMENT_WRITES_ENABLED=true` and the backend `cyberphone.sprint4.fulfillment-writes-enabled=true` flag. Both default OFF; prepare remains unavailable in this queue because it requires an order-line/IMEI assignment read contract.
- SELF order detail exposes report status and enables the customer action only while the feature flag and initial time window allow it.

## Acceptance criteria / planned cases

- AC-82-01: another CUSTOMER cannot report or read an order that is not owned by their user ID; response is indistinguishable from missing order.
- AC-82-02: report is accepted once only for an eligible unpaid `BANK_TRANSFER` order within the initial deadline; repeated report is a conflict and causes no second extension.
- AC-82-03: reported state remains unpaid and creates no payment transaction; verification deadline is capped at T0 + 45 minutes.
- AC-82-04: SALES queue returns only reported unpaid bank-transfer orders, with stable ordering, bounded pagination, and no customer address/phone.
- AC-82-05: disabled report flag returns 503 and detail does not advertise the action.
- AC-82-06: fulfillment preparation only assigns AVAILABLE IMEIs matching each reserved phone line; accessories receive none; duplicate device assignment is rejected.
- Preparation now locks variant balances in sorted order and verifies aggregate reserved quantity covers this order before locking/assigning IMEIs; it keeps the canonical order→items→balances→devices lock sequence.
- AC-82-07: pickup readiness requires a confirmed PICKUP order in PREPARING state and active reservation; repeated readiness returns the stored state without changing its timestamp.
- AC-82-08: pickup handover requires READY_FOR_PICKUP + PAID; atomically consumes reserved/on-hand quantities, marks assigned IMEI SOLD, writes one HANDOVER movement per line, and sets customer_received_at.
- AC-82-09: delivery handover consumes reserved/on-hand once, marks IMEI IN_TRANSIT and records one movement; delivery confirmation requires PAID and changes IMEI IN_TRANSIT→SOLD without a second stock movement.
- AC-82-10: delivery failure records reason/time only; it does not restore stock or mark the order completed.
- AC-82-11: failed-shipment receipt requires DELIVERY_FAILED, records one pending inspection per order item, moves received IMEI to RETURN_PENDING_CHECK, and does not increase inventory before inspection.

## Evidence and remaining work

- SOURCE: candidate implementation present.
- Idempotent `PREPARING` retries recheck locked reservation balances and verify every stored IMEI remains ALLOCATED for the matching order-line variant before returning success.
- Delivery confirmation verifies handed-over allocation for phones, unassigned state for accessories, and that each in-transit IMEI still matches its order-line variant.
- Handover, delivery confirmation, delivery-failure and failed-shipment receipt idempotency checks now require the matching PICKUP/DELIVERY method and compatible order state; handover/completion retries also retain their payment preconditions.
- Delivery handover requires PAID for every non-COD payment method; unpaid COD delivery may enter transit, but completion still depends on a separately verified PAID state. Failure reasons reject control characters.
- Sprint 4 QR expiry worker candidate and its fail-closed batch/row-lock behavior are documented in [`CODE0082_SPRINT4_QR_EXPIRY_STATUS.md`](CODE0082_SPRINT4_QR_EXPIRY_STATUS.md); scheduler flag defaults OFF.
- BUILD: backend compile PASS (JDK 21, 269 Java sources), frontend build PASS (147 modules), backend suite PASS (253 tests), and frontend suite PASS (117 tests); see logs in `EVIDENCE/0082/QA_LOGS/`. Dedicated B12 HTTP, SQL Server concurrency, browser and UAT checks remain NOT_RUN.
- No API contract signoff, G3/G4 approval, reviewer approval, or operational bank-evidence verification is claimed.
- Contract follow-up required: confirm late/unmatched payment queue behavior, eligibility states, and route contract; queue currently covers reported unpaid orders only.
- ReturnInspection has no DB sequence in V3.6. The candidate uses a SQL Server `UPDLOCK,HOLDLOCK` primary-key range allocator because schema changes are out of scope; concurrent allocation must be proven on TEST before enabling fulfillment writes.
- Fulfillment APIs #56–62 are candidate-only pending real SQL concurrency evidence and signoff.
- Fulfillment write flag `cyberphone.sprint4.fulfillment-writes-enabled` defaults to false; preparation/readiness are candidate-only until SQL Server lock/race and G4 review.
- Existing rules require a real SQL Server concurrency test before enabling the report writer. Keep `cyberphone.sprint4.payment-report-enabled=false` until that review is complete.
