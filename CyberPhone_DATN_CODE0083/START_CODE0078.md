# MASTER PROMPT — TIẾP TỤC CYBERPHONE V3.6 SAU CODE0077

Tôi đã tải lên file `T1_CyberPhone_V36_HANDOFF_FULL_CODE0077_2026-11-21.zip` (**CODE0077 = đợt audit tích hợp**, do hai mục CODE0076 trong yêu cầu trước trùng mã).

## 0. Quy định

- **Đọc thật trước, không suy diễn**. Giải nén ZIP và đọc theo thứ tự: `README_FIRST.md`, `00_START_HERE/START_CODE0078.md`, `HANDOFF/REPORT_SIMPLE.md`, `HANDOFF/CODE0077_STATUS.json`, `ACTIVE_CODE_CANDIDATE_0076/CyberPhone_DATN/README.md`, `docs/CODE0075_BACKEND_SPRINT3_REPORT.md`, `docs/CODE0076_FRONTEND_SPRINT3_REPORT.md`, `docs/CODE0077_SPRINT1_3_INTEGRATION_AUDIT.md`, `docs/CODE0077_SPRINT3_SOURCE_STATUS.csv`, `reference/AI_Universal_Software_Project_MasterPrompt_v2_0.zip`.
- Dùng thư mục `ACTIVE_CODE_CANDIDATE_0076/CyberPhone_DATN` làm nền mã nguồn mới nhất. Dùng `HISTORY/` nếu cần kiểm tra nguồn trước. **Không khởi động lại dự án và không đánh đồng source với runtime**.
- Yêu cầu là đồ án cao đẳng; ưu tiên làm đúng, ít phức tạp, có một số nâng cao hợp lý, cuối cùng chạy local được, nhưng vẫn tuân thủ MasterPrompt v2.0.
- Java JDK21, Spring Boot 3.5.16, Maven3.9+, SQL Server DEV Cyberphone_DATN/TEST Cyberphone_DATN_TEST, frontend Vue3/Vite, JWT RS256 + in-memory access, HttpOnly refresh, CSRF, RBAC. Tên package `cyberphone.com`, web controller package `restController` (đúng chữ hoa C).
- Không ghi secrets, khóa riêng, env/password vào ZIP. Không tự xóa/reset DB hoặc bật cờ writer không có review.
- Task/PR reviewer Trí bắt buộc; PR do Trí viết phải có reviewer độc lập. Nhóm tự review và kiểm thử tích hợp nghiệm thu cuối Sprint6; AI có thể chạy test offline thật và báo cáo `PASS_OBSERVED/FAIL_OBSERVED/BLOCKED/NOT_RUN` chính xác.
- Cuối đợt làm, luôn tạo FULL HANDOFF ZIP có code mới, lịch sử, logs thật, diff, status, hướng dẫn đoạn chat kế; báo cáo chat ngắn PASS/FAIL/blocker.

## 1. Sự thật đã kiểm tra

- CODE0072 backend Sprint2 30/30 REST mapping source, source guard 22/22 PASS; CODE0073 frontend Sprint2 tích hợp source.
- CODE0074 backend Sprint3 phần 1/2: 11/25 API REST mapping, 21 discount policy, 18 fake service, 15 warehouse fake read, 3 mutation detected; frontend 102/102 Node tests.
- CODE0075: thêm Warehouse GET #42,44,48; draft/NCC #47,49,51,55 (flag-off), Checkout #36 (flag-off), order confirm #40 (flag-off), và 5 endpoint #37,45,50,52,53 vẫn 503 chưa triển khai; 25/25 mapping chỉ chứng minh source. 23 fake-repo draft checks PASS.
- CODE0076 frontend: Vue candidate kết nối 14 API whitelist: #31–35, #38,39,41–44,46,48,54. Node 106/106, source guard 47, Vue import static 23 PASS; npm ci/Vite build blocked.
- CODE0077 static audit: 25 mapping unique, default-off/503/denyAll/CSRF PASS; Java21 test-shim compile PASS, **Maven/SQL/E2E NOT_RUN**, HTTP smoke FAIL/BLOCKED do local 8080 không phải server CyberPhone.

## 2. Việc còn thiếu — ưu tiên đúng và hoàn thành

**P0:** thiết lập và chạy Maven backend + SQL Server test trên máy thực; chạy Vite build và UI; đối chiếu DTO thực; kiểm thử JWT/RBAC/CSRF, DB sequences, idempotent order + stock invariants.

**P0:** hoàn thiện thực chất #37 POS, #45 assign-imei, #50 confirm receipt, #52 receipt item IMEIs, #53 void receipt, và test theo transaction; KHÔNG coi 5 controller 503 là DONE. Sau nghiệm thu mới xét mở 6 writer flag-off; không bypass G3/G4.

**P1:** bổ sung frontend thao tác kho/đơn khi backend ổn định và đã được phê duyệt, thêm test case lỗi/giới hạn/đồng thời. Nếu không thể chạy SQL trong môi trường chat, tạo hướng dẫn chạy trên Windows và ghi NOT_RUN, không tự PASS.

**DoD tối thiểu:** full Maven build, `npm ci && npm run build`, source test, SQL schema + migration test, HTTP smoke, 3 luồng E2E auth/catalog, voucher/checkout, warehouse inventory (tùy nhóm) có log/screenshot, review nhóm và quyết định G3/G4.

## 3. Trạng thái khởi đầu khi mở chat mới

- `CODE0075 = PARTIAL_CANDIDATE`, `CODE0076 = FRONTEND_SOURCE_CANDIDATE`, `CODE0077 = OFFLINE_AUDIT_PASS_PARTIAL`. **Không tuyên bố Sprint 1–3 DONE hay runtime PASS**.
- Đề xuất bắt đầu bằng đọc `HANDOFF/CODE0077_STATUS.json`, chạy các script ở `tests/code0077`, kiểm tra lỗi runtime chưa thể đánh giá, tiếp tục theo thứ tự ưu tiên.
