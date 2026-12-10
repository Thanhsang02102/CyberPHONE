# PROMPT TIẾP TỤC T1 CYBERPHONE V3.6 SAU CODE0078

Tôi đã tải lên `T1_CyberPhone_V36_HANDOFF_FULL_CODE0078_2026-11-21.zip`.
Đây là bản tiếp nối từ CODE0077, không khởi động lại dự án; thư mục code chính `ACTIVE_CODE_CANDIDATE_0078/CyberPhone_DATN`.

## Đọc tài liệu theo thứ tự

1. `README_FIRST.md` của ZIP và `HANDOFF/REPORT_SIMPLE.md`, `HANDOFF/CODE0078_STATUS.json`.
2. `ACTIVE_CODE_CANDIDATE_0078/CyberPhone_DATN/docs/CODE0078_BACKEND_SPRINT3_WRITERS.md` (hướng dẫn API 37,45,50,52,53 + limitations).
3. `docs/CODE0077_SPRINT1_3_INTEGRATION_AUDIT.md`, `docs/CODE0075_SCOPE_DECISIONS.md`, `docs/CODE0077_SPRINT3_SOURCE_STATUS.csv` (lịch sử SOURCE ONLY).
4. `reference/AI_Universal_Software_Project_MasterPrompt_v2_0.zip` (vẫn ràng buộc đầy đủ).
5. `HANDOFF/REPRODUCE_CODE0078_QA.md` và `HANDOFF/CHANGELOG_CODE0078.csv`.

## Tình trạng

- CODE0078 đã viết mã nguồn ứng viên thay 5 endpoint 503, nhưng tất cả 5 writer vẫn **OFF mặc định** qua flags `pos-writes-enabled:false` và `stock-transitions-enabled:false`. Những 6 writer từ CODE0075 cũng OFF theo flags hiện hữu.
- Offline QA PASS: Java21 shim compilation, 41/41 fake test, 57/57 source guard, Node 106/106, frontend guard 47, SFC 23, DB static 16/16, setup static 15/15.
- **Maven Spring thật, SQL Server transaction/rollback, npm ci/Vite, REST JWT/CSRF RBAC E2E chưa xác minh.** Script CODE0077 yêu cầu 503 placeholder nên không phù hợp trên CODE0078 (fail expected).
- SQL fresh DEV/TEST có 3 sequences bổ sung; existing DB cần migration 07 đúng môi trường, trước đó backup, không reset DB.
- Những quyết định G3/G4, duyệt PR (reviewer Trí bắt buộc, PR của Trí phải có reviewer độc lập), Sprint6 UAT do nhóm thực hiện: PENDING.

## Việc tiếp theo (ưu tiên)

1. Chạy `mvn clean test` / `mvn package` trên JDK21 + Maven3.9+, `npm ci && npm run build` Node 22+; sửa compile/build lỗi thực nếu có.
2. Backup/chuẩn bị SQL Server TEST, chạy đúng script 04/05/06/07 còn thiếu, chạy Spring Boot thật và kiểm tra JPA schema. **Không bật cờ trên PROD/DEV trước khi có SQL test.**
3. Test giao dịch receipt draft→IMEIs→confirm→void, tồn kho/reserved, assign IMEI, POS cash và payment ledger; phát hiện replay, concurrent double alloc, rollback, negative stock, invalid role, CSRF. Giải quyết sai khác contract nếu phát hiện.
4. Có bằng chứng chạy thực tế và nhóm duyệt mới bật flags trên TEST từng phần; sau đó hoàn thiện frontend cho 5 tác vụ (nếu được phép), lập bảng nghiệm thu Sprint1–3. Không coi 25/25 source mapping là 25/25 runtime.
5. Kết thúc đợt mới luôn xuất FULL HANDOFF ZIP có mã mới, logs quan sát thật, status, changelog, prompt kế tiếp.

## Quy ước

Ưu tiên đồ án cao đẳng **đúng, đơn giản vừa đủ, chạy local**, bảo toàn cấu trúc `cyberphone.com`, `restController`, Vue3/Vite, Spring Boot3.5.x JDK21, SQL Server, JWT RS256, CSRF, RBAC và MasterPrompt v2.0. Không ghi secrets hoặc giả PASS kiểm thử chưa chạy. Các test fake/stub chỉ hỗ trợ đọc/biên dịch, không thay thế Maven/SQL thật.
