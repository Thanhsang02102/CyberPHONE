# CyberPhone DATN — CODE0083

CODE0083 keeps the CODE0082 Spring Boot backend and SQL Server schema, then adapts the legacy `CyberPhone_DATN(old)` Vue frontend to the backend's `/api/v1` contract. The legacy project remains untouched.

## Layout

- `backend/` — CODE0082 backend source (Spring Boot, Java 21).
- `frontend/` — CODE0079/legacy Vue interface plus the CODE0083 API adapter.
- `database/sqlserver/00_CODE0083_SETUP_DEV.sql` — creates the isolated `Cyberphone_DATN_CODE0083` DEV database and schema. Reset is off by default.
- `database/sqlserver/01_CODE0083_SEED_CATALOG_DEV.sql` — repeatable sample catalog seed for browse/detail screens.
- `docs/CODE0083_INTEGRATION_STATUS.md` — API compatibility, known limits and verification status.
- `START_CODE0083.md` — local setup and handoff instructions.

## Important runtime limits

The CODE0082 backend still has gated writes and candidate endpoints. Checkout writes default to OFF; cart mutations, payment processing, reports, and several management features are not available in the current contract. CODE0083 displays backend errors for unsupported operations and does not report them as successful. The seeded catalog has no stock ledger, so it is browse/demo data and cannot be used to claim stock availability.

Build and source compatibility do not prove SQL Server, HTTP, browser or UAT behavior. See the integration status document before presenting the build as a complete end-to-end system.
