# CODE0074 — Backend Sprint 3 (phần 1/2)

## Mục tiêu và trạng thái

- **11/25 source mappings** theo danh mục API #31–55; **14 API còn chờ**. Đây không phải 11 API HTTP đã nghiệm thu.
- 4 Discount (B06): #32 `POST /api/v1/discounts/validate`; #33 `GET /api/v1/management/discounts`; #34 `POST /api/v1/management/discounts`; #35 `PATCH /api/v1/management/discounts/{id}`.
- Checkout preview (B07): #31 `POST /api/v1/checkout/preview` — chỉ đọc cart snapshot, **không tạo đơn, không khóa tồn, không tính phí vận chuyển, không tính voucher; không coi là số tiền thanh toán**.
- Staff order (B07): #38 `GET /api/v1/staff/orders` và #39 `GET /api/v1/staff/orders/{id}` — xem danh sách/đơn hàng cho ADMIN, MANAGER, SALES; không đổi trạng thái.
- Warehouse read (B09/B10): #41 `GET /api/v1/warehouse/devices`, #43 `GET /api/v1/warehouse/inventory`, #46 `GET /api/v1/warehouse/receipts`, #54 `GET /api/v1/warehouse/suppliers` — phân trang 1-based `page=1&size=20`, giới hạn size=1..50; ADMIN/MANAGER/WAREHOUSE.

## Ví dụ body DEV (không dùng giá trị giá/tồn do client nhập cho Checkout)

`POST /api/v1/discounts/validate` (Authorization: Bearer ACCESS_TOKEN; token CSRF theo Spring):

```json
{"code":"SAVE20","merchandiseAmount":100000.00}
```

`POST /api/v1/management/discounts` (ADMIN/MANAGER):

```json
{
 "code":"SAVE20","name":"Giảm giá học sinh","discountType":"PERCENT",
 "discountValue":20.00,"maxDiscount":50000.00,"minMerchandiseAmount":100000.00,
 "usageLimit":100,"startAt":"2026-11-01T00:00:00","endAt":"2026-12-31T23:59:59","status":"ACTIVE"
}
```

`PATCH /api/v1/management/discounts/{id}` nhận **các thuộc tính cần sửa**, ví dụ `{ "status": "INACTIVE" }`; code không được đổi. `usageCount` không được điều khiển bởi API quản trị. Các giá trị null trong PATCH được hiểu là giữ giá trị cũ.

**Cảnh báo:** Discount Validate chỉ tính theo snapshot hiện tại; không chiếm lượt sử dụng và không bảo đảm giá/voucher sẽ còn hợp lệ tại Checkout. Cần kiểm tra lại trong cùng transaction của đơn hàng.

## Cấu hình/migration SQL

- Database fresh: `00_SETUP_ALL_DEV.sql` tạo `dbo.Seq_Discount_Id` cùng các bảng.
- DB DEV đã có: sau khi **BACKUP** chạy `database/sqlserver/05_CODE0074_DISCOUNT_SEQUENCE_MIGRATION_DEV.sql`; migration kiểm tra DB và bảng, chỉ tạo sequence khi thiếu, không xóa dữ liệu.
- DB TEST: `05_CODE0074_DISCOUNT_SEQUENCE_MIGRATION_TEST.sql`; không chạy nhầm lên DEV.
- Không đổi tên cột Entity, không sửa source lịch sử CODE0073, không tạo password/key trong ZIP.

## Security và chức năng chưa mở

- Mọi REST endpoint mới kiểm tra JWT RS256/phiên và role hiện tại qua `S2RequestAccess`; Warehouse kiểm tra vai trò lần nữa tại source composition.
- Spring Security CSRF đang bật; `permitAll` của các route mới là **để controller tự xử lý authentication**, không phải cho phép truy cập ẩn danh.
- `POST /api/v1/orders`, `POST /api/v1/pos/orders`, `POST /api/v1/staff/orders/{id}/confirm`, Cart PUT/DELETE và mọi Warehouse writer tiếp tục deny. G3 Warehouse vẫn `PENDING_NOT_APPROVED`; G4 `NO-GO`.
- API chi tiết chưa ký BR/UC/AC/TC, 8 OPS OPEN, Sprint6 UAT PENDING. Trí reviewer bắt buộc; nhóm sẽ review/approval/SQL integration/UAT sau.

## Bằng chứng được phép kết luận

- JDK21 + framework **test-only stubs** compile main: có bằng chứng log, **không phải Maven thật**.
- JDK21 native policy Discount: 21/21; Service với fake repository: 18/18; Warehouse read fake source: 15/15.
- 3/3 compiled mutations bị test phát hiện (các lệnh mutation cố tình exit nonzero; đây là thành công của bộ test).
- Sprint2 source guard: 22/22, 30/30 API source; frontend 102 Node test PASS, 23 static Vue PASS.
- Maven/JUnit runtime dependency thật, Spring Boot ApplicationContext, SQL Server, HTTP E2E: **NOT_RUN trong môi trường bàn giao**.

## Tiếp theo: CODE0075

- Hoàn thành các API còn lại theo ma trận `CODE0074_SPRINT3_API_STATUS.csv`.
- Ưu tiên các GET còn thiếu và Order/POS nghiệp vụ có đủ contract. Checkout order writer / Warehouse atomic writer chỉ mở khi có thẩm định giao dịch, G3/đặc tả được phê duyệt.
- Ưu tiên `mvn clean test`, Spring Boot/SQL Server TEST trên Windows; kết quả có log mới được ghi PASS.
