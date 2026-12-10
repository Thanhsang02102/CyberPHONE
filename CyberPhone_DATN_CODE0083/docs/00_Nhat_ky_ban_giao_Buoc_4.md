# Nhật ký bàn giao — Bước 4 (CODE0083)

Phiên làm việc: 2026-12-09 (môi trường agent Linux sandbox; KHÔNG có JDK 21, Maven, SQL Server).
Người thực hiện: [CL] theo phạm vi đã giao. Mã gốc: CODE0083, không có Git (không có commit hash).

## 1. Trạng thái đầu phiên

- Đã đọc CLAUDE.md, START_CODE0083.md, docs/CLAUDE_PROJECT_MAP.md, docs/CLAUDE_ISSUE_MAP.md, docs/CODE0083_INTEGRATION_STATUS.md.
- Không có Git trong thư mục; không ghi được commit.
- Workbook DATN_Quan_Ly_Cyberphone.xlsx và DATN_CyberPhone_Buoc_3.docx có tại gốc.

## 2. Nhóm lỗi đã sửa (mã nguồn)

### Nhóm 1 — Checkout (TC-UI-KEY-01, TC-CHK-01/02)
- `frontend/src/views/Checkout.vue`: thay `crypto.randomUUID()` (gạch ngang, chữ thường, bị `CheckoutIdempotencyPolicy.requireClientKey` từ chối) bằng khóa hex hoa 32 ký tự từ `crypto.getRandomValues` (khớp `[A-Z0-9]{16,80}`). Khóa giữ nguyên trong cùng lần đặt kể cả khi retry lỗi; chỉ sinh khóa mới sau khi đặt thành công (phân biệt lần đặt mới).
- Backend không đổi: controller đã kiểm ORDER_CREATE trước cờ, 503 khi `cyberphone.sprint3.checkout-writes-enabled=false`.
- Dữ liệu mẫu UUID-X trong workbook và tài liệu: chưa sửa (chưa mở workbook bản sao — còn lại, xem mục 5).

### Nhóm 2 — Đăng ký nhanh (TC-UI-REG-01)
- `frontend/src/views/CheckoutAccount.vue`: form đổi thành fullName/username/email/password khớp `AuthService.Register`; sau khi POST /auth/register trả 201 `{id}` (không tạo phiên), tự động gọi login để tạo phiên rồi mới về /checkout.
- `frontend/src/services/api.js`: `quickRegister` gửi đúng username/email/password/fullName/phone; thêm thông báo lỗi 400/409 riêng.

### Nhóm 3 — Staff & giao nhận (TC-UI-STAFF-01, TC-WH-05)
- Backend `StaffOrderReadService`/`Impl`: thêm `OrderLine` (id, variantId, productName, sku, variant, quantity, unitSellingPrice, lineTotal, allocationStatus, deviceUnitId) và `lines` vào `OrderData`; `StaffOrderReadServiceImpl` nạp lines qua `OrderItemRepository.findAllByOrderIdInOrderByIdAsc` (method mới).
- `frontend/src/services/api.js`: `staffDetail`/`staffList` chuẩn hóa recipientName/recipientPhone/grandTotal/fulfillmentStatus → contactName/phone/total/fulfillment; `transition` map đúng route fulfillment và PREPARE gửi `{assignments:[{orderItemId,deviceUnitId}]}`; thêm `cancelStaff` (POST /staff/orders/{id}/cancel) và `confirmStaff` (POST /staff/orders/{id}/confirm); thêm `devices` (GET /warehouse/devices, quyền WAREHOUSE_VIEW).
- `frontend/src/views/StaffOrders.vue`: viết lại — ba loại trạng thái (đơn/giao nhận/thanh toán) hiển thị tách biệt; action sinh theo (orderStatus, fulfillmentMethod, fulfillmentStatus): CONFIRM/CANCEL ở PENDING; PREPARE (gán IMEI tự động từ danh sách devices AVAILABLE, mỗi dòng IPHONE một IMEI) ở CONFIRMED+NOT_STARTED/PREPARING; READY_FOR_PICKUP hoặc HANDOVER ở PREPARING tùy PICKUP/DELIVERY; PICKUP_HANDOVER ở READY_FOR_PICKUP; CONFIRM_DELIVERY/DELIVERY_FAILED ở IN_TRANSIT. Nút hiện theo quyền server thực: ORDER_MANAGE (fulfillment, cancel, confirm) và PAYMENT_MANAGE (xác nhận thực thu). Bỏ các quyền tưởng tượng ORDER_CONFIRM/ORDER_FULFILL/PAYMENT_CONFIRM.
- `frontend/src/views/management/ManagementPayments.vue`: quyền nút đổi PAYMENT_CONFIRM → PAYMENT_MANAGE khớp server.

### Nhóm 4 — COD xác nhận + QR đối soát (TC-ORD-02, TC-UI-QR-01, TC-CHK-04, TC-PAY-01, TC-ORD-03)
- TC-ORD-02 (dấu vết người xác nhận): `StaffOrderConfirmService.confirm(id, actorUserId)`; controller truyền actor từ `requirePermission(token,"ORDER_MANAGE")`; `StaffOrderConfirmServiceImpl` ghi bản ghi `AuditLog` (action=ORDER_CONFIRMED, oldValue=PENDING, newValue=CONFIRMED, actor_user_id) trong cùng transaction. Kiểm từ dữ liệu: SELECT * FROM AuditLog WHERE action='ORDER_CONFIRMED'.
- QR xác nhận thực thu (mới):
  - `PaymentReconciliationService` + `PaymentReconciliationServiceImpl`: POST xác nhận thực thu với các bất biến — cờ `cyberphone.sprint4.payment-reconcile-enabled` (mặc định false → 503), quyền PAYMENT_MANAGE ở controller, khóa pessimistic SalesOrder, chỉ nhận đơn BANK_TRANSFER + UNPAID, một PaymentTransaction duy nhất cho mỗi đơn (`transaction_code = QR-CONFIRM-<orderId>`; gọi lại trả kết quả hiện có, KHÔNG ghi giao dịch thứ hai), amount = grand_total, `confirmed_by`/`confirmed_at` ghi người xác nhận, chuyển paymentStatus=PAID, paymentReviewStatus=VERIFIED, ghi AuditLog PAYMENT_CONFIRM_RECEIVED.
  - Endpoint mới: `POST /api/v1/payments/reconciliation/{orderId}/confirm` trong `BankTransferReportRestController` (yêu cầu Authorization JWT + CSRF header như mọi POST; permitAll ở security chỉ để request đi tới gate controller, không phải public).
  - `PaymentInfoRestController` mới: `GET /api/v1/payments/qr-info` trả cấu hình QR hiển thị (configured/demoMode/bankName/accountNumber/accountHolder) từ properties, cần đăng nhập (`access.self`).
  - Properties: thêm `cyberphone.sprint4.payment-reconcile-enabled`, `cyberphone.payment.bank-name/account-number/account-holder/demo-mode` (application.properties mặc định trống/false; application-local.properties đặt giá trị DEMO cho DEV). Cờ `cyberphone.sprint4.payment-report-enabled` chỉ được bật trong application-local.
  - Security: thêm 2 route vào allowlist `HttpSecurityBoundaryConfiguration` (GET /api/v1/payments/qr-info; POST /api/v1/payments/reconciliation/*/confirm). CSRF vẫn bật cho POST.
  - Frontend: `operationsApi.confirmPayment(orderId, evidenceReference)` → endpoint thực; thêm `reconciliationQueue`, `paymentReport`; `paymentInfoApi.get` → GET /payments/qr-info (không còn hardcode configured:false). StaffOrders và ManagementPayments dùng quyền/nút đã nêu. Checkout.vue dùng paymentInfo thực.
- Tách hạn thanh toán (30 phút) và hạn đối soát (45 phút) đã có sẵn trong `BankTransferReportServiceImpl` (paymentDueAt / verificationDueAt) — không đổi.

### Nhóm 5 — Kho/đánh giá/truy vết (TC-WH-03, TC-REV-01, UC26)
- UC26 route đọc tồn/movement: đã xác nhận GET /warehouse/inventory và GET /warehouse/inventory/movements trỏ vào lớp đọc (WarehouseReadOnlyCandidateService, WarehouseDetailReadService.movementPage) — không trỏ lớp ghi. Không cần sửa.
- TC-WH-03: đối chiếu Excel — tiêu chí là "fail-closed khi metadata thiếu/rỗng". Test cũ `WarehousePageMetadataFailClosedTest` kiểm mismatch page/size. Bổ sung `WarehouseInventoryMetadataFailClosedTest` kiểm đủ 2 tình huống tách biệt: (1) request page/size sai bị chặn TRƯỚC khi đọc nguồn; (2) metadata nguồn thiếu (null page), rỗng (null rows) hoặc mismatch không được pass qua. Test movement tham số (`WarehouseMovementParamValidationTest`) giữ lại nhưng đã bỏ liên hệ sai với TC-WH-03 trong mô tả (chỉ là test bổ sung cho tham số pagination của movements).
- TC-REV-01: bổ sung `ReviewServiceImplDisabledFlagTest` — với `community-writes-enabled=false`, POST review (create/update) trả 503 trước khi chạm repository. Test cũ `CommunityRestControllerTest` chỉ kiểm quyền duyệt, không đúng tiêu chí Excel "CommunityRestControllerTest (đã pass)" — cần sửa lại ô Excel (xem mục 5).

## 3. Kiểm thử đã chạy trong phiên (kết quả thật)

### 3a. Lượt chạy trên Windows của người dùng (bằng chứng lần mới — 2026-12-09 17:42, máy phtri)

Sau 4 vòng sửa lỗi biên dịch (sai package import PaymentTransactionRepository; AuditLog constructor protected → thêm AuditLog.create(); test thiếu import SupplierRow/ReceiptRow/DeviceRow; CountingSource final và nhãn trang mismatch trong test TC-WH-03), người dùng chạy:

```
cd backend
mvn clean test
```

Kết quả: **BUILD SUCCESS — Tests run: 272, Failures: 0, Errors: 0, Skipped: 0** (JDK 21.0.6, Maven 3, Spring Boot 3.5.16, log ở phiên chat 2026-12-09). Bằng chứng gồm các test mới của Bước 4:

| Test | TC liên quan | Kết quả |
|---|---|---|
| ReviewServiceImplDisabledFlagTest (2 test: create/update trả 503 khi cờ tắt) | TC-REV-01 | PASS (2/2) |
| WarehouseInventoryMetadataFailClosedTest (5 test: request bounds chặn trước khi đọc; null page; null rows; page mismatch fail-closed; honest metadata pass-through) | TC-WH-03 | PASS (5/5) |
| WarehouseMovementParamValidationTest (2 test: tham số sai trả 400 trước repo; page 1-based → 0-based PageRequest) | bổ sung pagination movements | PASS (2/2) |
| WarehousePageMetadataFailClosedTest (cũ) | TC-WH-03 (một phần) | PASS (4/4) |

Cả 294 file main biên dịch bằng JDK 21 thành công. → Đủ điều kiện ghi mức **Unit test pass (lần mới, JDK 21)** cho TC-REV-01 và TC-WH-03 trong Excel. Các mức HTTP/SQL/E2E vẫn chưa chạy.

### 3b. Kiểm tĩnh đã chạy trong sandbox agent (2026-12-09)

| Kiểm | Lệnh | Kết quả |
|---|---|---|
| Audit hợp đồng API | `node tests/audit_api_contracts.mjs` | PASS — 37 controllers, 99 mappings, securityDenied=[] (sau khi allowlist 2 route mới) |
| Namespace | `python3 -I tests/verify_namespace.py` | PASS — 371 nguồn, 0 issue |
| Setup contract | `python3 -I tests/verify_setup_contract.py` | PASS — 17/17 |
| Database config | `python3 -I tests/verify_database_config.py` | PASS — 18/18 |
| Package checksum | `python3 -I tests/verify_package.py` | PASS — 553 tệp (SAU khi cập nhật CHECKSUMS_SHA256.txt cho 16 tệp sửa + 6 tệp mới + một số tệp tài liệu trước đó chưa có trong manifest) |
| Vue SFC compile | script `@vue/compiler-sfc` (parse + compileScript + compileTemplate) | PASS — 30/30 tệp, 0 lỗi |
| JS syntax | `node --input-type=module --check` cho 5 tệp .js | PASS |

LƯU Ý manifest: CHECKSUMS_SHA256.txt gốc không chứa CLAUDE.md, docs/CLAUDE_*.md, docx, xlsx… nhưng verify_package yêu cầu mọi tệp ngoài danh sách loại trừ phải được băm (nghĩa là manifest gốc đã lệch quy ước script). Bản mới hiện nhất quán với script. Nếu nhóm muốn manifest chỉ phủ source, cần sửa verify_package để thêm các tài liệu vào excluded_files và khôi phục manifest — quyết định này để nhóm.

## 4. Kiểm thử BỊ CHẶN trong phiên (lý do môi trường)

| Việc | Lệnh cần chạy | Chặn vì |
|---|---|---|
| Maven test (đủ 41 TC mức Unit/JVM) | `mvn -f backend/pom.xml test` | Sandbox không có JDK 21 (chỉ JRE 11, không có javac) và không có Maven. Tải JDK 21 từ api.adoptium.net bị proxy chặn HTTP 403; `apt-get install openjdk-21-jdk-headless maven` bị từ chối (không có root). |
| Build frontend | `cd frontend && npm run build` | `@rollup/rollup-linux-x64-gnu` thiếu (node_modules cài cho Windows); `npm install @rollup/rollup-linux-x64-gnu` bị chặn: npm registry trả 403 "host is not on the allow list" (registry.npmjs.org). |
| HTTP/Postman, SQL Server, E2E COD & QR | START_CODE0083.md + hướng dẫn mục 6 | Không có SQL Server Database Engine và không chạy được backend trong sandbox. |

→ KHÔNG có bất kỳ unit test Maven nào chạy lần mới trong phiên này. Hai test cũ nhóm từng ghi "Unit test pass" (TC-WH-03, TC-REV-01) CHƯA được chạy lại; chỉ có mã nguồn test mới đã viết sẵn để chạy bằng Maven khi có JDK 21.

## 5. Việc CÒN LẠI (điểm tiếp tục)

1. Cập nhật workbook bản sao (DATN_Quan_Ly_Cyberphone_Buoc_4.xlsx):
   - Sheet Kiểm thử: sửa ô tiêu chí/dữ liệu mẫu sai; UUID-X trong dữ liệu mẫu → khóa mẫu đúng định dạng [A-Z0-9]{16,80} (ví dụ A1B2C3D4E5F60718293A4B5C6D7E8F90). Cột kết quả: chỉ ghi khi có log chạy mới từ Windows. TC-REV-01: đổi tham chiếu test sang ReviewServiceImplDisabledFlagTest; TC-WH-03 giữ WarehousePageMetadataFailClosedTest + thêm WarehouseInventoryMetadataFailClosedTest.
   - CHƯA ghi Pass cho bất kỳ ca nào thiếu bằng chứng chạy thật (HTTP/SQL/unit log mới).
2. Bản nháp Word Bước 4 (Chương 7–9): mô tả tích hợp thật theo phần 2 ở trên; Bảng 8.1 khớp Excel; tổng quát 41 mã theo kết quả đã đối chiếu; ghi rõ các ca chưa chạy.
3. Đối chiếu SRS chi tiết các ca còn nghi vấn trước khi chốt tiêu chí (nhóm đã đối chiếu TC-WH-03, TC-REV-01 qua Excel; các ca khác chờ kết quả chạy thật).
4. Sau khi nhóm chạy trên Windows: cập nhật kết quả từng TC, xuất PDF từ Word.

## 6. Hướng dẫn chạy trên Windows để lấy minh chứng (JDK 21 + Maven + SQL Server DEV)

Chuẩn bị (START_CODE0083.md): JDK 21 + Maven trong PATH; SQL Server DEV đã chạy 00/01/08 scripts; `backend/setup-local.ps1` đã tạo config/backend.local.env. reset=0 giữ nguyên.

Bật cờ DEV để chạy 2 luồng: dùng profile `local` (application-local.properties đã đặt checkout-writes=true, payment-report=true, payment-reconcile=true, QR DEMO). Chạy backend: `.\run-backend.ps1` (xác nhận script chạy profile local; nếu script chưa chọn profile, chạy với `--spring.profiles.active=local`).

Chạy unit + tĩnh:
```
mvn -f backend/pom.xml test
node tests/audit_api_contracts.mjs
python tests/verify_package.py
cd frontend && npm run build
```

### Luồng COD (TC-CHK-01/02, TC-ORD-02, TC-UI-STAFF-01, TC-WH-05)
1. Đăng nhập `customer.demo` (mật khẩu Demo@123) → thêm hàng vào giỏ → checkout COD (giao tận nơi) → ghi mã đơn, kiểm HTTP 201/200 và khóa idempotency gửi đi (DevTools network: header/body idempotencyKey dạng hex hoa 32 ký tự).
2. Gửi lại cùng request cùng khóa (Postman): kết quả phải cùng một đơn (200), SQL: `SELECT COUNT(*) FROM SalesOrder WHERE request_key='U<userId>X<khóa>'` = 1.
3. Cờ tắt: chạy backend KHÔNG profile local (cờ false) → POST /api/v1/orders trả 503. Ghi log.
4. Quyền: dùng tài khoản không có ORDER_CREATE → 403.
5. Đăng nhập `staff.demo` → Đơn hàng → tìm đơn → Xác nhận đơn → kiểm HTTP 200, đơn CONFIRMED; SQL: `SELECT actor_user_id, action, old_value, new_value, created_at FROM AuditLog WHERE action='ORDER_CONFIRMED' AND target_id=<orderId>` phải có đúng người xác nhận.
6. PREPARE: nhân viên bấm "Chuẩn bị hàng (gán IMEI)" → hệ thống gán IMEI AVAILABLE; kiểm HTTP 200, SQL: OrderItem.device_unit_id + DeviceUnit.status=ALLOCATED; InventoryMovement có dòng HANDOVER khi bàn giao. Chạy đủ nhánh PICKUP (READY_FOR_PICKUP → PICKUP_HANDOVER) và DELIVERY (HANDOVER → CONFIRM_DELIVERY / DELIVERY_FAILED).

### Luồng QR (TC-UI-QR-01, TC-CHK-04, TC-PAY-01, TC-ORD-03)
1. `customer.demo` checkout BANK_TRANSFER → đơn UNPAID, hiển thị QR DEMO (GET /payments/qr-info configured=true, demoMode=true).
2. Khách "báo đã chuyển khoản": POST /me/orders/{id}/report-bank-transfer → đơn vẫn UNPAID, paymentReviewStatus=CUSTOMER_REPORTED, verificationDueAt = createdAt+45 phút.
3. `staff.demo` (hoặc manager.demo có PAYMENT_MANAGE) → màn thanh toán → "Xác nhận đã thu" → đơn PAID.
4. SQL kiểm: `SELECT * FROM PaymentTransaction WHERE order_id=<id>` (đúng 1 dòng, confirmed_by = userId staff); `SELECT COUNT(*) ...` chạy lại xác nhận không ghi lần 2; `SELECT * FROM AuditLog WHERE action='PAYMENT_CONFIRM_RECEIVED' AND target_id=<id>`.
5. Xác nhận đơn QR chưa PAID: POST /staff/orders/{id}/confirm trên đơn QR UNPAID phải 409 "QR payment not verified".
6. Cờ tắt: bỏ profile local → POST confirm trả 503.

Minh chứng cần thu mỗi ca: ảnh Postman/UI, câu SQL + kết quả, log backend. Che thông tin nhạy cảm (token, cookie, mật khẩu).

## 6b. Hồ sơ nháp đã tạo (chờ minh chứng Windows mới chốt)

- `DATN_Quan_Ly_Cyberphone_Buoc_4.xlsx` (bản sao workbook):
  - Sheet Kiểm thử, ô E10: dữ liệu mẫu đổi từ `UUID-X` sang `A1B2C3D4E5F60718293A4B5C6D7E8F90` (khớp `[A-Z0-9]{16,80}`).
  - Ô E39 (TC-UI-KEY-01): mô tả khóa sinh bằng `crypto.getRandomValues` hex hoa 32 ký tự.
  - Ô K21 (TC-WH-03): tham chiếu WarehousePageMetadataFailClosedTest + WarehouseInventoryMetadataFailClosedTest (mã nguồn mới, CHƯA chạy).
  - Ô K22 (TC-REV-01): tham chiếu ReviewServiceImplDisabledFlagTest (chưa chạy); nêu CommunityRestControllerTest chỉ kiểm quyền duyệt, không phải 503.
  - KHÔNG đổi cột H/I (Kết quả thực tế / Trạng thái) của bất kỳ ca nào — để trống "Chưa chạy" đến khi có log chạy thật.
- `DATN_CyberPhone_Buoc_4.docx` (bản sao Word, đã merge_runs + sửa văn bản, đã so khớp 0 thay đổi cấu trúc so với bản gốc):
  - Chương 7.4.4: cập nhật câu khóa checkout (hex hoa 32 ký tự), dòng paymentInfo (GET /payments/qr-info), dòng QR (endpoint xác nhận thực thu), dòng ManagementPayments (có nút xác nhận).
  - Bảng 7.4: cập nhật các ô lỗi thời (khóa checkout, QR, đăng ký nhanh).
  - Chương 8.2: nêu rõ hai ca TC-WH-03/TC-REV-01 CHƯA chạy lại theo tiêu chí mới; 41 ca chưa có bằng chứng chạy đúng tiêu chí.
  - Bảng 8.1: hai hàng TC-WH-03, TC-REV-01 đổi sang "Chưa chạy (có test mới ... chờ chạy)" / "Chưa chạy (chờ chạy lại)".
  - Chương 8.3: cập nhật mô tả kiểm tĩnh đã chạy + QR đã có endpoint xác nhận thực thu.
  - Chương 9.1: thêm đoạn tổng kết các sửa đổi Bước 4 chờ kiểm chứng.
  - Chưa xuất PDF chốt (theo yêu cầu: chỉ xuất bản cuối sau khi có minh chứng Windows).

## 7. Tệp đã đổi trong phiên

Backend main:
- config/HttpSecurityBoundaryConfiguration.java (allowlist 2 route payment mới)
- ops/entity/AuditLog.java (thêm static factory create() — constructor là protected, dịch vụ ngoài package cần factory)
- order/repository/OrderItemRepository.java (findAllByOrderIdInOrderByIdAsc)
- order/restController/BankTransferReportRestController.java (+POST reconciliation confirm)
- order/restController/StaffOrderConfirmRestController.java (truyền actor)
- order/service/PaymentReconciliationService.java (MỚI)
- order/service/StaffOrderConfirmService.java (confirm(id, actor))
- order/service/StaffOrderReadService.java (+OrderLine, lines)
- order/service/impl/PaymentReconciliationServiceImpl.java (MỚI)
- order/service/impl/StaffOrderConfirmServiceImpl.java (+AuditLog)
- order/service/impl/StaffOrderReadServiceImpl.java (nạp lines)
- payment/repository/PaymentTransactionRepository.java (findAllByOrderId)
- payment/restController/PaymentInfoRestController.java (MỚI)
- resources/application.properties, application-local.properties (cờ + QR config)

Backend test (MỚI, chưa chạy lần nào):
- review/service/impl/ReviewServiceImplDisabledFlagTest.java (TC-REV-01)
- warehouse/service/WarehouseInventoryMetadataFailClosedTest.java (TC-WH-03)
- warehouse/service/WarehouseMovementParamValidationTest.java (bổ sung pagination movements, không phải TC-WH-03)

Frontend:
- src/services/api.js (authApi.quickRegister, orderApi.staffDetail/staffList/transition/cancelStaff/confirmStaff/devices, operationsApi.confirmPayment/reconciliationQueue/paymentReport, paymentInfoApi)
- src/views/Checkout.vue (khóa idempotency)
- src/views/CheckoutAccount.vue (đăng ký + login)
- src/views/StaffOrders.vue (viết lại)
- src/views/management/ManagementPayments.vue (quyền + thông báo)

Gốc dự án:
- CHECKSUMS_SHA256.txt (cập nhật hash cho tệp đổi/thêm; thêm entry cho tài liệu chưa có trong manifest gốc — xem lưu ý mục 3)
