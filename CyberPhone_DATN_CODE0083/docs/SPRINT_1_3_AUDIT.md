> **Cập nhật CODE0072:** Tài liệu này mô tả baseline trước CODE0072. Xem `CODE0072_BACKEND_SPRINT2_STATUS.md` và ma trận 30 API mới; không còn sử dụng kết luận 8/30 của baseline cho candidate hiện hành.

# Kiểm toán mức độ đáp ứng Sprint 1–3 — CyberPhone_DATN

**Phạm vi kiểm tra:** Mã nguồn backend/frontend từ CODE0071 sau refactor, 30 API Sprint 2 trong `frontend/src/core/sprint2Contract.js` và 25 API Sprint 3 trong `frontend/src/core/sprint3Contract.js`, các mapping `@GetMapping`/`@PutMapping`/`@DeleteMapping`, Security, test. Đây là **kiểm toán source/candidate**, không phải biên bản nghiệm thu hệ thống.

| Sprint | Những gì đã có | Chưa có đủ bằng chứng / tồn đọng | Kết luận |
|---|---|---|---|
| Sprint 1 | Nền tảng Vue3, Vite, router, API client, responsive candidate; cấu trúc Java/JPA/SQL, quản trị dự án | Vite build và Spring Boot/ApplicationContext/SQL integration chưa chạy; WBS tài liệu/duyệt nhóm chưa xác nhận | **PARTIAL — NOT DONE** |
| Sprint 2 | Màn hình Auth/Profile/Catalog/Cart/Admin ở dạng candidate; 8 Controller mappings (`GET` 6, `PUT` 1, `DELETE` 1), Catalog/Cart/Profile read code | **22/30** hợp đồng API chưa có REST Controller, 2 HTTP Cart write bị `denyAll`, Auth/Role/Admin viết và backend session chưa hoàn chỉnh, chưa E2E | **PARTIAL — NOT DONE** |
| Sprint 3 | 25 API được liệt kê trong frontend, giao diện Discount, Checkout preview, Order, POS, Supplier/Receipt, Warehouse, IMEI; service/policy nội bộ của Checkout, Discount và read-only Warehouse | **0/25** REST Controller tương ứng. Contracts còn pending; Warehouse G3 pending; chưa có integration SQL transaction/HTTP thực, POS/ghi kho chưa sẵn sàng | **PARTIAL — NOT DONE** |

## Các đường HTTP hiện có — 8 mappings trong source

| Verb | Endpoint | Giới hạn |
|---|---|---|
| GET | `/api/v1/me` | Có gate xác thực nội bộ; không đồng nghĩa Auth API đã có |
| GET | `/api/v1/me/cart` | Có gate xác thực nội bộ |
| GET | `/api/v1/categories` | Candidate public read |
| GET | `/api/v1/products` | Candidate public read |
| GET | `/api/v1/products/{productId}` | Candidate public read |
| GET | `/api/v1/variants/{variantId}` | Candidate public read |
| PUT | `/api/v1/me/cart/items/{variantId}` | **DENY_ALL** |
| DELETE | `/api/v1/me/cart/items/{variantId}` | **DENY_ALL** |

`HttpSecurityBoundaryConfiguration` chứa `.anyRequest().denyAll()`; không bật endpoint thiếu hợp đồng chỉ vì frontend đã có nút/trang. Source có controller không đồng nghĩa server có thể khởi động và trả HTTP thành công.

## Bằng chứng kiểm thử được chạy sau khi đổi tên

| Lớp | Kết quả | Giới hạn |
|---|---|---|
| Namespace & import/package | PASS — 269 Java file | Static check |
| Giữ nguyên mã nghiệp vụ | PASS — đối chiếu 269/269 Java chỉ thay package/tên, một assertion về tên package | Source equivalence; không phải JUnit runtime |
| Java 21 | 202 Java main compile với 88 test-only Spring/JPA/Nimbus stubs PASS | Không thay thế `mvn verify` |
| Node tests | **85/85 PASS** | Không chứng minh render Vue/browser |
| Frontend source guard + SFC static | PASS — 23 file Vue | Không thay thế Vite build |
| Frontend mutation Sprint 3 | **5/5 DETECTED** | Mutation nguồn JS cục bộ |
| Backend offline direct JVM | JDBC 8 + 16, Discount/Warehouse 22+19, commit failure 15, JPA fake 17, Warehouse page 26, concurrent fake RBAC 203 — toàn bộ PASS | 7 probes, dùng fakes/stubs, không có SQL Server/Spring runtime |
| API audit | Sprint 2: 8/30 mappings, 2 DENY. Sprint 3: 0/25 | Đọc source, không gọi HTTP |
| SQL database DEV/TEST | 5 script SQL giữ nguyên SHA-256 | Chưa thực thi DB |
| Maven/JUnit runtime | NOT_RUN — `mvn` không có | Không đánh dấu PASS |
| npm Vite build | BLOCKED — dependency/Vite chưa cài thành công | Không đánh dấu PASS |
| HTTP E2E, Spring Boot, JPA, SQL Server | NOT_RUN | Không đủ môi trường; chưa xác nhận Sprint DONE |

**Quản trị:** Warehouse G3 `PENDING_NOT_APPROVED`, G4 `NO-GO`, OPS `OPEN`, Sprint6 UAT `PENDING`. Việc đổi tên package không cấp phép các nghiệp vụ này.

## Việc cần làm trước khi xác nhận Sprint DONE

1. Hoàn thiện và phê duyệt API contracts/BR/UC/AC/TC, đặc biệt Auth/Sprint 2 và 25 API Sprint 3. Không tự bật các writer đang DENY.
2. Trên máy nhóm: `npm ci && npm run build`, `mvn clean verify`; chạy Spring Boot với SQL Server DEV/TEST mới, schema validate và kiểm thử Security, transaction/idempotency, E2E.
3. Kết nối backend thực vào frontend theo đúng DTO `/api/v1`; chạy UAT nhóm, review/approval và hồ sơ test evidence.

**Kết luận:** Việc đổi tên và bảo toàn source đã được kiểm chứng trong phạm vi báo cáo; **Sprint 1–3 chưa đầy đủ nghiệp vụ/runtime để được nghiệm thu**. Các chức năng còn thiếu phải phát triển ở đợt tiếp theo có phê duyệt riêng.
