# CODE0082 · Sprint 5 · Favorite and review candidate

## Implemented source

- `GET /api/v1/me/favorites`, idempotent `PUT` and `DELETE` use the authenticated CUSTOMER ID and the ProductFavorite composite key.
- `POST /api/v1/me/reviews` derives product ownership from an OrderItem belonging to the signed-in user's ONLINE order; the order must be COMPLETED, PAID and have `customer_received_at`.
- Return does not disqualify a first review; review eligibility follows the original completed/paid/received order.
- `PATCH /api/v1/me/reviews/{id}` checks ownership, rechecks eligible purchase evidence and returns the review to PENDING.
- MANAGER queue/approve/reject endpoints moderate only PENDING rows. Public product review reads return APPROVED rows only and do not expose reviewer identity.
- Frontend includes product favorite actions, a SELF favorites page, public approved reviews, an order-line review form and a MANAGER moderation page.
- Sprint 5 B21 Contact is UI-only: public `/contact` page links to configured store phone/Zalo values and validates the phone and HTTPS Zalo host before rendering external links.
- SELF Favorites now clears its result and pending mutation state when the authenticated session changes; per-product Favorite feedback ignores stale responses. MANAGER review moderation clears its queue on session loss/role change and suppresses stale decision responses. SELF order-review submission also ignores results after its owning order/session view is superseded.

## Data and concurrency

- ProductFavorite relies on its V3.6 composite primary key; Product row locking serializes concurrent adds for the same product and user-level reads stay scoped.
- ProductReview relies on the V3.6 unique index `(user_id, product_id)` to reject concurrent duplicate submissions.
- ProductReview has a manual BIGINT ID and no V3.6 sequence. The candidate allocates IDs with SQL Server `UPDLOCK,HOLDLOCK` on the primary-key range. This needs SQL Server concurrency verification before enabling writes.
- `cyberphone.sprint5.community-writes-enabled` defaults to false. Favorite writes, review create/edit and moderation remain disabled until review.

## Acceptance criteria / remaining work

- AC-82-S5-01: one user cannot read, remove or edit another user's favorites/reviews.
- AC-82-S5-02: duplicate favorite requests converge to one composite-key row; DELETE is idempotent.
- AC-82-S5-03: unpaid, incomplete, unreceived, POS-anonymous or another user's OrderItem cannot create a review.
- AC-82-S5-04: updating an approved review makes it PENDING; public reads never return PENDING/REJECTED.
- AC-82-S5-05: managers can transition only PENDING reviews; repeated/stale moderation conflicts.
- SOURCE: candidate code present. Backend suite PASS (253 tests) and frontend suite PASS (117 tests), plus compile/build; see [`CODE0082_SPRINT6_BUILD_STATUS.md`](CODE0082_SPRINT6_BUILD_STATUS.md). Candidate-specific HTTP, SQL Server concurrency, browser and UAT checks remain NOT_RUN.
- Return intake and warehouse inspection are tracked separately in `CODE0082_SPRINT5_RETURN_STATUS.md`. Manager return decision remains unimplemented because API #90–91 have no new policy approval.
- The self-tier read candidate is tracked in `CODE0082_SPRINT5_TIER_STATUS.md`; its default-off endpoint is still `NOT_AUTHORIZED`. Tier calculation/override, audit-log API, customer management and management reports remain unimplemented source proposals.
