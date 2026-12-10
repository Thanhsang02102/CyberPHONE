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

## 8. CODE0084 — 10/12/2026

### Mục tiêu

Xác minh và sửa L07: `AuditLog` thiếu cơ chế cấp khóa chính an toàn đồng thời; hoàn thiện cấu hình feature flag DEV/TEST trong phạm vi đợt nền tảng.

### Thay đổi mã và SQL

- `backend/src/main/java/cyberphone/com/common/service/IdSequence.java`: thêm enum `AUDIT_LOG` và ánh xạ `Seq_AuditLog_Id`.
- `backend/src/main/java/cyberphone/com/ops/entity/AuditLog.java`: ghi rõ ID được cấp trước persist.
- `backend/src/main/java/cyberphone/com/order/service/impl/StaffOrderConfirmServiceImpl.java`: inject `IdSequence`, cấp `log.id`, lưu actor/action/target trong cùng transaction.
- `backend/src/main/java/cyberphone/com/order/service/impl/PaymentReconciliationServiceImpl.java`: cấp `log.id` bằng cùng sequence khi ghi đối soát.
- `backend/src/main/resources/application.properties`: thêm bảy feature flag theo biến môi trường với mặc định tắt.
- `backend/src/main/resources/application-local.properties`: xác nhận COD và thanh toán được bật cho DEV isolated; fulfillment, kho, cộng đồng tắt.
- `database/sqlserver/00_SETUP_ALL_DEV.sql`, `00_SETUP_ALL_TEST.sql`, `00_CODE0083_SETUP_DEV.sql`: tạo `Seq_AuditLog_Id` cho database mới.
- `database/sqlserver/08_CODE0084_AUDIT_LOG_SEQUENCE_DEV.sql`, `_TEST.sql`: migration additive, kiểm tra đúng DB, không reset hoặc restart sequence.
- `backend/src/test/java/cyberphone/com/ops/AuditLogIdAssignmentTest.java`: xác nhận Staff cấp ID đúng, actor/target/action; cờ tắt không cấp hoặc lưu log.
- `backend/src/test/java/cyberphone/com/ops/PaymentReconciliationAuditLogTest.java`: xác nhận đối soát cấp ID đúng và persist log actor/target.

### Kết quả kiểm thử 10/12/2026

| Kiểm thử | Kết quả |
|---|---|
| Maven JDK 21 lần mới | 275 test, 0 failure, 0 error, 0 skipped |
| `node tests/audit_api_contracts.mjs` | PASS — 37 controller, 99 mapping, 21 UI contract; kiểm tĩnh, không gọi HTTP thật |
| `python tests/verify_namespace.py` | PASS — 373 nguồn, 0 issue |
| `python tests/verify_setup_contract.py` | PASS — 17/17 |
| `python tests/verify_database_config.py` | PASS — 18/18 |
| `python tests/verify_package.py` | BLOCKED mismatch checksum `DATN_CyberPhone_Buoc_4.docx`; không tự sửa manifest |

### Chưa chạy được

- Không có `backend/config/backend.local.env`.
- Không chạy migration hoặc backend trên SQL Server DEV/TEST.
- Chưa có bằng chứng runtime cho commit, rollback, transaction đồng thời và ID không trùng.
- Vì vậy L07 chưa chuyển sang trạng thái hoàn tất nghiệm thu SQL.

### Hướng dẫn chạy lại Windows

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-21'
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"
cd C:\learning\code\CyberPhone_DATN_CODE0083
mvn -f backend/pom.xml clean test
node tests/audit_api_contracts.mjs
python tests/verify_namespace.py
python tests/verify_setup_contract.py
python tests/verify_database_config.py
python tests/verify_package.py
```

Sau khi tạo `backend/config/backend.local.env` cho database DEV/TEST riêng:
- Chạy migration `08_CODE0084_AUDIT_LOG_SEQUENCE_DEV.sql` hoặc `_TEST.sql` trong SSMS.
- Chạy backend bằng `backend\run-backend.ps1`.
- Kiểm tra AUDIT_LOG và sequence bằng dữ liệu demo, không reset DB.

### Điểm bắt đầu phiên tiếp theo

CODE0084 đã hoàn tất cho phạm vi nền tảng và AuditLog. Tiếp tục với CODE0085: kho, phân trang, SKU và IMEI. Không lặp lại migration hoặc sửa CODE0086–CODE0090 trong phiên mới.

### CODE0084 — nghiệm thu SQL bổ sung 10/12/2026

- Migration `08_CODE0084_AUDIT_LOG_SEQUENCE_DEV.sql` chạy thành công trên `Cyberphone_DATN_CODE0083`, instance `MSSQLSERVER02`.
- Backend Spring Boot khởi động thành công: Hikari ConnectionID 1, SQL Server 16.0, JPA EntityManager initialized, Tomcat port 8080.
- SQL: bảng `dbo.AuditLog` và sequence `dbo.Seq_AuditLog_Id` đều tồn tại.
- SQL concurrent sample: 100 lần cấp phát, 100 giá trị khác nhau.
- SQL rollback: insert `CODE0084_SQL_ROLLBACK` trong transaction rồi rollback; truy vấn không còn dòng test.
- Maven JDK 21 sau thay đổi: 275 test, 0 failures, 0 errors, 0 skipped.
- `verify_package.py`: PASS, 575 distributable files; manifest được tạo lại sau xác nhận lệch checksum cũ.

## CODE0084 — rà soát và hoàn thiện tiếp nhận — 10/12/2026

### Mục tiêu

Kiểm chứng bàn giao CODE0084 trên checkout hiện tại, xử lý sai lệch launcher/profile và manifest, đồng thời ghi đúng giới hạn SQL có thể kiểm tra trong phiên.

### File sửa trong lượt này

| File | Thay đổi | Lý do |
|---|---|---|
| `scripts/start-backend.ps1` | Kích hoạt profile `local` khi launcher local không nhận profile tường minh | Trước đó `application-local.properties` không được nạp qua đường chạy chuẩn |
| `tests/verify_database_config.py` | Thêm kiểm tra tĩnh profile mặc định | Ngăn hồi quy cấu hình launcher |
| `CHECKSUMS_SHA256.txt` | Cập nhật hash các file đã lệch và file trên | Đồng bộ manifest với nội dung checkout; không thêm file private |
| `docs/00_DOC_TRUOC_CODE0083.md`, `docs/02_LOI_CODE0083.md`, `docs/03_PLAN_FIX_CODE0083.md`, `docs/04_CHAY_TIEP_CODE0083.md`, nhật ký này | Ghi kết quả và giới hạn mới | Nhật ký cũ chưa phản ánh profile thực tế và quyền SQL TEST hiện tại |

Các sửa đổi có sẵn ở `frontend/src/services/api.js` và ba file warehouse không được chỉnh trong lượt này; chúng thuộc phạm vi kho CODE0085 và vẫn được giữ nguyên.

### Kết quả kiểm tra

| Lệnh/phép kiểm | Kết quả |
|---|---|
| `mvn -f backend/pom.xml clean test` với JDK 21 | 275 test, 0 failure, 0 error, 0 skipped |
| `node tests/audit_api_contracts.mjs` | PASS; source-only, không gọi HTTP/JWT/CSRF |
| `python tests/verify_namespace.py` | PASS; 373 nguồn, 0 issue |
| `python tests/verify_setup_contract.py` | PASS; 17/17 |
| `python tests/verify_database_config.py` | PASS sau khi thêm assertion profile |
| `python tests/verify_package.py` | PASS; 575 distributable files sau khi cập nhật manifest |
| SQL Server DEV read-only | Kết nối `MSSQLSERVER02`; đúng database; sequence tồn tại; `AuditLog.id` không phải IDENTITY |
| SQL Server TEST | BLOCKED: Windows principal hiện tại không được phép mở database TEST |

Lệnh chỉ đọc metadata TEST: `sqlcmd -S 'localhost\MSSQLSERVER02' -d Cyberphone_DATN_CODE0083_TEST -E -l 5 -b -W -h -1 -Q "SET NOCOUNT ON; SELECT @@SERVERNAME, DB_NAME(); SELECT name, current_value, is_cached FROM sys.sequences WHERE schema_id=SCHEMA_ID(N'dbo') AND name=N'Seq_AuditLog_Id';"`. Thực tế trả lỗi đăng nhập và không mở được database; không có thao tác ghi. Không ghi username hoặc thông tin xác thực vào nhật ký.

### Thử lại SQL TEST — 10/12/2026 08:30 GMT+7

- Chạy lại truy vấn metadata read-only trên `MSSQLSERVER02`; kết quả vẫn `Login failed` và `Cannot open database` cho TEST (exit code 1).
- Truy vấn metadata DEV thành công: `Seq_AuditLog_Id` tồn tại, `AuditLog.id` không phải IDENTITY. Không cấp sequence value và không thực hiện insert/rollback trên DEV.
- Không đọc mật khẩu trong `config/backend.local.env`; không dùng thông tin DB DEV để thử ghi vào TEST.
- Kết luận: chưa có quyền SQL TEST để hoàn tất nghiệm thu transaction và concurrency. Giữ CODE0084 mở.

Không chạy migration hoặc thao tác ghi trong DEV/TEST ở lượt rà soát này. Không đọc/ghi cấu hình chứa mật khẩu. Maven unit tests không thay cho kiểm chứng transaction SQL.

### Kết quả cuối CODE0084 — 10/12/2026 08:41 GMT+7

Sau khi người dùng cấp quyền database TEST, chạy lại xác minh trên `MSSQLSERVER02`:

| Phép kiểm | Kết quả |
|---|---|
| Metadata TEST | PASS; đúng `Cyberphone_DATN_CODE0083_TEST`, sequence tồn tại, `AuditLog.id` là BIGINT không identity |
| Migration `08_CODE0084_AUDIT_LOG_SEQUENCE_TEST.sql` | PASS; chạy lại trên DB có sequence, không reset/restart sequence |
| Insert AuditLog trong transaction rồi rollback | PASS; `ROLLBACK_REMAINS=0` |
| 24 SQL session đồng thời: sequence + insert + rollback | PASS; 24/24 thành công, 24 ID duy nhất, không còn dòng test |
| Maven JDK 21 | PASS; 275 test, 0 failure, 0 error, 0 skipped |
| API contract / namespace / setup / database config | PASS; source-only hoặc static theo bản chất từng script |
| Package verifier | PASS; 575 distributable files |

Các thao tác SQL ghi chỉ chạy trên TEST và đều rollback. Sequence là đối tượng non-transactional nên có thể có khoảng ID bị bỏ qua; điều này không tạo bản ghi AuditLog. Unit test riêng xác nhận hai service thiết lập actor/action/target. Không chạy HTTP/JWT/CSRF hoặc full Spring service integration trên TEST; các ca đó không được suy diễn Pass.

### SQL actor và trạng thái cũ/mới — 10/12/2026 08:45 GMT+7

- Trong một transaction TEST, tạo actor giả lập trạng thái `DISABLED` và AuditLog có actor, action, target, old_value/new_value; truy vấn xác nhận các trường lưu đúng.
- Rollback xóa cả actor giả lập và dòng AuditLog: `ACTOR_ROLLBACK_REMAINS=0|AUDIT_ROLLBACK_REMAINS=0`.
- Không tạo tài khoản hoặc audit data bền vững; sequence value có thể bị tiêu thụ bởi rollback theo đặc tính SQL Server sequence.

### Kết luận và điểm bắt đầu tiếp theo

CODE0084 hoàn tất theo phạm vi L07: cả hai service cấp ID qua sequence; unit, rollback DB và concurrency DB đạt. Chuyển sang CODE0085 chỉ trong phiên được giao tiếp theo; không triển khai CODE0085 trong phiên này. Giữ nguyên các thay đổi warehouse/frontend sẵn có và không sửa `WarehouseReadRestController.java`.

## CODE0085 — triển khai L01–L03 — 10/12/2026

### Mục tiêu và phạm vi

Chuẩn hóa phản hồi phân trang kho, ánh xạ SKU và số liệu tồn, tải thiết bị qua trang kế tiếp, giữ phân biệt lỗi 403 với kết quả hết hàng. Giữ nguyên permission gate hiện có; không tự cấp `WAREHOUSE_VIEW`.

### File sửa/tạo

| File | Thay đổi | Lý do |
|---|---|---|
| `backend/src/main/java/cyberphone/com/warehouse/service/WarehouseReadOnlyCandidateService.java` | Inventory row yêu cầu SKU/tên thật và số liệu hợp lệ; bỏ fallback SKU giả; sửa mô tả service đã được REST dùng | Fail-closed với catalog thiếu/sai |
| `backend/src/main/java/cyberphone/com/warehouse/repository/adapter/JpaWarehouseReadOnlyCandidateSource.java` | Yêu cầu catalog có SKU và variant name; ánh xạ nguồn inventory theo trang | L02 |
| `backend/src/main/java/cyberphone/com/warehouse/restController/WarehouseReadRestController.java` | Không sửa; endpoint hiện giữ role/permission gate và trả Envelope | Không cần thay đổi hợp đồng/quyền |
| `frontend/src/services/warehousePages.js` | Mới: đọc DTO kho và Spring Page; kiểm metadata, tổng ổn định, giới hạn trang và batch 4 request; map InventoryRow fail-closed | L01–L03 |
| `frontend/src/services/api.js` | Dùng helper cho inventory, suppliers, receipts, devices, movements; chuẩn hóa movements từ Spring Page | Các endpoint trước đây trả nhiều shape khác nhau |
| `backend/src/test/java/cyberphone/com/warehouse/repository/adapter/JpaWarehouseReadOnlyCandidateSourceTest.java` | Mới: page 2, 10/2/8, catalog SKU và fail-closed | L02 |
| `backend/src/test/java/cyberphone/com/warehouse/restController/WarehouseReadRestControllerTest.java` | Mới: Envelope/page 2 và 403 không gọi service | L01/L03 |
| `backend/src/test/java/cyberphone/com/warehouse/service/WarehouseReadOnlyCandidateServiceTest.java`, `WarehouseInventoryMetadataFailClosedTest.java`, `WarehousePageMetadataFailClosedTest.java` | Fixture dùng SKU/name thật | Không dựa vào dữ liệu giả |
| `tests/code0074/WarehouseReadBoundaryProbe.java` | Cập nhật fixture InventoryRow theo DTO mới | Giữ probe cũ tương thích |
| `tests/warehousePages.test.mjs` | Mới: 9 test FE cho rows/Page, page 2, bounds, lỗi metadata, 10/2/8 và SKU | Hồi quy L01–L03 |
| `docs/00_DOC_TRUOC_CODE0083.md`, `docs/02_LOI_CODE0083.md`, `docs/03_PLAN_FIX_CODE0083.md`, `docs/04_CHAY_TIEP_CODE0083.md`, nhật ký này, `CHECKSUMS_SHA256.txt` | Cập nhật tình trạng CODE0085, kết quả và prompt tiếp tục | Bàn giao |

Một số file kho và `frontend/src/services/api.js` đã ở trạng thái modified trước khi bắt đầu lượt CODE0085. Mình giữ thay đổi đó, kiểm chứng rồi chỉnh tiếp; không xóa các thay đổi khác trong working tree.

### Kiểm thử

| Lệnh | Kết quả |
|---|---|
| `mvn -f backend/pom.xml clean test` (JDK 21) | PASS — 280 test, 0 failure/error/skipped |
| `node --test tests/warehousePages.test.mjs` | PASS — 9/9 |
| `npm.cmd --prefix frontend run build` | PASS — Vite build 115 modules |
| `node tests/audit_api_contracts.mjs` | PASS — source-only, 37 controllers, 99 mappings, 21 UI contracts |
| `python tests/verify_namespace.py` | PASS — 375 nguồn, 0 issue |
| `python tests/verify_setup_contract.py` | PASS — 17/17 |
| `python tests/verify_database_config.py` | PASS — 19/19 |
| `python tests/verify_package.py` | PASS — 579 distributable files sau khi cập nhật manifest |

Lệnh `npm --prefix frontend run build` đầu tiên bị PowerShell ExecutionPolicy chặn file `npm.ps1`; dùng trực tiếp `npm.cmd` chạy thành công. Không thay ExecutionPolicy.

### Kết quả chức năng và giới hạn

- FE kiểm tra đúng cấu trúc `rows/page/size/total`; movements kiểm Spring `Page.content/number/size/totalElements` với `number` 0-based trong response và `page` 1-based trong query.
- Test xác nhận thiết bị `AVAILABLE` ở trang 2 vẫn được trả ra; controller giữ 403 khi thiếu quyền, không biến lỗi thành danh sách rỗng. `errorText` nhận status 403 và Staff UI đi nhánh lỗi.
- Inventory 10/2/8 và SKU được xác nhận qua adapter/unit, chưa xác nhận trên màn UI với SQL Server có dữ liệu.
- SQL Server TEST được kiểm tra read-only: `ProductVariant`, `InventoryBalance`, `DeviceUnit`, `Supplier`, `StockReceipt`, `InventoryMovement` đều có 0 dòng. Không tự tạo dữ liệu chỉ để chạy demo; cần fixture TEST được duyệt cho kiểm thử HTTP/UI.
- Chưa chạy HTTP/JWT/CSRF hoặc TC-INV-01/UC26 thật; không ghi TC thành Pass. Không chạy SQL warehouse trên DEV/TEST.
- CODE0085 đã xong phần mã/unit/build; tiếp tục CODE0085 để kiểm thử HTTP/UI. Không chuyển CODE0086.

## Bổ sung CODE0085 — tạo fixture TEST và xác minh — 10/12/2026

### Mục tiêu và môi trường
Windows 11 thật, PowerShell 5.1, SQL Server localhost\\MSSQLSERVER02, Windows principal LAPTOP-4OAG56V1\\Asus, sqlcmd -E; JDK 21 C:\\Program Files\\Java\\jdk-21; Maven 3.9.16; Node 24.19.0; Python 3.11.9. Chỉ ghi database TEST.

### Files tạo/cập nhật
- Tạo database/sqlserver/09_CODE0085_WAREHOUSE_FIXTURE_TEST.sql: category/product/variant SKU C0085-TEST-001, tồn 10/2/8, supplier, receipt, movement, actor DISABLED và 51 IMEI. Có DB_NAME guard, transaction, marker idempotent; không reset/xóa.
- Cập nhật CHECKSUMS_SHA256.txt và docs/00_DOC_TRUOC_CODE0083.md, docs/02_LOI_CODE0083.md, docs/03_PLAN_FIX_CODE0083.md, docs/04_CHAY_TIEP_CODE0083.md, nhật ký này. Các thay đổi mã kho/frontend/test đã liệt kê ở mục CODE0085 trước đó; thay đổi CODE0084 của nhóm được bảo toàn.

### SQL evidence
Lệnh sqlcmd -S localhost\\MSSQLSERVER02 -d Cyberphone_DATN_CODE0083_TEST -E -b -W -i database/sqlserver/09_CODE0085_WAREHOUSE_FIXTURE_TEST.sql — insert PASS; variant_id 1, SKU C0085-TEST-001, on_hand 10, reserved 2, available 8. Query xác nhận 51 thiết bị, chỉ một AVAILABLE; OFFSET 50 FETCH NEXT 1 trả IMEI 850000000000051, status AVAILABLE, variant_id 1. Receipt C0085-TEST-RECEIPT-001, supplier C0085-TEST-SUPPLIER và movement C0085-TEST-MOVEMENT-001 liên kết tồn tại. Chạy lại PASS idempotency, không thêm dòng. Fixture IMEI là dữ liệu tổng hợp riêng cho ca phân trang, không phải giao dịch mua thật.

### Kiểm thử
- mvn -f backend/pom.xml clean test (JDK 21): BUILD SUCCESS, 280 test, 0 fail/error/skipped; biên dịch 294 main + 81 test.
- node --test tests/warehousePages.test.mjs: 9/9 PASS.
- npm.cmd --prefix frontend run build: PASS, Vite 7.3.7, 115 modules.
- node tests/audit_api_contracts.mjs: PASS source-only, 37 controller/99 mapping/21 UI contract; không phải HTTP/JWT/CSRF/JPA.
- verify_namespace.py: 375 nguồn, 0 issue; verify_setup_contract.py 17/17; verify_database_config.py 19/19.
- verify_package.py: ban đầu báo script fixture chưa hash; sau cập nhật manifest xác minh lại.
- git diff --check exit 0, chỉ cảnh báo LF/CRLF.

### Chưa xác minh và điểm bắt đầu
Không chạy HTTP/JWT/CSRF/UI: không có backend lắng nghe 8080 và các biến runtime DB/JWT không có trong phiên. SQL TEST truy cập được bằng Integrated Authentication qua sqlcmd nhưng chưa có cấu hình JVM TEST được xác minh. Không đọc cấu hình private có thể nhắm DEV, không dùng password/key có sẵn. Một lệnh kết hợp query SQL với tìm cấu hình/crypto bị auto-review từ chối vì có thể in DB password/JWT/private key; phần SQL được tách và thực hiện an toàn, không thử lách cảnh báo. TC-INV-01, UC26, UI, 403 với tài khoản thật và L01–L03 cấp nghiệm thu vẫn CHƯA PASS; CODE0085 chưa đủ điều kiện chuyển CODE0086.

Chạy lại fixture trên Windows bằng lệnh sqlcmd ở trên; script idempotent, không reset TEST. Bước tiếp: cung cấp runtime DB/JWT TEST đã xác minh và hai tài khoản TEST có/không WAREHOUSE_VIEW; gọi GET inventory/suppliers/receipts/devices/movements, kiểm UI Kho, ghi response/evidence, rồi dừng CODE0085.

## CODE0086 — Staff và dữ liệu đơn hàng — 10/12/2026

### Mục tiêu và phạm vi

Theo chỉ đạo người dùng, hoãn HTTP/UI CODE0085 để bắt đầu CODE0086. Không đánh dấu TC-INV-01/UC26 Pass; trạng thái L01–L03 cấp tích hợp vẫn pending. Sửa L04–L06, L13–L15 trong giới hạn đợt 3; không chỉnh COD/QR của CODE0087. Làm trên Windows 11, PowerShell, JDK 21. Không chạy HTTP/SQL nghiệp vụ.

### Phát hiện đã đối chiếu với mã

- `StaffOrderReadServiceImpl` đã giữ `OrderItem.id`, nhưng `api.js` bỏ id khỏi line mapper. DTO cũng thiếu `fulfillmentMethod` và loại sản phẩm, dù SalesOrder/OrderItem liên kết ProductVariant/Product chứa nguồn tin cậy.
- Staff UI coi mọi dòng thiếu deviceUnitId là phone; PREPARE gửi dòng phụ kiện vào assignments và không cho accessory-only tiếp tục.
- Customer self-order DTO có grandTotal, shippingFee và các capability/payment fields; adapter chỉ trả một phần và gán order-item id thành variantId. History tiêu thụ `total`, không phải `grandTotal`.
- Staff list filter fulfillment status trong trường order status và chỉ tải 50 dòng đầu.

### File đã sửa/tạo

| File | Nội dung | Lý do |
|---|---|---|
| `backend/src/main/java/cyberphone/com/order/service/StaffOrderReadService.java` | Thêm fulfillmentMethod và productType vào read DTO, giữ ID line/variant riêng | L04–L06 |
| `backend/src/main/java/cyberphone/com/order/service/impl/StaffOrderReadServiceImpl.java` | Map method từ SalesOrder; nạp ProductVariant/Product theo batch để xác định productType; thiếu catalog metadata trả 503 | Không đoán loại sản phẩm, không N+1 theo từng line |
| `backend/src/main/java/cyberphone/com/order/service/SelfOrderReadService.java`, `impl/SelfOrderReadServiceImpl.java` | Detail trả fulfillmentMethod; line trả item id và variantId riêng | L14, giữ đúng định danh |
| `frontend/src/services/api.js` | Chuẩn hóa mine/detail/staff DTO, đọc staff Spring Page mọi trang, không coerce tiền thiếu về 0 | L13–L15 |
| `frontend/src/services/orderAdapters.js` | Mới: adapter có validate tiền, giữ cờ nghiệp vụ, tách filter, tạo assignments chỉ cho IPHONE và test helper PREPARE | L04/L06/L13–L15 |
| `frontend/src/views/StaffOrders.vue` | PREPARE theo productType, accessory-only dùng assignments rỗng, fail closed khi metadata sai; tách 3 filter | L05/L06/L15 |
| `frontend/src/views/OrderDetail.vue` | Dùng order-item id làm key dòng | L14 |
| `backend/src/test/java/cyberphone/com/order/service/impl/StaffOrderReadServiceImplTest.java` | Mới: method, id, type mapping và fail-closed khi catalog thiếu | Regression L04/L05/L06 |
| `backend/src/test/java/cyberphone/com/order/service/impl/SelfOrderReadServiceImplTest.java` | Mới: phí, capability/payment evidence và hai ID line được giữ | Regression L13/L14 |
| `tests/orderAdapters.test.mjs` | Mới: money validation, flags, filters, 51st order, accessory-only, mixed phones, retry và thiếu thiết bị | FE regression L04–L06/L13–L15 |
| `docs/00_DOC_TRUOC_CODE0083.md`, `02_LOI_CODE0083.md`, `03_PLAN_FIX_CODE0083.md`, `04_CHAY_TIEP_CODE0083.md`, nhật ký này | Trạng thái và prompt CODE0086; ghi rõ CODE0085 integration được hoãn chứ không Pass | Bàn giao |

### Kiểm thử đã chạy

| Lệnh | Kết quả |
|---|---|
| `mvn -f backend/pom.xml test -DskipTests=false` (JDK 21) | BUILD SUCCESS, 283 test; 0 failure/error/skipped |
| `node --test tests/orderAdapters.test.mjs tests/warehousePages.test.mjs` | 16/16 PASS (lần chạy gộp cuối; adapter 7/7, warehouse pages 9/9) |
| `npm.cmd --prefix frontend run build` | PASS, Vite 7.3.7, 116 modules |
| `node tests/audit_api_contracts.mjs` | PASS static-only: 37 controllers, 99 mappings, 21 UI contracts; không gọi HTTP/JWT/CSRF |
| `python tests/verify_namespace.py` | PASS 377 Java source, 0 issue |
| `python tests/verify_setup_contract.py` | PASS 17/17 |
| `python tests/verify_database_config.py` | PASS 19/19 |
| `git diff --check` | Exit 0; chỉ cảnh báo line ending LF/CRLF trên Windows |

### Chưa xác minh và điểm tiếp theo

Không chạy HTTP/JWT/CSRF, giao diện trình duyệt hoặc SQL nghiệp vụ; test 283 là Maven unit/mock/context, không chứng minh E2E. CODE0085 HTTP/UI bị hoãn theo chỉ đạo và vẫn pending. CODE0086 đã sửa mã và đạt unit/build/static; cần rà soát thêm luồng Staff, ma trận PICKUP/DELIVERY × IPHONE/ACCESSORY/mixed, đối chiếu số tiền history/detail/staff, trang thứ 51 và test thao tác không trừ tồn hai lần trước khi đóng. Tiếp tục CODE0086; không tự chuyển CODE0087.

### Lượt thử HTTP/UI tiếp theo — 10/12/2026

- `curl.exe --max-time 3` gọi API `127.0.0.1:8080/api/v1/warehouse/inventory` và UI `127.0.0.1:5173/`: cả hai connection refused, curl exit 7, HTTP 000.
- Xác nhận `scripts/start-backend.ps1` nạp `config/backend.local.env` và mặc định profile `local` (cấu hình cho DEV). Môi trường process hiện không có biến DB/JWT runtime.
- Auto-review từ chối chạy preflight/launcher vì luồng có thể nạp DB password và JWT private-key paths khi target chưa được xác minh là TEST. Không chạy lại bằng cách khác và không dùng local config. Đây là lý do cụ thể khiến HTTP/UI còn blocked.
- Đã cập nhật manifest sau khi sửa tài liệu; chưa có bằng chứng HTTP/UI mới, nên TC-INV-01/UC26 và L01–L03 cấp nghiệm thu vẫn chưa Pass. Điểm tiếp tục không đổi: cần runtime riêng đã xác minh TEST và tài khoản có/không `WAREHOUSE_VIEW`.



## CODE0087 — Thực thu COD và đối soát QR — 10/12/2026

### Phạm vi và phát hiện

Theo yêu cầu, chuyển từ CODE0086 sang CODE0087; không diễn giải việc chuyển đợt là nghiệm thu CODE0085/86. Đọc lại kế hoạch, issue L08–L12 và truy vết controller/service/entity/UI. QR info không có URL ảnh, trang management chưa dùng queue, report lặp trả conflict, QR replay bị kiểm UNPAID trước lookup giao dịch và service chưa loại trạng thái CANCELLED. COD giao tận nơi chưa có endpoint ghi nhận thu thực tế; pickup yêu cầu PAID nhưng thiếu bước thu tại quầy.

### Files sửa/tạo

| File | Thay đổi | Lý do |
|---|---|---|
| `backend/src/main/java/cyberphone/com/order/service/PaymentReconciliationService.java` | Thêm contract xác nhận COD thực thu | L09 |
| `backend/src/main/java/cyberphone/com/order/service/impl/PaymentReconciliationServiceImpl.java` | Khóa SalesOrder; ghi COD/QR PaymentTransaction + AuditLog + PAID trong transaction; COD chỉ IN_TRANSIT DELIVERY hoặc READY_FOR_PICKUP PICKUP; idempotent theo transaction code/evidence; từ chối CANCELLED/trạng thái sai; giới hạn evidence | L09–L11 |
| `backend/src/main/java/cyberphone/com/order/restController/BankTransferReportRestController.java` | Thêm POST COD confirm với PAYMENT_MANAGE | L09 |
| `backend/src/main/java/cyberphone/com/config/HttpSecurityBoundaryConfiguration.java` | Allowlist route để controller enforce permission; giữ CSRF | Quyền route mới |
| `backend/src/main/java/cyberphone/com/order/repository/SalesOrderRepository.java`, `service/BankTransferReportService.java`, `service/impl/BankTransferReportServiceImpl.java` | Queue lọc PENDING, trả tên/SĐT; report retry giữ kết quả/deadline gốc | L11/L12 |
| `backend/src/main/java/cyberphone/com/payment/restController/PaymentInfoRestController.java`, `backend/src/main/resources/application.properties`, `application-local.properties` | QR info có URL ảnh; chỉ HTTPS hoặc root-relative an toàn; local dùng SVG DEMO | L08 |
| `frontend/src/services/api.js` | API COD, queue phân trang | Kết nối FE/BE |
| `frontend/src/views/Checkout.vue`, `OrderDetail.vue` | Hiện QR, nút khách báo chuyển khoản có điều kiện, thông báo vẫn UNPAID | L08/L12 |
| `frontend/src/views/StaffOrders.vue` | Nút thu COD đúng điểm giao/nhận; QR confirm giới hạn PENDING/NOT_STARTED | L09/L11 |
| `frontend/src/views/management/ManagementPayments.vue` | Dùng queue khách đã báo chuyển | L12 |
| `backend/src/test/java/cyberphone/com/ops/PaymentReconciliationAuditLogTest.java` | Unit AuditLog, COD capture, canceled QR, QR replay | L09–L11 |
| `backend/src/test/java/cyberphone/com/order/service/impl/BankTransferReportServiceImplTest.java` | Unit report retry không đổi deadline | L12 |
| `backend/src/test/java/cyberphone/com/payment/restController/PaymentInfoRestControllerTest.java` | Unit QR URL an toàn/fail-closed | L08 |
| `docs/00_DOC_TRUOC_CODE0083.md`, `docs/02_LOI_CODE0083.md`, `docs/03_PLAN_FIX_CODE0083.md`, `docs/04_CHAY_TIEP_CODE0083.md`, nhật ký này, `CHECKSUMS_SHA256.txt` | Kết quả, giới hạn, prompt tiếp tục | Bàn giao |

Không thêm dependency hoặc migration SQL. Không bật cờ ghi mới cho production/shared DB; application.properties vẫn mặc định false. application-local.properties giữ cấu hình DEV cô lập sẵn có. Ảnh QR thật cần nhóm cấu hình URL đã xác minh; local dùng ảnh DEMO, không dùng chuyển tiền.

### Kiểm thử thực tế

| Kiểm tra | Kết quả | Pass | Fail/Blocked |
|---|---|---:|---:|
| Maven JDK 21.0.9, full suite | 289 tests | 289 | 0 |
| Payment tests sau hardening URL | 7 tests | 7 | 0 |
| Node order/warehouse | 16 tests | 16 | 0 |
| Vite build | 116 modules | Pass | 0 |
| API source contract | 37 controllers, 100 mappings, 21 UI contracts | Pass; securityDenied 0 | HTTP chưa chạy |
| Namespace/setup/DB config/package | 379/0; 17/17; 19/19; 585 files | Pass | 0 |

Lần Maven đầu theo PATH system dùng JDK 17 và báo `release version 21 not supported`; chạy lại với JAVA_HOME `C:\Program Files\Java\jdk-21` thành công. Đây không phải lỗi code. Unit/mock không chứng minh JPA commit/rollback.

### Chưa xác minh và điểm tiếp theo

Chưa gọi HTTP/JWT/CSRF, chưa khởi động app thanh toán, chưa chạy SQL Server TEST cho COD/QR, rollback/concurrency hoặc đối chiếu bảng. Các TC-ORD-02/03, TC-CHK-04, TC-PAY-01, TC-UI-QR-01 còn pending. CODE0085 HTTP/UI và CODE0086 UI/SQL vẫn pending; không tự chuyển trạng thái.

Chạy lại trên Windows:

```powershell
$env:JAVA_HOME='C:\Program Files\Java\jdk-21'
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"
mvn -f backend/pom.xml test -DskipTests=false
node --test tests/orderAdapters.test.mjs tests/warehousePages.test.mjs
npm.cmd --prefix frontend run build
node tests/audit_api_contracts.mjs
```

Nghiệm thu tích hợp cần runtime riêng đã xác minh trỏ TEST, tài khoản CUSTOMER và PAYMENT_VIEW/PAYMENT_MANAGE, CSRF. Thử QR report/replay/confirm/replay/sai evidence/CANCELLED và COD delivery/pickup; đối chiếu SQL để chứng minh một PaymentTransaction/AuditLog, PAID đúng, inventory không đổi bởi endpoint thanh toán và rollback khi lỗi. Không dùng cấu hình local nếu target chưa xác minh.

**Điểm bắt đầu:** tiếp tục CODE0087 với HTTP/SQL TEST và kiểm tra concurrency/negative cases; chưa chuyển CODE0088.
## CODE0085/CODE0086 — kiểm tra tiếp, 10/12/2026

**Mục tiêu:** thử hoàn tất kiểm chứng tích hợp hai đợt theo yêu cầu người dùng, không chuyển tiếp sang đợt khác.

**Bằng chứng:**
- `mvn -f backend/pom.xml clean test` với JDK 21: 289 test, 0 failure/error/skipped. Lần gọi đầu dùng JDK 17 nên không hỗ trợ release 21; chạy lại bằng `C:\Program Files\Java\jdk-21` thành công.
- `node --test tests/orderAdapters.test.mjs tests/warehousePages.test.mjs`: 16/16 pass.
- `node tests/audit_api_contracts.mjs`: 37 controllers, 100 mappings, 21 UI contracts; source-only, không gọi HTTP.
- SQL Server TEST, truy vấn chỉ đọc: `C0085-TEST-001 | 10 | 2 | 8`.
- HTTP: `localhost:5173/` trả 200; DEV inventory API 8080 trả 403 chưa xác thực; TEST 5174 và TEST API 8081 không phản hồi. File `config/backend.test.local.env` không tồn tại.

**Kết luận:** chưa đủ điều kiện đóng CODE0085 hoặc CODE0086. CODE0085 cần gọi API và xem UI Tồn kho bằng tài khoản TEST có `WAREHOUSE_VIEW`. CODE0086 cần chạy ma trận PICKUP/DELIVERY × IPHONE/ACCESSORY/mixed và đối chiếu dữ liệu sau thao tác. Không sử dụng thông tin khóa/DB của DEV làm TEST.

**Tiếp tục:** người vận hành tạo cấu hình local TEST theo `config/backend.test.local.env.example` (không gửi bí mật qua hội thoại), khởi động backend TEST và Vite TEST, dùng tài khoản TEST hợp lệ; sau đó chạy UC26/TC-INV-01 và ma trận Staff/order CODE0086, ghi kết quả HTTP/UI/SQL riêng từng ca.
## Thử cấp runtime TEST bị chặn — 10/12/2026

**Kiểm tra:** SQL Server TEST là đúng database; phiên Windows có quyền SQL quản trị. Kiểm tra sau lần bị chặn xác nhận chưa có `config/backend.test.local.env`, thư mục khóa TEST hay SQL login ứng dụng dự kiến.

**Hành động cần thiết:** backend cần SQL Authentication và JWT key riêng. Auto-review từ chối tạo login SQL lâu dài kèm quyền `db_datareader`, `db_datawriter`, `EXECUTE` chỉ trong TEST và lưu mật khẩu trong env local khi chưa có chấp thuận rõ. Không bypass quyết định này. Database TEST không bị sửa bởi thao tác bị chặn; fixture trước đó vẫn giữ nguyên.

**Tiếp tục:** cần user chấp thuận tạo principal riêng cho TEST với quyền nêu trên và khóa/env local, hoặc người vận hành tự provision cấu hình TEST; sau đó chạy lại HTTP/UI và đối chiếu SQL cho CODE0085, CODE0086.

## CODE0085/CODE0086 ? nghi?m thu TEST ti?p t?c ? 10/12/2026

### M?i tr??ng v? quy?n

?? x?c minh SQL Server instance `LAPTOP-4OAG56V1\MSSQLSERVER02` v? database `Cyberphone_DATN_CODE0083_TEST` ONLINE. T?o login ?ng d?ng TEST ri?ng v? ?nh x? user trong ??ng database TEST. Quy?n c?p: `db_datareader`, `db_datawriter`; kh?ng `db_owner`, `sysadmin`, DEV mapping ho?c `EXECUTE`. Kh?ng reset/x?a d? li?u. JWT TEST ??c l?p, private keys v? th?ng tin ??ng nh?p ch? n?m trong local ignored files. Backend TEST 8081, Vite TEST 5174; DEV 8080/5173 kh?ng ??i.

C?c grant nghi?p v? trong TEST gi?i h?n: WAREHOUSE ? `WAREHOUSE_VIEW`; SALES ? `ORDER_VIEW`, `ORDER_MANAGE`; CUSTOMER ? `ORDER_CREATE`. Ca warehouse th?nh c?ng d?ng user ho?t ??ng; actor DISABLED kh?ng d?ng ?? ??ng nh?p.

### K?t qu? CODE0085

| Ki?m tra | K?t qu? th?c t? |
|---|---|
| HTTP inventory `C0085-TEST-001` | 200; on_hand=10, reserved=2, available=8 |
| HTTP thi?t b? page=2,size=50 | 200; row AVAILABLE c? m?t |
| UI T?n kho | ??ng nh?p TEST; SKU hi?n 10/2/8; thi?t b? AVAILABLE hi?n trong trang UI |
| T?i kho?n thi?u WAREHOUSE_VIEW | 403 |

CODE0085 ??t ti?u ch? HTTP/UI ???c giao.

### K?t qu? CODE0086

?? t?o ??n COD TEST ma tr?n; gi? tr? SQL sau l?n ch?y:

| Order | Method | Lo?i d?ng | orderItemId | order / fulfillment |
|---:|---|---|---|---|
| 1 | PICKUP | ACCESSORY | 1 | CONFIRMED / NOT_STARTED |
| 2 | DELIVERY | ACCESSORY | 2 | CONFIRMED / NOT_STARTED |
| 3 | PICKUP | IPHONE | 3 | CONFIRMED / NOT_STARTED |
| 4 | DELIVERY | IPHONE | 4 | PENDING / NOT_STARTED |
| 5 | PICKUP | ACCESSORY + IPHONE | 5 + 6 | PENDING / NOT_STARTED |
| 6 | DELIVERY | ACCESSORY + IPHONE | 7 + 8 | PENDING / NOT_STARTED |

GET staff detail ho?t ??ng; user staff TEST c? `ORDER_MANAGE`. POST confirm/prepare qua HTTP/UI v?n nh?n 403. SQL cho th?y reservation c?c d?ng c?n ACTIVE, phone lines ch?a ???c g?n device, kh?ng fulfillment n?o ho?n t?t. Stock CODE86 hi?n phone/accessory 10/4/6. V? v?y ch?a c? b?ng ch?ng SQL sau transition, payload `orderItemId` th?c nh?n ? backend, handover, ho?c xu?t kho.

### Ki?m th?

- Maven JDK21: 289/289 pass; targeted `RequestAccessPermissionTest`: 2/2 pass.
- `node --test tests/orderAdapters.test.mjs tests/warehousePages.test.mjs`: 16/16 pass.
- `npm --prefix frontend run build`: pass (116 modules).
- `verify_local_run_modes.py`: 11/11; `verify_setup_contract.py`: 17/17; `verify_database_config.py`: 20/20; namespace: PASS.
- HTTP/UI: CODE0085 pass; CODE0086 GET/detail pass, write transition 403 (blocked).
- Auto-review t? ch?i b?t Spring Security DEBUG v? ghi log v? c? nguy c? Authorization/CSRF credential l?t log. Kh?ng ti?p t?c thao t?c log ??; c?n breakpoint debugger IDE ho?c ph??ng ph?p ?? redact ?? ph?n bi?t filter v?i RequestAccess.

### File/code ?? thay ??i ho?c th?m trong c?c l??t chu?n b? TEST

C?c script fixture/migration: `database/sqlserver/09_CODE0085_WAREHOUSE_FIXTURE_TEST.sql`, `10_CODE0085_86_TEST_ROLE_PERMISSION_SCHEMA.sql`, `11_CODE0086_ACCESSORY_FIXTURE_TEST.sql`, `12_CODE0086_PHONE_FULFILLMENT_FIXTURE_TEST.sql`. Local launcher/config, FE warehouse permission gates, Staff adapters/tests v? t?i li?u ???c c?p nh?t trong c?c l??t tr??c; kh?ng ghi th?ng tin b? m?t. Ri?ng l??t ?i?u tra n?y ch? th? matcher allowlist v? ?? gi? l?i pattern c? th? theo b?y route; thay ??i ?? ch?a gi?i quy?t 403.

### Ti?p t?c

D?ng debugger runtime kh?ng ghi token/header, x?c ??nh ch?nh x?c request 403 ph?t sinh tr??c controller hay ? `RequestAccess`. Kh?ng t?t CSRF, kh?ng m? allowlist r?ng, kh?ng c?p th?m SQL quy?n. Sau khi POST ???c ph?p theo ??ng quy?n, ch?y ?? s?u transition PICKUP/DELIVERY ? IPHONE/ACCESSORY/mixed, ki?m `orderItemId`, tr?ng th?i giao nh?n v? SQL t?n/IMEI/audit. D?ng sau CODE0086; kh?ng ch?y CODE0087.


### B? sung gi?i h?n ch?n ?o?n 403 ? 10/12/2026

IDE debugger b?o kh?ng c? session v? project kh?ng c? run configuration hi?n h?u ?? attach v?o backend ?ang ch?y t? PowerShell. Auto-review t? ch?i b?t Spring Security DEBUG v? c? th? ghi Authorization/CSRF credential ra log. Kh?ng t?o log ch?n ?o?n v? kh?ng ??a secret v?o tham s? IDE. V? v?y ngu?n ph?t sinh 403 ch?a ???c ph?n bi?t ch?c ch?n; phi?n sau c?n ch?y backend TEST trong c?u h?nh debugger an to?n ??c local env ho?c d?ng probe ?? redact.
