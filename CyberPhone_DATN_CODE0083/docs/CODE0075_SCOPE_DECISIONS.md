# CODE0075 — decision record (capstone scope)

- Permission: user explicitly approved CODE0075 work after reviewing CODE0072–0074. This authorizes developing candidate code and offline QA; it **does not** constitute Warehouse G3 review, SQL migration approval, group PR approval, or production release.
- Built: #42 device history, #44 inventory movement page, #48 receipt detail; #47 draft receipt creation, #49 draft cancellation, #51 replace draft lines, #55 supplier create.
- Warehouse writes (#47,#49,#51,#55): concrete transaction/validation services exist, but are **disabled by default** via `cyberphone.sprint3.warehouse-writes-enabled:false` until group approves G3 and verifies SQL/HTTP.
- #45 IMEI assignment, #50 receipt confirmation, #52 receipt IMEI binding and #53 receipt void: guarded source mappings explicitly return 503; **not implemented**. The #37 POS mapping also returns 503. Do not mark them DONE based on controller count.
- #36 and #40 are candidate source but fail closed by default; no HTTP or SQL evidence. Existing #31–35, #38–39, #41, #43, #46, #54 from CODE0074 are retained unchanged.
- Order submit #36 reuses the existing transactional supervisor with raw JSON/duplicate-key control (default flag OFF); staff confirm #40 uses transactional row lock (default flag OFF); POS #37 explicitly returns 503. All require SQL integration/security review before activation. This is NOT a complete Sprint3 runtime release.
- SQL fresh scripts add only sequences for supplier and draft receipt tables; upgrade migrations `06_CODE0075_..._DEV/TEST.sql` are non-destructive, target DB-guarded, and start after the actual maximum IDs. Requires backup and human approval before applying.

> SOURCE mapping != functional HTTP PASS. No SQL Server test environment or Maven real dependencies are available in current sandbox.
