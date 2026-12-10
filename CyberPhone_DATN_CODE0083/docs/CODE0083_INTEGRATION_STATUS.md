# CODE0083 integration status

## What changed

CODE0083 is a separate working copy. Its backend source is copied from CODE0082; its frontend source is copied from `CyberPhone_DATN(old)` and uses a new adapter in `frontend/src/services/api.js`.

The adapter uses `/api/v1`, `S2Envelope.data`, the CODE0082 access token, HttpOnly refresh cookie and CSRF header. Refresh is attempted before the Vue app mounts so an existing cookie session can be restored. Access tokens are kept in memory; only the non-secret user summary is cached in session storage.

The complete `database` directory is copied from `CyberPhone_DATN`, with SQL and documentation retargeted to the isolated database names `Cyberphone_DATN_CODE0083` and `Cyberphone_DATN_CODE0083_TEST`. The CODE0083 setup entry point is retained as an alias of `00_SETUP_ALL_DEV.sql`. The schema preserves its five built-in roles and reset remains disabled by default. `01_SETUP_ALL_DEV.sql` provides the source DEV seed (demo users/roles, customers, catalog, variants, images, inventory balances, discount, supplier, cart and favorite) and is safe to rerun. This copies database scripts and seed definitions; it does not restore rows from a running SQL Server database.

## API coverage

Source-level adapter mappings are present for public categories/products/details, register/login/profile, self-order reads/cancellation, order checkout request shape, self-cart reads/writes, staff order reads, favorites/reviews, warehouse reads/receipt drafts, and the available management endpoints.

The role-permission matrix is backed by `RolePermission`, `/api/v1/admin/permissions/*`, and `/api/v1/me/permissions`; protected controllers read current grants from SQL rather than trusting cached frontend roles. Apply `database/sqlserver/08_SETUP_ROLE_PERMISSIONS_DEV.sql` after the schema and seed scripts. Only ADMIN can administer the matrix, and ADMIN cannot revoke its own `PERMISSION_MANAGE` grant. Admin user listing, role assignment and account status require `USER_MANAGE`; status/role changes increment `role_version` and reject self-demotion/disable. Review moderation, catalog/image writes, customer search, and discount administration also check their corresponding grants. Favorite statistics and bounded image listing now have backend API endpoints.

Guest order lookup, admin dashboard/reports, chat, refund/payment confirmation, warehouse issues, and several product/category visibility actions still have no enabled matching CODE0082 API and remain unavailable. Review writes/moderation return HTTP 503 while `cyberphone.sprint5.community-writes-enabled` is false; customer search returns HTTP 503 while `cyberphone.sprint5.customer-search-enabled` is false. Checkout POST is mapped to the current wire format but the backend `cyberphone.sprint3.checkout-writes-enabled` flag defaults to false. Do not enable these switches until their SQL/transaction gates have been reviewed. A catalog seed does not create inventory or prove purchasable stock.

The management payment screen reads up to the 50 newest staff-order records from `/api/v1/staff/orders` and filters their payment status locally. This supports a limited order/payment-status view only; there is no aggregate payment report or enabled payment-confirmation endpoint, and the screen must not be presented as a transaction ledger or reconciliation report.

Checkout POST requires the database-backed `ORDER_CREATE` grant. The baseline grants it to CUSTOMER, SALES, MANAGER, and ADMIN, so consumer and management roles can check out through the same endpoint; a role without this grant is denied. Cart reads and mutations still require an authenticated account with a current role assignment, and the cart frontend synchronizes its account-owned server cart before checkout. Cart PUT/DELETE routes remain protected by Spring CSRF. Checkout writes still return HTTP 503 by default because `cyberphone.sprint3.checkout-writes-enabled` remains disabled pending SQL Server transaction and G4 review. Re-run the idempotent permission script to apply the new grant; no database was accessed or changed as part of these code changes.

Product list filters are limited to keyword/category and the backend's supported sort order. The backend intentionally does not expose exact stock counts or untrusted image URLs. The UI uses bundled demo SVGs when there is no approved image URL and describes stock as checked during checkout.

## Verification

- Source API audit, Vite production build, Maven tests on JDK 21, and SHA-256 manifest checks pass.
- Admin user list, role assignment, account status, matrix changes, review moderation, catalog images, and favorite statistics use signed-token/session checks plus server-side permissions; CSRF remains enabled for writes.
- SQL Server execution, HTTP/JWT/CSRF integration, browser QA and UAT have not been run. The role-permission migration and JPQL queries still need runtime verification against SQL Server.
- CODE0082's existing build/test evidence is inherited context only; it is not evidence for the CODE0083 frontend adapter or the new database seed.

## Fresh local setup

1. Run `database/sqlserver/00_CODE0083_SETUP_DEV.sql` in SSMS against the intended DEV SQL Server.
2. Run `database/sqlserver/01_SETUP_ALL_DEV.sql`.
3. Run `database/sqlserver/08_SETUP_ROLE_PERMISSIONS_DEV.sql`.
4. Run `backend/setup-local.ps1` and provide local SQL/JWT development settings. This generates the ignored `config/backend.local.env`; do not share it.
5. Start backend with `backend/run-backend.ps1` and frontend with `npm.cmd ci` then `npm.cmd run dev` from `frontend/`.

The schema setup can erase data only if its reset flag is deliberately changed to `1`; leave it at `0` for routine setup. These scripts are for the isolated CODE0083 DEV database only.
