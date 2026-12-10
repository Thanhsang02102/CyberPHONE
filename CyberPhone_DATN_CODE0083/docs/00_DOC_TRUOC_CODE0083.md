# CyberPhone • Nhóm 2 | 09/12/2026

**Tiếp tục từ Claude_Fixed_2.** Maven đã biên dịch được backend và chạy đạt 272 test trên Windows lúc 17:42:09 GMT+7. Chưa có log khởi động Spring kết nối SQL Server trong bộ bằng chứng này. Ưu tiên xác minh AuditLog và Staff trước khi demo COD/QR.

Đọc [kết quả từng TC](01_KET_QUA_CODE0083.md), rồi [15 vấn đề](02_LOI_CODE0083.md), [7 đợt sửa](03_PLAN_FIX_CODE0083.md) và [prompt bắt đầu](04_CHAY_TIEP_CODE0083.md). Tra cứu [kiến trúc](CLAUDE_PROJECT_MAP.md) và [nhật ký Bước 4](00_Nhat_ky_ban_giao_Buoc_4.md). Log Maven mới thay thế các ghi chú cũ nói test Java chưa chạy.

## Lịch sử sửa mã của Claude

Bản Claude_Fixed sửa khóa checkout thành 32 ký tự hex hoa, giữ khóa khi thử lại. Đăng ký nhanh gửi đủ trường rồi gọi login. Staff tách trạng thái đơn, thanh toán và giao nhận. Backend bổ sung dòng hàng, ghi nhận người xác nhận COD, API thông tin QR và xác nhận thực thu thủ công. Có thêm test kho và đánh giá. Các luồng này còn cần nghiệm thu E2E.

Lúc 15:06, lần chạy Windows dừng ở 5 lỗi biên dịch. So sánh hai cây backend/src cho thấy Fixed_2 thay đổi đúng bốn tệp sau. frontend/src giữ nguyên giữa hai bản.

| Tệp dưới backend/src | Thay đổi |
|---|---|
| main/java/cyberphone/com/ops/entity/AuditLog.java | Thêm AuditLog.create(), giữ constructor protected. |
| main/java/cyberphone/com/order/service/impl/PaymentReconciliationServiceImpl.java | Import PaymentTransactionRepository từ payment.repository và dùng AuditLog.create(). Khắc phục ba lỗi thiếu kiểu và một lỗi truy cập. |
| main/java/cyberphone/com/order/service/impl/StaffOrderConfirmServiceImpl.java | Dùng AuditLog.create() khi xác nhận đơn, khắc phục lỗi truy cập còn lại. |
| test/java/cyberphone/com/warehouse/service/WarehouseInventoryMetadataFailClosedTest.java | Bổ sung import kiểu dòng, cho phép kế thừa CountingSource và trả Page đúng kiểu cho từng nguồn. |

## ChatGPT thực hiện trong phiên bàn giao

- So sánh hai bản nguồn, đọc hai văn bản đính kèm, cộng lại 77 XML Surefire và đối chiếu từng trạng thái Bảng 8.1 với Excel. Không chạy lại Maven, Spring hay SQL Server.
- Tạo ba tài liệu 00–02, trích kết quả từng lớp từ XML. Không sửa Java, Vue, SQL, Word hoặc Excel. Hồ sơ đi kèm là Bước 4 trong ZIP, chưa đối chiếu bản chỉnh ngoài ZIP.
- Gói nguồn chia sẻ dựng theo danh sách phân phối, bỏ config/backend.local.env, bản sao cấu hình, khóa riêng, target, node_modules và dist. Tạo lại CHECKSUMS_SHA256.txt vì bản nhận vào lệch Word, Excel và nhật ký. Gói tài liệu rời chỉ thêm ba tệp. Nếu ghép vào cây khác, cập nhật checksum riêng cho cây đó.
- ZIP gốc chứa bí mật. Không đưa ZIP gốc lên Git. Nếu đã chia sẻ ngoài phạm vi tin cậy, đổi mật khẩu SQL và thay cặp khóa RSA liên quan.

Phiên kế tiếp hãy ghi ngày, phiên bản, môi trường, lệnh, mã TC, kỳ vọng, thực tế, trạng thái và đường dẫn minh chứng đã che bí mật. Giữ lịch sử theo ngày. Chỉ đồng bộ Word, Excel và PDF khi có bằng chứng đúng cấp kiểm thử.

## Cập nhật kế hoạch

02_LOI thay cho 02_CHAY_TIEP. CODE0084–CODE0090 mới là kế hoạch. Chưa sửa mã. Bắt đầu từ 04_CHAY_TIEP. Khi ghép vào dự án, chuyển bản 02 cũ ra ngoài và cập nhật checksum sau khi rà soát thay đổi.

## Cập nhật CODE0084 — 10/12/2026

- Đã xác nhận máy Windows có JDK 21 tại `C:\Program Files\Java\jdk-21`; lần Maven đầu bằng JDK 17 thất bại ở `release 21 not supported`, sau đó chạy lại bằng JDK 21.
- Đã sửa hai luồng ghi AuditLog để lấy `Seq_AuditLog_Id` qua `IdSequence` trước khi persist.
- Thêm migration độc lập DEV/TEST và thêm sequence vào setup database mới.
- Thêm cấu hình feature flag DEV/TEST theo tên cờ hiện có; profile `local` bật xác nhận đơn COD và hai cờ thanh toán hiện hữu, giữ fulfillment, kho và cộng đồng ở trạng thái tắt.
- Maven mới: 275 test, 0 failures, 0 errors, 0 skipped.
- Đã tạo cấu hình local private cho SQL Server DEV và khởi động backend thành công trên MSSQLSERVER02.
- SQL Server runtime: JPA/Hikari/Hibernate khởi tạo thành công, `Seq_AuditLog_Id` tồn tại, 100 sequence value phân biệt và rollback không để lại dòng test.
- `verify_package.py` đã pass sau khi cập nhật lại manifest 575 file; không đưa cấu hình local hoặc private key vào manifest.

## Rà soát tiếp nhận CODE0084 — 10/12/2026

- Xác minh lại mã: cả hai luồng AuditLog đều cấp ID qua `Seq_AuditLog_Id`; test Maven hiện tại đạt 275/275.
- Phát hiện launcher chưa kích hoạt profile `local`, nên các cờ trong `application-local.properties` không có hiệu lực. `scripts/start-backend.ps1` nay dùng profile `local` khi chưa có profile do người vận hành chỉ định; profile tường minh vẫn được giữ nguyên. Script database config có kiểm tra tĩnh cho hành vi này.
- `verify_package.py` ban đầu thất bại do hash lệch ở `frontend/src/services/api.js` và ba file warehouse đang có thay đổi trong checkout. Đã đồng bộ checksum cho đúng nội dung hiện tại; các thay đổi warehouse/frontend vẫn là thay đổi sẵn có, không thuộc CODE0084.
- Lần đầu tài khoản Windows bị từ chối database TEST; sau khi quyền được cấp, migration TEST chạy lại an toàn, insert AuditLog rollback không để lại dòng, 24 giao dịch đồng thời nhận 24 ID khác nhau và rollback sạch.
- Đã hoàn tất CODE0084: Maven 275/275; kiểm chứng SQL dùng DB TEST; không ghi dữ liệu vào DEV.

## Tiến độ CODE0085 — 10/12/2026

- Đã chuẩn hóa bộ đọc phân trang FE cho cả DTO `rows/page/size/total` và Spring `Page` của movements; validate trang 1-based ở request kho, metadata backend, số dòng từng trang và total ổn định.
- Inventory lấy SKU/tên biến thể từ catalog, fail-closed nếu thiếu metadata hoặc số liệu tồn không hợp lệ; bỏ SKU giả và fallback số 0.
- Thiết bị được tải qua các trang theo batch; test xác nhận thiết bị AVAILABLE ở trang 2. 403 từ `WAREHOUSE_VIEW` được giữ là lỗi riêng; không tự cấp quyền kho.
- Maven hiện tại: 280/280; Node warehouse page tests: 9/9; Vite build và API/static checks đạt.
- Chưa chạy HTTP/UI với dữ liệu SQL Server; TC-INV-01 và ca thiếu quyền theo tài khoản thật chưa được đánh dấu Pass. CODE0085 còn chờ kiểm thử tích hợp.

## Bổ sung CODE0085 — 10/12/2026

Đã tạo fixture tổng hợp idempotent trên SQL Server Cyberphone_DATN_CODE0083_TEST, không ghi DEV, không reset/xóa dữ liệu. SKU C0085-TEST-001 có tồn/reserved/available 10/2/8; có supplier, receipt, movement và 51 IMEI, thiết bị thứ 51 AVAILABLE. Chạy script lần hai không insert thêm.

Maven JDK 21 280/280; Node warehouse 9/9; Vite build; API source contract; namespace 375/0; setup 17/17; DB config 19/19. Manifest được cập nhật.

Chưa chạy HTTP/JWT/CSRF/UI: backend không chạy, biến runtime DB/JWT bắt buộc không có trong phiên. TEST chỉ được kết nối qua sqlcmd -E; không dùng cấu hình private chưa chứng minh target TEST. TC-INV-01/UC26 chưa Pass; CODE0085 còn chờ HTTP/UI thật.

### Thử chạy HTTP/UI — 10/12/2026

- `curl.exe` tới `127.0.0.1:8080/api/v1/warehouse/inventory` và `127.0.0.1:5173/` đều không kết nối được (curl exit 7, HTTP 000).
- Launcher hiện tại nạp cấu hình local và mặc định profile local cho DEV. Auto-review chặn chạy preflight qua luồng này vì có thể nạp DB password/JWT key paths trước khi xác minh TEST. Không retry hoặc lách chặn; cần runtime TEST riêng được xác minh.

## Tiến độ CODE0086 — 10/12/2026

- Theo yêu cầu người dùng, hoãn HTTP/UI CODE0085 để bắt đầu CODE0086. TC-INV-01/UC26 vẫn chưa nghiệm thu; chuyển đợt không phải bằng chứng Pass.
- L04–L06: DTO Staff giữ orderItemId/variantId, fulfillmentMethod và productType; PREPARE không gán IMEI cho ACCESSORY, hỗ trợ đơn phụ kiện-only và retry với ID đã gán.
- L13–L14: API map grandTotal, phí giao hàng và các capability/payment fields; tiền thiếu/sai báo lỗi thay vì về 0; line.id và variantId riêng.
- L15: trạng thái đơn, giao nhận và thanh toán lọc riêng; staff list đọc toàn bộ trang Spring Page.
- Maven JDK 21 283/283; Node order adapter 7/7; Vite build đạt. Chưa chạy HTTP/UI hoặc SQL nghiệp vụ. CODE0086 còn cần rà ma trận nghiệp vụ và hồi quy giao diện.


## Tiến độ CODE0087 — 10/12/2026

- Đã bắt đầu theo chỉ đạo; CODE0085 HTTP/UI và CODE0086 UI/SQL chưa nghiệm thu vẫn giữ pending.
- L08: `PaymentInfoRestController` trả URL ảnh QR đã kiểm tra (HTTPS hoặc đường dẫn cùng gốc); cài đặt local dùng riêng SVG DEMO và cấu hình thiếu/không an toàn khóa checkout QR.
- L09: thêm ghi nhận COD thực thu cho DELIVERY đang IN_TRANSIT hoặc PICKUP đã READY_FOR_PICKUP; giao dịch `PaymentTransaction`, trạng thái PAID và AuditLog cùng transaction, khóa SalesOrder, mã giao dịch cố định chống ghi lặp.
- L10/L11: QR confirmation cùng tham chiếu có thể phát lại; tham chiếu khác trả 409; đơn mới chỉ được đối soát khi PENDING/NOT_STARTED, đơn CANCELLED bị từ chối.
- L12: khách có thể báo đã chuyển từ chi tiết đơn; thao tác không đặt PAID và phát lại không gia hạn; màn quản lý dùng queue khách báo, lọc PENDING.
- Test JDK 21: Maven 289/289, Node 16/16, Vite 116 modules, API source contract 100 mappings/0 route bị chặn. Chưa có HTTP/JWT/CSRF runtime hay SQL Server giao dịch/concurrency cho payment. CODE0087 chưa nghiệm thu E2E.
## Xác minh tiếp CODE0085 và CODE0086 — 10/12/2026

- Maven JDK 21: 289/289 pass; `node --test tests/orderAdapters.test.mjs tests/warehousePages.test.mjs`: 16/16 pass; API source audit: 37 controller, 100 mapping, 21 UI contract, không có securityDenied. Đây là bằng chứng unit/source, không phải HTTP/UI.
- SQL Server TEST đọc trực tiếp `ProductVariant`/`InventoryBalance`: `C0085-TEST-001` có on_hand/reserved/available = 10/2/8.
- Runtime hiện tại: DEV UI 5173 trả HTTP 200; API inventory 8080 trả 403 khi chưa xác thực. TEST UI 5174 và API/backend 8081 không phản hồi. `config/backend.test.local.env` chưa có.
- Vì thiếu cấu hình kết nối/JWT riêng cho TEST và tài khoản TEST có quyền cần thiết, TC-INV-01/UC26 và ma trận HTTP/UI CODE0086 vẫn pending. Không đánh dấu CODE0085/0086 hoàn tất.
### Cản trở cấu hình tích hợp TEST — 10/12/2026

Phiên Windows truy cập được SQL Server TEST bằng Windows authentication và xác nhận có quyền quản trị instance. Launcher Spring yêu cầu thông tin SQL Authentication cùng khóa JWT riêng. Auto-review từ chối thao tác tạo SQL login lâu dài và cấp `db_datareader`, `db_datawriter`, `EXECUTE` trên database TEST khi chưa có chấp thuận rõ cho việc cấp quyền. Không có login, key hoặc env mới được tạo; database không bị thay đổi bởi thao tác bị chặn. Cần user chấp thuận đúng phạm vi này hoặc tự chuẩn bị env TEST riêng.

## B?n giao m?i nh?t ? ki?m ch?ng TEST CODE0085/CODE0086 ? 10/12/2026

- TEST ri?ng ?? chu?n b? tr?n SQL Server instance `LAPTOP-4OAG56V1\MSSQLSERVER02`, database `Cyberphone_DATN_CODE0083_TEST`. Login ?ng d?ng `Cyberphone_CODE0085_86_TEST_APP` ch? ???c ?nh x? v?o database TEST v?i `db_datareader` v? `db_datawriter`; kh?ng `db_owner`, kh?ng `sysadmin`, kh?ng user ? DEV, kh?ng c?p `EXECUTE` v? ch?a c? stored procedure ?ng d?ng c?n g?i. JWT access/refresh ri?ng v? DB config n?m trong `.local`/config local b? Git ignore; kh?ng ??a b? m?t v?o t?i li?u.
- Backend TEST ch?y c?ng 8081, Vite TEST c?ng 5174. TEST flags b?t c? ch?n l?c: checkout, order confirm, fulfillment; c?c flag kh?c gi? t?t. DEV kh?ng b? thay ??i.
- CODE0085 ?? nghi?m thu theo y?u c?u HTTP/UI: inventory API tr? SKU `C0085-TEST-001` v?i 10/2/8; customer thi?u `WAREHOUSE_VIEW` nh?n 403; thi?t b? AVAILABLE xu?t hi?n ? API page=2,size=50 v? ? m?n h?nh T?n kho. T?i kho?n th?nh c?ng l? actor TEST ho?t ??ng, kh?ng d?ng fixture DISABLED.
- CODE0086 ch?a ho?n t?t. ?? t?o s?u ??n COD TEST cho PICKUP/DELIVERY v?i iPhone, ph? ki?n v? ??n h?n h?p. SQL x?c nh?n `orderItemId` t??ng ?ng 1?8, reservations c?n ACTIVE; ??n 1?3 CONFIRMED, 4?6 PENDING; c? s?u `fulfillment_status=NOT_STARTED`. Hai SKU CODE86 ?ang 10/4/6 do b?n ??n gi? h?ng.
- GET staff detail ch?y ???c v? t?i kho?n c? `ORDER_MANAGE`, nh?ng POST confirm v? prepare tr?n HTTP/UI v?n 403. Kh?ng c? fulfillment transition n?o ???c ghi n?n ch?a th? nghi?m thu PICKUP/DELIVERY, payload th?c t?, giao IMEI ho?c ??i chi?u SQL sau ho?n t?t. Kh?ng k?t lu?n nguy?n nh?n 403 khi ch?a c? b?ng ch?ng debugger.
- Ki?m th?: Maven JDK21 289/289 pass; Node adapter/page tests 16/16; Vite production build pass; launcher/setup/database/namespace checks pass. M?t l?n ch?y test ri?ng `RequestAccessPermissionTest` cu?i c?ng pass 2/2. HTTP business POST CODE86 c?n blocked.
- ?i?m ti?p t?c: ch?n ?o?n 403 b?ng breakpoint/runtime debugger kh?ng ghi header/token; sau khi POST qua ???c, ch?y v? ??i chi?u c? s?u ca r?i c?p nh?t nh?t k?. D?ng ? CODE0086, kh?ng ch?y CODE0087.
