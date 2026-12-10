# START HERE — AFTER CODE0073 / CyberPhone_DATN

- Latest candidate: **CyberPhone_DATN_CODE0073.zip** and `ACTIVE_CODE_CANDIDATE_0073/CyberPhone_DATN/` in FULL HANDOFF.
- Previous full handoff is nested unchanged in `00_PARENT_HANDOFF/` for historical reference.
- Read `docs/CODE0073_FRONTEND_SPRINT2_STATUS.md` and `CODE0073_HANDOFF/` in the full archive before editing.
- Current status: CODE0073 frontend Sprint2 source candidate implemented; 101/101 Node tests PASS, 18/18 mutations DETECTED; npm/Vite build BLOCKED, browser HTTP integration NOT_RUN. Backend CODE0072 unchanged. Cart PUT/DELETE DENY_ALL, G3 pending and G4 NO-GO.
- Next plan: CODE0074 **backend Sprint3 phase 1** (25 API list, Discount, Checkout, POS, Warehouse/Inventory; check dependencies, approval gates and test evidence), CODE0075 Sprint3 phase 2, CODE0076 integration. DO NOT advance without authorization.
- Priorities: run `npm.cmd ci`, `npm.cmd test`, `npm.cmd run build` on Windows; integration with Spring Boot, SQL Server `Cyberphone_DATN`; verify Auth cookie/CSRF and ADMIN/MANAGER role checks; preserve existing tests, log fail and blocked precisely.
- Do NOT expose private JWT keys, DB credentials, or embed `.env` in ZIP.
- User wants a workable college capstone with correct core behavior and limited advanced additions, aligned to AI_Universal_Software_Project_MasterPrompt_v2_0.
