# 04 · Prompt tiếp tục CyberPhone

## Trạng thái hiện tại — nghiệm thu CODE0085 và CODE0086 — 10/12/2026

Theo yêu cầu mới nhất, quay lại hoàn tất kiểm chứng CODE0085 rồi CODE0086 trước khi tiếp tục CODE0087. Maven JDK 21 289/289 và Node order/warehouse 16/16 đã pass; fixture TEST là 10/2/8. Chưa có `config/backend.test.local.env`, tài khoản TEST hoặc listener 8081; vì vậy chưa thể xác minh HTTP/UI. Tạo cấu hình TEST local theo `docs/CONFIGURATION.md`, không dùng secret DEV; sau đó chạy TC-INV-01/UC26 với WAREHOUSE_VIEW và ma trận Staff PICKUP/DELIVERY × IPHONE/ACCESSORY/mixed, đối chiếu SQL. Giữ trạng thái pending đến khi có bằng chứng thực tế.

Phiên Windows có SQL Server quyền cao nhưng thao tác tạo SQL login ứng dụng riêng (chỉ quyền đọc/ghi/execute trên TEST) và lưu thông tin local bị auto-review chặn khi chưa được user chấp thuận rõ. Không tự lách. Chờ user chấp thuận thao tác cấp quyền TEST này hoặc người vận hành tự tạo env/khóa TEST.

## Chỉ đạo CODE0087 đã hoãn — 10/12/2026

Người dùng yêu cầu chuyển qua CODE0087. L08–L12 đã có code và unit/build, nhưng đợt chưa nghiệm thu HTTP/SQL. Giữ CODE0085 HTTP/UI và CODE0086 UI/SQL ở pending, không tự đánh dấu Pass. Chỉ làm tiếp CODE0087: kiểm tra thay đổi thanh toán, bổ sung test retry evidence mismatch, COD pickup/delivery, đơn CANCELLED, report lặp; chạy đúng DB TEST đã xác minh với quyền CUSTOMER và PAYMENT_MANAGE, có CSRF; đối chiếu SalesOrder, PaymentTransaction, AuditLog, InventoryMovement/tồn và rollback/concurrency. Không chuyển tiền thật; dùng QR demo. Giữ các cờ ghi mặc định an toàn, không mở production. Ghi bằng chứng, cập nhật nhật ký và checksum. Nếu HTTP/SQL không thể chạy, ghi rõ lỗi môi trường và dừng ở CODE0087; chưa chuyển CODE0088.

### Kết quả code hiện có

Maven JDK 21: 289/289; Node 16/16; Vite build 116 modules; API source contract 37 controller, 100 mapping, không có route bị chặn. Source changes nằm trong nhật ký CODE0087. Đây chưa phải bằng chứng HTTP/SQL.

---


## Chỉ đạo hiện tại — CODE0086 — 10/12/2026

Người dùng đã yêu cầu hoãn HTTP/UI của CODE0085 và chuyển sang CODE0086. Đây là hoãn kiểm thử, không phải nghiệm thu: TC-INV-01/UC26 vẫn pending. Tiếp tục phạm vi L04–L06, L13–L15 trong docs/02_LOI_CODE0083.md và đợt 3 trong docs/03_PLAN_FIX_CODE0083.md. Giữ mọi thay đổi CODE0084/0085; không sửa COD/QR thuộc CODE0087. Rà ma trận PICKUP/DELIVERY × IPHONE/ACCESSORY/mixed, so sánh total/shipping giữa history/detail/staff, kiểm trang 51, rồi cập nhật bằng chứng thật. Nếu còn thiếu tiêu chí thì tiếp tục CODE0086; không tự chuyển CODE0087.

## Bổ sung trạng thái phiên — 10/12/2026

Fixture đã có trong Cyberphone_DATN_CODE0083_TEST. SQL xác nhận SKU C0085-TEST-001 tồn 10/2/8 và thiết bị AVAILABLE thứ 51. Maven 280/280, Node 9/9, Vite build, API/static checks và manifest đạt.

HTTP/JWT/CSRF/UI chưa chạy vì thiếu biến môi trường runtime DB/JWT và backend không chạy. Không dùng cấu hình local chưa xác minh để tránh nhắm nhầm DEV. CODE0085 chưa đủ điều kiện chuyển tiếp.

Lần thử gần nhất: API 8080 và UI 5173 đều không kết nối (curl exit 7). Auto-review chặn luồng launcher/preflight có thể nạp cấu hình private trước khi xác minh DB TEST. Chỉ tiếp tục khi có runtime TEST an toàn được nạp rõ ràng; không dùng launcher local mặc định cho DEV.

### Prompt tiếp tục CODE0085 sau khi đã có fixture

Tiếp tục duy nhất CODE0085; không sửa/reset fixture, không chuyển CODE0086. Cấu hình runtime tách biệt đã xác minh rõ trỏ Cyberphone_DATN_CODE0083_TEST, JWT key test và tài khoản TEST có/không có WAREHOUSE_VIEW; không in secret. Chạy backend an toàn, gọi GET inventory/suppliers/receipts/devices/movements và kiểm tra UI Kho: SKU C0085-TEST-001 10/2/8, movement, supplier/receipt, thiết bị AVAILABLE thứ 51 tại page=2,size=50, và 403 hiển thị riêng với tài khoản thiếu quyền. Không cấp quyền rộng hoặc chạy ghi nghiệp vụ. Ghi evidence HTTP/UI; chỉ cập nhật trạng thái L01–L03/TC-INV-01/UC26 theo bằng chứng và dừng CODE0085.
## Trạng thái mới nhất — tiếp tục nghiệm thu CODE0085/CODE0086

Chưa chuyển sang đợt tiếp theo. Unit/source pass (Maven 289/289, Node 16/16), fixture TEST tồn 10/2/8, nhưng HTTP/UI TEST chưa chạy vì thiếu `config/backend.test.local.env`, tài khoản TEST và backend 8081. Tiếp tục cấu hình local TEST theo `docs/CONFIGURATION.md`; không dùng secret DEV. Khi runtime sẵn sàng, nghiệm thu CODE0085 (UC26, TC-INV-01, quyền WAREHOUSE_VIEW, trang thiết bị thứ hai) rồi CODE0086 (PICKUP/DELIVERY × IPHONE/ACCESSORY/mixed, kiểm tra không trừ kho hai lần). Chỉ cập nhật trạng thái Pass khi có bằng chứng HTTP/UI/SQL.

## Prompt ti?p t?c ? ho?n t?t CODE0086 (c?p nh?t 10/12/2026)

Ti?p t?c duy nh?t CODE0086 trong repository CyberPhone. CODE0085 ?? ??t ki?m tra HTTP/UI ???c y?u c?u: `C0085-TEST-001` t?n 10/2/8, thi?t b? AVAILABLE API page=2 v? UI, user thi?u WAREHOUSE_VIEW nh?n 403. TEST backend ch?y 8081, Vite 5174; DB `Cyberphone_DATN_CODE0083_TEST`; local config/keys n?m trong Git ignored. Kh?ng ??c/in secret.

CODE0086 c?n blocked: GET staff detail ???c, user TEST c? ORDER_MANAGE nh?ng POST confirm/fulfillment tr? 403. S?u ??n TEST ?? t?n t?i (#1 ACCESSORY/PICKUP, #2 ACCESSORY/DELIVERY, #3 IPHONE/PICKUP, #4 IPHONE/DELIVERY, #5 mixed/PICKUP, #6 mixed/DELIVERY); item IDs 1?8 ?? ??i chi?u SQL. Tr?ng th?i hi?n t?i: #1?3 CONFIRMED, #4?6 PENDING, m?i fulfillment NOT_STARTED, reservations ACTIVE, ch?a g?n phone IMEI. Kh?ng x?a/reset c?c ??n hay fixture.

D?ng debugger IDE ho?c probe runtime ?? redact ?? x?c ??nh 403 ? Spring Security filter/matcher hay RequestAccess. Gi? JWT, CSRF, RBAC; kh?ng c?p quy?n r?ng, kh?ng d?ng actor DISABLED. S?a root cause c? test h?i quy. Sau ?? ch?y t?ng ca PICKUP/DELIVERY ? IPHONE/ACCESSORY/mixed, ki?m payload `orderItemId`, k?t th?c giao/nh?n, so SQL `SalesOrder`, `OrderItem`, `DeviceUnit`, `InventoryBalance`, `InventoryMovement`, AuditLog v? rollback/kh?ng tr? kho hai l?n. Ch?y l?i Maven, Node, Vite v? static/package checks. Ghi tr?ng th?i t?ng ca; ch? ??ng CODE0086 khi ?? HTTP/UI/SQL. D?ng sau CODE0086, kh?ng chuy?n CODE0087.
