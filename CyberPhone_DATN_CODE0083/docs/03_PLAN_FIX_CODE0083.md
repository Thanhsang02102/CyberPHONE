# 03 · Kế hoạch sửa CyberPhone | CODE0084–CODE0090

[Danh sách lỗi](02_LOI_CODE0083.md) · [Prompt khởi động](04_CHAY_TIEP_CODE0083.md)

CODE0083 là mốc gốc. Bảy mã sau là phiên bản dự kiến, chưa triển khai. Mỗi đợt một mã. Không đổi tên package, database, biến môi trường hoặc thay hàng loạt chuỗi CODE0083. Không gộp với nhánh refactor CODE0083.5.

| Đợt | Phiên bản | Phạm vi | Trạng thái |
|---|---|---|---|
| 1 | CODE0084 | Nền tảng DEV và AuditLog | Hoàn tất; unit và SQL TEST transaction/concurrency đạt |
| 2 | CODE0085 | Kho, phân trang và IMEI | Người dùng yêu cầu hoãn HTTP/UI; TC-INV-01/UC26 vẫn chưa nghiệm thu |
| 3 | CODE0086 | Staff và dữ liệu đơn hàng | Đang thực hiện; unit/build đạt, còn rà soát và hồi quy |
| 4 | CODE0087 | Thực thu COD và đối soát QR | Đã triển khai mã/unit/build; nghiệm thu HTTP/SQL còn pending |
| 5 | CODE0088 | Rà soát giao diện và thông báo | Chưa bắt đầu |
| 6 | CODE0089 | Kiểm thử hồi quy tự động | Chưa bắt đầu |
| 7 | CODE0090 | Nghiệm thu E2E và bàn giao | Chưa bắt đầu |

Lưu mốc trước khi sửa, xem thay đổi của thành viên khác, chỉ chỉnh tệp liên quan. Viết test hồi quy ngay khi sửa từng lỗi. Đợt 6 kiểm tra chéo. Đợt 7 nghiệm thu. Nếu thiếu môi trường, ghi Bị chặn kèm lệnh và nguyên nhân, làm tiếp phần độc lập trong đợt. Không tuyên bố hoàn tất khi thiếu kiểm chứng bắt buộc.

## Đợt 1 · CODE0084 · Nền tảng DEV và AuditLog

**Phạm vi** — L07. Bắt đầu từ Claude_Fixed_2.

**Công việc** — Đối chiếu DDL với DB đang dùng, cấu hình Hibernate và cơ chế cấp ID của dự án. Xác minh profile khi chạy launcher. Ghi bảng cờ theo use case, tách cấu hình DEV khỏi mặc định. Nếu cần sequence, chuẩn bị migration tương thích DB đã có dữ liệu và hướng dẫn khôi phục riêng. Sửa cả hai nơi ghi log.

**Điều kiện nghiệm thu** — Kiểm Save/flush thành công, đúng actor, action, target, ID duy nhất, rollback khi lỗi. Chạy song song hai đơn khác nhau. Nếu chưa có SQL, giữ trạng thái chờ xác minh ghi DB.

**Khi gặp lỗi** — Không reset DB. Nếu migration lỗi, dừng ghi, giữ dữ liệu và quay lại phiên bản ứng dụng tương thích.

**Bàn giao** — Ghi vào docs/00_Nhat_ky_ban_giao_Buoc_4.md dưới mục CODE0084. Kèm danh sách file, log, ID lỗi, kết quả và điểm dừng.

**Tiến độ 10/12/2026** —
- Đã hoàn thành đổi mã cấp ID cho xác nhận đơn và đối soát thanh toán.
- Đã chuẩn bị sequence mới cho setup và migration DEV/TEST.
- Đã thống nhất cờ local DEV: checkout và xác nhận đơn COD đều opt-in; fulfillment và kho giữ tắt; đánh giá giữ tắt; QR báo cáo/đối soát hiện hữu giữ opt-in trong profile local.
- Maven JDK 21: 275/275 pass.
- Backend đã khởi động thật trên MSSQLSERVER02 và JPA validation pass.
- Sequence DB tồn tại; 100 cấp phát khác nhau; rollback insert không để lại dữ liệu.
- Kiểm thử HTTP/JWT/CSRF nghiệp vụ vẫn thuộc các đợt sau hoặc cần kịch bản UAT.

### Rà soát tiếp nhận 10/12/2026

- Đã sửa launcher local để kích hoạt profile `local` theo mặc định, chỉ khi operator chưa đặt `SPRING_PROFILES_ACTIVE`; giữ nguyên lựa chọn profile tường minh.
- Đã thêm assertion vào `verify_database_config.py` cho điều kiện kích hoạt profile.
- Maven hiện tại đạt 275/275. Các kiểm tra tĩnh đều đạt ngoài manifest lúc đầu; checksum đã được sửa theo nội dung hiện tại của checkout.
- Chưa tái xác minh rollback/đồng thời trên SQL Server TEST do quyền đăng nhập bị từ chối. Chưa đóng điều kiện nghiệm thu SQL ở L07.

### Kết quả cuối CODE0084 — 10/12/2026

- SQL TEST đã truy cập được sau khi môi trường được cấp quyền. Migration chạy lại an toàn.
- Transaction insert/rollback để lại 0 dòng; 24 giao dịch đồng thời cấp 24 ID khác nhau và rollback sạch.
- Maven 275/275; toàn bộ script tĩnh và package manifest đạt.
- CODE0084 hoàn tất. CODE0085 vẫn là đợt tiếp theo, không triển khai trong phiên này.

## Đợt 2 · CODE0085 · Kho, phân trang và IMEI

**Phạm vi** — L01, L02, L03. Dùng kết quả đã xác minh của CODE0084.

**Công việc** — Lập mẫu phản hồi inventory, suppliers, receipts, devices và movements. Chuẩn hóa tại adapter, phân biệt trang kho bắt đầu từ 1 và API Spring bắt đầu từ 0 theo controller. Bổ sung SKU, xử lý trang sau, lỗi quyền và dữ liệu rỗng.

**Điều kiện nghiệm thu** — UC26 và TC-INV-01 hiển thị 10/2/8. Mở đủ tab không lỗi filter/reduce. Thiết bị trang 2 tìm được. Kiểm thiếu quyền trả lỗi rõ. Chưa kết luận TC-WH-03 HTTP từ unit.

**Khi gặp lỗi** — Giữ adapter cũ cho endpoint chưa chuyển. Hoàn tác adapter và view cùng nhau.

**Bàn giao** — Ghi vào docs/00_Nhat_ky_ban_giao_Buoc_4.md dưới mục CODE0085. Kèm danh sách file, log, ID lỗi, kết quả và điểm dừng.

**Tiến độ CODE0085 — 10/12/2026** —
- API kho trả `rows/page/size/total`; movements dùng Spring `Page` và được chuẩn hóa riêng tại FE.
- FE xác thực metadata và số dòng, đọc hết trang theo batch tối đa 4 yêu cầu, phát lỗi khi tổng đổi hoặc hợp đồng sai.
- Inventory DTO/adapter bổ sung SKU và tên biến thể từ ProductVariant; giá trị thiếu/sai fail-closed, không sinh SKU giả hoặc ép số về 0.
- Thiết bị dùng chung bộ tải nhiều trang; 403 không bị biến thành hết hàng. Gate `WAREHOUSE_VIEW` được giữ nguyên, không tự cấp thêm quyền.
- Unit, Node test và build đạt; chưa chạy HTTP/JWT/CSRF/UI với DB có dữ liệu. Không đánh dấu TC-INV-01/UC26 Pass từ unit.
- Tiếp tục CODE0085 bằng kiểm thử HTTP/UI với user có/không có `WAREHOUSE_VIEW`, tồn 10/2/8, movements, suppliers, receipts và device AVAILABLE ở trang 2. Không chuyển CODE0086 trước các kiểm tra đó.

## Đợt 3 · CODE0086 · Staff và dữ liệu đơn hàng

**Phạm vi** — L04, L05, L06, L13, L14, L15. Dùng kết quả đã xác minh của CODE0085.

**Công việc** — Dựa trên schema thiết bị đợt 2. Bổ sung method và loại sản phẩm vào DTO, cập nhật constructor, mapper và fixture. Giữ ID dòng, tách bộ lọc. Đồng bộ Summary, Detail, phí giao hàng và cờ thao tác khách hàng. Chuyển dữ liệu cờ sang đợt 4.

**Điều kiện nghiệm thu** — Kiểm TC-UI-STAFF-01 và TC-WH-05. Chạy ma trận PICKUP/DELIVERY × điện thoại/phụ kiện/hỗn hợp. So sánh giá giữa lịch sử, chi tiết và Staff. Không trừ kho hai lần.

**Khi gặp lỗi** — Hoàn tác đồng bộ DTO, adapter và view. Không tự đảo giao dịch tồn kho đã commit.

**Bàn giao** — Ghi vào docs/00_Nhat_ky_ban_giao_Buoc_4.md dưới mục CODE0086. Kèm danh sách file, log, ID lỗi, kết quả và điểm dừng.

### Tiến độ CODE0086 — 10/12/2026

- Theo chỉ đạo trực tiếp, hoãn HTTP/UI CODE0085 và bắt đầu CODE0086. Đây không phải xác nhận TC-INV-01/UC26 đạt; các trạng thái đó giữ nguyên chưa nghiệm thu.
- L04: giữ OrderItem.id trong payload Staff; line DTO giữ id và variantId riêng.
- L05: thêm fulfillmentMethod vào Staff DTO; action giao nhận chỉ được tạo khi method là PICKUP hoặc DELIVERY.
- L06: đọc productType từ catalog theo lô; FE chỉ gán IMEI cho IPHONE. Thiếu metadata thì 503/hiển thị lỗi, không tự đoán.
- L13/L14: map grandTotal sang total, giữ phí/cờ/payment evidence; tiền thiếu hoặc sai làm adapter báo lỗi thay vì hiển thị 0; line id và variantId được tách đúng.
- L15: tách bộ lọc order/fulfillment/payment, nạp toàn bộ trang Spring Page thay vì chỉ trang đầu 50.
- Maven 283/283, order adapter Node 7/7, build Vite đạt. Tiếp tục đối chiếu giao diện và regression theo ma trận PICKUP/DELIVERY × IPHONE/ACCESSORY/mixed; CODE0086 chưa đóng nếu thiếu các kiểm tra còn lại.

## Đợt 4 · CODE0087 · Thực thu COD và đối soát QR

**Phạm vi** — L08, L09, L10, L11, L12. Dùng kết quả đã xác minh của CODE0086.

**Công việc** — Dựa trên AuditLog và Staff. Chốt nghiệp vụ thu COD, trạng thái hợp lệ, hợp đồng gọi lại, QR tĩnh hay theo đơn và vai trò được phép. Khóa đơn trước khi kiểm tra trạng thái. Nối ảnh, nút báo chuyển và queue theo SRS. Giữ xác thực, quyền và CSRF.

**Điều kiện nghiệm thu** — Kiểm TC-ORD-02, TC-ORD-03, TC-CHK-04, TC-PAY-01, TC-UI-QR-01 và ca bổ sung. Thử hủy tranh chấp với xác nhận, gọi lặp, sai tham chiếu, sai quyền. Đối chiếu SalesOrder, PaymentTransaction, AuditLog và tồn kho.

**Khi gặp lỗi** — Tắt cờ ghi liên quan trên DEV khi có sai lệch. Giữ bằng chứng, không xóa giao dịch để chạy lại.

**Bàn giao** — Ghi vào docs/00_Nhat_ky_ban_giao_Buoc_4.md dưới mục CODE0087. Kèm danh sách file, log, ID lỗi, kết quả và điểm dừng.

## Đợt 5 · CODE0088 · Rà soát giao diện và thông báo

**Phạm vi** — L01–L06, L08, L11–L15. Dùng kết quả đã xác minh của CODE0087.

**Công việc** — Kiểm lại các sửa đổi đợt 2–4 trên màn hình thật. Rà trạng thái tải, trống, 403, 409, 503, nút bị khóa khi đang gửi và sau timeout. Kiểm bộ lọc trên 50 đơn, số tiền và QR demo. Đợt này chỉ xử lý phần hiển thị còn tồn tại.

**Điều kiện nghiệm thu** — Chụp trước/sau tại cùng mã đơn. Đổi vai trò khách, Staff, kho và quản lý. Kiểm trên màn hình 1440px. Không có thao tác sai quyền, tiền thiếu không bị biến thành 0.

**Khi gặp lỗi** — Hoàn tác thay đổi view độc lập, giữ kiểm soát tại server.

**Bàn giao** — Ghi vào docs/00_Nhat_ky_ban_giao_Buoc_4.md dưới mục CODE0088. Kèm danh sách file, log, ID lỗi, kết quả và điểm dừng.

## Đợt 6 · CODE0089 · Kiểm thử hồi quy tự động

**Phạm vi** — L01–L15. Dùng kết quả đã xác minh của CODE0088.

**Công việc** — Tập hợp test đã thêm mỗi đợt. Viết fixture đúng Envelope, rows, content và DTO. Kiểm cả dữ liệu thiếu/sai, hai yêu cầu đồng thời, rollback, đăng ký 201 rồi login và retry checkout cùng khóa. Tách unit, mock HTTP và tích hợp SQL.

**Điều kiện nghiệm thu** — Chạy Maven, build Vite, kiểm API và script Python. So kết quả với mốc 272, giải thích số tăng giảm và skipped. Gắn từng L01–L15 với test hoặc kịch bản thủ công. Không sửa kỳ vọng chỉ để xanh.

**Khi gặp lỗi** — Nếu có hồi quy, xác định thay đổi gây lỗi và trả về đợt tương ứng. Giữ log thất bại.

**Bàn giao** — Ghi vào docs/00_Nhat_ky_ban_giao_Buoc_4.md dưới mục CODE0089. Kèm danh sách file, log, ID lỗi, kết quả và điểm dừng.

## Đợt 7 · CODE0090 · Nghiệm thu E2E và bàn giao

**Phạm vi** — L01–L15 và 41 TC. Dùng kết quả đã xác minh của CODE0089.

**Công việc** — Chạy trên SQL Server DEV/TEST thật. Thực hiện đăng ký, giỏ, checkout, COD, QR, gán IMEI, giao hàng, nhận tại quầy, hủy và đối chiếu kho. Chạy lại 41 TC theo Excel kể cả ca cũ. Ghi kết quả riêng từng lần.

**Điều kiện nghiệm thu** — Có ảnh UI, request/response và SQL cùng mã đơn cho các luồng chính. Đối chiếu 41 TC với 16 dòng trích và TC-UAT-01. Chỉ chốt hồ sơ khi có đủ bằng chứng theo phạm vi. Cập nhật nhật ký và checksum cuối.

**Khi gặp lỗi** — Giữ bản trước, báo cáo ca chưa đạt hoặc bị chặn. Không thay thế hồ sơ nộp nếu chưa được giao.

**Bàn giao** — Ghi vào docs/00_Nhat_ky_ban_giao_Buoc_4.md dưới mục CODE0090. Kèm danh sách file, log, ID lỗi, kết quả và điểm dừng.

## Lệnh tham khảo tại gốc dự án trong PowerShell

    mvn -f backend/pom.xml clean test
    npm --prefix frontend ci
    npm --prefix frontend run build
    node tests/audit_api_contracts.mjs
    python tests/verify_namespace.py
    python tests/verify_setup_contract.py
    python tests/verify_database_config.py
    python tests/verify_package.py

npm ci cài lại node_modules theo lockfile. Chỉ chạy khi cần chuẩn bị thư viện. Kiểm tra hash lệch trước khi cập nhật manifest, không băm tệp bí mật. Chạy backend và frontend ở hai terminal riêng sau khi kiểm tra DB, profile và cờ.

    .\backend\run-backend.ps1

    npm --prefix frontend run dev

## Mẫu ghi nhận từng lần

| Phiên bản | ID lỗi/TC | Môi trường, ngày giờ | Lệnh hoặc bước | Kỳ vọng | Thực tế | Trạng thái | Bằng chứng |
|---|---|---|---|---|---|---|---|
| | | | | | | | |

Phân biệt Đạt, Không đạt, Bị chặn và Chưa chạy. Ghi cấp kiểm thử. Che token, cookie, khóa, mật khẩu và thông tin cá nhân. Dùng dữ liệu demo, không chuyển tiền thật.

### Cập nhật CODE0085 — 10/12/2026

- Fixture SQL TEST an toàn, chạy lặp không thêm dòng: SKU C0085-TEST-001 = 10/2/8, 51 IMEI với AVAILABLE ở trang 2, supplier/receipt/movement tổng hợp. Không ghi DEV.
- Maven JDK 21 280/280, Node 9/9, build Vite, API/static checks; manifest đã được cập nhật và xác minh.
- Chưa nghiệm thu TC-INV-01/UC26: không có biến môi trường DB/JWT trong phiên để khởi chạy ứng dụng; thiếu HTTP/JWT/CSRF/UI thật. CODE0085 còn mở; tiếp tục đúng CODE0085.
- Đã thử cổng API 8080 và UI 5173; cả hai chưa có dịch vụ lắng nghe. Auto-review chặn chạy launcher có thể nạp config private chưa xác nhận target TEST; cần runtime TEST tách biệt trước khi tiếp tục.


### Tiến độ CODE0087 — 10/12/2026

- Đã xử lý L08–L12 trong source: QR image URL có kiểm tra an toàn và demo local; COD capture theo trạng thái handover; QR confirmation có replay có điều kiện; CANCELLED bị từ chối; báo chuyển khoản và queue đã nối vào UI. Cờ ghi không bật thêm cho môi trường chung.
- JDK 21 Maven 289/289; Node 16/16; Vite build; API contract 100 mappings pass.
- CODE0087 chưa đóng: còn cần chạy HTTP với PAYMENT_MANAGE/CUSTOMER và TEST, CSRF/403, DB SQL Server xác minh rollback và concurrency, đối chiếu transaction/audit/order, ma trận COD pickup/delivery + QR cancel/replay. Tiếp tục CODE0087, chưa chuyển CODE0088. CODE0085/86 integration pending vẫn giữ nguyên.
### Cập nhật nghiệm thu CODE0085/CODE0086 — 10/12/2026

- CODE0085: code/unit và fixture SQL TEST 10/2/8 đã xác minh; HTTP/UI, quyền WAREHOUSE_VIEW và UC26 còn pending.
- CODE0086: adapter/unit và build hiện có; ma trận PICKUP/DELIVERY × IPHONE/ACCESSORY/mixed cùng đối chiếu SQL chưa chạy HTTP/UI, còn pending.
- Hồi quy hiện tại: Maven JDK 21 289/289; Node order/warehouse 16/16; source API audit pass. Runtime TEST chưa khởi động vì thiếu env riêng và tài khoản TEST.
- Điều kiện đóng hai đợt: cấu hình TEST local hợp lệ, tài khoản thử nghiệm phù hợp, chạy HTTP và UI trên TEST, lưu bằng chứng từng ca; không lấy DEV 403 hoặc unit test làm kết quả tích hợp.
### Chặn runtime TEST — 10/12/2026

Để chạy backend cần SQL Authentication và JWT TEST riêng. Tạo application principal với `db_datareader`, `db_datawriter`, `EXECUTE` chỉ trong `Cyberphone_DATN_CODE0083_TEST` bị auto-review từ chối khi chưa có chấp thuận tường minh. Tiếp tục sau khi được chấp thuận tạo principal/cấu hình local, hoặc khi người vận hành tự tạo `config/backend.test.local.env` cùng khóa TEST. Không dùng account/secret DEV.

## K?t qu? ki?m ch?ng CODE0085/CODE0086 ? 10/12/2026

### CODE0085

??t c?c ti?u ch? HTTP/UI ?? ???c y?u c?u: t?n `10/2/8` cho `C0085-TEST-001`, thi?t b? AVAILABLE ? API page 2 v? tr?n UI T?n kho, ki?m tra user thi?u `WAREHOUSE_VIEW` nh?n 403. CODE0085 ho?n th?nh trong ph?m vi nghi?m thu TEST c?a phi?n n?y.

### CODE0086

Ch?a ho?n t?t. D? li?u g?m s?u ??n COD theo ma tr?n PICKUP/DELIVERY ? IPHONE/ACCESSORY/mixed; orderItemId v? lo?i d?ng ?? ???c ??i chi?u SQL. Tuy nhi?n POST confirm/fulfillment v?n 403 d? user TEST c? `ORDER_MANAGE`; ch?a th? ch?y c?c transition ?? ki?m tr?ng th?i cu?i, payload th?c g?i hay thay ??i t?n/IMEI sau thao t?c. Kh?ng chuy?n sang CODE0087.

Maven 289/289, Node 16/16, Vite build v? static setup/database/namespace checks ??t. C?n debugger runtime kh?ng ghi token/header ?? ph?n lo?i 403, s?a ??ng root cause, sau ?? ch?y ?? ma tr?n v? SQL h?u ki?m. Login DB TEST ch? db_datareader/db_datawriter; kh?ng c?p th?m quy?n n?u ch?a ch?ng minh c?n.
