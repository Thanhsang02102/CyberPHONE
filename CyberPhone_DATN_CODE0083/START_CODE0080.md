# MASTER PROMPT TIẾP TỤC T1 CYBERPHONE V3.6 — CODE0080

Bản xuất phát: `T1_CyberPhone_V36_HANDOFF_FULL_CODE0079_2026-11-21.zip`.
Làm tiếp từ `ACTIVE_CODE_CANDIDATE_0079/CyberPhone_DATN`. Không khởi động lại; không dùng code V15 thay CODE0079. Đồ án cao đẳng: ưu tiên đúng, chạy local và vừa đủ, tuân thủ `reference/AI_Universal_Software_Project_MasterPrompt_v2_0.zip`.

## Đọc trước

1. `README_FIRST.md`, `HANDOFF/CODE0079_STATUS.json`, `HANDOFF/REPORT_SIMPLE.md`.
2. `docs/CODE0079_SPRINT1_3_RUNTIME_AUDIT.md` và `docs/CODE0079_WINDOWS_RUNTIME_CHECKLIST.md`.
3. `docs/CODE0078_BACKEND_SPRINT3_WRITERS.md`, `docs/CODE0077_SPRINT1_3_INTEGRATION_AUDIT.md`.
4. `QA_LOGS/` và `HANDOFF/REPRODUCE_CODE0079_QA.md`.
5. Toàn bộ code thực trong `ACTIVE_CODE_CANDIDATE_0079/CyberPhone_DATN`.

## CODE0079 đã làm

- Sửa metadata Sprint3 nguồn 25/25 (chỉ SOURCE_CANDIDATE) và các trang Vue role parity cho SALES/WAREHOUSE, backend RBAC vẫn quyết định cuối.
- Sửa các test source audit/namespace và HTTP smoke sai trạng thái, bổ sung kiểm tra API-Security + Entity-SQL + safe flags + route parity.
- Offline Node 108/108 và mutation 5/5; Java21 compile bằng stub và fake-JPA 41/41; SQL entity check 28 bảng/328 cột/60 FK/18 sequence; API source 30+25+CSRF.
- Maven, SQL Server TEST, Vite build, HTTP E2E **chưa chạy** vì thiếu môi trường/dependencies; chưa có G3/G4/UAT.

## CODE0080 ƯU TIÊN

1. Lấy log **thực** từ người dùng (nếu có) sau khi chạy `scripts/code0079-verify-windows.ps1` trên Windows 11; kiểm tra `mvn clean test`, `mvn package`, `npm ci`, `npm run build`; sửa lỗi thực tế và bổ sung test.
2. Backup SQL Server TEST, áp migration 04/05/06/07 đúng môi trường, kiểm tra read-only schema/columns; Hibernate `ddl-auto=validate` startup. Không tự chạy DROP/RESET, không ghi secrets trong ZIP.
3. Test GET/POST JWT/CSRF/roles, receipt/IMEI/confirm/void, POS CASH, order/discount và concurrency/rollback/replay (ưu tiên cao); chỉ bật cờ writer tạm thời trong TEST khi nhóm phê duyệt.
4. Giải quyết 2 cart mutation vẫn `denyAll` và hoàn thiện UI tác vụ Sprint3 sau khi có runtime evidence/authorization. Không tự coi Sprint1–3 hoàn tất nếu chưa chạy thực.
5. Kết thúc CODE0080 xuất FULL HANDOFF ZIP kế thừa đầy đủ, log, status, changelog, prompt tiếp theo. Reviewer Trí cho mọi PR; PR của Trí phải có reviewer độc lập; G3/G4/UAT vẫn PENDING.

Quy ước: `cyberphone.com`, `restController` (giữ chữ thường package hiện có), JDK21, Spring Boot3.5.x, Maven3.9+, Vue3/Vite, SQL Server, JWT RS256, CSRF và RBAC. Không tự bật security-sensitive mutation. PASS fake != PASS Maven/SQL/HTTP.
