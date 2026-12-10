# 02 · CyberPhone CODE0083 | 15 vấn đề cần xử lý

Ngày 09/12/2026 • Nhóm 2 • Nguồn Claude_Fixed_2. [Kế hoạch](03_PLAN_FIX_CODE0083.md) · [Prompt](04_CHAY_TIEP_CODE0083.md)

Đây là 15 mục rà soát, có thể chung nguyên nhân. P0 ưu tiên trước demo vì có thể chặn luồng hoặc làm sai dữ liệu. P1 ảnh hưởng tính đúng, trải nghiệm hoặc phạm vi báo cáo. 5 mục giả lập đã thử hàm độc lập với dữ liệu theo DTO. 7 mục đọc mã là đối chiếu tĩnh. 3 mục cần SQL chưa có kết luận runtime. Chưa sửa hoặc đóng mục nào trong phiên này.

Mốc trước đó đã hết 5 lỗi biên dịch. Log Windows và 77 XML ghi 272 test đạt. Excel Bước 4 có 2/41 đạt cấp unit, 39 chưa chạy. Không ghi đè kết quả đó bằng nhận định dưới đây.

## Tra cứu nhanh

| ID | Mức | Bằng chứng | Vấn đề | Đợt chính |
|---|---|---|---|---|
| L01 | P0 | Giả lập | Kho nhận đối tượng thay vì mảng | CODE0085 |
| L02 | P0 | Đọc mã | Sai tên trường và thiếu thông tin SKU | CODE0085 |
| L03 | P0 | Giả lập | Thiết bị có sẵn nhưng Staff nhận mảng rỗng | CODE0085 |
| L04 | P0 | Giả lập | Mất khóa dòng hàng khi PREPARE | CODE0086 |
| L05 | P0 | Đọc mã | Đơn nhận tại quầy bị chọn nhầm hành động giao vận | CODE0086 |
| L06 | P0 | Đọc mã | Đơn chỉ có phụ kiện bị yêu cầu IMEI | CODE0086 |
| L07 | P0 | Cần SQL | AuditLog chưa thấy cấp khóa chính | CODE0084 |
| L08 | P1 | Đọc mã | Trang chi tiết không có nguồn ảnh QR | CODE0087 |
| L09 | P0 | Cần SQL | Chưa tìm thấy đường ghi thực thu COD online | CODE0087 |
| L10 | P1 | Đọc mã | Nhánh gọi lại QR không đạt như mô tả | CODE0087 |
| L11 | P0 | Cần SQL | Điều kiện xác nhận đơn hủy không thống nhất | CODE0087 |
| L12 | P1 | Đọc mã | Chưa nối thao tác báo chuyển khoản và hàng đợi | CODE0087 |
| L13 | P1 | Giả lập | Lịch sử đơn hiển thị sai tổng tiền | CODE0086 |
| L14 | P1 | Giả lập | Chi tiết đơn mất phí và cờ nghiệp vụ | CODE0086 |
| L15 | P1 | Đọc mã | Lọc nhầm trạng thái đơn và giao nhận | CODE0086 |

## Vị trí mã nguồn

Số dòng theo Fixed_2, ưu tiên tìm theo tên hàm khi code đã đổi. Đường dẫn từ gốc dự án.

- backend/src/main/java/cyberphone/com/common/service/IdSequence.java
- backend/src/main/java/cyberphone/com/ops/entity/AuditLog.java
- backend/src/main/java/cyberphone/com/order/restController/BankTransferReportRestController.java
- backend/src/main/java/cyberphone/com/order/service/FulfillmentTransitionService.java
- backend/src/main/java/cyberphone/com/order/service/PosOrderService.java
- backend/src/main/java/cyberphone/com/order/service/SelfOrderReadService.java
- backend/src/main/java/cyberphone/com/order/service/StaffOrderReadService.java
- backend/src/main/java/cyberphone/com/order/service/impl/PaymentReconciliationServiceImpl.java
- backend/src/main/java/cyberphone/com/order/service/impl/SelfOrderReadServiceImpl.java
- backend/src/main/java/cyberphone/com/order/service/impl/StaffOrderConfirmServiceImpl.java
- backend/src/main/java/cyberphone/com/order/service/impl/StaffOrderReadServiceImpl.java
- backend/src/main/java/cyberphone/com/payment/restController/PaymentInfoRestController.java
- backend/src/main/java/cyberphone/com/warehouse/restController/WarehouseReadRestController.java
- backend/src/main/java/cyberphone/com/warehouse/service/WarehouseReadOnlyCandidateService.java
- frontend/src/services/api.js
- frontend/src/stores/cart.js
- frontend/src/views/Checkout.vue
- frontend/src/views/OrderDetail.vue
- frontend/src/views/OrderHistory.vue
- frontend/src/views/StaffOrders.vue
- frontend/src/views/Warehouse.vue
- frontend/src/views/management/ManagementPayments.vue

## Chi tiết

### L01 · Kho nhận đối tượng thay vì mảng

**P0 · Giả lập · CODE0085**

**Vị trí** — WarehouseReadOnlyCandidateService.java:25 và WarehouseReadRestController.java:23–42 → api.js:280–284 → Warehouse.vue:64–89

**Nguyên nhân và cách nhận biết** — Sau khi bỏ Envelope, API trả {rows, page, size, total}. load() gán nguyên result.value vào ref rồi gọi filter/reduce. Với {rows:[{variantId:1}],page:1,size:20,total:1}, gọi filter phát sinh “filter is not a function”.

**Ảnh hưởng** — Tồn kho, nhà cung cấp và phiếu nhập có thể lỗi khi render. API movements dùng dạng Page khác nên cũng cần đối chiếu riêng.

**Hướng xử lý và kiểm tra lại** — Tách mảng và metadata theo endpoint. Thử trang rỗng, một dòng, hơn 20 dòng, trang cuối và phản hồi sai cấu trúc. Không biến lỗi API thành danh sách rỗng thành công.

### L02 · Sai tên trường và thiếu thông tin SKU

**P0 · Đọc mã · CODE0085**

**Vị trí** — WarehouseReadOnlyCandidateService.java:36 → api.js:281 → Warehouse.vue:49–50,65–69,126

**Nguyên nhân và cách nhận biết** — InventoryRow trả variantId/onHand/reserved/available. Màn hình đọc id/stockQuantity/reservedQuantity/availableQuantity và sku. Sau khi tách rows, thuộc tính thiếu vẫn bị quy về 0.

**Ảnh hưởng** — Tổng kho, lọc còn hàng và danh sách chọn SKU nhập kho sai. Liên quan UC26 và TC-INV-01.

**Hướng xử lý và kiểm tra lại** — Ánh xạ bốn trường theo thứ tự trên. Lấy mã SKU từ nguồn danh mục được phép hoặc bổ sung DTO. Với variantId=1 và 10/2/8 phải hiện đúng 10/2/8 và chọn đúng biến thể. Phân biệt tổng trang với tổng toàn kho.

### L03 · Thiết bị có sẵn nhưng Staff nhận mảng rỗng

**P0 · Giả lập · CODE0085**

**Vị trí** — WarehouseReadRestController.java:16–21,33–37 → api.js:109,262,350 → StaffOrders.vue:54–72 và Warehouse.vue:21–22,73

**Nguyên nhân và cách nhận biết** — pageContent chỉ đọc items/content. Thử rows chứa một thiết bị AVAILABLE có id=3, variantId=1, kết quả là []. Hàm orderApi.devices còn giới hạn trang đầu 50 dòng. operationsApi.allDevices lại trả cả đối tượng.

**Ảnh hưởng** — Không tìm được IMEI. API còn kiểm vai trò và WAREHOUSE_VIEW, trong khi thao tác chuẩn bị cần ORDER_MANAGE. Thiếu quyền có thể bị hiểu nhầm là hết hàng.

**Hướng xử lý và kiểm tra lại** — Dùng chung bộ đọc trang kho. Thử thiết bị ở trang 2, sai variant, đã được gán, không đủ quyền. Phân biệt 403 và hết hàng. Không tự cấp quyền kho cho mọi nhân viên.

### L04 · Mất khóa dòng hàng khi PREPARE

**P0 · Giả lập · CODE0086**

**Vị trí** — StaffOrderReadService.java:10 → StaffOrderReadServiceImpl.java, hàm line → api.js:231–240 → StaffOrders.vue:68 → FulfillmentTransitionService.java:64–68

**Nguyên nhân và cách nhận biết** — Adapter tạo lại từng phần tử lines nhưng bỏ id. Với id=12, line.id thành undefined, Number trả NaN và JSON gửi orderItemId=null.

**Ảnh hưởng** — Backend không thể đối chiếu dòng với đơn. Hỏng bước gán IMEI trước bàn giao, liên quan TC-WH-05.

**Hướng xử lý và kiểm tra lại** — Giữ id của OrderItem riêng với variantId. Thử hai dòng cùng biến thể, hai thiết bị khác nhau. Kiểm payload đúng từng cặp và chặn ID trống, lặp hoặc ngoài đơn.

### L05 · Đơn nhận tại quầy bị chọn nhầm hành động giao vận

**P0 · Đọc mã · CODE0086**

**Vị trí** — StaffOrderReadService.java:14–17 → StaffOrderReadServiceImpl.java, hàm view → api.js:234 → StaffOrders.vue:35–39 → FulfillmentTransitionService.java:335–348

**Nguyên nhân và cách nhận biết** — OrderData thiếu fulfillmentMethod. Adapter đọc trường không có. Với CONFIRMED và PREPARING, so sánh PICKUP thất bại nên rơi xuống HANDOVER.

**Ảnh hưởng** — Đơn nhận tại quầy bị gửi sai route và có thể bị từ chối. channel và fulfillmentStatus không thay thế phương thức nhận.

**Hướng xử lý và kiểm tra lại** — Truyền fulfillmentMethod từ SalesOrder qua cả list/detail. PICKUP chỉ cho READY_FOR_PICKUP, DELIVERY chỉ cho HANDOVER. Nếu thiếu phương thức, ẩn thao tác và báo lỗi dữ liệu.

### L06 · Đơn chỉ có phụ kiện bị yêu cầu IMEI

**P0 · Đọc mã · CODE0086**

**Vị trí** — StaffOrders.vue:54–73 → api.js:246–255 → FulfillmentTransitionService.java:58,91–98

**Nguyên nhân và cách nhận biết** — UI coi mọi dòng chưa có deviceUnitId là điện thoại và dừng khi assignments rỗng. Backend chỉ yêu cầu tập ID của dòng IPHONE. ACCESSORY không được gán IMEI.

**Ảnh hưởng** — Đơn chỉ có phụ kiện không thể vào bước chuẩn bị. Đơn hỗn hợp có thể gửi thiếu thiết bị.

**Hướng xử lý và kiểm tra lại** — Bổ sung productType hoặc requiresDevice từ nguồn tin cậy cho DTO. Thử phụ kiện với assignments=[], điện thoại thiếu máy phải bị chặn, đơn hỗn hợp chỉ gán đúng dòng IPHONE. Kiểm cả lần bấm lại.

### L07 · AuditLog chưa thấy cấp khóa chính

**P0 · Cần SQL · CODE0084**

**Vị trí** — AuditLog.java:17–24 → StaffOrderConfirmServiceImpl.java:49–59 và PaymentReconciliationServiceImpl.java:93–105 → database/sqlserver/00_CODE0083_SETUP_DEV.sql:483–494

**Nguyên nhân và cách nhận biết** — create() chỉ gọi constructor. Hai đường ghi chưa gán log.id. Entity dùng @Id, chưa thấy @GeneratedValue. DDL id BIGINT NOT NULL, không IDENTITY. IdSequence.java chưa có AUDIT_LOG.

**Ảnh hưởng** — Có nguy cơ lỗi persist hoặc save và rollback cả xác nhận COD lẫn QR. Maven xanh chưa chứng minh commit được.

**Hướng xử lý và kiểm tra lại** — Kiểm schema đang chạy và generator hiện hữu. Nếu thiếu, dùng cơ chế cấp ID an toàn đồng thời tương thích dữ liệu cũ. Không dùng MAX+1 không khóa. Thử hai giao dịch song song, đúng actor/target, không trùng ID. Ép lỗi ghi log trên TEST và kiểm rollback.

### L08 · Trang chi tiết không có nguồn ảnh QR

**P1 · Đọc mã · CODE0087**

**Vị trí** — PaymentInfoRestController.java, QrInfo và info → api.js:356 → Checkout.vue và OrderDetail.vue:49–53

**Nguyên nhân và cách nhận biết** — QrInfo trả configured, demoMode, bankName, accountNumber, accountHolder. Thẻ img cần qrImageUrl. configured chỉ xét tên ngân hàng và số tài khoản.

**Ảnh hưởng** — Có thể xem số tài khoản nhưng ảnh QR không xuất hiện dù checkout thông báo sẽ hiện QR. TC-UI-QR-01 chỉ kiểm tình huống chưa cấu hình.

**Hướng xử lý và kiểm tra lại** — Chốt QR tĩnh hay theo đơn. Trả ảnh hợp lệ hoặc tạo từ dữ liệu đã kiểm tra. Thử thiếu cấu hình, ảnh lỗi và demo. Không hiển thị QR cho đơn đã hủy, không tự chuyển PAID.

### L09 · Chưa tìm thấy đường ghi thực thu COD online

**P0 · Cần SQL · CODE0087**

**Vị trí** — StaffOrderConfirmServiceImpl.java:38–45 → FulfillmentTransitionService.java:201–209,335–351 → StaffOrders.vue:129 và PaymentReconciliationServiceImpl.java:53–56

**Nguyên nhân và cách nhận biết** — Xác nhận đơn COD chỉ chuyển trạng thái đơn. Giao thành công và bàn giao tại quầy đòi PAID. API đối soát chỉ nhận BANK_TRANSFER. PosOrderService.java:146 xử lý bán tại quầy, không chứng minh thu COD online.

**Ảnh hưởng** — Đơn COD có thể kẹt ở IN_TRANSIT hoặc READY_FOR_PICKUP. Cần kiểm thêm nếu nhóm thu hộ bằng quy trình ngoài hệ thống.

**Hướng xử lý và kiểm tra lại** — Chốt ai ghi nhận tiền, thời điểm và bằng chứng. Kiểm COD giao tận nơi và chính sách COD nhận tại quầy. Chưa thu không được PAID. Sau thu chỉ một giao dịch, một lần trừ kho, gọi lại không thu hai lần.

### L10 · Nhánh gọi lại QR không đạt như mô tả

**P1 · Đọc mã · CODE0087**

**Vị trí** — PaymentReconciliationServiceImpl.java:50–64,88–90 → api.js:347 → StaffOrders.vue và ManagementPayments.vue

**Nguyên nhân và cách nhận biết** — Điều kiện khác UNPAID trả 409 trước khi tìm giao dịch QR-CONFIRM. Sau lần đầu thành công đơn là PAID. Nhánh trả giao dịch cũ không chạy theo trình tự đó.

**Ảnh hưởng** — Nhân viên bấm lại sau mất mạng có thể nhận lỗi dù tiền đã được ghi. Chưa có bằng chứng tạo hai bản ghi.

**Hướng xử lý và kiểm tra lại** — Chốt hợp đồng cho lần lặp. Nếu cho phép trả kết quả cũ, kiểm đúng đơn, số tiền và tham chiếu. Thử cùng bằng chứng, bằng chứng khác và hai request đồng thời. Chỉ một giao dịch được commit.

### L11 · Điều kiện xác nhận đơn hủy không thống nhất

**P0 · Cần SQL · CODE0087**

**Vị trí** — ManagementPayments.vue:27 ↔ StaffOrders.vue:129 → BankTransferReportRestController.java:54–61 → PaymentReconciliationServiceImpl.java:50–65

**Nguyên nhân và cách nhận biết** — Trang quản lý loại CANCELLED nhưng trang Staff chỉ xét BANK_TRANSFER, UNPAID và quyền. Service chưa thấy kiểm orderStatus sau khóa đơn.

**Ảnh hưởng** — Nếu trạng thái CANCELLED + UNPAID còn tồn tại, có nguy cơ ghi nhận thanh toán cho đơn hủy. Cần kiểm cả đường hủy đơn.

**Hướng xử lý và kiểm tra lại** — Xác định danh sách trạng thái hợp lệ tại service sau khóa. Thử gọi API trực tiếp với đơn hủy, sai quyền, thiếu CSRF và hủy đồng thời. Đơn bị từ chối không phát sinh giao dịch thành công.

### L12 · Chưa nối thao tác báo chuyển khoản và hàng đợi

**P1 · Đọc mã · CODE0087**

**Vị trí** — BankTransferReportRestController.java:31–52 → api.js:348–349 → OrderDetail.vue và ManagementPayments.vue

**Nguyên nhân và cách nhận biết** — Đã khai báo paymentReport và reconciliationQueue nhưng chưa tìm thấy nơi gọi trong Vue. mineDetail cũng bỏ canReportBankTransfer. Màn hình quản lý dùng nguồn danh sách đơn khác.

**Ảnh hưởng** — Nếu SRS yêu cầu khách báo đã chuyển, khách không thực hiện được và nhân viên có thể bỏ sót yêu cầu. Cần xác nhận phạm vi với nhóm.

**Hướng xử lý và kiểm tra lại** — Nếu thuộc phạm vi, hiện nút theo quyền và trạng thái, kiểm thao tác báo lặp, tải queue trang 0 và trang sau. Báo chuyển khoản không đồng nghĩa xác nhận thực thu.

### L13 · Lịch sử đơn hiển thị sai tổng tiền

**P1 · Giả lập · CODE0086**

**Vị trí** — SelfOrderReadService.java, Summary → api.js:219 → OrderHistory.vue:9,15 → stores/cart.js:44

**Nguyên nhân và cách nhận biết** — mine() trả nguyên content. Với grandTotal=123000, o.total là undefined. money chuyển giá trị thiếu thành 0.

**Ảnh hưởng** — Đơn có tiền có thể hiện 0 đồng, khác chi tiết và danh sách Staff.

**Hướng xử lý và kiểm tra lại** — Chuẩn hóa grandTotal thành total hoặc đổi view theo DTO. So sánh đơn 123000, đơn 0 hợp lệ và trường bị thiếu. Không dùng 0 để che dữ liệu lỗi.

### L14 · Chi tiết đơn mất phí và cờ nghiệp vụ

**P1 · Giả lập · CODE0086**

**Vị trí** — SelfOrderReadService.java:16–20 → api.js:220–225 → OrderDetail.vue:46–56

**Nguyên nhân và cách nhận biết** — Adapter chỉ trải detail.order và chọn vài trường ngoài. Với shippingFee=30000, kết quả mất trường này. Cũng bỏ canRequestCancellation, canReportBankTransfer, paymentReviewStatus, paymentReportedAt và canReview. line.id đang được gán thành variantId dù DTO không có trường variantId riêng.

**Ảnh hưởng** — Phí có thể về 0, tổng hiển thị khó đối chiếu. UI thiếu điều kiện hủy, đánh giá và báo chuyển khoản.

**Hướng xử lý và kiểm tra lại** — Giữ các trường cần dùng. Kiểm nghĩa của line.id ở SelfOrderReadServiceImpl trước khi đổi tên. So sánh phí 30000 và 0, đơn có giảm giá, quyền thao tác bật/tắt, đối chiếu với lịch sử.

### L15 · Lọc nhầm trạng thái đơn và giao nhận

**P1 · Đọc mã · CODE0086**

**Vị trí** — StaffOrders.vue:15–18,31–44,118 → api.js:243–245 → StaffOrderReadService.java:14–17

**Nguyên nhân và cách nhận biết** — Bộ lọc so với o.status nhưng có PREPARING, SHIPPED, PICKUP_READY. Backend dùng fulfillmentStatus với PREPARING, IN_TRANSIT, READY_FOR_PICKUP.

**Ảnh hưởng** — Danh sách có dữ liệu nhưng lọc ra trống. staffList chỉ lấy 50 đơn đầu, nên cần kiểm thêm phạm vi lọc.

**Hướng xử lý và kiểm tra lại** — Tách bộ lọc đơn, giao nhận và thanh toán. Tạo đơn CONFIRMED + IN_TRANSIT, CONFIRMED + READY_FOR_PICKUP. Kiểm kết hợp, xóa lọc, chuyển trang và đơn thứ 51.

## Cấu hình dùng chung, ngoài 15 mục

Đọc backend/src/main/resources/application.properties, application-local.properties, scripts/start-backend.ps1 và backend/tools/run_backend_validation.ps1. Profile local có checkout-writes-enabled, payment-report-enabled và payment-reconcile-enabled bật. Chưa thấy local bật order-confirm-enabled, fulfillment-writes-enabled, stock-transitions-enabled hoặc community-writes-enabled. Môi trường có thể ghi đè. Phải xác minh profile và từng cờ lúc chạy. Không coi mọi 503 là lỗi. Giữ ca đánh giá tắt cờ cho TC-REV-01.
