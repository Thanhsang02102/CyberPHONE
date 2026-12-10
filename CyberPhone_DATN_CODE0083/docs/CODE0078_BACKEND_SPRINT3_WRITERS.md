# CODE0078 — Backend Sprint 3: 5 API trước đây trả HTTP 503

**Ngày 21/11/2026 · Đồ án cao đẳng · Trạng thái: SOURCE CANDIDATE, NO RELEASE**

## 1. Phạm vi

Nền: mã nguồn `ACTIVE_CODE_CANDIDATE_0076/CyberPhone_DATN` của FULL HANDOFF CODE0077, KHÔNG làm lại từ đầu. Người dùng đồng ý làm CODE0078 bổ sung 5 API thiếu. Điều đó cho phép AI viết **candidate**, không thay thế phê duyệt G3/G4, kiểm thử SQL, hoặc review PR của nhóm.

| # | HTTP | Java controller → service | Nghiệp vụ (mã nguồn) | Gate |
|---|---|---|---|---|
| 37 | POST `/api/v1/pos/orders` | `S3PosPendingRestController` → `S3PosOrderService` | POS **cash-only**: kiểm tồn khả dụng, giá lấy từ DB, khóa SKU/balance/device, tạo SalesOrder + OrderItem + movement + PaymentTransaction, idempotent requestKey | `pos-writes-enabled:false` |
| 45 | POST `/api/v1/warehouse/orders/{orderId}/assign-imei` | `S3WarehouseG3PendingRestController` → `S3WarehouseTransitionService.assignImeis` | Chỉ đơn CONFIRMED, chỉ iPhone có ACTIVE reservation & mỗi dòng quantity=1, IMEI IN_STOCK đúng SKU; chuyển RESERVED, không trừ tồn lần thứ hai | `stock-transitions-enabled:false` |
| 50 | POST `/api/v1/warehouse/receipts/{id}/confirm` | cùng controller → `.confirm` | DRAFT có dòng hợp lệ; iPhone đủ số IMEI đang RECEIVING, accessory không IMEI; tăng on_hand, ghi InventoryMovement; chuyển CONFIRMED | cùng cờ stock |
| 52 | PUT `/api/v1/warehouse/receipts/{id}/items/{itemId}/imeis` | cùng controller → `.bindImeis` | Chỉ phiếu DRAFT và dòng iPhone; kiểm số IMEI 15 chữ số không trùng, tạo DeviceUnit RECEIVING + StockReceiptDevice DRAFT; PUT trùng giữ nguyên; PUT `[]` gỡ IMEI nháp để chỉnh/hủy | cùng cờ stock |
| 53 | POST `/api/v1/warehouse/receipts/{id}/void` | cùng controller → `.voidConfirmed` | Chỉ CONFIRMED, cần lý do 10–500 ký tự và ADMIN/MANAGER; kiểm đủ tồn khả dụng, thiết bị còn IN_STOCK/chưa có đơn; đảo stock, ghi movement âm, VOIDED | cùng cờ stock |

**Quan trọng:** 5 API có xử lý source mới không đồng nghĩa chạy HTTP được. Mặc định 503 do cờ OFF là hành vi an toàn có chủ đích, không còn là placeholder chưa được viết.

## 2. API request mẫu (không có secret)

- #37 `POST /api/v1/pos/orders`:
```json
{"requestKey":"AABBCCDDEEFF1122","customerName":"Khách tại quầy","cashReceived":12000000,"cashAccepted":true,"lines":[{"variantId":10,"quantity":1,"deviceUnitIds":[500]}]}
```
Với phụ kiện: `deviceUnitIds: []`. Giá trị và tổng tiền từ DB, không nhận tổng tiền do client tự tính. `cashAccepted: true` là xác nhận của nhân viên đã trực tiếp nhận tiền, không phải xác thực chuyển khoản ngân hàng. API không hỗ trợ QR trong CODE0078.
- #45 `POST /api/v1/warehouse/orders/400/assign-imei`:
```json
{"items":[{"orderItemId":401,"deviceUnitId":500}]}
```
- #50 `POST /api/v1/warehouse/receipts/100/confirm` (không cần body).
- #52 `PUT /api/v1/warehouse/receipts/100/items/101/imeis`:
```json
{"imeis":["123456789012345","123456789012346"]}
```
`{"imeis":[]}` chỉ gỡ liên kết đang DRAFT. Cần thực hiện trước khi `cancel-draft` hoặc `replaceItems` nếu đã có liên kết IMEI.
- #53 `POST /api/v1/warehouse/receipts/100/void`:
```json
{"reason":"Nhập kho nhầm mã phiếu, được quản lý phê duyệt"}
```

Tất cả 5 API: Spring Security CSRF cho HTTP ghi + Bearer token; controller RBAC theo vai trò hiện hành. Các ví dụ giả định có bản ghi hợp lệ, không phải seed mặc định.

## 3. SQL & migration

- DB mới DEV/TEST: `00_SETUP_ALL_DEV.sql`, `00_SETUP_ALL_TEST.sql` có thêm 3 SQL sequence:
  - `dbo.Seq_DeviceUnit_Id`
  - `dbo.Seq_StockReceiptDevice_Id`
  - `dbo.Seq_PaymentTransaction_Id`
- DB hiện hữu: chạy migration bổ sung theo đúng DB sau khi **backup** và rà soát: `07_CODE0078_STOCK_POS_SEQUENCES_DEV.sql` (DEV), `07_CODE0078_STOCK_POS_SEQUENCES_TEST.sql` (TEST). Script giữ nguyên dữ liệu và không reset sequence đang tồn tại. Với DB cũ vẫn phải chạy migration 04/05/06 chưa từng áp dụng trước đó; tránh chạy đè một DB đang sử dụng.
- **InventoryBalance:** mã nguồn Sprint2 tạo SKU mới chưa tạo dòng tồn kho. CODE0078 sẽ tạo dòng `InventoryBalance(variant_id, on_hand=0, reserved=0)` trong cùng transaction khi **xác nhận receipt đầu tiên**; nếu 2 transaction cùng thêm dòng, PK ngăn ghi trùng và transaction lỗi phải rollback/thử lại. POS và gán IMEI vẫn từ chối nếu thiếu dòng tồn; nhóm cần đối chiếu tồn thực tế trước khi thử.

## 4. Luồng test thực tế bắt buộc (chưa chạy)

1. Maven `clean test`, `package`, Spring Boot startup/JPA validate trên SQL Server test. Các test Mockito/MockMvc bổ sung nếu có dependency thật.
2. SQL Server migration 07 trên TEST có dữ liệu và DB mới, kiểm tra FK, UNIQUE IMEI, UNIQUE eventKey, UNIQUE requestKey, ID sequences không trùng.
3. DRAFT receipt → items → PUT IMEIs → confirm → stock on_hand tăng → void → stock giảm. PUT trùng trả kết quả giống, confirm trùng/void trùng trả conflict. Test lỗi lượng/IMEI sai, số bị trùng, phiếu sai trạng thái, concurrency.
4. Cố tình gán IMEI cho đơn để kiểm tra void **không thành công**; gán IMEI không làm thay đổi on_hand/reserved; POS bán 1 iPhone thì giảm on_hand 1, ghi payment cash và sự kiện. Cố gắng mua IMEI đã RESERVED hoặc SOLD phải bị chặn.
5. Kiểm thử quyền Customer/SALES/WAREHOUSE/ADMIN/MANAGER, 401/403/CSRF, không để API POST/PUT public. Thử refresh/restart, chạy request đồng thời và transaction rollback khi có lỗi bất kỳ.
6. Sau khi các kiểm thử trên đã được nhóm xem xét và phê duyệt mới cân nhắc bật từng cờ trên môi trường **TEST**. Trên môi trường DEV/nhóm, mặc định tiếp tục OFF; không chèn secret hoặc cờ bật vào ZIP.

## 5. Evidence & giới hạn

| Hạng mục | Kết quả hiện tại |
|---|---|
| Java 21 compile toàn bộ main source bằng **stub không phải Spring runtime** | PASS_OBSERVED (log) |
| 41 fake-JPA/pure checks CODE0078 | PASS_OBSERVED 41/41; fake EntityManager không rollback / không SQL |
| Static CODE0078 API/migration/security checks | PASS_OBSERVED 57/57 |
| Frontend kế thừa Node tests | PASS_OBSERVED 106/106 |
| Frontend static source guard / SFC | PASS_OBSERVED 47 files / 23 Vue checks |
| Database / Windows setup static audit | PASS_OBSERVED 16/16 + 15/15 |
| CODE0077 static status script | FAIL_EXPECTED vì script cũ cố ý yêu cầu 5 controller chứa placeholder SERVICE_UNAVAILABLE; **không sửa lịch sử** |
| npm ci --offline | BLOCKED: thiếu cached `vue-router` |
| Maven thật, npm ci online/Vite build, SQL Server thật, HTTP/E2E, multi-threaded txn | NOT_RUN/BLOCKED |
| Nhóm review G3/G4, PR reviewer Trí, UAT | PENDING |

**Quyết định:** `CODE0078 = FIVE_API_SOURCE_CANDIDATE_CREATED / NO_RUNTIME_VERIFICATION`. Không tuyên bố Sprint 1-3 đã đạt nghiệm thu hoàn toàn.

## 6. Các file chính mới/sửa

- `warehouse/service/S3WarehouseTransitionService.java`, `warehouse/service/S3InventoryWritePolicy.java`, `warehouse/restController/S3WarehouseG3PendingRestController.java`.
- `order/service/S3PosOrderService.java`, `order/restController/S3PosPendingRestController.java`.
- `common/service/S2IdSequence.java` thêm 3 enum/sequence.
- Entity constructor `DeviceUnit`, `StockReceiptDevice`, `PaymentTransaction`, `InventoryBalance` đổi `protected` → `public` để service có thể tạo entity; không đổi mapping/column.
- 2 setup SQL DEV/TEST; 2 migration SQL mới; `tests/code0078/Code0078WriterProbe.java`, `tests/code0078/verify_code0078_source.py`.
- Không thay đổi Vue frontend ở CODE0078; kế thừa CODE0076.

### Ghi chú để nhóm tránh hiểu sai

- CODE0077 cũ là **lịch sử**, kiểm tra script của CODE0077 được giữ nguyên, nên fail trên source mới là điều dự kiến.
- POS cash được ghi nhận theo khai báo nhân viên đã nhận tiền, không phải đối soát ngân hàng. Với QR cần luồng đối soát thực riêng.
- Chưa có logic mở cờ tự động. Mọi write vẫn mặc định chặn 503 cho đến khi nhóm có SQL/HTTP evidence và xác nhận nghiệp vụ.
- Không dùng stub của gói handoff để chạy server thật; Maven phải resolve dependency Spring/Hibernate thật.
