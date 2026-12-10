# CODE0073 — FRONTEND SPRINT 2 / SOURCE CANDIDATE

**Date:** 2026-11-21. **User authorization:** CODE0073 only. **Backend baseline:** CODE0072. **Status:** SOURCE_IMPLEMENTED; HTTP_E2E NOT_RUN; UI_BUILD BLOCKED.

## What is implemented

| Area | Files | Source implementation | End-to-end |
|---|---|---|---|
| Auth | `views/AuthView.vue`, `services/sprint2Auth.js`, `core/sprint2Payloads.js` | Register/login/refresh/logout/forgot/reset, valid payload shapes, csrf fetch; refreshed HttpOnly cookie, no stored access token | NOT_RUN |
| Profile | `views/ProfileView.vue`, `services/account.js`, `services/sprint2Management.js` | Read `GET /me`, PATCH name/phone via verified session | NOT_RUN |
| Account/User Role | `views/AdminModuleView.vue`, `services/sprint2Management.js` | Read users/roles, change status/role with authenticated ADMIN | NOT_RUN |
| Catalog | `views/CategoriesView.vue`, `views/CatalogView.vue`, `views/ProductView.vue`, `services/catalog.js`, `services/sprint2Management.js` | Public reads and role-gated category/product/variant/image writes | NOT_RUN |
| Cart | `views/CartView.vue`, `services/cart.js` | GET SELF cart only; PUT and DELETE explicitly DENY_ALL | NOT_RUN |
| Foundation | `src/router.js`, `src/App.vue`, `core/session.js`, `core/permissions.js`, `core/requestPolicy.js`, `services/http.js`, `vite.config.js` | Role-aware navigation (client hint only), same-origin Vite API proxy, CSRF header `X-XSRF-TOKEN`, in-memory access token | NOT_RUN |

## Evidence

- 101 Node tests PASS (85 earlier baseline tests updated for CODE0072 + 16 new CODE0073 tests). This is pure logic, not HTTP.
- 18/18 mutations detected (Foundation 3, S2 5, S3 5, CODE0073 5); mutation scripts operate on copies.
- Security source guard PASS; static SFC/local import validation PASS for 23 `.vue` files; **not** a Vue compiler/runtime proof.
- `npm ci --offline` FAILED: missing vue-router package in npm cache; online installation timed out (network). `npm run build`: BLOCKED (vite executable absent). No HTTP E2E or UI browser test performed.
- All backend CODE0072 files retained unchanged (SHA-256 comparison in handoff). No SQL, entity, REST Controller or security-filter changes.

## Known limitations / safety

1. All 30 Sprint2 APIs have source controller mappings in CODE0072; this does **not** mean all 30 HTTP routes work. Frontend has candidates for 28; the two cart writes (#26, #27) remain denied.
2. Server controls authorization. Role-based route/menu checks are navigation hints based on the GET `/me` profile, not a separate server permission grant.
3. Auth endpoints use Spring CSRF via `GET /api/v1/auth/csrf` and `X-XSRF-TOKEN` on unsafe requests. Access JWT stays in memory and refresh JWT in backend-created HttpOnly cookie. `Secure` cookie behavior on local HTTP browser/localhost requires integration verification; run Vite on `localhost` consistently.
4. SMTP is required for forgot/reset email delivery. Without SMTP, backend returns 503, not a fake success.
5. Catalog management list APIs are **not** defined in Sprint2 beyond public listings. Admin UI list displays publicly available category/products only, not all draft/inactive catalog records. Create/edit endpoints use ID input; image list does not exist.
6. Authentication/API/DB runtime, cross-tab refresh concurrency, CSRF integration and 401/403 semantics still need real browser+Spring+SQL test. No claim of Sprint2 DONE.
7. G3 Warehouse PENDING_NOT_APPROVED, G4 NO-GO, 8 OPS OPEN; Sprint3 write HTTP blocked; Sprint6 UAT pending.

## Next approved roadmap (CODE0074 onward requires new explicit authorization)

CODE0074 = backend Sprint3 phase 1; CODE0075 = backend Sprint3 phase 2; CODE0076 = integration of Sprint1–3 (Spring/SQL/Vue HTTP tests and decision). Keep Sprint4 out of scope until review.
