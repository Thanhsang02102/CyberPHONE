# CODE0082 · Sprint 5 · SELF tier read candidate

## Source added

- Candidate `GET /api/v1/me/tier` resolves the customer profile using the verified CUSTOMER user ID; no caller-supplied customer ID is accepted.
- CUSTOMER page `/account/tier` calls only this SELF endpoint, clears state on session changes, and ignores a response from a previous session. When the endpoint is disabled or unavailable it shows an unavailable message and does not invent a tier.
- Candidate `GET /api/v1/management/customers?q=...` is restricted to SALES/MANAGER and a default-off `cyberphone.sprint5.customer-search-enabled` flag. Search matches a bounded display-name prefix, uses stable `Slice` pagination without disclosing total customer count, and selects/returns only customer ID, display name and stored effective tier; phone/email and tier writes are excluded. `/staff/customers` exposes this candidate to those roles and clears prior results on session changes.
- It returns only the effective tier already stored in `Customer`: `manual_tier_override` when present, otherwise `auto_tier`. It does not recalculate sales, adjust tiers, or create a customer row.
- Recognized values follow the V3.6 data dictionary: `NORMAL`, `THAN_THIET`, `VIP`. Unknown persisted values produce SERVICE_UNAVAILABLE rather than being silently normalized.
- `cyberphone.sprint5.tier-read-enabled` defaults to false. The route uses the current JWT/session/RBAC gate; CSRF is unchanged because the route is read-only.

## Policy boundary and evidence

- API #100 remains `NOT_AUTHORIZED` and its contract is unsigned in the S5 API gate. API #84 is `ROLE_ONLY_CONTRACT_NOT_SIGNED`; both source candidates remain unavailable by default until contract review.
- This read does not depend on VIP thresholds. Automatic tier calculation, sales aggregation, Return treatment, MANAGER override and audit logging (#85) remain unimplemented pending contract and policy review.
- SOURCE: tier and customer-search candidates present. Backend suite PASS (253 tests) and frontend suite PASS (117 tests), plus compile/build. Raw logs and remaining Sprint 6 gates: [build status](CODE0082_SPRINT6_BUILD_STATUS.md). Candidate-specific HTTP, SQL, browser and UAT remain NOT_RUN.
