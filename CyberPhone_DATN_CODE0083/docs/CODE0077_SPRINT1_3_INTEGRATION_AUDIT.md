# CODE0077 — Rà soát tích hợp Sprint 1–3 (KHÔNG phải release)

**Mã đợt kiểm tra:** CODE0077, tách riêng vì yêu cầu ban đầu dùng nhãn CODE0076 cho cả frontend và kiểm thử; tránh trùng tên ZIP/công việc.  
**Mức dự án:** đồ án tốt nghiệp cao đẳng, giữ đầy đủ xác minh nguồn và báo cáo thật theo MasterPrompt v2.0, không đòi hệ thống production-scale.

## Kết quả đã chạy trên nguồn CODE0076

| Kiểm tra / lệnh | Bằng chứng | Kết quả |
|---|---|---|
| `python tests/code0072/verify_sprint2.py` | `CODE0077_SPRINT2_RECHECK.log` | **PASS_OBSERVED 22/22**; 30/30 Sprint 2 mapping ở source |
| `python tests/code0077/verify_sprint3_source.py` | `CODE0077_STATIC_AUDIT.log`, `CODE0077_SPRINT3_SOURCE_STATUS.csv` | **PASS_OBSERVED** 25/25 Sprint 3 mapping unique ở source; phân loại 11 cũ, 3 GET mới, 6 flag-off, 5 HTTP 503 chưa làm |
| Java 21 `javac` với Spring/JPA *test-only stubs* | `CODE0077_FULL_COMPILE.log`, nguồn stub trong FULL HANDOFF | **PASS_OBSERVED — COMPILE_ONLY**, không phải Maven thật |
| Java `S3WarehouseDraftProbe` fake repository | `CODE0077_DRAFT_PROBE.log` | **PASS_OBSERVED 23/23** validation/guard nháp kho, không JPA/SQL transaction |
| Java `DiscountServiceProbe` fake repository | `CODE0077_DISCOUNT_SERVICE.log` | **PASS_OBSERVED 18/18** |
| Java `WarehouseReadBoundaryProbe` | `CODE0077_WAREHOUSE_READ.log` | **PASS_OBSERVED 15/15** |
| Native Java Discount Policy CODE0074 | `CODE0074_VERIFICATION.log` trong handoff lịch sử | **PASS_OBSERVED 21/21**, mutation **3/3 phát hiện** trên CODE0074; không tự gán chạy lại trên 0077 |
| `npm test` | `CODE0077_FRONTEND_NODE.log` | **PASS_OBSERVED 106/106** |
| `npm run audit:source` | `CODE0077_SOURCE_GUARD.log` | **PASS_OBSERVED source guard 47 files** |
| `node scripts/verify-sfc.mjs` | `CODE0077_SFC.log` | **PASS_OBSERVED 23 Vue static import checks** |
| `python tests/verify_database_config.py` | `CODE0077_verify_database_config.log` | **PASS_OBSERVED 16/16 static** |
| `python tests/verify_setup_contract.py` | `CODE0077_verify_setup_contract.log` | **PASS_OBSERVED 15/15 static** |
| `python tests/smoke_backend.py` | `CODE0077_smoke_backend.log` | **FAIL/BLOCKED**: tại cổng local 8080 không có backend CyberPhone phù hợp; kiểm tra `/api/v1/me` nhận 404 thay vì 401. Đây không là bằng chứng ứng dụng có lỗi khi deploy đúng. |
| Maven `mvn clean test`, Maven package | không có Maven + Maven dependencies trên máy QA | **BLOCKED/NOT_RUN** |
| npm dependency/Vite production build | cache/npm dependency không đầy đủ | **BLOCKED/NOT_RUN** |
| SQL Server thật, migrate, REST/JWT/CSRF/RBAC E2E | không có SQL Server / backend chạy thật ở máy QA | **NOT_RUN** |

Kết quả 25/25 mapping ở nguồn **không tương đương** 25/25 API chạy thực tế; các API 37,45,50,52,53 vẫn chưa triển khai, 36,40,47,49,51,55 khóa mặc định. `CODE0077_SPRINT3_SOURCE_STATUS.csv` là ma trận chính thức cho lần bàn giao này.

## Những việc nhóm phải làm trước khi gọi là PASS tích hợp

**Ưu tiên P0 — chạy đúng trước:**

1. Trên Windows 11 kiểm tra `java -version` JDK 21, `mvn -version` Maven 3.9+, `node -v` Node 22+, SQL Server và `npm.cmd ci`; chạy `npm.cmd test` và `npm.cmd run build`. Nếu fail, lưu nguyên log.
2. Sao lưu database hiện có. Không reset DB. Với DB đã có dữ liệu: xác nhận và chạy các migration `04`, `05`, `06` phù hợp DEV/TEST qua SSMS, rồi chạy SQL verify readonly. Với DB trống: chạy `00_SETUP_ALL_DEV.sql` với cờ reset mặc định 0; DB test dùng `00_SETUP_ALL_TEST.sql` riêng.
3. Cấu hình local bằng `backend/setup-local.ps1` với secrets nằm ở `.local` và `config/backend.local.env`; KHÔNG gửi các file đó vào ZIP. Chạy `mvn clean test`, `mvn spring-boot:run`/`run-backend.ps1` và xác nhận Spring, JPA schema validate.
4. Chạy `python tests/smoke_backend.py` khi backend thực sự chạy, rồi kiểm thử đăng ký→đăng nhập→refresh→profile→RBAC denied→product/category, backend + Vue.
5. Kiểm thử discount #32–35, checkout preview #31, staff order #38–39, Warehouse GET #41–44, #46, #48, #54 với seed thật và JWT đúng quyền. Dữ liệu rỗng hợp lệ phải phân biệt lỗi 401/403/500.
6. **Không bật** flag tạo đơn/xác nhận đơn/warehouse writer trước khi thử DB transaction, duplicate/replay, phantom stock, locks và rollback, kiểm tra bất biến tồn kho + IMEI. Không demo các tác vụ #37,45,50,52,53 là hoàn tất.
7. Nhóm làm review PR/UAT Sprint 6 và test case trên máy nhóm (theo quy ước từ trước); ghi reviewer Trí, mọi PR Trí viết phải có reviewer khác tác giả. Đây là việc **PENDING**, không tự chuyển PASS.

## Risk log ngắn

| ID | Mức | Nội dung | Cách xử lý |
|---|---|---|---|
| R-01 | P0 | 5 endpoint Sprint 3 chỉ trả 503 | Hoàn thiện giao dịch stock/IMEI/POS có kiểm thử |
| R-02 | P0 | 6 endpoint writer vẫn tắt mặc định | G3/G4 phê duyệt và test SQL trước mở |
| R-03 | P0 | Chưa chứng minh Maven/Vite build, Spring JPA SQL | Chạy máy Windows/SQL Server nhóm và lưu log |
| R-04 | P1 | DTO, pagination, validation ở frontend chưa browser-test | Test UI/UX với 2–3 tài khoản, form lỗi, refresh |
| R-05 | P1 | F5 setup trên DB có dữ liệu có thể xóa nếu bật reset | Backup; giữ `@RESET_EXISTING_DEV_DATABASE=0`; dùng migration |

**Sprint 1:** kế thừa source cũ, không tự chứng nhận 100% Sprint 1 vì không chạy HTTP tích hợp.  
**Sprint 2:** 30/30 mapping source + 22/22 guard; frontend Node tests PASS, runtime tích hợp chưa chạy.  
**Sprint 3:** 25/25 mapping source nhưng **14 nguồn có handler cũ/mới + 6 writer flag-off + 5 chỉ 503**; không đủ điều kiện DONE.  
**Release status:** `NO-GO / PENDING HUMAN INTEGRATION`, không phải thất bại của tất cả các test offline.
