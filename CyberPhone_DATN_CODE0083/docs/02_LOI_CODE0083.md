# 02 · CyberPhone CODE0083 | 15 vấn đề cần xử lý

Ngày 09/12/2026 • Nhóm 2 • Nguồn Claude_Fixed_2. [Kế hoạch](03_PLAN_FIX_CODE0083.md) · [Prompt](04_CHAY_TIEP_CODE0083.md)

Đây là 15 mục rà soát, có thể chung nguyên nhân. P0 ưu tiên trước demo vì có thể chặn luồng hoặc làm sai dữ liệu. P1 ảnh hưởng tính đúng, trải nghiệm hoặc phạm vi báo cáo. 5 mục giả lập đã thử hàm độc lập với dữ liệu theo DTO. 7 mục đọc mã là đối chiếu tĩnh. 3 mục cần SQL chưa có kết luận runtime. Chưa sửa hoặc đóng mục nào trong phiên này.

Mốc trước đó đã hết 5 lỗi biên dịch. Log Windows và 77 XML ghi 272 test đạt. Excel Bước 4 có 2/41 đạt cấp unit, 39 chưa chạy. Không ghi đè kết quả đó bằng nhận định dưới đây.

## Tra cứu nhanh

| ID | Mức | Bằng chứng | Vấn đề | Đợt chính |
|---|---|---|---|---|
| L01 | P0 | Đã sửa; unit FE pass, HTTP chưa chạy | Kho nhận đối tượng thay vì mảng | CODE0085 |
| L02 | P0 | Đã sửa; adapter/unit pass, SQL UI chưa chạy | Sai tên trường và thiếu thông tin SKU | CODE0085 |
| L03 | P0 | Đã sửa; unit trang 2/403 pass, HTTP chưa chạy | Thiết bị có sẵn nhưng Staff nhận mảng rỗng | CODE0085 |
| L04 | P0 | Đã sửa; Maven/Node unit đạt | Mất khóa dòng hàng khi PREPARE | CODE0086 |
| L05 | P0 | Đã sửa; Maven unit + mapper đạt | Đơn nhận tại quầy bị chọn nhầm hành động giao vận | CODE0086 |
| L06 | P0 | Đã sửa; Maven unit + Node matrix đạt | Đơn chỉ có phụ kiện bị yêu cầu IMEI | CODE0086 |
| L07 | P0 | Đã sửa; unit và SQL TEST đạt | AuditLog thiếu cấp khóa chính | CODE0084 |
| L08 | P1 | Đã sửa; JUnit QR config + Vite; UI HTTP chưa chạy | Trang chi tiết không có nguồn ảnh QR | CODE0087 |
| L09 | P0 | Đã thêm service/API và unit; SQL/HTTP chưa chạy | Chưa tìm thấy đường ghi thực thu COD online | CODE0087 |
| L10 | P1 | Đã thêm replay cùng bằng chứng; unit; HTTP/concurrency chưa chạy | Nhánh gọi lại QR không đạt như mô tả | CODE0087 |
| L11 | P0 | Service khóa đơn và từ chối CANCELLED; unit; SQL/HTTP chưa chạy | Điều kiện xác nhận đơn hủy không thống nhất | CODE0087 |
| L12 | P1 | Đã nối nút và hàng đợi; Maven/Vite; browser/API chưa chạy | Chưa nối thao tác báo chuyển khoản và hàng đợi | CODE0087 |
| L13 | P1 | Đã sửa; Maven/Node mapper đạt | Lịch sử đơn hiển thị sai tổng tiền | CODE0086 |
| L14 | P1 | Đã sửa; Maven/Node mapper đạt | Chi tiết đơn mất phí và cờ nghiệp vụ | CODE0086 |
| L15 | P1 | Đã sửa; Node filter/page contract đạt | Lọc nhầm trạng thái đơn và giao nhận | CODE0086 |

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

**Kết quả CODE0085** — FE đọc đầy đủ `rows/page/size/total` cho endpoint kho và Spring `Page` riêng cho movements. Đã thêm kiểm tra trang 1-based, số dòng và total ổn định; unit test trang rỗng, sai metadata và nhiều trang đạt. Chưa chạy HTTP trên database có dữ liệu.

### L02 · Sai tên trường và thiếu thông tin SKU

**P0 · Đọc mã · CODE0085**

**Vị trí** — WarehouseReadOnlyCandidateService.java:36 → api.js:281 → Warehouse.vue:49–50,65–69,126

**Nguyên nhân và cách nhận biết** — InventoryRow trả variantId/onHand/reserved/available. Màn hình đọc id/stockQuantity/reservedQuantity/availableQuantity và sku. Sau khi tách rows, thuộc tính thiếu vẫn bị quy về 0.

**Ảnh hưởng** — Tổng kho, lọc còn hàng và danh sách chọn SKU nhập kho sai. Liên quan UC26 và TC-INV-01.

**Hướng xử lý và kiểm tra lại** — Ánh xạ bốn trường theo thứ tự trên. Lấy mã SKU từ nguồn danh mục được phép hoặc bổ sung DTO. Với variantId=1 và 10/2/8 phải hiện đúng 10/2/8 và chọn đúng biến thể. Phân biệt tổng trang với tổng toàn kho.

**Kết quả CODE0085** — Adapter nạp SKU/tên biến thể từ `ProductVariant`; thiếu catalog hoặc SKU thì fail-closed. FE giữ mapping `onHand/reserved/available` sang tổng kho và không tạo SKU giả/đổi số thiếu thành 0. Adapter/unit test kiểm case 10/2/8 và metadata thiếu đạt; TC-INV-01 trên UI/SQL chưa chạy.

### L03 · Thiết bị có sẵn nhưng Staff nhận mảng rỗng

**P0 · Giả lập · CODE0085**

**Vị trí** — WarehouseReadRestController.java:16–21,33–37 → api.js:109,262,350 → StaffOrders.vue:54–72 và Warehouse.vue:21–22,73

**Nguyên nhân và cách nhận biết** — pageContent chỉ đọc items/content. Thử rows chứa một thiết bị AVAILABLE có id=3, variantId=1, kết quả là []. Hàm orderApi.devices còn giới hạn trang đầu 50 dòng. operationsApi.allDevices lại trả cả đối tượng.

**Ảnh hưởng** — Không tìm được IMEI. API còn kiểm vai trò và WAREHOUSE_VIEW, trong khi thao tác chuẩn bị cần ORDER_MANAGE. Thiếu quyền có thể bị hiểu nhầm là hết hàng.

**Hướng xử lý và kiểm tra lại** — Dùng chung bộ đọc trang kho. Thử thiết bị ở trang 2, sai variant, đã được gán, không đủ quyền. Phân biệt 403 và hết hàng. Không tự cấp quyền kho cho mọi nhân viên.

**Kết quả CODE0085** — `orderApi.devices`, `operationsApi.devices/allDevices` tải các trang theo lô nhỏ; test xác nhận IMEI AVAILABLE ở trang 2 được giữ. Controller test xác nhận thiếu quyền trả 403, không gọi service và không thành công với mảng rỗng. Không tự cấp `WAREHOUSE_VIEW`; HTTP theo tài khoản Staff thật chưa chạy.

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

**P0 · Đã sửa và xác minh · CODE0084 · 10/12/2026**

**Vị trí** — AuditLog.java:17–24 → StaffOrderConfirmServiceImpl.java:49–59 và PaymentReconciliationServiceImpl.java:93–105 → database/sqlserver/00_CODE0083_SETUP_DEV.sql:483–494

**Nguyên nhân và cách nhận biết** — create() chỉ gọi constructor. Hai đường ghi chưa gán log.id. Entity dùng @Id, chưa thấy @GeneratedValue. DDL id BIGINT NOT NULL, không IDENTITY. IdSequence.java chưa có AUDIT_LOG.

**Ảnh hưởng** — Có nguy cơ lỗi persist hoặc save và rollback cả xác nhận COD lẫn QR. Maven xanh chưa chứng minh commit được.

**Hướng xử lý và kiểm tra lại** — Kiểm schema đang chạy và generator hiện hữu. Nếu thiếu, dùng cơ chế cấp ID an toàn đồng thời tương thích dữ liệu cũ. Không dùng MAX+1 không khóa. Thử hai giao dịch song song, đúng actor/target, không trùng ID. Ép lỗi ghi log trên TEST và kiểm rollback.

**Thực trạng sau CODE0084** —
- Nguyên nhân đã xác nhận: DDL dùng `BIGINT NOT NULL`, không IDENTITY; entity thiếu cách cấp ID; cả hai dịch vụ ghi log chưa gán ID.
- Đã thêm `AUDIT_LOG -> Seq_AuditLog_Id` vào `IdSequence.java`.
- `StaffOrderConfirmServiceImpl` và `PaymentReconciliationServiceImpl` đều cấp ID trước khi lưu/persist.
- Thêm `08_CODE0084_AUDIT_LOG_SEQUENCE_DEV.sql` và `_TEST.sql`; setup DEV/TEST mới cũng tạo `Seq_AuditLog_Id`.
- Bổ sung test unit cho ID, actor, target và nhánh cờ tắt.
- Maven JDK 21 mới: 275 test, 0 failure, 0 error, 0 skipped.
- Đã chạy migration additive trên `Cyberphone_DATN_CODE0083` qua MSSQLSERVER02.
- Backend khởi động thành công với JPA/Hikari/Hibernate và `ddl-auto=validate`.
- SQL trực tiếp cấp 100 giá trị sequence; 100 giá trị khác nhau.
- Transaction insert AuditLog chạy rồi rollback; không để lại dòng `CODE0084_SQL_ROLLBACK`.
- Chưa thử hai HTTP nghiệp vụ đồng thời end-to-end; unit test và SQL sequence/concurrency cốt lõi đã có bằng chứng.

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

Đọc backend/src/main/resources/application.properties, application-local.properties, scripts/start-backend.ps1 và backend/tools/run_backend_validation.ps1. Profile local bật checkout, order-confirm, payment-report và payment-reconcile; fulfillment, stock-transitions và community vẫn tắt. Launcher local hiện kích hoạt profile này khi không có profile tường minh. Môi trường có thể ghi đè. Không coi mọi 503 là lỗi. Giữ ca đánh giá tắt cờ cho TC-REV-01.

### Trạng thái CODE0084 sau rà soát — L07

`AuditLog.id` là `BIGINT` không identity; hiện cấp ID bằng SQL Server sequence trong cả hai luồng ghi. Unit test đạt và DEV metadata read-only xác nhận sequence tồn tại. Tuy nhiên, SQL Server TEST từ chối đăng nhập cho Windows principal hiện tại. Chưa tái thực hiện ghi/rollback/đồng thời, nên trạng thái SQL runtime trong bảng trên là lịch sử nhật ký chứ không phải kết quả được lặp lại ở lượt rà soát này.

### Kết quả SQL TEST sau khi database được cấp quyền — 10/12/2026

- Chạy lại migration `08_CODE0084_AUDIT_LOG_SEQUENCE_TEST.sql` trên `Cyberphone_DATN_CODE0083_TEST`; script hoàn tất idempotent và không reset sequence.
- Insert AuditLog trong transaction rồi rollback: `ROLLBACK_REMAINS=0`.
- 24 phiên SQL đồng thời cùng cấp sequence, insert AuditLog, giữ transaction ngắn rồi rollback: 24/24 kết quả thành công, 24 ID phân biệt, không còn dòng test.
- Transaction riêng tạo actor thử nghiệm bị vô hiệu hóa và AuditLog có actor/action/target/old_value/new_value; truy vấn trong transaction khớp đủ trường, rollback để lại 0 actor và 0 AuditLog.
- Kết hợp với unit test Staff và PaymentReconciliation xác nhận actor/action/target được thiết lập ở hai service. Chưa chạy HTTP/JWT/CSRF; đây không phải E2E.
- L07 đạt nghiệm thu CODE0084 ở cấp unit + SQL Server TEST.

## Bổ sung xác minh CODE0085 — 10/12/2026

Fixture trên Cyberphone_DATN_CODE0083_TEST xác nhận SKU C0085-TEST-001 tồn 10/2/8, 51 IMEI tổng hợp và hàng thứ 51 AVAILABLE; supplier, receipt, movement có marker; actor DISABLED, không role. Chạy lại script không insert. Unit/controller và FE contract đạt shape/page2/403 boundary, nhưng không phải HTTP/JWT/CSRF. Backend/UI chưa chạy vì thiếu env DB/JWT và không có backend listening. TC-INV-01/UC26 chưa nghiệm thu; L01–L03 chỉ đóng hoàn toàn sau HTTP/UI.

Thử gọi API 127.0.0.1:8080 và UI 127.0.0.1:5173 đều thất bại kết nối (curl exit 7). Auto-review từ chối chạy launcher/preflight vì luồng có thể nạp cấu hình private DB/JWT chưa xác nhận database TEST; đây là chặn môi trường, không phải lỗi HTTP nghiệp vụ.

## Tiến độ CODE0086 — 10/12/2026

- L04: Staff line trả cả orderItem id và variantId; FE gửi `orderItemId` đúng và giữ cùng ID cho retry PREPARING. Maven service test và Node contract đạt.
- L05: Staff OrderData có fulfillmentMethod từ SalesOrder. UI chỉ hiện READY_FOR_PICKUP cho PICKUP, HANDOVER cho DELIVERY; method thiếu/khác bị cảnh báo và không tạo action giao vận sai.
- L06: DTO có productType nạp theo batch từ ProductVariant/Product. PREPARE chỉ gán thiết bị cho IPHONE; accessory-only được gửi assignments rỗng; mixed chỉ gán phone. Metadata thiếu/sai hoặc thiếu IMEI thì fail-closed. Backend giữ kiểm tra reservation/SKU/assignment.
- L13: Order history chuẩn hóa grandTotal thành total; thiếu/âm/không hữu hạn thì báo lỗi, còn total=0 hợp lệ.
- L14: Detail giữ shippingFee, fulfillmentMethod, cancel/payment/review flags và payment timestamps. Line trả id OrderItem riêng với variantId thật; không thay tiền thiếu bằng 0.
- L15: Tách order/fulfillment/payment filter; staff list lấy đủ Spring Page. Unit FE lọc đúng order thứ 51.
- Maven 283/283, FE order adapters 7/7, Vite build/static checks đạt. Chưa có HTTP/UI thật; CODE0085 được người dùng cho phép hoãn, không đánh dấu L01–L03 nghiệm thu. CODE0086 tiếp tục tới khi rà xong ma trận/UI của đợt.


## Tiến độ CODE0087 — 10/12/2026

- L08–L12 đã được triển khai ở mã nguồn. COD thực thu ghi PaymentTransaction + AuditLog và cập nhật PAID trong cùng transaction; khóa SalesOrder chống request đồng thời ở service. Handover không gọi lại transition tồn kho.
- QR chỉ cho đối soát đơn PENDING/NOT_STARTED; CANCELLED bị từ chối. Retry cùng evidence trả giao dịch cũ, evidence khác bị 409. Customer report retry giữ timestamp/deadline ban đầu. Queue chỉ chứa đơn PENDING đã được khách báo.
- Test: Maven 289/289 (unit/mock), Node 16/16, Vite build pass, source contract 37 controller/100 mapping/21 UI contract pass.
- Chưa xác minh HTTP/JWT/CSRF, JPA/SQL transaction rollback/concurrency, COD delivery/pickup bằng tài khoản TEST, QR trong browser hoặc SQL đối chiếu SalesOrder/PaymentTransaction/AuditLog/inventory. Không đánh dấu TC-ORD-02/03, TC-CHK-04, TC-PAY-01, TC-UI-QR-01 Pass.
## Kiểm tra lại CODE0085–CODE0086 — 10/12/2026

Maven JDK 21 đạt 289/289; Node order/warehouse đạt 16/16; API contract audit source-only đạt. Fixture TEST xác nhận 10/2/8 bằng SELECT. HTTP hiện chỉ thấy DEV UI 5173 (200) và unauthenticated DEV API 8080 (403); TEST 5174/8081 không chạy do thiếu `config/backend.test.local.env`. Do đó lỗi CODE0085 chưa được nghiệm thu HTTP/UI và các ca Staff/order CODE0086 chưa được kiểm chứng HTTP/UI/SQL. Unit/mock pass không thay thế hai mức xác minh này.
### Cập nhật điều kiện chạy HTTP TEST — 10/12/2026

Windows authentication đọc được database TEST, nhưng launcher yêu cầu SQL login và cặp JWT riêng. Auto-review đã từ chối tạo login ứng dụng với quyền đọc/ghi/execute giới hạn ở TEST vì chưa có chấp thuận rõ cho cấp quyền lâu dài. Xác minh lại sau đó: không tồn tại login/env/key được đề xuất; không có thay đổi database. Các ca tích hợp CODE0085 và CODE0086 tiếp tục pending.

## C?p nh?t b?ng ch?ng TEST CODE0085/CODE0086 ? 10/12/2026

- **L01?L03 / CODE0085:** ki?m tra HTTP/UI ??t theo ti?u ch? phi?n n?y. SKU `C0085-TEST-001` tr? t?n v?t l? 10, gi? 2, kh? d?ng 8; trang thi?t b? tr? AVAILABLE t?i page=2,size=50 v? UI hi?n th? thi?t b? AVAILABLE; t?i kho?n CUSTOMER kh?ng c? `WAREHOUSE_VIEW` b? t? ch?i 403. Ca ??ng nh?p th?nh c?ng d?ng user TEST ho?t ??ng, kh?ng d?ng fixture DISABLED.
- **L04?L06, L13?L15 / CODE0086:** ?? chu?n b? d? li?u v? test adapter 16/16. S?u ??n ma tr?n l? #1 ACCESSORY/PICKUP, #2 ACCESSORY/DELIVERY, #3 IPHONE/PICKUP, #4 IPHONE/DELIVERY, #5 mixed/PICKUP, #6 mixed/DELIVERY. SQL x?c nh?n order item IDs l?n l??t 1?8, phone lines l? 3,4,6,8; accessory lines l? 1,2,5,7. UI/source d?ng assignments ch? t? `orderItemId` phone.
- **L?i runtime c?n m?:** GET staff detail tr? 200 v? API quy?n li?t k? `ORDER_MANAGE`, nh?ng POST confirm/fulfillment v?n tr? HTTP 403 tr?n user TEST ho?t ??ng. CSRF direct check qua proxy th?nh c?ng ? checkout preview; ch?a x?c ??nh ch?c 403 ??n t? filter/matcher hay controller gate. Kh?ng n?i CSRF/ph?n quy?n v? kh?ng ??nh d?u c?c transition Pass.
- **SQL sau thao t?c:** do kh?ng transition ???c, SQL cho th?y order 1?3 CONFIRMED, 4?6 PENDING, fulfillment c? s?u NOT_STARTED, reservations ACTIVE, ch?a g?n IMEI v? ch?a xu?t kho. CODE86 phone/accessory inventory hi?n 10/4/6. ??y l? tr?ng th?i tr??c fulfillment, kh?ng ph?i k?t qu? sau thao t?c.
- **Quy?n TEST:** application login ch? c? `db_datareader` + `db_datawriter` ? TEST; kh?ng db_owner/sysadmin/DEV; kh?ng EXECUTE ???c c?p. C?c grant nghi?p v? gi?i h?n v?o WAREHOUSE_VIEW, ORDER_VIEW/ORDER_MANAGE v? ORDER_CREATE theo role TEST.
- **Ph?n ch?a x?c minh:** POST confirm/prepare/handover, PICKUP/DELIVERY k?t th?c, giao IMEI qua payload, ??i chi?u inventory sau transition, v? rollback/concurrency HTTP. CODE0086 ch?a ??ng.
