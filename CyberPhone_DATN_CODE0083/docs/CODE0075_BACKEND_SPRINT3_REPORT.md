# CODE0075 — Backend Sprint 3, phần 2 (CyberPhone DATN V3.6)

**Ngày:** 2026-11-21 · **Phạm vi:** đồ án tốt nghiệp cao đẳng; ưu tiên đúng, dễ chạy, an toàn dữ liệu.  
**Quyết định:** Người dùng đã phê duyệt AI tiếp tục viết CODE0075 sau khi rà soát CODE0072–0074. Điều này là **APPROVED: candidate implementation**; KHÔNG thay thế G3 Warehouse, review PR của nhóm, nghiệm thu SQL hoặc G4 release.

## Kế thừa

- CODE0072 Backend Sprint 2: 30/30 endpoint mapping có trong source. 22/22 kiểm tra cấu trúc PASS; Spring/SQL/HTTP chưa được chạy chứng minh.
- CODE0073 Frontend Sprint 2: các luồng Auth/Profile/Role/Catalog kết nối qua axios candidate; có Node tests, chưa Vite build/E2E.
- CODE0074 Backend Sprint 3 phần 1: #31–35, #38–39, #41, #43, #46, #54 = 11/25 nguồn REST; discount và Warehouse-read fake checks PASS; 14 API chưa có controller lúc CODE0074.

## Thực hiện CODE0075

| Nhóm | API # | Mã nguồn mới | Trạng thái thực chất |
|---|---|---|---|
| Warehouse đọc chi tiết/lịch sử | 42, 44, 48 | `S3WarehouseDetailReadService`, `S3WarehouseDetailReadRestController` | **CODE_CANDIDATE**, có repository/DTO/phân trang, chưa chạy SQL/HTTP |
| Warehouse nháp/NCC | 47, 49, 51, 55 | `S3WarehouseDraftService`, `S3WarehouseDraftRestController`, JPA repo, 3 ID sequences | **FLAG_OFF**; xử lý transaction candidate và kiểm tra input, không mở khi chưa duyệt G3 + SQL |
| Đặt hàng khách | 36 | `S3CheckoutSubmitRestController` sử dụng `CheckoutWireJsonDecoder` + `CheckoutProgrammaticTransactionSupervisor` | **FLAG_OFF** do không có bằng chứng idempotency/transaction thật |
| Xác nhận đơn nhân viên | 40 | `S3StaffOrderConfirmService`, `S3StaffOrderConfirmRestController`, `SalesOrderRepository.findTopById` khóa pessimistic | **FLAG_OFF**, chưa thử chạy đồng thời/SQL |
| POS | 37 | `S3PosPendingRestController` | **NOT_IMPLEMENTED** — cố ý trả HTTP 503 |
| Gán IMEI / hoàn tất nhập kho / liên kết IMEI / void phiếu | 45, 50, 52, 53 | `S3WarehouseG3PendingRestController` | **NOT_IMPLEMENTED** — cố ý trả HTTP 503 |

Các mapping mới có `S2RequestAccess` hiện hành và CSRF ở SecurityFilterChain. Giữ nguyên `.anyRequest().denyAll()`. Controller hiện diện **không** chứng minh nghiệp vụ được hoàn tất; riêng 5 mục cuối là stub chặn chủ đích, không được đếm là endpoint làm xong.

Các flag đều **false mặc định** trong code, chỉ bật sau kiểm thử và phê duyệt:

```properties
cyberphone.sprint3.warehouse-writes-enabled=false
cyberphone.sprint3.checkout-writes-enabled=false
cyberphone.sprint3.order-confirm-enabled=false
```

### Database và cấu trúc

- `database/sqlserver/00_SETUP_ALL_DEV.sql` và `00_SETUP_ALL_TEST.sql`: thêm `Seq_Supplier_Id`, `Seq_StockReceipt_Id`, `Seq_StockReceiptItem_Id` cho DB trống.
- `06_CODE0075_WAREHOUSE_DRAFT_SEQUENCES_DEV.sql` và `_TEST.sql`: bổ sung sequences không xóa dữ liệu, chỉ khi thiếu và sau MAX ID thực tế. **Chưa chạy trên SQL Server.**
- `S2IdSequence.Table` bổ sung 3 loại sequence, không dựng SQL từ giá trị client.
- `StockReceiptRepository.findTopById`: sử dụng JPA `@Lock(PESSIMISTIC_WRITE)` theo mã nguồn. Chưa chứng minh mapping thực thi đúng trên SQL Server.

### Lỗ hổng còn lại

1. #37, #45, #50, #52, #53 thiếu tác vụ ghi thực tế. Cần design transaction và trạng thái hàng/IMEI an toàn, quyền G3 và phép thử integration trước khi viết/mở.
2. #36, #40, #47, #49, #51, #55 có source nhưng chưa kích hoạt; chỉ mở cờ sau khi test transaction, privilege và dữ liệu.
3. Build Maven thật, chạy Spring + SQL Server và HTTP E2E **NOT_RUN**. Java21 compile bằng **thư viện test-only giả lập** không thay được Maven/JPA.

**Không báo Sprint 3 backend 100% hoàn tất.** Đạt tiến độ source candidate, chưa đạt DoD runtime. Việc này bám nguyên tắc `READ_FIRST_CLAIM_SECOND` của MasterPrompt v2.0.
