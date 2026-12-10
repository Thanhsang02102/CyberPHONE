# CyberPhone CODE0083 — Hồ sơ bàn giao mã nguồn

**Nguồn** `CyberPhone_DATN_CODE0083(1).zip` · **Snapshot** trước refactor · **Thư mục gốc ZIP** `CyberPhone_DATN_CODE0083/`.
**SHA-256 ZIP** `b3c4504e76703ed651936df41c02be794bc9c715a4cc4622564bb9ed977e3434`.
**Phạm vi** 283 file Java chạy ứng dụng, 37 file frontend source, 71 file test Java, cùng SQL/cấu hình/tài liệu và probe.
Hồ sơ đọc độc lập để đưa sang chat hoặc AI agent khác. Các đường dẫn tính từ gốc dự án trong ZIP. Dependency đã cài, đầu ra build, cache/IDE và cấu hình riêng được lược khỏi mục lục mã. Nội dung mô tả source tại thời điểm bàn giao.
## Đọc nhanh

- Mục 1–3 trình bày kiến trúc, luồng nghiệp vụ, dữ liệu và mức xác minh.
- Mục 4 có đường dẫn HTTP, quyền và công tắc tính năng theo nguồn.
- Mục 5–8 tra theo file Java/Vue, SQL, tài nguyên, test và tài liệu đi kèm.
## 1. Kiến trúc và đường dẫn để tiếp tục làm việc

CyberPhone là ứng dụng bán lẻ iPhone và phụ kiện, gồm cửa hàng trực tuyến và giao diện quản lý. Tác nhân trong mã gồm khách hàng, nhân viên bán hàng, kho, quản lý và quản trị viên. Nghiệp vụ ở backend bao gồm cả POS, đối soát, giao nhận và trả hàng. Mức tích hợp của từng luồng nằm ở các mục bên dưới.

| Thư mục | Nội dung sử dụng khi tiếp tục |
|---|---|
| `frontend/src` | Vue 3 SPA. `main.js` khôi phục phiên trước khi mount, `router.js` áp điều kiện mở trang, `services/api.js` ánh xạ hợp đồng HTTP, `stores/cart.js` quản lý giỏ xem trước trên trình duyệt. |
| `backend/src/main/java/cyberphone/com` | Spring Boot REST. `CyberPhoneDatnApplication` là điểm khởi động. Package nghiệp vụ thường chứa HTTP controller, service/policy, entity và repository/adapter. |
| `backend/src/main/resources` | Cấu hình datasource, JWT, CORS, mail, profile và cờ tính năng. `application.properties` dùng Hibernate `ddl-auto=validate`. Profile `local` khai báo bật checkout. |
| `database/sqlserver`, `database/erd` | DDL, seed, các script đọc để xác minh database, migration sequence và ERD tham khảo. |
| `backend/src/test`, `tests` | JUnit/MockMvc và probe ngoài Maven. Có kiểm tra hợp đồng, kiểm tra source, smoke và log từ các lần đóng gói. |
| `config`, `scripts`, `backend/tools` | Cấu hình mẫu, launcher, setup và công cụ xác minh. |
| `docs`, `START_CODE*.md` | Tài liệu phát triển theo từng mốc. Dùng mã nguồn, cấu hình và DDL của đúng gói để xác định hành vi hiện tại. |

Stack đọc từ manifest gồm Java 21, Spring Boot 3.5.16, Maven, Spring MVC/Security/Data JPA, Nimbus JOSE JWT, SQL Server JDBC, Vue 3, Vite 7, Vue Router và Axios. Phiên bản và tên hiển thị trong manifest được liệt kê ở phần tệp dự án. Giao diện gọi `/api/v1` qua Vite proxy ở môi trường dev. HTTP response thành công thường có `Envelope.data`; auth CSRF, lỗi, phân trang và response rỗng có hợp đồng riêng. `*Repository` thường là interface Spring Data, còn lớp `Jpa…` trong `repository/adapter` là mã dự án tự viết để cài một port của service bằng repository, EntityManager hoặc transaction manager. Các policy và DTO là các điểm đọc nhanh để hiểu điều kiện/định dạng một luồng.

## 2. Bản đồ nghiệp vụ và mức hoàn thiện

**Cách đọc trạng thái.** “Có triển khai” xác nhận thấy đường gọi hoặc logic trong ZIP. “Có cờ” cần xét cấu hình hiệu lực trước khi đánh giá sử dụng được. “Giao diện giới hạn” có thể là chức năng dựng từ dữ liệu mẫu hoặc chưa khớp API. Các dòng dưới đây là kết quả đọc tĩnh. Tên controller chứa `Pending` hoặc service chứa `Candidate` cần được xác định qua method và wiring thực tế.

### 2.1. Tài khoản, xác thực và người dùng

- **Đăng ký.** `AuthRestController` gọi `AuthService.register`, chuẩn hóa và kiểm thông tin, chống trùng username/email, tạo `AppUser`, gán vai trò CUSTOMER và thêm hồ sơ `Customer`. `Register.vue` dẫn người dùng sang đăng nhập. 
- **Đăng nhập và phiên.** `AuthService` kiểm thông tin đăng nhập, lưu `AuthSession`, ký access/refresh JWT bằng `TokenIssuer`. Client giữ access token trong bộ nhớ, refresh dùng cookie HttpOnly và được gọi trước khi mount hoặc khi request hợp lệ gặp 401. JWT được kiểm chữ ký và đối chiếu trạng thái phiên, người dùng và `role_version`. Refresh xoay token và cập nhật thế hệ phiên. Logout thu hồi phiên. CORS/CSRF và đường dẫn HTTP được khai báo trong `HttpSecurityBoundaryConfiguration`; controller/service giữ điều kiện quyền nghiệp vụ. 
- **Khôi phục mật khẩu.** API yêu cầu reset và xác nhận token, backend lưu hash có thời hạn, cập nhật mật khẩu và thu hồi phiên sau reset. `ForgotPassword.vue` hỗ trợ hai bước; việc gửi qua mail phụ thuộc cấu hình.
- **Hồ sơ và vận hành.** `GET/PATCH /me` có trang `Profile.vue`, phần sửa tập trung tên và điện thoại. `AdminUserRestController`/ `AdminUserServiceImpl` liệt kê người dùng, thay vai trò và bật/tắt trạng thái. Đổi vai trò/trạng thái cập nhật `role_version` và có kiểm tra thao tác trên chính tài khoản thực hiện. Tìm khách theo tiền tố tên và đọc hạng tự động/ghi đè thủ công có service, DTO và endpoint, mặc định bị khóa bởi các cờ riêng. Trang quản lý khách chưa cung cấp lịch sử mua hàng đầy đủ.

**Phân quyền trong snapshot.** Backend dùng vai trò hiện hành trong DB. `RequestAccess.require` đối chiếu mã vai trò; `requireAnyRolePrincipal` cho phép tài khoản xác thực có vai trò hiện hành vào POST checkout. Ví dụ quản trị người dùng dùng ADMIN, quản trị catalog và mã giảm dùng ADMIN/MANAGER. `permissionsFor` trong frontend suy ra quyền theo vai trò, `syncPermissions` cập nhật từ user state, màn hình ma trận quyền đi vào `FEATURE_UNAVAILABLE`.

### 2.2. Catalog, khuyến mãi và cộng đồng

- **Catalog công khai.** `PublicCategory/Variant/ProductList/ProductDetail…` đọc danh mục, danh sách, SKU và chi tiết. Sản phẩm và biến thể được tách thành `Product` và `ProductVariant`, có thuộc tính và ảnh. Repository/adapter đọc dữ liệu rồi service áp lọc khả dụng công khai, phân trang hữu hạn, giá hiển thị và lọc URL ảnh. Không có số tồn có thể bán chính xác trong payload catalog. SPA dùng ảnh SVG mẫu khi thiếu URL, các bộ lọc/khoảng giá/sort trên màn hình cần xét mapping thật trong `api.js`. Hàm lấy thông số và danh sách ưu đãi ở catalog trả mảng rỗng.
- **Quản trị catalog.** `CatalogManagementService` và `CatalogManagementRestController` có tạo/sửa danh mục, sản phẩm, biến thể, thay thuộc tính, thao tác ảnh. Có kiểm vòng lặp cây danh mục và validation dữ liệu. Các nút ẩn hoặc đổi trạng thái riêng trong adapter dùng `FEATURE_UNAVAILABLE`; kiểm endpoint PATCH để biết trường mà form cho phép cập nhật.
- **Khuyến mãi.** `DiscountFormPolicy` kiểm dữ liệu tạo/sửa. `DiscountQuoteEvaluationPolicy` tính theo phần trăm hoặc số tiền, áp hạn mức, thời hạn, lượt dùng và tiền hàng tối thiểu. API validate tính thử; lượt sử dụng được xử lý trong giao dịch checkout khi áp coupon. Các đường quản trị đọc/tạo/sửa đã có endpoint, không có API xóa riêng trong controller.
- **Yêu thích và đánh giá.** `CommunityRestController` gom endpoint cá nhân, đánh giá công khai và kiểm duyệt. Đánh giá gắn với dòng hàng đã mua, điều kiện đọc từ `OrderItemRepository`; bản công khai lấy review đã duyệt. Yêu thích gắn tài khoản và sản phẩm. Ghi yêu thích/đánh giá và đổi trạng thái duyệt chịu cờ cộng đồng. Giao diện chưa nối chức năng xóa đánh giá. `ProductDetail.vue` gửi rating/comment và adapter bổ sung `productId`, trong khi `ReviewService.Submit` cần `orderItemId` dương để xác thực món hàng đã mua. Form gửi hiện tại chưa cung cấp trường bắt buộc đó. Chat hỗ trợ vẫn gọi nhánh `FEATURE_UNAVAILABLE`.
- **Thống kê và ảnh quản trị.** Adapter lấy ảnh từng sản phẩm từ chi tiết công khai và gọi API thêm/xóa ảnh. Thống kê yêu thích và danh sách ảnh toàn cục dùng nhánh chưa hỗ trợ.

### 2.3. Giỏ, xem trước và tạo đơn online

1. `Cart.vue` đọc giỏ địa phương từ `stores/cart.js`. `cartApi.sync` đọc giỏ chính chủ, xóa các dòng không còn và PUT số lượng theo lựa chọn hiện tại trước khi gửi đơn. Backend có ba controller giỏ riêng cho đọc/PUT/DELETE. Các lớp policy/decoder kiểm payload, số lượng và định danh SKU. Adapter cart truy vấn hoặc mutation qua JPA, scope theo tài khoản. Các thao tác ghi phối hợp khóa AppUser với checkout.
2. `CheckoutPreviewRestController` gọi luồng readiness để đánh giá giỏ và tính giá hàng tham khảo. Preview yêu cầu CUSTOMER ở controller và trả dữ liệu tham khảo, không ghi đơn hoặc giữ tồn. `Checkout.vue` tự tính tạm tính để hiển thị và gửi intent khi đặt hàng.
3. `CheckoutSubmitRestController` nhận `POST /api/v1/orders`, kiểm quyền và cờ, gọi `CheckoutWireJsonDecoder` để đọc JSON đúng hợp đồng. `CheckoutIntent` chuẩn hóa người nhận, phương thức nhận/thanh toán, địa chỉ khi giao hàng, coupon và danh sách SKU/số lượng. `CheckoutFingerprintPolicy` tạo dấu vân tay cho intent. `CheckoutIdempotencyPolicy` ràng buộc khóa theo người dùng và phân biệt replay với tái dùng khóa cho yêu cầu khác.
4. `CheckoutProgrammaticTransactionSupervisor` điều phối transaction. `CheckoutSubmissionGuardImpl` phối hợp khóa chủ giỏ, kiểm đơn theo khóa, đối chiếu các dòng giỏ và khóa tồn theo variant. `CheckoutAtomicSubmitServiceImpl` đọc dữ liệu giá/coupon qua adapter và gọi `CheckoutQuotePolicy`. Giá, điều kiện giảm, phí giao hàng và tồn được quyết định ở backend. Giá bán ưu đãi của SKU theo cửa sổ thời gian. Phí giao cố định 30.000 đồng, nhận tại cửa hàng bằng 0.
5. `JpaCheckoutAtomicStore` ghi `SalesOrder`, dòng `OrderItem` chứa snapshot, `InventoryMovement` giữ tồn và cập nhật `InventoryBalance.reserved`; cập nhật lượt coupon và xóa dòng giỏ trong transaction. iPhone tách dòng theo thiết bị để phục vụ gán IMEI, phụ kiện có thể giữ số lượng trên cùng dòng. Hình thức wire `QR` được lưu là `BANK_TRANSFER`.
6. Các lớp `Checkout…Gate`, `…EvidencePolicy`, `…ReplayService` và `…DispositionService` kiểm biên transaction, xử lý kết quả lỗi/không rõ lúc commit và đọc lại đơn trong điều kiện cho phép. Nhánh không rõ kết quả không tự phát lại INSERT. Controller phân biệt 201 (tạo), 200 (replay), 409 (khóa xung đột) và 503 theo điều kiện lỗi/khóa. Cần phân biệt 503 do cấu hình và 503 của kết quả xử lý.

**Mức tích hợp.** Có đường HTTP, service, JPA và test tương ứng. Cờ checkout tắt ở cấu hình mặc định, profile local khai báo bật. Chưa xác minh tính nhất quán trên SQL Server thật. Khi đối chiếu tĩnh, `Checkout.vue` tạo khóa bằng `crypto.randomUUID()`, adapter gửi nguyên khóa, trong khi `CheckoutIdempotencyPolicy` yêu cầu 16–80 ký tự chữ in hoa/số liền nhau. UUID chuẩn có dấu gạch ngang, vì vậy khóa do màn hình tạo không khớp parser khi request qua được quyền và cờ. `CheckoutAccount.vue` thu `login` và mật khẩu, còn backend đăng ký cần trường `username` và `email` cùng các trường hồ sơ theo `AuthService`; kiểm mapping `quickRegister` trước khi đánh dấu luồng tạo nhanh là hoàn chỉnh. `paymentInfoApi.get()` trả `configured:false`, nên giao diện hiện chặn chọn chuyển khoản để đặt đơn.

### 2.4. Đơn bán, giao nhận, đối soát, POS và trả hàng

| Nhánh | Mã điều phối | Hành vi và điều kiện hiện có |
|---|---|---|
| Đơn cá nhân, đơn nhân viên | `SelfOrderRead…`, `StaffOrder…` | Đọc danh sách/chi tiết. Luồng khách scope theo người tạo và kênh online. SPA lịch sử và màn hình staff đọc dữ liệu, một số trang chỉ tải 50 đơn rồi lọc cục bộ. Tra cứu khách vãng lai chưa có API nối từ SPA. |
| Xác nhận và hủy | `StaffOrderConfirmServiceImpl`, `CancelOrderService` | Xác nhận đơn chờ theo trạng thái thanh toán. Hủy kiểm chủ thể/trạng thái, giải phóng reservation và coupon khi phù hợp. Có cờ riêng cho xác nhận, hủy và job hết hạn; `StaffOrders.vue` còn cần đối chiếu action/payload với controller cụ thể. |
| Giao/nhận tại cửa hàng | `FulfillmentQueueService`, `FulfillmentTransitionService` | Đọc hàng đợi, chuẩn bị/gán IMEI, sẵn sàng nhận, bàn giao, giao thành công, giao thất bại, nhận kiện hoàn. Tách trục `orderStatus`, `paymentStatus` và `fulfillmentStatus`. Khi bàn giao, policy reservation và movement cập nhật tồn; các bước đối chiếu trạng thái/IMEI. Ghi vận hành theo cờ fulfillment. |
| Chuyển khoản/QR | `BankTransferReportServiceImpl`, `QrExpiryJob`, `PickupEscalationJob` | Có luồng thông báo đã chuyển, hàng đợi đối soát, hết hạn đơn chờ chuyển khoản và xử lý quá hạn nhận tại cửa hàng. Các phần này dùng cờ tương ứng. Chức năng xác nhận thực nhận thủ công chưa được nối từ UI; đọc `payment` và `order` để phân biệt thông báo, quan sát và xác nhận. |
| POS | `PosPendingRestController`, `PosOrderService` | Đường tạo đơn quầy, kiểm actor/key, số lượng và IMEI với mặt hàng quản lý theo thiết bị. Cập nhật đơn, tồn, movement và thanh toán theo service. Có cờ POS và cần verification SQL thực tế. |
| Giao dịch và hoàn tiền | `PaymentReadRestController`, `RefundReadRestController` | API đọc giao dịch/hoàn tiền, cờ refund read riêng. `ManagementPayments.vue` dựng màn hình trạng thái từ tập đơn gần đây của staff. Không có luồng ghi hoàn tiền ở package `payment`. |
| Trả hàng | `ReturnRestController`, `ReturnServiceImpl` | Nhân viên lập yêu cầu với đơn phù hợp, kho kiểm từng dòng và hoàn tất kiểm định. Kiểm hóa đơn đã hoàn tất/đã trả tiền và giới hạn thời gian từ lúc nhận. iPhone đối chiếu IMEI/điều kiện; phân biệt lượng nhận và lượng có thể bán lại. Có endpoint đọc và cờ cho ghi. Không thấy màn hình Vue chuyên cho quy trình trả hàng. |

**Chỗ cần kiểm khi tiếp tục tích hợp màn hình staff.** `StaffOrders.vue` gửi các action `CONFIRM`, `CANCEL`, `FULFILL`, `COMPLETE` qua `orderApi.transition`, nhưng adapter chưa ánh xạ các tên đó. `PREPARE` có ánh xạ, song frontend gửi `note` còn API chuẩn bị hàng dùng `PrepareInput.assignments` để gán IMEI cho các dòng cần thiết. Tình trạng quyền và bật cờ cần được xét riêng với hai lệch hợp đồng này.

### 2.5. Kho và quản trị

- **Dữ liệu kho.** `InventoryBalance` có số lượng thực tế `onHand` và đã giữ `reserved`; số có thể bán là hiệu. `InventoryMovement` ghi biến động bằng khóa sự kiện. `DeviceUnit` theo dõi thiết bị/IMEI. Phiếu nhập có header, dòng SKU và liên kết IMEI. Đọc kho qua `WarehouseReadOnlyCandidateService` và nguồn JPA, đọc chi tiết qua `WarehouseDetailReadService`. `Warehouse.vue` dùng các API tồn, nhà cung cấp, phiếu, thiết bị và theo dõi biến động.
- **Ghi kho.** `WarehouseDraftService` tạo nhà cung cấp, tạo phiếu DRAFT, thay dòng và hủy nháp. `WarehouseTransitionService` gắn IMEI, xác nhận/đảo phiếu và gán IMEI đơn. Xác nhận kiểm đủ IMEI cho iPhone, phụ kiện không mang IMEI, sau đó đổi trạng thái và cộng tồn trong transaction. Đảo phiếu kiểm thiết bị và hàng vẫn phù hợp. Cờ ghi nháp và cờ chuyển tồn tách riêng. Các policy kho còn có nhánh đọc/rà soát bằng chứng khóa, độ mới, idempotency hoặc sai lệch catalog. Có class chính sách không đồng nghĩa đã được gắn vào luồng production.
- **Màn hình quản lý.** `ManagementLayout.vue` dựng menu theo quyền của SPA. `ManagementHome.vue` tổng hợp nhiều API hiện có, KPI tính trên tập dữ liệu hữu hạn. `ManagementPayments.vue` đọc trạng thái đơn, `ManagementReports.vue` xử lý báo cáo chưa có API, và `AdminFeatures.vue` gom tác vụ quản lý tài khoản, giảm giá, review, ảnh và các tab hỗ trợ. Phiếu xuất kho, chat, xuất báo cáo và xác nhận thanh toán thủ công còn các nhánh `FEATURE_UNAVAILABLE`. `printDocuments.js` dựng bản in từ dữ liệu màn hình, dùng cho phiếu và đơn.

## 3. Runtime, dữ liệu và bằng chứng kiểm thử

Dự án dùng DB DEV `Cyberphone_DATN_CODE0083` và TEST `Cyberphone_DATN_CODE0083_TEST`. Setup DEV tạo cấu trúc; `01_SETUP_ALL_DEV.sql` thêm dữ liệu mẫu. `00_CODE0083_SETUP_DEV.sql` là tên setup DEV được tài liệu dùng. `00_SETUP_ALL_TEST.sql` phục vụ schema kiểm thử riêng. Các file verify chọn dữ liệu/metadata để kiểm tra. Sequence cấp ID, khóa ghép, FK, ràng buộc trạng thái/tồn và unique key là một phần hợp đồng của service. ERD trong gói là bản tham khảo 28 bảng base. Khi cần quan hệ hay cột chính xác, tra DDL và mapping `@Table` ở mục lục Java.

DDL cơ sở khai báo 28 bảng. Quyền vận hành dựa vào `Role` và `UserRole`. Thư mục `reference/` có ZIP tư liệu lịch sử. Các artifact sẵn trong gói như dependency FE, build FE và target Maven là bản đóng gói, trạng thái chạy của source cần được xác minh độc lập.

Môi trường chạy theo tài liệu dùng JDK 21, Maven, npm và SQL Server. Điểm khởi động backend là `backend/setup-local.ps1` và `backend/run-backend.ps1`. Frontend đọc cấu hình trong `frontend/vite.config.js` và dùng các script npm trong `frontend/package.json`. Tệp cấu hình mẫu được ghi trong phụ lục. Các dòng cấu hình riêng, khóa và giá trị đăng nhập không được sao vào hồ sơ.

**Bằng chứng đi kèm.** `docs/CODE0083_INTEGRATION_STATUS.md` báo kiểm tĩnh namespace, setup/API, JDK-only preflight và Vite build đã pass trong lần chuẩn bị được mô tả. Tài liệu đó ghi Maven bị chặn ở môi trường JDK 17 và chưa có SQL Server/HTTP/browser/UAT. Các log khác có thể thuộc mốc cũ hơn. Lượt lập hồ sơ này đọc tĩnh và không chạy SQL, build, HTTP hay UAT.

**Cách tiếp tục từ hồ sơ này.** Tìm luồng trong mục 2, dùng mục 4 để lấy đường dẫn controller hoặc cờ, rồi dùng mục lục Java/Vue để định vị service, repository và test. Khi một nghiệp vụ ảnh hưởng đến ghi tiền, tồn, phiên hoặc SQL, đọc tiếp method được chỉ rõ và cấu hình hiệu lực. Build, test hợp đồng và smoke thật là các mức kiểm chứng khác nhau.

## 4. Bản đồ endpoint và cờ cấu hình

Có **90 mapping HTTP** dạng GET/POST/PUT/PATCH/DELETE trong Java. Quyền dưới đây là điều kiện ghi nhận ở các lời gọi trực tiếp trong controller; một controller có thể áp điều kiện khác nhau theo endpoint hoặc qua service. Xem phần nghiệp vụ ở mục 2 để biết tính năng có màn hình và cờ.
| Controller | Mapping | Điều kiện nhìn thấy trong controller |
|---|---|---|
| `account/restController/AdminUserRestController.java` | `GET /api/v1/admin/roles`<br>`GET /api/v1/admin/users`<br>`GET /api/v1/admin/users/{userId}`<br>`PUT /api/v1/admin/users/{userId}/roles`<br>`PATCH /api/v1/admin/users/{userId}/status` | `ADMIN` |
| `account/restController/AuthRestController.java` | `GET /api/v1/auth/csrf`<br>`POST /api/v1/auth/register`<br>`POST /api/v1/auth/login`<br>`POST /api/v1/auth/refresh`<br>`POST /api/v1/auth/logout`<br>`POST /api/v1/auth/forgot-password`<br>`POST /api/v1/auth/reset-password` | Xem xác thực và kiểm nghiệp vụ trong method |
| `account/restController/CustomerSearchRestController.java` | `GET /api/v1/management/customers` | `SALES`; `MANAGER` |
| `account/restController/MeProfileRestController.java` | `GET /api/v1/me` | xác thực/chính chủ tùy route |
| `account/restController/SelfProfileUpdateRestController.java` | `PATCH /api/v1/me` | xác thực/chính chủ tùy route |
| `account/restController/TierRestController.java` | `GET /api/v1/me/tier` | `CUSTOMER` |
| `cart/restController/SelfCartDeleteRestController.java` | `DELETE /api/v1/me/cart/items/{variantId}` | Xem xác thực và kiểm nghiệp vụ trong method |
| `cart/restController/SelfCartPutRestController.java` | `PUT /api/v1/me/cart/items/{variantId}` | Xem xác thực và kiểm nghiệp vụ trong method |
| `cart/restController/SelfCartReadRestController.java` | `GET /api/v1/me/cart` | xác thực/chính chủ tùy route |
| `catalog/restController/CatalogManagementRestController.java` | `POST /api/v1/management/categories`<br>`PATCH /api/v1/management/categories/{id}`<br>`POST /api/v1/management/products`<br>`PATCH /api/v1/management/products/{id}`<br>`POST /api/v1/management/products/{id}/variants`<br>`PATCH /api/v1/management/variants/{variantId}`<br>`PUT /api/v1/management/variants/{variantId}/attributes`<br>`POST /api/v1/management/products/{id}/images`<br>`PATCH /api/v1/management/images/{imageId}`<br>`DELETE /api/v1/management/images/{imageId}` | `ADMIN`; `MANAGER` |
| `catalog/restController/PublicCategoryRestController.java` | `GET /api/v1/categories` | Xem xác thực và kiểm nghiệp vụ trong method |
| `catalog/restController/PublicProductDetailRestController.java` | `GET /api/v1/products/{productId}` | Xem xác thực và kiểm nghiệp vụ trong method |
| `catalog/restController/PublicProductListRestController.java` | `GET /api/v1/products` | Xem xác thực và kiểm nghiệp vụ trong method |
| `catalog/restController/PublicVariantRestController.java` | `GET /api/v1/variants/{variantId}` | Xem xác thực và kiểm nghiệp vụ trong method |
| `discount/restController/DiscountRestController.java` | `POST /api/v1/discounts/validate`<br>`GET /api/v1/management/discounts`<br>`POST /api/v1/management/discounts`<br>`PATCH /api/v1/management/discounts/{id}` | `CUSTOMER`; `ADMIN`; `MANAGER` |
| `order/restController/BankTransferReportRestController.java` | `POST /api/v1/me/orders/{orderId}/report-bank-transfer`<br>`GET /api/v1/payments/reconciliation-queue` | `CUSTOMER`; `SALES` |
| `order/restController/CancelOrderRestController.java` | `POST /api/v1/me/orders/{orderId}/cancel`<br>`POST /api/v1/staff/orders/{id}/cancel` | `CUSTOMER`; `SALES`; `MANAGER` |
| `order/restController/CheckoutPreviewRestController.java` | `POST /api/v1/checkout/preview` | `CUSTOMER` |
| `order/restController/CheckoutSubmitRestController.java` | `POST /api/v1/orders` | có vai trò hiện hành |
| `order/restController/FulfillmentQueueRestController.java` | `GET /api/v1/fulfillment/queues` | `WAREHOUSE`; `SALES`; `MANAGER` |
| `order/restController/FulfillmentTransitionRestController.java` | `POST /api/v1/fulfillment/orders/{id}/prepare`<br>`POST /api/v1/fulfillment/orders/{id}/ready-for-pickup`<br>`POST /api/v1/fulfillment/orders/{id}/pickup-handover`<br>`POST /api/v1/fulfillment/orders/{id}/handover`<br>`POST /api/v1/fulfillment/orders/{id}/confirm-delivery`<br>`POST /api/v1/fulfillment/orders/{id}/mark-delivery-failed`<br>`POST /api/v1/fulfillment/orders/{id}/receive-failed-shipment` | `WAREHOUSE`; `SALES` |
| `order/restController/PosPendingRestController.java` | `POST /api/v1/pos/orders` | `ADMIN`; `MANAGER`; `SALES` |
| `order/restController/SelfOrderReadRestController.java` | `GET /api/v1/me/orders`<br>`GET /api/v1/me/orders/{orderId}` | `CUSTOMER` |
| `order/restController/StaffOrderConfirmRestController.java` | `POST /api/v1/staff/orders/{id}/confirm` | `ADMIN`; `MANAGER`; `SALES` |
| `order/restController/StaffOrderRestController.java` | `GET /api/v1/staff/orders`<br>`GET /api/v1/staff/orders/{id}` | `ADMIN`; `MANAGER`; `SALES` |
| `payment/restController/PaymentReadRestController.java` | `GET /api/v1/orders/{orderId}/payments`<br>`GET /api/v1/payments/{paymentId}` | `SALES`; `MANAGER` |
| `payment/restController/RefundReadRestController.java` | `GET /api/v1/staff/refunds`<br>`GET /api/v1/staff/refunds/{id}` | `SALES`; `MANAGER` |
| `returns/restController/ReturnRestController.java` | `GET /api/v1/staff/returns`<br>`POST /api/v1/staff/returns`<br>`GET /api/v1/staff/returns/{id}`<br>`PUT /api/v1/warehouse/returns/{id}/inspections/{orderItemId}`<br>`POST /api/v1/warehouse/returns/{id}/finish-inspection` | `SALES`; `WAREHOUSE`; `MANAGER` |
| `review/restController/CommunityRestController.java` | `GET /api/v1/me/favorites`<br>`PUT /api/v1/me/favorites/{productId}`<br>`DELETE /api/v1/me/favorites/{productId}`<br>`POST /api/v1/me/reviews`<br>`PATCH /api/v1/me/reviews/{id}`<br>`GET /api/v1/management/reviews`<br>`POST /api/v1/management/reviews/{id}/approve`<br>`POST /api/v1/management/reviews/{id}/reject`<br>`GET /api/v1/products/{productId}/reviews` | `CUSTOMER`; `MANAGER`; `ADMIN` |
| `warehouse/restController/WarehouseDetailReadRestController.java` | `GET /api/v1/warehouse/devices/{id}/history`<br>`GET /api/v1/warehouse/inventory/movements`<br>`GET /api/v1/warehouse/receipts/{id}` | `ADMIN`; `MANAGER`; `WAREHOUSE` |
| `warehouse/restController/WarehouseDraftRestController.java` | `POST /api/v1/warehouse/suppliers`<br>`POST /api/v1/warehouse/receipts`<br>`POST /api/v1/warehouse/receipts/{id}/cancel-draft`<br>`PUT /api/v1/warehouse/receipts/{id}/items` | `ADMIN`; `MANAGER`; `WAREHOUSE` |
| `warehouse/restController/WarehouseG3PendingRestController.java` | `POST /api/v1/warehouse/orders/{orderId}/assign-imei`<br>`POST /api/v1/warehouse/receipts/{id}/confirm`<br>`PUT /api/v1/warehouse/receipts/{id}/items/{itemId}/imeis`<br>`POST /api/v1/warehouse/receipts/{id}/void` | `ADMIN`; `MANAGER`; `WAREHOUSE` |
| `warehouse/restController/WarehouseReadRestController.java` | `GET /api/v1/warehouse/suppliers`<br>`GET /api/v1/warehouse/receipts`<br>`GET /api/v1/warehouse/devices`<br>`GET /api/v1/warehouse/inventory` | `ADMIN`; `MANAGER`; `WAREHOUSE` |

### Cờ ghi/đọc trong backend

Tìm thấy **15 cờ** có hậu tố `-enabled` được tiêm với mặc định false. Cấu hình theo profile có thể ghi đè. Các đường gắn cờ gián tiếp qua service được mô tả ở mục 2. Định kỳ có thể bỏ qua chạy khi cờ tắt.

| Property | Nơi đọc |
|---|---|
| `cyberphone.sprint3.checkout-writes-enabled` | `order/restController/CheckoutSubmitRestController.java` |
| `cyberphone.sprint3.order-confirm-enabled` | `order/service/impl/StaffOrderConfirmServiceImpl.java` |
| `cyberphone.sprint3.pos-writes-enabled` | `order/service/PosOrderService.java` |
| `cyberphone.sprint3.stock-transitions-enabled` | `warehouse/service/WarehouseTransitionService.java` |
| `cyberphone.sprint3.warehouse-writes-enabled` | `warehouse/service/WarehouseDraftService.java` |
| `cyberphone.sprint4.fulfillment-writes-enabled` | `order/service/FulfillmentTransitionService.java` |
| `cyberphone.sprint4.order-cancel-enabled` | `order/service/CancelOrderService.java` |
| `cyberphone.sprint4.payment-report-enabled` | `order/restController/BankTransferReportRestController.java`<br>`order/service/impl/BankTransferReportServiceImpl.java` |
| `cyberphone.sprint4.pickup-escalation-enabled` | `order/service/PickupEscalationJob.java`<br>`order/service/PickupEscalationService.java` |
| `cyberphone.sprint4.qr-expiry-enabled` | `order/service/CancelOrderService.java`<br>`order/service/QrExpiryJob.java` |
| `cyberphone.sprint4.refund-read-enabled` | `payment/service/impl/RefundReadServiceImpl.java` |
| `cyberphone.sprint5.community-writes-enabled` | `favorite/service/impl/FavoriteServiceImpl.java`<br>`review/service/impl/ReviewServiceImpl.java` |
| `cyberphone.sprint5.customer-search-enabled` | `account/service/impl/CustomerSearchServiceImpl.java` |
| `cyberphone.sprint5.return-writes-enabled` | `returns/service/impl/ReturnServiceImpl.java` |
| `cyberphone.sprint5.tier-read-enabled` | `account/service/impl/TierReadServiceImpl.java` |

## 5. Mục lục từng file Java chính

Đường dẫn bên dưới tính từ `backend/src/main/java/cyberphone/com`. Tên phương thức, entity, record hoặc bean đi kèm giúp tìm đúng điểm đọc trong source. Mục 2 và 4 mô tả trạng thái vận hành; interface, DTO và policy hỗ trợ không có trạng thái UI độc lập.

### `entrypoint` (1 file)

- `CyberPhoneDatnApplication.java` — Điểm khởi động Spring Boot. Job được bật qua cấu hình lập lịch riêng. Điểm tra cứu `main()`.

### `account` (32 file)

- `account/entity/AppUser.java` — Entity bảng `AppUser`, tài khoản đăng nhập. Bảng `AppUser`. Điểm tra cứu `getId()`, `setId()`, `getUsername()`, `setUsername()`, `getEmail()`, `setEmail()`.
- `account/entity/AuthSession.java` — Entity lưu vòng đời phiên, dấu vết refresh, thời hạn, lượt xoay và trạng thái thu hồi. Bảng `AuthSession`. Điểm tra cứu `getId()`, `setId()`, `getUserId()`, `setUserId()`, `getSessionPublicId()`, `setSessionPublicId()`.
- `account/entity/Customer.java` — Entity bảng `Customer`, hồ sơ khách hàng (tách khỏi tài khoản để cho phép khách không có tài khoản). Bảng `Customer`. Điểm tra cứu `getId()`, `setId()`, `getUserId()`, `setUserId()`, `getFullName()`, `setFullName()`.
- `account/entity/Role.java` — Entity ánh xạ mô hình lưu trữ Role. Bảng `Role`. Điểm tra cứu `getId()`, `setId()`, `getCode()`, `setCode()`, `getName()`, `setName()`.
- `account/entity/UserRole.java` — Entity bảng `UserRole` (PK phức hợp `userId+roleId`), có `assigned_by`, `assigned_at`. Factory `UserRole.create(userId, roleId, assignedBy, now)`. Bảng `UserRole`. Điểm tra cứu `create()`, `getUserId()`, `setUserId()`, `getRoleId()`, `setRoleId()`, `getAssignedBy()`.
- `account/entity/id/UserRoleId.java` — Khóa phức hợp `(userId, roleId)` với `equals/hashCode` + `serialVersionUID`. Điểm tra cứu `getUserId()`, `setUserId()`, `getRoleId()`, `setRoleId()`.
- `account/repository/AppUserRepository.java` — `findByUsernameIgnoreCase`, `findByEmailIgnoreCase`, `findByResetTokenHash`. Điểm tra cứu `findByUsernameIgnoreCase()`, `findByEmailIgnoreCase()`, `findByResetTokenHash()`.
- `account/repository/AuthSessionRepository.java` — `findBySessionPublicId(UUID)`, `findAllByUserId`, và `findForGuardBySessionPublicId` có `@EntityGraph(userIdRef, FETCH)` để lấy kèm AppUser trong 1 query (tránh 2 lazy SELECT khi kiểm guard). Điểm tra cứu `findBySessionPublicId()`, `findAllByUserId()`, `findForGuardBySessionPublicId()`.
- `account/repository/CustomerRepository.java` — `findByUserId` (checkout online chỉ dùng userId từ JWT đã xác minh); `findByFullNameStartingWithIgnoreCaseOrderByFullNameAscIdAsc(prefix, Pageable)` trả `Slice<CustomerSearchProjection>`. Điểm tra cứu `findByUserId()`.
- `account/repository/CustomerSearchProjection.java` — Projection đóng cho tìm khách: chỉ `id`, `fullName`, `autoTier`, `manualTierOverride`. **Không select email/phone** → tránh lộ liên hệ. Điểm tra cứu `getId()`, `getFullName()`, `getAutoTier()`, `getManualTierOverride()`.
- `account/repository/RoleRepository.java` — `findByCode`. Điểm tra cứu `findByCode()`.
- `account/repository/UserRoleRepository.java` — `findByUserId(Pageable)`, `deleteByUserId`, `findAllByRoleId`, và `findAllByUserId` có `@EntityGraph(roleIdRef, FETCH)` để lấy kèm Role. Điểm tra cứu `findByUserId()`, `deleteByUserId()`, `findAllByRoleId()`, `findAllByUserId()`.
- `account/restController/AdminUserRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `roles()`, `users()`, `user()`, `status()`. Tham chiếu `AdminUserService`, `RequestAccess`, `Envelope`.
- `account/restController/AuthRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `csrf()`, `register()`, `login()`, `refresh()`, `logout()`, `forgot()`. Tham chiếu `Envelope`, `AuthService`.
- `account/restController/CustomerSearchRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `search()`. Tham chiếu `RequestAccess`, `CustomerSearchService`, `Envelope`.
- `account/restController/MeProfileRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `getMe()`. Tham chiếu `MeProfileService`, `AccessRequestGate`.
- `account/restController/SelfProfileUpdateRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `update()`. Tham chiếu `Envelope`, `RequestAccess`, `SelfProfileUpdateService`.
- `account/restController/TierRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `myTier()`. Tham chiếu `RequestAccess`, `TierReadService`, `Envelope`.
- `account/service/AdminUserService.java` — Thành phần Admin User Service trong package nghiệp vụ. Điểm tra cứu `list()`, `one()`, `listRoles()`, `status()`, `roles()`.
- `account/service/AuthService.java` — Điều phối đăng ký, đăng nhập, phát hành/xoay phiên, đăng xuất, yêu cầu và xác nhận reset mật khẩu. Điểm tra cứu `register()`, `login()`, `rotate()`, `prepareReset()`, `resetPassword()`, `logout()`.
- `account/service/CustomerSearchService.java` — Thành phần Customer Search Service trong package nghiệp vụ. Điểm tra cứu `search()`.
- `account/service/LocalAdminBootstrapService.java` — Thành phần Local Admin Bootstrap Service trong package nghiệp vụ. Điểm tra cứu `bootstrap()`.
- `account/service/MeProfileService.java` — Thành phần Me Profile Service trong package nghiệp vụ. Điểm tra cứu `getForVerifiedSelf()`.
- `account/service/RequestAccess.java` — Xác minh principal từ access token và phiên, kiểm quyền truy cập tại thời điểm request. Kiểm role cụ thể hoặc có ít nhất một role. Điểm tra cứu `self()`, `require()`, `requirePrincipal()`, `requireAnyRolePrincipal()`.
- `account/service/SelfProfileUpdateService.java` — Thành phần Self Profile Update Service trong package nghiệp vụ. Điểm tra cứu `update()`.
- `account/service/TierReadService.java` — Thành phần Tier Read Service trong package nghiệp vụ. Điểm tra cứu `forSelf()`.
- `account/service/TokenIssuer.java` — `@Component` ký JWT RS256 bằng Nimbus (`RSASSASigner`). Điểm tra cứu `sign()`.
- `account/service/impl/AdminUserServiceImpl.java` — Cài đặt nghiệp vụ/hợp đồng `AdminUserService`. Điểm tra cứu `list()`, `one()`, `listRoles()`, `status()`, `roles()`.
- `account/service/impl/CustomerSearchServiceImpl.java` — cờ `cyberphone.sprint5.customer-search-enabled` (mặc định **false** → 503). Điểm tra cứu `search()`. Có cờ ở mục 4.
- `account/service/impl/MeProfileServiceImpl.java` — đọc AppUser theo principal, kiểm `ACTIVE`, đọc toàn bộ `UserRole` + Role (đối chiếu chéo id để phát hiện ánh xạ hỏng), sort role, trả `ProfileData`. Bất kỳ bất thường → `ProfileAccessRevokedException` (401). Điểm tra cứu `getForVerifiedSelf()`.
- `account/service/impl/SelfProfileUpdateServiceImpl.java` — `PATCH /me`: khoá bi quan, chỉ cho đổi `fullName` (≤150) và `phone` (regex), set `updated_at`. Điểm tra cứu `update()`.
- `account/service/impl/TierReadServiceImpl.java` — cờ `cyberphone.sprint5.tier-read-enabled` (mặc định **false** → 503); trả tier hiệu lực, tier lạ → 503. Điểm tra cứu `forSelf()`. Có cờ ở mục 4.

### `cart` (26 file)

- `cart/dto/CartData.java` — `record CartData(List<CartLine> items, boolean cartDoesNotReserveStock, String priceAsOf)`; constructor chặn `cartDoesNotReserveStock=false` (đọc giỏ **không bao giờ** giữ tồn). Record `items`, `cartDoesNotReserveStock`, `priceAsOf`.
- `cart/dto/CartLine.java` — `record CartLine(String variantId, int quantity, String displayPrice, boolean availableForCheckout)`; `variantId` serialize dạng **chuỗi** (quy ước BIGINT → string). Record `variantId`, `quantity`, `displayPrice`, `availableForCheckout`.
- `cart/dto/CartQuantityRequest.java` — record `@NotNull @Min(1) @Max(20) Integer quantity`; **ghi chú rõ chỉ dùng cho `@Valid` tương lai**, hiện tại PUT dùng decoder streaming nghiêm ngặt. Record `1`.
- `cart/entity/CartItem.java` — Entity dòng giỏ gắn tài khoản và biến thể, số lượng theo SKU. Bảng `CartItem`. Điểm tra cứu `getId()`, `setId()`, `getUserId()`, `setUserId()`, `getVariantId()`, `setVariantId()`.
- `cart/repository/CartItemRepository.java` — `findAllByUserIdOrderByIdAsc`, `findByUserId(Pageable)`, `findByUserIdAndVariantId`, `deleteByUserIdAndVariantId` (derived delete, phải gọi trong transaction). Điểm tra cứu `findAllByUserIdOrderByIdAsc()`, `findByUserId()`, `findByUserIdAndVariantId()`, `deleteByUserIdAndVariantId()`.
- `cart/repository/adapter/JpaCartUserWriteLock.java` — cài `CartUserWriteLock`: `entityManager.find(AppUser, id, PESSIMISTIC_WRITE)`; trả true chỉ khi user tồn tại & `ACTIVE`. Mọi thao tác ghi giỏ của cùng 1 user bị **tuần tự hóa** qua khóa này. Điểm tra cứu `lockExistingActiveUser()`. Tham chiếu `AppUser`, `CartUserWriteLock`.
- `cart/repository/adapter/JpaCurrentCustomerRoleChecker.java` — cài `CustomerRoleChecker`: `isCurrentCustomer` (có role CUSTOMER), `hasAnyAssignedRole` (có bất kỳ role hợp lệ — dùng cho checkout/giỏ), `isEligibleForCheckout`. Kiểm chéo `assignment.userId` và `role.id` để phát hiện dữ liệu hỏng. Điểm tra cứu `hasAnyAssignedRole()`, `isCurrentCustomer()`, `isEligibleForCheckout()`. Tham chiếu `SelfCartReadService`, `Role`, `UserRole`, `UserRoleRepository`.
- `cart/repository/adapter/JpaSelfCartDeleteSource.java` — cài `OwnLineDeleter`: gọi derived delete theo `(userId, variantId)`; nếu số dòng xóa >1 → `IllegalStateException` (vi phạm unique). Điểm tra cứu `deleteOwnLine()`. Tham chiếu `CartItemRepository`, `SelfCartDeleteService`.
- `cart/repository/adapter/JpaSelfCartPutCatalogReader.java` — đọc trạng thái SKU + Product để preflight (`VariantStatus(exists, variantActive, productActive)`); không ghi. Điểm tra cứu `read()`. Tham chiếu `Product`, `ProductVariant`, `ProductRepository`, `ProductVariantRepository`, `SelfCartPutPreflightService`.
- `cart/repository/adapter/JpaSelfCartPutWriter.java` — upsert dòng giỏ của chính chủ: tìm theo `(userId,variantId)`, có thì cập nhật, chưa có thì tạo; kiểm lại quyền sở hữu dòng; đặt `updated_at` theo `Clock`. Không chạm tồn kho/giá/coupon/đơn. Điểm tra cứu `upsert()`. Tham chiếu `CartItem`, `CartItemRepository`, `SelfCartPutService`.
- `cart/repository/adapter/JpaSelfCartReadSource.java` — đọc snapshot: mọi `CartItem` theo userId; toàn bộ Category `ACTIVE`; với mỗi dòng đọc `ProductVariant`, `Product`, `InventoryBalance` → tạo `CartRow`. Không JPQL/native; cảnh báo N+1 cần test thật. Điểm tra cứu `readOwnCart()`. Tham chiếu `SelfCartReadService`, `CartItem`, `Category`, `InventoryBalance`, `Product`.
- `cart/restController/SelfCartDeleteRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `deleteOwnLine()`. Tham chiếu `SelfCartDeleteService`, `CartVariantIdPolicy`, `AccessRequestGate`.
- `cart/restController/SelfCartPutRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `putOwnLine()`. Tham chiếu `CartPutWireInputPolicy`, `CartVariantIdPolicy`, `SelfCartPutPreflightService`, `SelfCartPutRequestPolicy`, `SelfCartPutService`.
- `cart/restController/SelfCartReadRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `getOwnCart()`. Tham chiếu `SelfCartReadService`, `CartData`, `AccessRequestGate`.
- `cart/service/CartPutWireInputPolicy.java` — kiểm Content-Type `application/json` (tùy chọn `charset=utf-8`, không chấp nhận `text/plain`, `+json`, nhiều charset, header trùng) và **UTF-8 hợp lệ** (từ chối BOM, từ chối byte hỏng thay vì thay U+FFFD). Điểm tra cứu `requireJsonContentType()`, `requireWellFormedUtf8()`.
- `cart/service/CartUserWriteLock.java` — `@FunctionalInterface boolean lockExistingActiveUser(long verifiedUserId)`; hợp đồng: gọi **trong cùng transaction** với thao tác ghi; false = tài khoản mất/khóa → fail closed. Điểm tra cứu `lockExistingActiveUser()`.
- `cart/service/CartVariantIdPolicy.java` — parse `variantId` từ path: chỉ chữ số, ≤19 ký tự, >0; sai → `InvalidVariantId` (400). Thuần JDK. Điểm tra cứu `requirePositiveBigint()`.
- `cart/service/SelfCartDeleteService.java` — Thành phần Self Cart Delete Service trong package nghiệp vụ. Điểm tra cứu `deleteForVerifiedSelf()`.
- `cart/service/SelfCartPutPreflightService.java` — kiểm trước: có role bất kỳ (không → `Forbidden`), SKU tồn tại (không → `VariantNotFound`), SKU + Product `ACTIVE` (không → `InactiveSkuOrProduct`); trả `PreparedPut(userId,variantId,quantity)`. Điểm tra cứu `prepare()`.
- `cart/service/SelfCartPutRequestPolicy.java` — luật body: sau khi parse phải là `Map` size 1, key `quantity`, giá trị `Integer` 1..20 (không ép kiểu từ String/Double/Long). Điểm tra cứu `requireQuantityOnly()`.
- `cart/service/SelfCartPutService.java` — Thành phần Self Cart Put Service trong package nghiệp vụ. Điểm tra cứu `putForVerifiedSelf()`.
- `cart/service/SelfCartPutWireJsonDecoder.java` — đọc body ≤ **1024 byte**, `STRICT_DUPLICATE_DETECTION`: phải là `{"quantity": <int>}` đúng 1 field, kiểu INT, không field lạ, không ký tự thừa sau `}`; cuối cùng gọi `SelfCartPutRequestPolicy.requireQuantityOnly`. Điểm tra cứu `decode()`.
- `cart/service/SelfCartReadService.java` — Thành phần Self Cart Read Service trong package nghiệp vụ. Điểm tra cứu `getForVerifiedSelf()`.
- `cart/service/impl/SelfCartDeleteServiceImpl.java` — Xóa dòng giỏ theo người sở hữu và SKU trong biên ghi. Điểm tra cứu `deleteForVerifiedSelf()`.
- `cart/service/impl/SelfCartPutServiceImpl.java` — Điều phối preflight, kiểm dữ liệu hiện hành và cập nhật số lượng giỏ theo chủ. Điểm tra cứu `putForVerifiedSelf()`.
- `cart/service/impl/SelfCartReadServiceImpl.java` — Dựng giỏ chính chủ và quan sát dữ liệu catalog/tồn phục vụ hiển thị. Điểm tra cứu `getForVerifiedSelf()`.

### `catalog` (27 file)

- `catalog/entity/Category.java` — bảng `Category`: `parent_id` (tự tham chiếu, cho phép cây danh mục), `name`, `slug` (unique), `status` (`ACTIVE`/`INACTIVE`), `created_at`. Quan hệ `parentIdRef` chỉ-đọc. Bảng `Category`. Điểm tra cứu `getId()`, `setId()`, `getParentId()`, `setParentId()`, `getName()`, `setName()`.
- `catalog/entity/Product.java` — bảng `Product`: `category_id`, `name`, `slug` (unique), `product_type`, `brand_name`, `description` (NVARCHAR MAX), `status`. Bảng `Product`. Điểm tra cứu `getId()`, `setId()`, `getCategoryId()`, `setCategoryId()`, `getName()`, `setName()`.
- `catalog/entity/ProductImage.java` — bảng `ProductImage`: `product_id`, `variant_id` (nullable — ảnh chung hoặc ảnh theo phiên bản), `image_url` (1000), `alt_text`, `sort_order`, `is_primary` (BIT). Bảng `ProductImage`. Điểm tra cứu `getId()`, `setId()`, `getProductId()`, `setProductId()`, `getVariantId()`, `setVariantId()`.
- `catalog/entity/ProductVariant.java` — bảng `ProductVariant` (SKU): `sku_code` (unique), `variant_name`, `variant_signature` (unique trong 1 product), `price` DECIMAL(19,2), `sale_price` (nullable, DB CHECK `0 <= sale_price <= price`), `sale_start_at`, `sale_end_at`, `status`. Bảng `ProductVariant`. Điểm tra cứu `getId()`, `setId()`, `getProductId()`, `setProductId()`, `getSkuCode()`, `setSkuCode()`.
- `catalog/entity/VariantAttribute.java` — bảng `VariantAttribute`, PK `(variant_id, attribute_code)`, `attribute_value`; factory `create(variantId, code, value)`. Dùng cho "Dung lượng: 256GB", "Màu: Titan". Bảng `VariantAttribute`. Điểm tra cứu `create()`, `getVariantId()`, `setVariantId()`, `getAttributeCode()`, `setAttributeCode()`, `getAttributeValue()`.
- `catalog/entity/id/VariantAttributeId.java` — khóa phức hợp. Điểm tra cứu `getVariantId()`, `setVariantId()`, `getAttributeCode()`, `setAttributeCode()`.
- `catalog/repository/CategoryRepository.java` — `findByStatus(status, Pageable)`, `findAllByStatus(status)` (lấy hết để lọc tổ tiên trong bộ nhớ). Điểm tra cứu `findByStatus()`, `findAllByStatus()`.
- `catalog/repository/ProductImageRepository.java` — `findByProductId`, `findAllByProductId`, `findAllByProductIdIn(ids)`. Điểm tra cứu `findByProductId()`, `findAllByProductId()`, `findAllByProductIdIn()`.
- `catalog/repository/ProductRepository.java` — `findByCategoryId`, `findAllByStatus`, `findAllByStatus(status, Pageable)` (phân trang có thứ tự id xác định). Điểm tra cứu `findByCategoryId()`, `findAllByStatus()`.
- `catalog/repository/ProductVariantRepository.java` — `findByProductId`, `findAllByProductId`, `findAllByStatus`, `findAllByProductIdInAndStatus(ids, "ACTIVE")` (batch load tối đa 50 product). Điểm tra cứu `findByProductId()`, `findAllByProductId()`, `findAllByStatus()`, `findAllByProductIdInAndStatus()`.
- `catalog/repository/VariantAttributeRepository.java` — `findAllByVariantId`, `deleteByVariantId`. Điểm tra cứu `findAllByVariantId()`, `deleteByVariantId()`.
- `catalog/repository/adapter/JpaPublicProductDetailSource.java` — cài `PublicProductDetailService.SnapshotSource`: đọc Product (phải `ACTIVE`), toàn bộ Category ACTIVE, toàn bộ Variant của product (kể cả INACTIVE — service tự lọc), toàn bộ Image của product. Trả `ProductSnapshot`. Điểm tra cứu `load()`. Tham chiếu `Category`, `CategoryRepository`, `Product`, `ProductImage`, `ProductImageRepository`.
- `catalog/repository/adapter/JpaPublicProductListSource.java` — cài `BoundedSnapshotSource` (5 method). Điểm tra cứu `loadActiveCategories()`, `loadActiveProductPage()`, `loadActiveVariantsForIds()`, `loadImagesForIds()`, `load()`. Tham chiếu `BoundedPublicProductPager`, `Category`, `CategoryRepository`, `Product`, `ProductImage`.
- `catalog/repository/adapter/JpaPublicVariantSource.java` — cài `PublicVariantService.SnapshotSource`: Variant phải `ACTIVE` và Product phải `ACTIVE`, kèm danh sách category ACTIVE + attributes. Điểm tra cứu `load()`. Tham chiếu `Category`, `CategoryRepository`, `Product`, `ProductRepository`, `ProductVariant`.
- `catalog/restController/CatalogManagementRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `addCategory()`, `editCategory()`, `addProduct()`, `editProduct()`, `addVariant()`, `editVariant()`. Tham chiếu `Envelope`, `RequestAccess`, `CatalogManagementService`.
- `catalog/restController/PublicCategoryRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `getCategories()`. Tham chiếu `PublicCategoryService`.
- `catalog/restController/PublicProductDetailRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `getProduct()`. Tham chiếu `PublicProductDetailService`.
- `catalog/restController/PublicProductListRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `getProducts()`. Tham chiếu `PublicProductListService`.
- `catalog/restController/PublicVariantRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `getVariant()`. Tham chiếu `PublicVariantService`.
- `catalog/service/BoundedPublicProductPager.java` — đọc catalog theo lô 50 product, giữ đúng thứ tự id. Điểm tra cứu `list()`.
- `catalog/service/CatalogManagementService.java` — CRUD danh mục/sản phẩm/SKU/thuộc tính/ảnh (ghi). Điểm tra cứu `createCategory()`, `updateCategory()`, `createProduct()`, `updateProduct()`, `createVariant()`, `updateVariant()`.
- `catalog/service/PublicCategoryService.java` — Thành phần Public Category Service trong package nghiệp vụ. Điểm tra cứu `list()`.
- `catalog/service/PublicProductDetailService.java` — chi tiết sản phẩm công khai. Điểm tra cứu `get()`.
- `catalog/service/PublicProductListService.java` — Thành phần Public Product List Service trong package nghiệp vụ. Điểm tra cứu `list()`.
- `catalog/service/PublicVariantService.java` — chi tiết 1 SKU: Variant ACTIVE + Product ACTIVE + category public; attributes sort theo code; giá hiển thị như trên. Trả `PublicVariant{id,productId,skuCode,variantName,attributes,displayPrice,priceAsOf}`. Điểm tra cứu `get()`.
- `catalog/service/TrustedPublicImageUrlPolicy.java` — **cổng lọc URL ảnh**. Điểm tra cứu `isPublic()`.
- `catalog/service/impl/PublicCategoryServiceImpl.java` — trả danh mục công khai. Điểm tra cứu `list()`.

### `common` (7 file)

- `common/dto/ApiErrorResponse.java` — DTO lỗi dùng chung chứa mã, thông báo và metadata request. Record `error`, `meta`. Điểm tra cứu `from()`.
- `common/dto/Envelope.java` — Vỏ dữ liệu thành công dùng ở nhiều controller, kèm metadata request.
- `common/exception/BusinessException.java` — exception nghiệp vụ mang `ErrorCode`; message = tên enum (không lộ chi tiết). Điểm tra cứu `errorCode()`.
- `common/exception/ErrorCode.java` — enum 7 mã lỗi có `httpStatus`, `code`, `publicMessage` (tiếng Việt): `INVALID_REQUEST(400)`, `VALIDATION_FAILED(400)`, `RESOURCE_NOT_FOUND(404)`, `BUSINESS_CONFLICT(409)`, `IDEMPOTENCY_KEY_REUSED(409)`, `AUTHENTICATION_REQUIRED(401)`, `ACCESS_DENIED(403)`. Điểm tra cứu `httpStatus()`, `code()`, `publicMessage()`.
- `common/exception/GlobalRestExceptionHandler.java` — Tập trung xử lý exception MVC, giữ hợp đồng HTTP được khai báo. Điểm tra cứu `handleBusiness()`, `handleBeanValidation()`, `handleConstraint()`, `handleMalformedBody()`, `handleIntegrity()`.
- `common/service/IdSequence.java` — cấp ID từ SQL Server SEQUENCE qua `JdbcTemplate`. Điểm tra cứu `next()`.
- `common/service/ReviewIdAllocator.java` — bảng `ProductReview` **không có sequence** trong V3.6, nên cấp ID bằng `SELECT COALESCE(MAX(id),0)+1 FROM ProductReview WITH (UPDLOCK, HOLDLOCK)` (khóa bảng để tránh trùng). Điểm tra cứu `next()`.

### `config` (7 file)

- `config/DevAdminBootstrapConfiguration.java` — chỉ chạy khi `cyberphone.dev.bootstrap-admin=true` **và** JDBC URL đúng `localhost/127.0.0.1` + `databaseName=Cyberphone_DATN_CODE0083`; mật khẩu admin ≥ 12 ký tự. Điểm tra cứu `bootstrapLocalAdmin()`.
- `config/HttpSecurityBoundaryConfiguration.java` — Cấu hình ranh giới HTTP, CORS, CSRF và danh sách route vào MVC. Điểm tra cứu `securityFilterChain()`.
- `config/MeCandidateWiring.java` — **nơi lắp ráp bean** cho toàn bộ các port/adapter (vì nhiều adapter là class thường, không `@Service`). Điểm tra cứu `jpaCartRoleChecker()`, `jpaSelfCartSnapshotSource()`, `cartReadService()`, `cartDeleteSource()`, `selfCartDeleteService()`, `cartPutCatalogReader()`.
- `config/QrExpirySchedulingConfiguration.java` — `@EnableScheduling` **chỉ khi** bật `sprint4.qr-expiry-enabled` hoặc `sprint4.pickup-escalation-enabled`.
- `config/ScheduledJobsEnabledCondition.java` — điều kiện trên. Điểm tra cứu `matches()`.
- `config/TrustedRsaPemLoader.java` — nạp **public key PEM** từ đường dẫn tuyệt đối tin cậy: từ chối symlink, file <100B hoặc >16KB, chỉ nhận `BEGIN PUBLIC KEY`, base64 hợp lệ, RSA ≥ 2048 bit. Điểm tra cứu `loadPublicKey()`.
- `config/WarehouseReadOnlyConfiguration.java` — Cấu hình bean và tích hợp Spring cho Warehouse Read Only. Điểm tra cứu `warehouseReadOnlyCandidateService()`.

### `discount` (7 file)

- `discount/entity/Discount.java` — bảng `Discount`: `code` (unique), `name`, `discount_type` (`PERCENT`/`AMOUNT`), `discount_value`, `max_discount`, `min_merchandise_amount`, `usage_limit` (nullable = không giới hạn), `usage_count`, `start_at`, `end_at`, `status`, `version` (`@Version`). Bảng `Discount`. Điểm tra cứu `getId()`, `setId()`, `getCode()`, `setCode()`, `getName()`, `setName()`.
- `discount/repository/DiscountRepository.java` — `findByCode(code)`. Điểm tra cứu `findByCode()`.
- `discount/restController/DiscountRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `validate()`, `list()`, `create()`, `update()`. Tham chiếu `RequestAccess`, `Envelope`, `DiscountFormPolicy`, `DiscountService`.
- `discount/service/DiscountFormPolicy.java` — validate form (dùng chung cho create/update). Điểm tra cứu `validate()`, `validateMerchandise()`.
- `discount/service/DiscountQuoteEvaluationPolicy.java` — **luật tính giảm giá thuần** (không ghi DB, không tăng usage). Điểm tra cứu `calculate()`.
- `discount/service/DiscountService.java` — Thành phần Discount Service trong package nghiệp vụ. Điểm tra cứu `list()`, `create()`, `update()`, `validate()`.
- `discount/service/impl/DiscountServiceImpl.java` — Cài đặt nghiệp vụ/hợp đồng `DiscountService`. Điểm tra cứu `list()`, `create()`, `update()`, `validate()`.

### `favorite` (5 file)

- `favorite/entity/ProductFavorite.java` — bảng `ProductFavorite`, PK `(user_id, product_id)`, `created_at`; factory `create`. Bảng `ProductFavorite`. Điểm tra cứu `create()`, `getUserId()`, `setUserId()`, `getProductId()`, `setProductId()`, `getCreatedAt()`.
- `favorite/entity/id/ProductFavoriteId.java` — khóa phức hợp. Điểm tra cứu `getUserId()`, `setUserId()`, `getProductId()`, `setProductId()`.
- `favorite/repository/ProductFavoriteRepository.java` — `findAllByUserIdOrderByCreatedAtDescProductIdAsc`, `deleteByUserIdAndProductId`, và JPQL `findFavoriteStats(pageable)` trả projection `(productId, name, favorites)` sắp theo số lượt giảm dần. Điểm tra cứu `deleteByUserIdAndProductId()`.
- `favorite/service/FavoriteService.java` — Thành phần Favorite Service trong package nghiệp vụ. Điểm tra cứu `list()`, `add()`, `remove()`.
- `favorite/service/impl/FavoriteServiceImpl.java` — Cài đặt nghiệp vụ/hợp đồng `FavoriteService`. Điểm tra cứu `list()`, `add()`, `remove()`. Có cờ ở mục 4.

### `ops` (3 file)

- `ops/BackendEnvironmentPreflight.java` — công cụ **offline** (chạy `main`) kiểm tra biến môi trường trước khi khởi động backend. Điểm tra cứu `inspect()`, `main()`.
- `ops/entity/AuditLog.java` — bảng `AuditLog`: `actor_user_id`, `action`, `target_type`, `target_id`, `old_value`, `new_value`, `reason`, `correlation_id`, `created_at`. Bảng `AuditLog`. Điểm tra cứu `getId()`, `setId()`, `getActorUserId()`, `setActorUserId()`, `getAction()`, `setAction()`.
- `ops/repository/AuditLogRepository.java` — `JpaRepository` rỗng (chưa có truy vấn nào dùng). Interface. Tham chiếu `AuditLog`.

### `order` (81 file)

- `order/dto/CheckoutCouponSnapshot.java` — bản chụp Discount đọc dưới khóa DB; **không phải** voucher đã áp. Record `id`, `code`, `status`, `type`, `value`, `maximum`, `minimum`, `usageLimit`.
- `order/dto/CheckoutIntent.java` — "ý định đặt hàng" đã chuẩn hóa (record có validate trong compact constructor). Record `fulfillmentMethod`, `paymentMethod`, `recipientName`, `recipientPhone`, `deliveryAddress`, `couponCode`, `shippingQuoteRef`, `currency`.
- `order/dto/CheckoutIntentLine.java` — `(variantId>0, quantity 1..20)`. Record `variantId`, `quantity`.
- `order/dto/CheckoutOwnedCartLine.java` — dòng giỏ đọc từ DB theo owner (không bao giờ từ HTTP body). Record `ownerUserId`, `variantId`, `quantity`.
- `order/dto/CheckoutPricedSku.java` — snapshot giá SKU đọc dưới khóa (listPrice, salePrice, saleStart/End, trạng thái product/variant). Record `variantId`, `skuCode`, `variantName`, `productName`, `productType`, `productStatus`, `variantStatus`, `listPrice`.
- `order/dto/CheckoutQuote.java` — tổng hợp bảng giá: `lines, subtotal, skuDiscountTotal, merchandiseAmount, discountId, discountCode, orderDiscountTotal, shippingFee, grandTotal`. Record `lines`, `subtotal`, `skuDiscountTotal`, `merchandiseAmount`, `discountId`, `discountCode`, `orderDiscountTotal`, `shippingFee`.
- `order/dto/CheckoutQuoteLine.java` — giá từng dòng (unitListPrice, unitSellingPrice, listTotal, skuDiscountTotal, lineTotal). Record `variantId`, `quantity`, `productName`, `skuCode`, `variantName`, `productType`, `unitListPrice`, `unitSellingPrice`.
- `order/dto/CheckoutReadinessData.java` — kết quả preview: `lines, advisoryMerchandiseSubtotal, readyForFinalValidation, blockers, observedAt, stockNotReserved, orderNotCreated` — luôn khẳng định **không giữ tồn, không tạo đơn**; khi chặn thì **không trả tổng tiền**. Record `lines`, `advisoryMerchandiseSubtotal`, `readyForFinalValidation`, `blockers`, `observedAt`, `stockNotReserved`, `orderNotCreated`.
- `order/dto/CheckoutReadinessLine.java` — dòng advisory (variantId, quantity, advisoryUnitPrice, advisoryLineSubtotal, currentlyEligible). Record `variantId`, `quantity`, `advisoryUnitPrice`, `advisoryLineSubtotal`, `currentlyEligible`.
- `order/dto/CheckoutReplayData.java` — bản ghi đơn tối thiểu cho replay (orderId, orderCode, 3 trạng thái). Record `orderId`, `orderCode`, `orderStatus`, `paymentStatus`, `fulfillmentStatus`.
- `order/dto/CheckoutStockSnapshot.java` — quan sát InventoryBalance dưới khóa (onHand, reserved, available=onHand-reserved, version); lệch → ném lỗi. Record `variantId`, `onHand`, `reserved`, `available`, `version`.
- `order/dto/CheckoutWireRequest.java` — JSON đã parse nghiêm ngặt: `idempotencyKey` (qua `CheckoutIdempotencyPolicy.requireClientKey`) + `CheckoutIntent`. Record `idempotencyKey`, `intent`. Tham chiếu `CheckoutIdempotencyPolicy`.
- `order/entity/OrderItem.java` — bảng `OrderItem`, ID từ `dbo.Seq_OrderItem_Id`. Bảng `OrderItem`. Điểm tra cứu `getId()`, `setId()`, `getOrderId()`, `setOrderId()`, `getVariantId()`, `setVariantId()`.
- `order/entity/SalesOrder.java` — bảng `SalesOrder`, ID từ `dbo.Seq_SalesOrder_Id`. Bảng `SalesOrder`. Điểm tra cứu `getId()`, `setId()`, `getOrderCode()`, `setOrderCode()`, `getRequestKey()`, `setRequestKey()`.
- `order/repository/OrderItemRepository.java` — Repository Spring Data cho `OrderItem`. Điểm tra cứu `findAllByOrderIdOrderByVariantIdAscIdAsc()`, `findAllForUpdateByOrderIdOrderByVariantIdAscIdAsc()`, `findReviewEligibleItem()`, `findByIdAndOrderId()`.
- `order/repository/SalesOrderRepository.java` — Repository Spring Data cho `SalesOrder`. Điểm tra cứu `findTopById()`, `findByCreatedByUserIdAndChannel()`, `findByIdAndCreatedByUserIdAndChannel()`, `findByRequestKeyAndCreatedByUserId()`.
- `order/repository/adapter/JpaCheckoutAtomicStore.java` — Adapter thực hiện ghi đơn/dòng hàng, giữ tồn, ghi movement, cập nhật coupon và xóa giỏ. Điểm tra cứu `requireJoinedTransaction()`, `commitLocked()`. Tham chiếu `CartItemRepository`, `CustomerRepository`, `Customer`, `CheckoutFingerprintPolicy`, `CheckoutIdempotencyPolicy`.
- `order/repository/adapter/JpaCheckoutOwnedCartReader.java` — đọc giỏ của chính chủ sau khi đã khóa AppUser; >200 dòng → lỗi; kiểm ownership từng dòng. Điểm tra cứu `readForVerifiedOwner()`. Tham chiếu `CartItem`, `CartItemRepository`, `CheckoutOwnedCartLine`, `CheckoutSubmissionGuard`.
- `order/repository/adapter/JpaCheckoutQuoteSource.java` — đọc giá + coupon dưới khóa: `PESSIMISTIC_READ` cho ProductVariant & Product theo id tăng dần; coupon: tra lần đầu không khóa (`findByCode`), rồi khóa lại `PESSIMISTIC_WRITE` — không khớp → lỗi. Điểm tra cứu `readLockedSortedVariants()`. Tham chiếu `Product`, `ProductVariant`, `Discount`, `DiscountRepository`, `CheckoutCouponSnapshot`.
- `order/repository/adapter/JpaCheckoutReplayReader.java` — đọc đơn theo `(scopedKey, ownerId)`; kiểm lại ownership trước khi trả. Điểm tra cứu `findByOwnerAndKey()`. Tham chiếu `CheckoutReplayData`, `SalesOrder`, `SalesOrderRepository`, `CheckoutReplayService`.
- `order/repository/adapter/JpaCheckoutStockLock.java` — khóa InventoryBalance **theo thứ tự variantId tăng dần** (validate toàn chuỗi trước khi khóa bất kỳ dòng nào); từng dòng kiểm hợp lệ; trả `CheckoutStockSnapshot`. Điểm tra cứu `lockSortedUniqueVariants()`. Tham chiếu `CheckoutStockSnapshot`, `CheckoutStockLock`, `InventoryBalance`.
- `order/repository/adapter/SpringCheckoutJpaTransactionAffinityGate.java` — gate kiểm `PlatformTransactionManager` phải là `JpaTransactionManager` đúng EMF; sau khi begin phải có resource EMF gắn thread. Điểm tra cứu `requireCompatibleManager()`, `requireJoinedJpaContext()`. Tham chiếu `CheckoutJpaTransactionAffinityGate`.
- `order/repository/adapter/SpringCheckoutMethodAdvisabilityGate.java` — kiểm tĩnh chuỗi AOP của bean submit: đúng 1 `TransactionInterceptor`, pointcut khớp method `submit`, transaction attribute `REQUIRED` + write + đúng manager. Điểm tra cứu `requireTransactionalSubmitProxy()`. Tham chiếu `CheckoutWireRequest`, `CheckoutAtomicSubmitService`, `CheckoutTransactionBeanNames`, `CheckoutTransactionalAopGate`, `CheckoutAtomicSubmitServiceImpl`.
- `order/repository/adapter/SpringCheckoutProgrammaticBoundary.java` — mở transaction `REQUIRES_NEW` qua supervisor, kiểm gate trước; nếu JPA không gắn được → rollback ngay. Điểm tra cứu `begin()`, `commit()`, `rollback()`, `rollbackOnlyObservation()`, `isCompleted()`. Tham chiếu `CheckoutProgrammaticTransactionSupervisor`, `CheckoutJpaTransactionAffinityGate`, `CheckoutTransactionalAopGate`.
- `order/repository/adapter/SpringCheckoutRecoveryTransactionGate.java` — cấm recovery khi còn transaction/synchronization active. Điểm tra cứu `requireOutsideTransaction()`. Tham chiếu `CheckoutRecoveryTransactionGate`.
- `order/repository/adapter/SpringCheckoutTransactionalAopGate.java` — kiểm proxy có `TransactionInterceptor` và `@Transactional` trên method `submit` đúng manager/propagation/không readOnly. Điểm tra cứu `requireTransactionalSubmitProxy()`. Tham chiếu `CheckoutWireRequest`, `CheckoutAtomicSubmitService`, `CheckoutTransactionBeanNames`, `CheckoutTransactionalAopGate`, `CheckoutAtomicSubmitServiceImpl`.
- `order/restController/BankTransferReportRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `report()`, `queue()`. Tham chiếu `RequestAccess`, `Envelope`, `BankTransferReportService`. Có cờ ở mục 4.
- `order/restController/CancelOrderRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `cancelSelf()`, `cancelStaff()`. Tham chiếu `RequestAccess`, `Envelope`, `CancelOrderService`.
- `order/restController/CheckoutPreviewRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `preview()`. Tham chiếu `RequestAccess`, `Envelope`, `CheckoutReadinessData`, `SelfCheckoutReadinessService`.
- `order/restController/CheckoutSubmitRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `submit()`. Tham chiếu `RequestAccess`, `Envelope`, `CheckoutWireRequest`, `CheckoutProgrammaticTransactionSupervisor`, `CheckoutWireInputPolicy`. Có cờ ở mục 4.
- `order/restController/FulfillmentQueueRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `list()`. Tham chiếu `RequestAccess`, `Envelope`, `FulfillmentQueueService`.
- `order/restController/FulfillmentTransitionRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `prepare()`, `readyForPickup()`, `pickupHandover()`, `deliveryHandover()`, `confirmDelivery()`, `markDeliveryFailed()`. Tham chiếu `RequestAccess`, `Envelope`, `FulfillmentTransitionService`.
- `order/restController/PosPendingRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `create()`. Tham chiếu `RequestAccess`, `Envelope`, `PosOrderService`, `PosInput`.
- `order/restController/SelfOrderReadRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `list()`, `detail()`. Tham chiếu `RequestAccess`, `Envelope`, `SelfOrderReadService`.
- `order/restController/StaffOrderConfirmRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `confirm()`. Tham chiếu `RequestAccess`, `Envelope`, `StaffOrderConfirmService`.
- `order/restController/StaffOrderRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `list()`, `one()`. Tham chiếu `RequestAccess`, `Envelope`, `StaffOrderReadService`, `OrderData`.
- `order/service/BankTransferReportService.java` — Thành phần Bank Transfer Report Service trong package nghiệp vụ. Điểm tra cứu `canReport()`, `report()`, `reconciliationQueue()`.
- `order/service/CancelOrderService.java` — Thành phần Cancel Order Service trong package nghiệp vụ. Điểm tra cứu `cancel()`, `expireUnverifiedBankTransfer()`, `canRequestCancellation()`. Có cờ ở mục 4.
- `order/service/CheckoutAtomicStore.java` — Port ghi đơn, dòng hàng, movement, reservation và giỏ trong biên giao dịch. Điểm tra cứu `requireJoinedTransaction()`.
- `order/service/CheckoutAtomicSubmitService.java` — Thành phần Checkout Atomic Submit Service trong package nghiệp vụ. Điểm tra cứu `submit()`.
- `order/service/CheckoutCommitOutcomeEvidencePolicy.java` — bảng quyết định cho commit không xác định (mất ACK): chỉ khi reporter tin cậy + transaction đã kết thúc + đúng biên commit + đúng signal → cho phép đọc đối soát. **Không bao giờ** cho retry INSERT. Điểm tra cứu `mayPerformOwnerScopedRead()`, `mayRetryInsertAutomatically()`, `review()`.
- `order/service/CheckoutCommitTransportSignalPolicy.java` — Phân loại tín hiệu lỗi ở thời điểm commit để chọn hướng đối soát. Điểm tra cứu `review()`.
- `order/service/CheckoutFingerprintPolicy.java` — SHA-256 của intent chuẩn hóa, version `CP-V36-CHECKOUT-INTENT-V1`; ghi từng field bằng length-prefix (không nối chuỗi mơ hồ); hash cũ **không bao giờ** được tính lại theo quy tắc mới. Điểm tra cứu `sha256()`.
- `order/service/CheckoutIdempotencyPolicy.java` — `scopedKey = "U{userId}X{clientKey}"` (clientKey `[A-Z0-9]{16,80}`); so request hash 64-hex bằng `MessageDigest.isEqual` (constant-time) → `REPLAY_SAME_REQUEST | REJECT_KEY_REUSE`. Điểm tra cứu `scopedKey()`, `requireClientKey()`, `compareRequestHashes()`.
- `order/service/CheckoutJpaTransactionAffinityGate.java` — Thành phần Checkout Jpa Transaction Affinity Gate trong package nghiệp vụ. Điểm tra cứu `requireCompatibleManager()`, `requireJoinedJpaContext()`.
- `order/service/CheckoutPostRollbackPolicy.java` — bảng quyết định sau rollback: `RETURN_EXISTING_ORDER | REJECT_KEY_REUSE | INVESTIGATE_NO_MATCH_AFTER_UNIQUE_VIOLATION | UNKNOWN_COMMIT_DO_NOT_AUTO_RETRY`. Điểm tra cứu `decide()`.
- `order/service/CheckoutPostRollbackRecoveryService.java` — Thành phần Checkout Post Rollback Recovery Service trong package nghiệp vụ. Interface. Tham chiếu `CheckoutReplayData`, `CheckoutWireRequest`, `AccessRequestGate`.
- `order/service/CheckoutPostTransactionDispositionService.java` — hợp nhất các nhánh recovery thành `Disposition{REPLAY_EXISTING_ORDER, REJECT_KEY_REUSE, VERIFIED_UNIQUE_NO_VISIBLE_ORDER_INVESTIGATE, COMMIT_UNKNOWN_DO_NOT_RETRY, UNVERIFIED_SQL_FAILURE_NO_REPLAY}`. Điểm tra cứu `mayRetryInsertAutomatically()`, `afterFailedUniqueInsert()`, `afterIndeterminateCommit()`, `afterIndeterminateCommitWithEvidence()`.
- `order/service/CheckoutProgrammaticTransactionSupervisor.java` — Điều phối begin/submit/commit/rollback và kết quả cần đối soát. Điểm tra cứu `mayRetryInsertAutomatically()`, `submitOnce()`.
- `order/service/CheckoutQuotePolicy.java` — Tính giá SKU, coupon, phí giao hàng và tổng tiền theo dữ liệu server. Điểm tra cứu `calculate()`.
- `order/service/CheckoutQuoteSource.java` — Thành phần Checkout Quote Source trong package nghiệp vụ. Điểm tra cứu `readLockedSortedVariants()`.
- `order/service/CheckoutRecoveryTransactionGate.java` — Thành phần Checkout Recovery Transaction Gate trong package nghiệp vụ. Điểm tra cứu `requireOutsideTransaction()`.
- `order/service/CheckoutReplayService.java` — Thành phần Checkout Replay Service trong package nghiệp vụ. Điểm tra cứu `inspect()`.
- `order/service/CheckoutSqlServerDuplicateKeyPolicy.java` — Phân loại lỗi unique key SQL Server trong luồng checkout. Điểm tra cứu `classify()`.
- `order/service/CheckoutSqlServerUniqueRecoveryDispatcher.java` — Thành phần Checkout Sql Server Unique Recovery Dispatcher trong package nghiệp vụ. Điểm tra cứu `resolveIfVerifiedAfterRollback()`.
- `order/service/CheckoutStockLock.java` — Thành phần Checkout Stock Lock trong package nghiệp vụ. Điểm tra cứu `lockSortedUniqueVariants()`.
- `order/service/CheckoutSubmissionGuard.java` — Thành phần Checkout Submission Guard trong package nghiệp vụ. Điểm tra cứu `inspectLocked()`.
- `order/service/CheckoutTransactionBeanNames.java` — Thành phần Checkout Transaction Bean Names trong package nghiệp vụ.
- `order/service/CheckoutTransactionBoundaryStatePolicy.java` — Đánh giá quan sát trạng thái giao dịch trước commit. Điểm tra cứu `beforeCommit()`.
- `order/service/CheckoutTransactionalAopGate.java` — Thành phần Checkout Transactional Aop Gate trong package nghiệp vụ. Điểm tra cứu `requireTransactionalSubmitProxy()`.
- `order/service/CheckoutWireInputPolicy.java` — Chính sách Content-Type và kích thước/định dạng dữ liệu thô của checkout. Điểm tra cứu `requireContentType()`, `requireUtf8()`.
- `order/service/CheckoutWireJsonDecoder.java` — Chuyển JSON thành wire request và intent đã kiểm tra. Điểm tra cứu `decode()`.
- `order/service/FulfillmentQueueService.java` — hàng đợi fulfillment (read-only): status mở = NOT_STARTED, PREPARING, READY_FOR_PICKUP, IN_TRANSIT, DELIVERED, DELIVERY_FAILED, RETURN_PENDING, RETURN_RECEIVED; page/size ≤ 50. Điểm tra cứu `list()`.
- `order/service/FulfillmentTransitionService.java` — các chuyển trạng thái fulfillment, cờ `sprint4.fulfillment-writes-enabled`. Thứ tự khóa nhất quán: **SalesOrder → OrderItem → InventoryBalance → DeviceUnit**. Điểm tra cứu `prepare()`, `readyForPickup()`, `pickupHandover()`, `deliveryHandover()`, `confirmDelivery()`, `markDeliveryFailed()`. Có cờ ở mục 4.
- `order/service/PickupEscalationJob.java` — Job quét lô đơn quá hạn nhận và gọi xử lý cảnh báo. Điểm tra cứu `scheduledRun()`, `markBatch()`. Có cờ ở mục 4.
- `order/service/PickupEscalationService.java` — Thành phần Pickup Escalation Service trong package nghiệp vụ. Điểm tra cứu `markForManager()`. Có cờ ở mục 4.
- `order/service/PosOrderService.java` — bán tại quầy, cờ `sprint3.pos-writes-enabled`. Điểm tra cứu `create()`. Có cờ ở mục 4.
- `order/service/QrExpiryJob.java` — Job quét lô đơn chuyển khoản quá hạn và gọi dịch vụ xử lý. Điểm tra cứu `scheduledRun()`, `expireBatch()`. Có cờ ở mục 4.
- `order/service/SelfCheckoutReadinessService.java` — Thành phần Self Checkout Readiness Service trong package nghiệp vụ. Điểm tra cứu `inspectForVerifiedSelf()`.
- `order/service/SelfOrderReadService.java` — Thành phần Self Order Read Service trong package nghiệp vụ. Điểm tra cứu `list()`, `detail()`.
- `order/service/StaffOrderConfirmService.java` — Thành phần Staff Order Confirm Service trong package nghiệp vụ. Điểm tra cứu `confirm()`.
- `order/service/StaffOrderReadService.java` — Thành phần Staff Order Read Service trong package nghiệp vụ. Điểm tra cứu `list()`, `one()`.
- `order/service/impl/BankTransferReportServiceImpl.java` — Cài đặt nghiệp vụ/hợp đồng `BankTransferReportService`. Điểm tra cứu `canReport()`, `report()`, `reconciliationQueue()`. Có cờ ở mục 4.
- `order/service/impl/CheckoutAtomicSubmitServiceImpl.java` — Điều phối guard, nguồn báo giá, tính tiền và ghi đơn trong transaction. Điểm tra cứu `submit()`.
- `order/service/impl/CheckoutPostRollbackRecoveryServiceImpl.java` — cài đặt interface recovery: bắt buộc qua `CheckoutRecoveryTransactionGate.requireOutsideTransaction()` trước khi đọc; gọi `CheckoutReplayService.inspect` (bean riêng `@Transactional(readOnly=true)`); dựng `Resolution(action, order)`. Bản thân class **không** `@Transactional`. Điểm tra cứu `resolveAfterCompletedTransaction()`.
- `order/service/impl/CheckoutReplayServiceImpl.java` — Cài đặt nghiệp vụ/hợp đồng `CheckoutReplayService`. Điểm tra cứu `inspect()`.
- `order/service/impl/CheckoutSubmissionGuardImpl.java` — Khóa chủ giỏ, kiểm vai trò hiện hành, replay theo owner, đối chiếu giỏ và quan sát tồn. Điểm tra cứu `inspectLocked()`.
- `order/service/impl/SelfCheckoutReadinessServiceImpl.java` — Cài đặt nghiệp vụ/hợp đồng `SelfCheckoutReadinessService`. Điểm tra cứu `inspectForVerifiedSelf()`.
- `order/service/impl/SelfOrderReadServiceImpl.java` — Cài đặt nghiệp vụ/hợp đồng `SelfOrderReadService`. Điểm tra cứu `list()`, `detail()`.
- `order/service/impl/StaffOrderConfirmServiceImpl.java` — Cài đặt nghiệp vụ/hợp đồng `StaffOrderConfirmService`. Điểm tra cứu `confirm()`. Có cờ ở mục 4.
- `order/service/impl/StaffOrderReadServiceImpl.java` — cài `StaffOrderReadService`: `list` (page 0..100000, size 1..50, sort id giảm) và `one`; map `SalesOrder` → `OrderData` DTO, không serialize entity. Điểm tra cứu `list()`, `one()`.

### `payment` (11 file)

- `payment/entity/PaymentTransaction.java` — Entity ánh xạ mô hình lưu trữ Payment Transaction. Bảng `PaymentTransaction`. Điểm tra cứu `getId()`, `setId()`, `getTransactionCode()`, `setTransactionCode()`, `getOrderId()`, `setOrderId()`.
- `payment/entity/Refund.java` — Entity ánh xạ mô hình lưu trữ Refund. Bảng `Refund`. Điểm tra cứu `getId()`, `setId()`, `getRefundCode()`, `setRefundCode()`, `getRequestKey()`, `setRequestKey()`.
- `payment/repository/PaymentTransactionRepository.java` — `findByOrderIdOrderByCreatedAtDescIdDesc`, `findByIdAndOrderId`. Điểm tra cứu `findByOrderIdOrderByCreatedAtDescIdDesc()`, `findByIdAndOrderId()`.
- `payment/repository/RefundReadProjection.java` — projection đóng: chỉ 11 trường an toàn. Điểm tra cứu `getId()`, `getRefundCode()`, `getOrderId()`, `getPaymentTransactionId()`, `getRefundReason()`, `getStatus()`.
- `payment/repository/RefundRepository.java` — 2 JPQL trả projection đọc (loại bỏ evidence/transfer reference). Điểm tra cứu `findAllReadProjection()`, `findReadProjectionById()`.
- `payment/restController/PaymentReadRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `forOrder()`, `one()`. Tham chiếu `RequestAccess`, `Envelope`, `PaymentReadService`.
- `payment/restController/RefundReadRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `list()`, `one()`. Tham chiếu `RequestAccess`, `Envelope`, `RefundReadService`.
- `payment/service/PaymentReadService.java` — Thành phần Payment Read Service trong package nghiệp vụ. Điểm tra cứu `forOrder()`, `one()`.
- `payment/service/RefundReadService.java` — Thành phần Refund Read Service trong package nghiệp vụ. Điểm tra cứu `list()`, `one()`.
- `payment/service/impl/PaymentReadServiceImpl.java` — Cài đặt nghiệp vụ/hợp đồng `PaymentReadService`. Điểm tra cứu `forOrder()`, `one()`.
- `payment/service/impl/RefundReadServiceImpl.java` — Cài đặt nghiệp vụ/hợp đồng `RefundReadService`. Điểm tra cứu `list()`, `one()`. Có cờ ở mục 4.

### `returns` (9 file)

- `returns/entity/ReturnInspection.java` — Entity ánh xạ mô hình lưu trữ Return Inspection. Bảng `ReturnInspection`. Điểm tra cứu `create()`, `getId()`, `setId()`, `getInspectionSource()`, `setInspectionSource()`, `getReturnRequestId()`.
- `returns/entity/ReturnRequest.java` — Entity ánh xạ mô hình lưu trữ Return Request. Bảng `ReturnRequest`. Điểm tra cứu `create()`, `getId()`, `setId()`, `getReturnCode()`, `setReturnCode()`, `getOrderId()`.
- `returns/repository/ReturnInspectionRepository.java` — `findAllByOrderItemIdInAndInspectionSource`, `findAllByReturnRequestIdOrderByOrderItemIdAsc`, `findByReturnRequestIdAndOrderItemId`. Điểm tra cứu `findAllByReturnRequestIdOrderByOrderItemIdAsc()`, `findByReturnRequestIdAndOrderItemId()`.
- `returns/repository/ReturnRequestRepository.java` — `findAllByOrderByRequestedAtDescIdDesc`, `findByOrderIdAndStatusIn(orderId, ACTIVE)` (chặn 2 return cùng đơn). Điểm tra cứu `findAllByOrderByRequestedAtDescIdDesc()`, `findByOrderIdAndStatusIn()`.
- `returns/restController/ReturnRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `list()`, `create()`, `detail()`, `inspect()`, `finishInspection()`. Tham chiếu `RequestAccess`, `Envelope`, `ReturnService`.
- `returns/service/ReturnInspectionIdAllocator.java` — Thành phần Return Inspection Id Allocator trong package nghiệp vụ. Điểm tra cứu `next()`.
- `returns/service/ReturnRequestIdAllocator.java` — Thành phần Return Request Id Allocator trong package nghiệp vụ. Điểm tra cứu `next()`.
- `returns/service/ReturnService.java` — Thành phần Return Service trong package nghiệp vụ. Điểm tra cứu `create()`, `list()`, `detail()`, `inspect()`, `finishInspection()`.
- `returns/service/impl/ReturnServiceImpl.java` — cờ `sprint5.return-writes-enabled` (false → 503/403). Điểm tra cứu `create()`, `list()`, `detail()`, `inspect()`, `finishInspection()`. Có cờ ở mục 4.

### `review` (5 file)

- `review/entity/ProductReview.java` — bảng `ProductReview`: PK thủ công (không sequence), `user_id`, `product_id`, `order_item_id` (**bằng chứng mua**), `rating` (DB CHECK 1–5), `comment` (≤2000), `status` (PENDING/APPROVED/REJECTED), `moderated_by/at`. Factory `create` đặt PENDING. Unique `(user_id, product_id)`. Bảng `ProductReview`. Điểm tra cứu `create()`, `getId()`, `setId()`, `getUserId()`, `setUserId()`, `getProductId()`.
- `review/repository/ProductReviewRepository.java` — `findByUserIdAndProductId`, `findAllByStatusOrderByCreatedAtAscIdAsc` (PENDING cho moderation), `findAllByProductIdAndStatusOrderByCreatedAtDescIdDesc` (APPROVED công khai). Điểm tra cứu `findByUserIdAndProductId()`.
- `review/restController/CommunityRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `favorites()`, `addFavorite()`, `removeFavorite()`, `createReview()`, `updateReview()`, `moderationQueue()`. Tham chiếu `RequestAccess`, `Envelope`, `FavoriteService`, `ReviewService`.
- `review/service/ReviewService.java` — Thành phần Review Service trong package nghiệp vụ. Điểm tra cứu `create()`, `update()`, `publicForProduct()`, `moderationQueue()`, `moderate()`.
- `review/service/impl/ReviewServiceImpl.java` — cờ `sprint5.community-writes-enabled`. Điểm tra cứu `create()`, `update()`, `publicForProduct()`, `moderationQueue()`, `moderate()`. Có cờ ở mục 4.

### `security` (19 file)

- `security/crypto/JwtRegisteredClaimsPolicy.java` — **luật kiểm claims thuần** (không phải parser, không verify chữ ký). Điểm tra cứu `validate()`.
- `security/crypto/JwtRsaKeyRing.java` — chọn khóa công khai theo `kid` từ cấu hình tin cậy (**không bao giờ lấy từ header URL/x5u/jku**). Điểm tra cứu `select()`, `trustedKeyIds()`.
- `security/crypto/NimbusRs256JwtVerifier.java` — adapter Nimbus thật sự verify. Điểm tra cứu `verify()`.
- `security/crypto/RefreshTokenHmac.java` — HMAC-SHA256 với **khóa riêng** (≥32 byte, không dùng khóa ký JWT) trên chuỗi JWT compact. Điểm tra cứu `computeHex()`, `verify()`.
- `security/crypto/Rs256SignatureEvidence.java` — primitive JCA `SHA256withRSA` độc lập để test (không phải parser JWT). Điểm tra cứu `verify()`.
- `security/decision/AccessSessionGuardPolicy.java` — quyết định sau khi JWT đã verify: `sid` và `userId` khớp session DB, session chưa revoke, user `ACTIVE`, chưa hết hạn, `role_version` trong token **bằng** trong DB → `ALLOW_TO_RBAC`; ngược lại `DENY_401`. `ALLOW_TO_RBAC` **chưa phải** cho phép truy cập — vẫn phải qua RBAC. Điểm tra cứu `decide()`.
- `security/decision/LogoutDecisionPolicy.java` — bảng quyết định logout: CSRF sai → 403; bearer & cookie khác `sid` → 401 (không thu hồi gì); cookie hợp lệ + bearer khớp/absent/expired → 204 (revoke hoặc idempotent); trường hợp lạ → `BLOCKED_NEEDS_CONTRACT` (status 0, không phải HTTP). Điểm tra cứu `verified()`, `absent()`, `expired()`, `invalid()`, `decide()`.
- `security/decision/RefreshCommitCoordinator.java` — điều phối refresh có commit thật. Điểm tra cứu `outcome()`, `httpStatus()`, `mayIssueAfterCommit()`, `execute()`.
- `security/decision/RefreshRotationDecisionPolicy.java` — bảng quyết định refresh: `ROTATE_REQUIRED`, `REPLAY_REVOKE_REQUIRED`, `DENY_NO_MUTATION`, `BLOCKED_NEEDS_CONTRACT`; kèm `MutationIntent` (CAS_ROTATE_ONCE / REVOKE_WITH_AUDIT / NONE). Điểm tra cứu `canIssueNewRefreshBeforeCommit()`, `decide()`.
- `security/integration/AccessRequestGate.java` — **cổng tổng hợp truy cập** (dùng khắp nơi). Điểm tra cứu `canProceedToRbac()`, `httpStatusOrZero()`, `evaluate()`.
- `security/integration/JpaJoinedSessionSnapshotProvider.java` — biến thể **1 query** với `@EntityGraph(userIdRef)` để giảm cửa sổ TOCTOU. **Không** là `@Service` (tránh 2 bean cùng interface gây ambiguous) — hiện code dùng `JpaSessionSnapshotProvider`. Điểm tra cứu `findCurrent()`.
- `security/integration/JpaSessionSnapshotProvider.java` — Adapter hạ tầng cho Session Snapshot Provider. Điểm tra cứu `findCurrent()`.
- `security/integration/NimbusAccessTokenProofProvider.java` — cầu nối `AccessRequestGate.TokenProofProvider` → `NimbusRs256JwtVerifier`. Điểm tra cứu `verifyAccess()`.
- `security/web/CsrfOriginPolicy.java` — quyết định CSRF/Origin thuần. Điểm tra cứu `allowedOrigins()`, `requireHttps()`, `evaluate()`.
- `security/web/RefreshCookieAttributes.java` — thuộc tính cookie refresh: `HttpOnly`, `Secure`, host-only, `SameSite=Lax`, `Path=/api/v1/auth`, maxAge ≤ 7 ngày; `planRefresh` chỉ trả plan khi coordinator đã `ROTATED_COMMITTED`; `planClear` để xóa cookie. Điểm tra cứu `planRefresh()`, `planClear()`.
- `security/web/RestAccessDeniedHandler.java` — Thành phần Rest Access Denied Handler trong package nghiệp vụ. Điểm tra cứu `handle()`.
- `security/web/RestAuthenticationEntryPoint.java` — Thành phần Rest Authentication Entry Point trong package nghiệp vụ. Điểm tra cứu `commence()`.
- `security/web/SecurityApiErrorWriter.java` — ghi JSON 401/403 bằng message server, header `Cache-Control: no-store`, `X-Content-Type-Options: nosniff`; không ghi đè response đã commit. Điểm tra cứu `write()`.
- `security/web/SessionBoundCsrfTokens.java` — token CSRF gắn phiên. Điểm tra cứu `value()`, `expiresAt()`, `verify()`, `issue()`.

### `warehouse` (43 file)

- `warehouse/dto/InventoryCatalogEvidence.java` — DTO bằng chứng catalog dùng để đánh giá chuyển tồn. Record `variantId`, `productId`, `productType`, `variantStatus`, `productStatus`, `skuCode`, `listPrice`, `salePrice`. Điểm tra cứu `hasRequiredReviewMetadata()`, `authorizedForWarehouseWrite()`.
- `warehouse/dto/InventoryLockedContext.java` — DTO ngữ cảnh khóa và các quan sát dùng cho chính sách kho. Record `orderId`, `reservation`, `stockVersion`, `device`. Tham chiếu `InventoryReservationTransitionPolicy`.
- `warehouse/entity/DeviceUnit.java` — thiết bị vật lý: `imei` VARCHAR(15) **UNIQUE**, `variant_id`, `status` (RECEIVING → IN_STOCK → ALLOCATED/RESERVED → IN_TRANSIT/SOLD → RETURN_PENDING_CHECK/VOIDED), `condition_status`. Bảng `DeviceUnit`. Điểm tra cứu `getId()`, `setId()`, `getImei()`, `setImei()`, `getVariantId()`, `setVariantId()`.
- `warehouse/entity/InventoryBalance.java` — số dư tồn, PK = `variant_id`: `on_hand ≥ 0`, `reserved ≥ 0`, DB CHECK `reserved <= on_hand`, `version` (`@Version`). Bảng `InventoryBalance`. Điểm tra cứu `getVariantId()`, `setVariantId()`, `getOnHand()`, `setOnHand()`, `getReserved()`, `setReserved()`.
- `warehouse/entity/InventoryMovement.java` — nhật ký: `event_key` **UNIQUE** (chống ghi trùng), `movement_type` (RESERVE/RELEASE/HANDOVER/RECEIPT_CONFIRM/RECEIPT_VOID/POS_SALE), `on_hand_delta`, `reserved_delta`, FK tới `order_item_id`, `receipt_item_id`, `stock_receipt_device_id`, `device_unit_id`, `performed_by`, `note`. Bảng `InventoryMovement`. Điểm tra cứu `getId()`, `setId()`, `getEventKey()`, `setEventKey()`, `getVariantId()`, `setVariantId()`.
- `warehouse/entity/StockReceipt.java` — phiếu nhập: `receipt_code` (unique, `NK-{id}`), `supplier_id`, `status` (DRAFT/CONFIRMED/CANCELLED/VOIDED), `note`, `created_by`, `confirmed_by/at`, `void_approved_by`, `void_reason`, `voided_at`. Bảng `StockReceipt`. Điểm tra cứu `getId()`, `setId()`, `getReceiptCode()`, `setReceiptCode()`, `getSupplierId()`, `setSupplierId()`.
- `warehouse/entity/StockReceiptDevice.java` — liên kết IMEI ↔ dòng phiếu: `receipt_item_id`, `device_unit_id` (unique cặp), `link_status` (DRAFT/CONFIRMED/VOIDED), `linked_by/at`, `confirmed_at`, `voided_at`. Bảng `StockReceiptDevice`. Điểm tra cứu `getId()`, `setId()`, `getReceiptItemId()`, `setReceiptItemId()`, `getDeviceUnitId()`, `setDeviceUnitId()`.
- `warehouse/entity/StockReceiptItem.java` — dòng phiếu: `receipt_id`, `variant_id` (unique trong phiếu), `quantity` 1..200, `unit_cost`. Bảng `StockReceiptItem`. Điểm tra cứu `getId()`, `setId()`, `getReceiptId()`, `setReceiptId()`, `getVariantId()`, `setVariantId()`.
- `warehouse/entity/Supplier.java` — `supplier_code` (unique, `[A-Z0-9_-]{2,50}`), `name`, `phone`, `email`, `address`, `status`. Bảng `Supplier`. Điểm tra cứu `getId()`, `setId()`, `getSupplierCode()`, `setSupplierCode()`, `getName()`, `setName()`.
- `warehouse/repository/DeviceUnitRepository.java` — Repository Spring Data cho `DeviceUnit`. Interface. Tham chiếu `DeviceUnit`.
- `warehouse/repository/InventoryBalanceRepository.java` — Repository Spring Data cho `InventoryBalance`. Interface. Tham chiếu `InventoryBalance`.
- `warehouse/repository/InventoryMovementRepository.java` — Repository Spring Data cho `InventoryMovement`. Điểm tra cứu `findByEventKey()`, `findByVariantId()`, `findByDeviceUnitId()`.
- `warehouse/repository/StockReceiptDeviceRepository.java` — Repository Spring Data cho `StockReceiptDevice`. Điểm tra cứu `findByReceiptItemIdIn()`.
- `warehouse/repository/StockReceiptItemRepository.java` — Repository Spring Data cho `StockReceiptItem`. Điểm tra cứu `findByReceiptIdOrderByIdAsc()`.
- `warehouse/repository/StockReceiptRepository.java` — Repository Spring Data cho `StockReceipt`. Điểm tra cứu `findTopById()`.
- `warehouse/repository/SupplierRepository.java` — Repository Spring Data cho `Supplier`. Điểm tra cứu `existsBySupplierCode()`.
- `warehouse/repository/adapter/JpaInventoryTransitionEvidenceReader.java` — Đọc bằng chứng và quan sát dữ liệu liên quan tới chuyển tồn bằng JPA. Điểm tra cứu `readWithinLockedTransaction()`. Tham chiếu `InventoryMovement`, `InventoryMovementRepository`, `InventoryReservationTransitionPolicy`, `InventoryTransitionIdempotencyPolicy`, `InventoryTransitionEvidenceSource`.
- `warehouse/repository/adapter/JpaInventoryTransitionLockSource.java` — Hiện thực cổng lấy dữ liệu dưới khóa cho bước chuyển tồn. Điểm tra cứu `lockForInternalReview()`. Tham chiếu `Product`, `ProductVariant`, `OrderItem`, `InventoryLockedContext`, `DeviceUnit`.
- `warehouse/repository/adapter/JpaWarehouseReadOnlyCandidateSource.java` — Adapter phân trang đọc nhà cung cấp, phiếu, thiết bị và tồn kho bằng JPA. Điểm tra cứu `suppliers()`, `receipts()`, `devices()`, `inventory()`. Tham chiếu `WarehouseReadOnlyCandidateService`.
- `warehouse/restController/WarehouseDetailReadRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `history()`, `movements()`, `receipt()`. Tham chiếu `RequestAccess`, `Envelope`, `WarehouseDetailReadService`.
- `warehouse/restController/WarehouseDraftRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `supplier()`, `createReceipt()`, `cancel()`, `items()`. Tham chiếu `RequestAccess`, `Envelope`, `WarehouseDraftService`.
- `warehouse/restController/WarehouseG3PendingRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `assign()`, `confirm()`, `imeis()`, `voidReceipt()`. Tham chiếu `RequestAccess`, `Envelope`, `WarehouseTransitionService`.
- `warehouse/restController/WarehouseReadRestController.java` — Điểm vào HTTP. Tra phương thức, quyền và route khai báo ở mục 4. Điểm tra cứu `suppliers()`, `receipts()`, `devices()`, `inventory()`. Tham chiếu `RequestAccess`, `Envelope`, `AccessRequestGate`, `WarehouseReadOnlyCandidateService`.
- `warehouse/service/CrossWorkflowLockCyclePolicy.java` — Phát hiện chu trình khóa giữa các workflow (checkout ↔ kho ↔ trả hàng). Điểm tra cứu `assess()`.
- `warehouse/service/InventoryCatalogCohortConsistencyPolicy.java` — Kiểm tính nhất quán giữa SKU trong cùng lô/catalog. Điểm tra cứu `has()`, `review()`.
- `warehouse/service/InventoryCatalogDriftReviewPolicy.java` — Rà soát lệch giữa catalog và tồn. Điểm tra cứu `driftObserved()`, `compare()`.
- `warehouse/service/InventoryCatalogEvidencePolicy.java` — Luật về bằng chứng catalog dùng khi chuyển tồn. Điểm tra cứu `inspectUnprotectedMetadata()`.
- `warehouse/service/InventoryCatalogFreshnessReviewPolicy.java` — Rà soát độ mới của dữ liệu catalog. Điểm tra cứu `review()`.
- `warehouse/service/InventoryCatalogObservationSeriesPolicy.java` — Chuỗi quan sát catalog theo thời gian. Điểm tra cứu `observedDrift()`, `observedAba()`, `review()`.
- `warehouse/service/InventoryCatalogReadSequenceReviewPolicy.java` — Thứ tự đọc để tránh kết luận sai. Điểm tra cứu `has()`, `review()`.
- `warehouse/service/InventoryCatalogSkuCollationReviewPolicy.java` — Rà soát collation/so sánh SKU (SQL Server case-insensitive). Điểm tra cứu `has()`, `review()`.
- `warehouse/service/InventoryReservationTransitionPolicy.java` — **Bảng chuyển trạng thái giữ chỗ**: `Operation{RELEASE, CONSUME}`, `Snapshot(...)`, `Plan(nextReserved, nextOnHand, nextReservationStatus, onHandDelta, reservedDelta)`. Dùng bởi hủy đơn và handover. Điểm tra cứu `plan()`.
- `warehouse/service/InventoryTransitionEvidenceSource.java` — port interface (9 dòng) cung cấp bằng chứng đọc cho các policy chuyển tồn; adapter cài là `JpaInventoryTransitionEvidenceReader`. Interface.
- `warehouse/service/InventoryTransitionIdempotencyPolicy.java` — Chống ghi trùng movement theo `event_key`. Điểm tra cứu `eventKey()`, `decide()`.
- `warehouse/service/InventoryTransitionLockSource.java` — Hợp đồng nguồn khóa và ngữ cảnh tồn phục vụ các policy chuyển tồn. Điểm tra cứu `lockForInternalReview()`.
- `warehouse/service/InventoryTransitionReplayEvidencePolicy.java` — Đánh giá bằng chứng khi replay một transition. Điểm tra cứu `decide()`.
- `warehouse/service/InventoryTransitionReviewCoordinator.java` — Điều phối rà soát transition. Điểm tra cứu `inspectWithinCallerTransaction()`.
- `warehouse/service/InventoryWritePolicy.java` — Cửa ngõ chung cho ghi kho: `enabled(flag)`, `id(...)`, `quantity(...)`, `imeis(...)`, `balance(onHand,reserved,delta)`, `reason(...)`, `editable(status, expected)`. Điểm tra cứu `id()`, `quantity()`, `balance()`, `imeis()`, `reason()`, `editable()`.
- `warehouse/service/WarehouseBatchLockPlanPolicy.java` — Lập kế hoạch khóa theo lô, thứ tự xác định (chống deadlock). Điểm tra cứu `reviewPlan()`.
- `warehouse/service/WarehouseDetailReadService.java` — đọc chi tiết (DTO thuần): `movementPage` (1-based, size ≤50, desc id), `deviceHistory(deviceId)`, `receipt(receiptId)` (kèm items + devices). Điểm tra cứu `movementPage()`, `deviceHistory()`, `receipt()`.
- `warehouse/service/WarehouseDraftService.java` — tạo nháp phiếu nhập, cờ `sprint3.warehouse-writes-enabled` (false → 503). Điểm tra cứu `createSupplier()`, `createReceipt()`, `cancelDraft()`, `replaceItems()`. Có cờ ở mục 4.
- `warehouse/service/WarehouseReadOnlyCandidateService.java` — Đọc danh sách kho có kiểm quyền và kiểm metadata phân trang. Điểm tra cứu `suppliers()`, `receipts()`, `devices()`, `inventory()`.
- `warehouse/service/WarehouseTransitionService.java` — Gắn IMEI, xác nhận và đảo phiếu, gán IMEI cho đơn; cập nhật tồn/movement theo bước chuyển. Điểm tra cứu `bindImeis()`, `confirm()`, `voidConfirmed()`, `assignImeis()`. Có cờ ở mục 4.

## 6. Mục lục từng file frontend source

Đường dẫn tính từ `frontend/src`. Mô tả mức hoàn thiện theo nghiệp vụ ở mục 2.

- `App.vue` — Khung cửa hàng, điều hướng, vùng router, footer và widget chat sau đăng nhập. Module dùng trực tiếp `./components/ChatWidget.vue`.
- `components/ChatWidget.vue` — Widget chat nổi, các thao tác chat đi qua adapter chưa có API hỗ trợ. Module dùng trực tiếp `../services/api`.
- `components/ManagementTableToolbar.vue` — Thanh tìm kiếm, bộ lọc và nút thao tác của bảng quản trị.
- `components/StatusTag.vue` — Nhãn trạng thái và màu theo trạng thái đơn, kho hoặc review.
- `components/TablePagination.vue` — Điều hướng trang, kích thước trang và khoảng kết quả.
- `layouts/ManagementLayout.vue` — Shell quản trị, nhóm menu, menu theo quyền, breadcrumb và thoát phiên. Module dùng trực tiếp `../services/api`.
- `main.js` — Khởi tạo phiên rồi mount Vue với router và CSS. Module dùng trực tiếp `./App.vue`, `./router`, `./services/api`, `./style.css`.
- `management.css` — CSS cho layout và màn hình quản trị.
- `router.js` — Định tuyến cửa hàng/management, redirect URL cũ và guard đăng nhập/quyền. Module dùng trực tiếp `./views/Catalog.vue`, `./views/ProductDetail.vue`, `./views/Login.vue`, `./views/Register.vue`.
- `services/api.js` — Axios client, CSRF, refresh/session, mapping API và các nhánh FEATURE_UNAVAILABLE. Export tiêu biểu `session`, `setSession`, `logout`, `initializeSession`, `isAdmin`, `hasRole`, `hasPermission`, `syncPermissions`, `errorText`, `catalogApi`, `authApi`, `adminApi`, `orderApi`, `cartApi`.
- `stores/cart.js` — Giỏ localStorage, số lượng theo variant, ước tính giảm và định dạng tiền. Export tiêu biểu `promotion`, `selectPromotion`, `clearPromotion`, `cart`, `estimatedPromotion`, `addToCart`, `removeFromCart`, `clearCart`, `money`.
- `style.css` — CSS chung cho cửa hàng, biểu mẫu, card và bố cục.
- `utils/printDocuments.js` — In phiếu đơn và phiếu kho từ dữ liệu màn hình. Export tiêu biểu `printOrderDocument`, `printWarehouseVoucher`.
- `views/AdminCatalog.vue` — Màn quản trị catalog còn trong source; xem router để xác định đường dẫn thực tế sang quản lý sản phẩm. Module dùng trực tiếp `../services/api`.
- `views/AdminDashboard.vue` — Màn quản trị tổng quan còn trong source; router chuyển đường dẫn dashboard cũ. Module dùng trực tiếp `../services/api`, `../stores/cart`.
- `views/AdminFeatures.vue` — Các tab tài khoản, mã giảm, duyệt đánh giá, yêu thích, ảnh và chat; mức hỗ trợ tùy từng API. Module dùng trực tiếp `../services/api`, `../components/ManagementTableToolbar.vue`, `../components/StatusTag.vue`, `../components/TablePagination.vue`.
- `views/Cart.vue` — Hiển thị giỏ trình duyệt, sửa số lượng, xóa, dự kiến giảm, đi tới thanh toán. Module dùng trực tiếp `../services/api`, `../stores/cart`.
- `views/Catalog.vue` — Danh sách sản phẩm, phân trang, tìm kiếm, lọc, sort và ảnh fallback. Module dùng trực tiếp `../services/api`.
- `views/Checkout.vue` — Form nhận/giao, coupon và thanh toán, đồng bộ giỏ, tạo key và gửi checkout; xem lỗi khớp key ở mục 2.3. Module dùng trực tiếp `../stores/cart`, `../services/api`.
- `views/CheckoutAccount.vue` — Bước tạo nhanh tài khoản trước checkout; shape form cần rà soát với API đăng ký. Module dùng trực tiếp `../services/api`, `../stores/cart`.
- `views/Favorites.vue` — Danh sách yêu thích và thao tác xóa; ghi chịu cờ cộng đồng. Module dùng trực tiếp `../services/api`.
- `views/ForgotPassword.vue` — Yêu cầu reset qua email, nhập token và mật khẩu mới. Module dùng trực tiếp `../services/api`.
- `views/Login.vue` — Đăng nhập bằng tên/email và điều hướng sau đăng nhập.
- `views/OrderDetail.vue` — Đọc đơn cá nhân, nhánh tra cứu guest chưa có API, hủy đơn và in. Module dùng trực tiếp `../services/api`, `../stores/cart`, `../utils/printDocuments.js`.
- `views/OrderHistory.vue` — Đọc đơn chính chủ và phân trang trong tập tải về. Module dùng trực tiếp `../components/TablePagination.vue`, `../services/api`, `../stores/cart`.
- `views/ProductDetail.vue` — Chọn SKU, gallery, giỏ, yêu thích, đánh giá và ưu đãi; thông số kỹ thuật chưa có nguồn API đầy đủ. Module dùng trực tiếp `../services/api`, `../stores/cart`.
- `views/Profile.vue` — Đọc và sửa tên/điện thoại của tài khoản. Module dùng trực tiếp `../services/api`.
- `views/Register.vue` — Form đăng ký đầy đủ và điều hướng sang đăng nhập. Module dùng trực tiếp `../services/api`.
- `views/StaffOrders.vue` — Đọc và xử lý đơn staff; cần đối chiếu action/DTO với service ghi có cờ. Module dùng trực tiếp `../services/api`, `../stores/cart`, `../components/ManagementTableToolbar.vue`, `../components/StatusTag.vue`.
- `views/Warehouse.vue` — Giao diện tồn, hàng nhập, nhà cung cấp, thiết bị và biến động; phiếu xuất dùng nhánh chưa hỗ trợ. Module dùng trực tiếp `../services/api`, `../stores/cart`, `../components/ManagementTableToolbar.vue`, `../components/StatusTag.vue`.
- `views/management/ManagementCategories.vue` — Danh mục quản trị với danh sách, tạo và sửa. Module dùng trực tiếp `../../services/api`, `../../components/ManagementTableToolbar.vue`, `../../components/TablePagination.vue`.
- `views/management/ManagementCustomers.vue` — Tìm khách theo tiền tố qua endpoint có cờ, hiển thị kết quả giới hạn. Module dùng trực tiếp `../../services/api`, `../../stores/cart`, `../../components/ManagementTableToolbar.vue`, `../../components/TablePagination.vue`.
- `views/management/ManagementHome.vue` — Tổng hợp trạng thái từ các API hiện có trên tập dữ liệu hữu hạn. Module dùng trực tiếp `../../services/api`, `../../stores/cart`.
- `views/management/ManagementPayments.vue` — Hiển thị trạng thái thanh toán từ tập đơn staff mới nhất. Module dùng trực tiếp `../../services/api`, `../../stores/cart`, `../../components/ManagementTableToolbar.vue`, `../../components/StatusTag.vue`.
- `views/management/ManagementPermissions.vue` — Màn ma trận vai trò–quyền. Adapter ma trận/cấp quyền dùng nhánh chưa hỗ trợ. Module dùng trực tiếp `../../components/TablePagination.vue`, `../../components/ManagementTableToolbar.vue`, `../../services/api`.
- `views/management/ManagementProducts.vue` — Danh sách, form sản phẩm và biến thể trong management. Module dùng trực tiếp `../../services/api`, `../../stores/cart`, `../../components/ManagementTableToolbar.vue`, `../../components/TablePagination.vue`.
- `views/management/ManagementReports.vue` — Khung báo cáo/xuất dữ liệu; adapter báo tính năng chưa hỗ trợ. Module dùng trực tiếp `../../components/TablePagination.vue`, `../../services/api`, `../../stores/cart`.

## 7. SQL, cấu hình và các tệp hỗ trợ

Các bảng được khai báo trong schema DEV và migration đi kèm (28): `AppUser`, `Role`, `UserRole`, `Customer`, `Category`, `Product`, `ProductVariant`, `VariantAttribute`, `ProductImage`, `CartItem`, `Discount`, `Supplier`, `StockReceipt`, `StockReceiptItem`, `StockReceiptDevice`, `DeviceUnit`, `InventoryBalance`, `InventoryMovement`, `SalesOrder`, `OrderItem`, `PaymentTransaction`, `Refund`, `ReturnRequest`, `ReturnInspection`, `ProductFavorite`, `ProductReview`, `AuditLog`, `AuthSession`.

Manifest báo backend `0.83.0-SNAPSHOT`, frontend `8.3.0` (`cyberphone-datn-code0083`).

### Thư mục gốc

- `.claudeignore` — Tệp cấu hình hoặc tài nguyên đi kèm.
- `.clineignore` — Tệp cấu hình hoặc tài nguyên đi kèm.
- `.gitignore` — Tệp cấu hình hoặc tài nguyên đi kèm.
- `CHECKSUMS_SHA256.txt` — Manifest checksum đi kèm gói.
- `README.md` — Điểm vào của gói và hướng dẫn đọc/chạy.
- `START_CODE0073.md` — Hướng dẫn khởi động mốc CODE0073.
- `START_CODE0074.md` — Hướng dẫn khởi động mốc CODE0074.
- `START_CODE0075.md` — Hướng dẫn khởi động mốc CODE0075.
- `START_CODE0078.md` — Hướng dẫn khởi động mốc CODE0078.
- `START_CODE0079.md` — Hướng dẫn khởi động mốc CODE0079.
- `START_CODE0080.md` — Hướng dẫn khởi động mốc CODE0080.
- `START_CODE0081.md` — Hướng dẫn khởi động mốc CODE0081.
- `START_CODE0082.md` — Hướng dẫn khởi động mốc CODE0082.
- `START_CODE0083.md` — Hướng dẫn khởi động mốc CODE0083.

### Tài nguyên frontend public

- `frontend/public/README_PAYMENT_QR_V4.txt` — Tài liệu, ma trận hoặc ghi nhận cho README PAYMENT QR V4.
- `frontend/public/demo/airpods-4.svg` — Asset SVG hiển thị ở frontend.
- `frontend/public/demo/airpods-pro.svg` — Asset SVG hiển thị ở frontend.
- `frontend/public/demo/apple-watch.svg` — Asset SVG hiển thị ở frontend.
- `frontend/public/demo/cable-usbc.svg` — Asset SVG hiển thị ở frontend.
- `frontend/public/demo/case-magsafe.svg` — Asset SVG hiển thị ở frontend.
- `frontend/public/demo/charger-20w.svg` — Asset SVG hiển thị ở frontend.
- `frontend/public/demo/ipad-air.svg` — Asset SVG hiển thị ở frontend.
- `frontend/public/demo/ipad-mini.svg` — Asset SVG hiển thị ở frontend.
- `frontend/public/demo/iphone-13.svg` — Asset SVG hiển thị ở frontend.
- `frontend/public/demo/iphone-14.svg` — Asset SVG hiển thị ở frontend.
- `frontend/public/demo/iphone-15-pro-max.svg` — Asset SVG hiển thị ở frontend.
- `frontend/public/demo/iphone-15.svg` — Asset SVG hiển thị ở frontend.
- `frontend/public/demo/iphone-16-pro-max.svg` — Asset SVG hiển thị ở frontend.
- `frontend/public/demo/iphone-16-pro.svg` — Asset SVG hiển thị ở frontend.
- `frontend/public/demo/iphone-16.svg` — Asset SVG hiển thị ở frontend.
- `frontend/public/payment-qr-demo.svg` — Asset SVG hiển thị ở frontend.

### backend

- `backend/bootstrap-local-admin.ps1` — Launcher bootstrap tài khoản quản trị local.
- `backend/pom.xml` — Manifest Maven, Spring Boot parent, Java 21, dependencies JDBC/JPA, Web/Security/Mail, JWT và JUnit.
- `backend/run-backend.ps1` — Đọc môi trường local, preflight và khởi động Maven/Spring.
- `backend/setup-local.ps1` — Nhập thông tin DB/JWT và sinh cấu hình chạy local.
- `backend/src/main/resources/application-example.properties` — Giá trị/mẫu cấu hình tham khảo.
- `backend/src/main/resources/application-local.properties` — Override theo profile local, gồm bật cờ checkout.
- `backend/src/main/resources/application.properties` — Thiết lập mặc định, datasource, Hibernate validate, JWT và cấu hình runtime.
- `backend/tools/GenerateDevRsaKeys.java` — Công cụ sinh cặp khóa phát triển theo cấu hình local.
- `backend/tools/run_backend_validation.ps1` — Công cụ hoặc probe cho run backend validation.
- `backend/tools/run_backend_validation.sh` — Công cụ hoặc probe cho run backend validation.

### config

- `config/backend.local.env` — Tệp cấu hình hoặc tài nguyên đi kèm.
- `config/backend.local.env.backup-20261204-093423` — Tệp cấu hình hoặc tài nguyên đi kèm.
- `config/backend.local.env.example` — Mẫu biến môi trường để chạy backend.

### database

- `database/README.md` — Điểm vào của gói và hướng dẫn đọc/chạy.
- `database/erd/00_OVERVIEW_28_BANG.png` — Ảnh tổng quan ERD 28 bảng base.
- `database/erd/CyberPhone_ERD_V3_6_28_Bang_Reviewed_DRAFT.drawio` — Nguồn sơ đồ ERD chỉnh sửa bằng draw.io.
- `database/sqlserver/00_CODE0083_SETUP_DEV.sql` — Điểm vào setup DEV cho schema CODE0083.
- `database/sqlserver/00_PRECHECK_READONLY.sql` — Kiểm tra DB/metadata bằng truy vấn đọc.
- `database/sqlserver/00_SETUP_ALL_DEV.sql` — Tạo DB/schema DEV, sequence, constraint và baseline role.
- `database/sqlserver/00_SETUP_ALL_TEST.sql` — Tạo schema môi trường TEST riêng.
- `database/sqlserver/01_SETUP_ALL_DEV.sql` — Seed người dùng vai trò và dữ liệu demo catalog/kho/giỏ/ưu đãi.
- `database/sqlserver/02_VERIFY_SCHEMA_READONLY.sql` — Kiểm bảng, constraint và cấu trúc schema.
- `database/sqlserver/03_VERIFY_COLUMNS_FKS_READONLY.sql` — Kiểm cột, kiểu và khóa ngoại qua metadata.
- `database/sqlserver/04_CODE0072_SPRINT2_SEQUENCE_MIGRATION_DEV.sql` — Script sequence/migration cho CODE0072 SPRINT2 SEQUENCE MIGRATION DEV.
- `database/sqlserver/05_CODE0074_DISCOUNT_SEQUENCE_MIGRATION_DEV.sql` — Script sequence/migration cho CODE0074 DISCOUNT SEQUENCE MIGRATION DEV.
- `database/sqlserver/05_CODE0074_DISCOUNT_SEQUENCE_MIGRATION_TEST.sql` — Script sequence/migration cho CODE0074 DISCOUNT SEQUENCE MIGRATION TEST.
- `database/sqlserver/06_CODE0075_WAREHOUSE_DRAFT_SEQUENCES_DEV.sql` — Script sequence/migration cho CODE0075 WAREHOUSE DRAFT SEQUENCES DEV.
- `database/sqlserver/06_CODE0075_WAREHOUSE_DRAFT_SEQUENCES_TEST.sql` — Script sequence/migration cho CODE0075 WAREHOUSE DRAFT SEQUENCES TEST.
- `database/sqlserver/07_CODE0078_STOCK_POS_SEQUENCES_DEV.sql` — Script sequence/migration cho CODE0078 STOCK POS SEQUENCES DEV.
- `database/sqlserver/07_CODE0078_STOCK_POS_SEQUENCES_TEST.sql` — Script sequence/migration cho CODE0078 STOCK POS SEQUENCES TEST.

### docs

- `docs/CODE0072_API30_MATRIX.json` — Tài liệu, ma trận hoặc ghi nhận cho CODE0072 API30 MATRIX.
- `docs/CODE0072_BACKEND_SPRINT2_STATUS.md` — Tài liệu, ma trận hoặc ghi nhận cho CODE0072 BACKEND SPRINT2 STATUS.
- `docs/CODE0073_FRONTEND_SPRINT2_STATUS.md` — Tài liệu, ma trận hoặc ghi nhận cho CODE0073 FRONTEND SPRINT2 STATUS.
- `docs/CODE0074_BACKEND_SPRINT3_PART1.md` — Tài liệu, ma trận hoặc ghi nhận cho CODE0074 BACKEND SPRINT3 PART1.
- `docs/CODE0074_SPRINT3_API_STATUS.csv` — Tài liệu, ma trận hoặc ghi nhận cho CODE0074 SPRINT3 API STATUS.
- `docs/CODE0075_BACKEND_SPRINT3_REPORT.md` — Tài liệu, ma trận hoặc ghi nhận cho CODE0075 BACKEND SPRINT3 REPORT.
- `docs/CODE0075_SCOPE_DECISIONS.md` — Tài liệu, ma trận hoặc ghi nhận cho CODE0075 SCOPE DECISIONS.
- `docs/CODE0076_FRONTEND_SPRINT3_REPORT.md` — Tài liệu, ma trận hoặc ghi nhận cho CODE0076 FRONTEND SPRINT3 REPORT.
- `docs/CODE0077_SPRINT1_3_INTEGRATION_AUDIT.md` — Tài liệu, ma trận hoặc ghi nhận cho CODE0077 SPRINT1 3 INTEGRATION AUDIT.
- `docs/CODE0077_SPRINT3_SOURCE_STATUS.csv` — Tài liệu, ma trận hoặc ghi nhận cho CODE0077 SPRINT3 SOURCE STATUS.
- `docs/CODE0078_API25_STATUS.csv` — Tài liệu, ma trận hoặc ghi nhận cho CODE0078 API25 STATUS.
- `docs/CODE0078_BACKEND_SPRINT3_WRITERS.md` — Tài liệu, ma trận hoặc ghi nhận cho CODE0078 BACKEND SPRINT3 WRITERS.
- `docs/CODE0079_SPRINT1_3_RUNTIME_AUDIT.md` — Tài liệu, ma trận hoặc ghi nhận cho CODE0079 SPRINT1 3 RUNTIME AUDIT.
- `docs/CODE0079_WINDOWS_RUNTIME_CHECKLIST.md` — Tài liệu, ma trận hoặc ghi nhận cho CODE0079 WINDOWS RUNTIME CHECKLIST.
- `docs/CODE0082_SPRINT4_B12_STATUS.md` — Tài liệu, ma trận hoặc ghi nhận cho CODE0082 SPRINT4 B12 STATUS.
- `docs/CODE0082_SPRINT4_PICKUP_ESCALATION_STATUS.md` — Tài liệu, ma trận hoặc ghi nhận cho CODE0082 SPRINT4 PICKUP ESCALATION STATUS.
- `docs/CODE0082_SPRINT4_QR_EXPIRY_STATUS.md` — Tài liệu, ma trận hoặc ghi nhận cho CODE0082 SPRINT4 QR EXPIRY STATUS.
- `docs/CODE0082_SPRINT4_REFUND_READ_STATUS.md` — Tài liệu, ma trận hoặc ghi nhận cho CODE0082 SPRINT4 REFUND READ STATUS.
- `docs/CODE0082_SPRINT5_COMMUNITY_STATUS.md` — Tài liệu, ma trận hoặc ghi nhận cho CODE0082 SPRINT5 COMMUNITY STATUS.
- `docs/CODE0082_SPRINT5_RETURN_STATUS.md` — Tài liệu, ma trận hoặc ghi nhận cho CODE0082 SPRINT5 RETURN STATUS.
- `docs/CODE0082_SPRINT5_TIER_STATUS.md` — Tài liệu, ma trận hoặc ghi nhận cho CODE0082 SPRINT5 TIER STATUS.
- `docs/CODE0082_SPRINT6_BUILD_STATUS.md` — Tài liệu, ma trận hoặc ghi nhận cho CODE0082 SPRINT6 BUILD STATUS.
- `docs/CODE0083_INTEGRATION_STATUS.md` — Tài liệu, ma trận hoặc ghi nhận cho CODE0083 INTEGRATION STATUS.
- `docs/CONFIGURATION.md` — Tài liệu, ma trận hoặc ghi nhận cho CONFIGURATION.
- `docs/LOCAL_SQL_TLS_V15.md` — Tài liệu, ma trận hoặc ghi nhận cho LOCAL SQL TLS V15.
- `docs/REFACTOR_RECORD.json` — Tài liệu, ma trận hoặc ghi nhận cho REFACTOR RECORD.
- `docs/RENAME_AND_COMPATIBILITY.md` — Tài liệu, ma trận hoặc ghi nhận cho RENAME AND COMPATIBILITY.
- `docs/SPRINT_1_3_AUDIT.md` — Tài liệu, ma trận hoặc ghi nhận cho SPRINT 1 3 AUDIT.
- `docs/STATUS_AND_LIMITS.md` — Tài liệu, ma trận hoặc ghi nhận cho STATUS AND LIMITS.

### frontend

- `frontend/.env.example` — Tệp cấu hình hoặc tài nguyên đi kèm.
- `frontend/index.html` — HTML shell chứa mount point cho Vue.
- `frontend/package-lock.json` — Khóa phiên bản dependency npm.
- `frontend/package.json` — Manifest npm, scripts Vite và dependencies Vue/Axios/router.
- `frontend/vite.config.js` — Plugin Vue và proxy API dev.

### reference

- `reference/AI_Universal_Software_Project_MasterPrompt_v2_0.zip` — Tư liệu lưu trữ tham khảo; ngoài mã nguồn ứng dụng đang dùng.
- `reference/CyberPhone_Reworked_S1-S6_V15_JPA_CANDIDATE.zip` — Tư liệu lưu trữ tham khảo; ngoài mã nguồn ứng dụng đang dùng.
- `reference/README.md` — Điểm vào của gói và hướng dẫn đọc/chạy.

### scripts

- `scripts/code0079-verify-windows.ps1` — Công cụ hoặc probe cho code0079 verify windows.
- `scripts/run-tests.ps1` — Điều phối các kiểm tra source/hợp đồng và Maven.
- `scripts/start-backend.ps1` — Công cụ hoặc probe cho start backend.
- `scripts/start-frontend.ps1` — Công cụ hoặc probe cho start frontend.

## 8. Mục lục kiểm thử và bằng chứng

Các test/probe sau có mặt trong source. Tên method/hợp đồng giúp chọn đúng tệp để tra cứu. Log là bằng chứng đi kèm, xem mức xác minh ở mục 3.

### Test Java trong Maven

Đường dẫn tính từ `backend/src/test/java/cyberphone/com`.

- `RestControllerNamingContractTest.java` — kiểm tra Rest Controller Naming Contract.
- `account/restController/MeProfileRestControllerTest.java` — kiểm tra Me Profile Rest Controller.
- `account/service/MeProfileServiceTest.java` — kiểm tra Me Profile Service.
- `account/service/TokenIssuerRealNimbusTest.java` — kiểm tra Token Issuer Real Nimbus.
- `cart/repository/adapter/JpaCurrentCustomerRoleCheckerTest.java` — kiểm tra Jpa Current Customer Role Checker. Case tra cứu `adminCanCheckoutAndUseItsOwnCartButIsNotACustomer`, `customerCanCheckout`, `staffOnlyRoleCanCheckoutAndUseItsOwnCart`.
- `cart/service/CartPutWireInputPolicyTest.java` — kiểm tra Cart Put Wire Input Policy.
- `cart/service/CartVariantIdPolicyTest.java` — kiểm tra Cart Variant Id Policy.
- `cart/service/SelfCartDeleteServiceContractTest.java` — kiểm tra Self Cart Delete Service Contract.
- `cart/service/SelfCartPutPreflightServiceTest.java` — kiểm tra Self Cart Put Preflight Service.
- `cart/service/SelfCartPutRequestPolicyTest.java` — kiểm tra Self Cart Put Request Policy.
- `cart/service/SelfCartPutServiceContractTest.java` — kiểm tra Self Cart Put Service Contract.
- `cart/service/SelfCartPutWireJsonDecoderTest.java` — kiểm tra Self Cart Put Wire Json Decoder.
- `cart/service/SelfCartReadServiceContractTest.java` — kiểm tra Self Cart Read Service Contract.
- `catalog/PublicProductDetailContractTest.java` — kiểm tra Public Product Detail Contract.
- `catalog/PublicProductListContractTest.java` — kiểm tra Public Product List Contract.
- `catalog/restController/PublicCategoryRestControllerTest.java` — kiểm tra Public Category Rest Controller.
- `catalog/service/BoundedPublicProductPagerTest.java` — kiểm tra Bounded Public Product Pager.
- `catalog/service/PublicCategoryServiceTest.java` — kiểm tra Public Category Service.
- `catalog/service/PublicVariantServiceTest.java` — kiểm tra Public Variant Service.
- `common/GlobalRestExceptionHandlerTest.java` — kiểm tra Global Rest Exception Handler.
- `config/CartDeleteSecurityBoundaryMockMvcTest.java` — kiểm tra Cart Delete Security Boundary Mock Mvc.
- `config/CartPutSecurityBoundaryMockMvcTest.java` — kiểm tra Cart Put Security Boundary Mock Mvc.
- `config/HttpSecurityBoundaryMockMvcTest.java` — kiểm tra Http Security Boundary Mock Mvc.
- `discount/DiscountFormPolicyTest.java` — kiểm tra Discount Form Policy.
- `discount/service/DiscountQuoteEvaluationPolicyTest.java` — kiểm tra Discount Quote Evaluation Policy.
- `ops/BackendEnvironmentPreflightTest.java` — kiểm tra Backend Environment Preflight.
- `order/CheckoutSqlServerDuplicateKeyPolicyTest.java` — kiểm tra Checkout Sql Server Duplicate Key Policy.
- `order/service/CheckoutAfterCommitObservationTest.java` — kiểm tra Checkout After Commit Observation.
- `order/service/CheckoutAopProxyGateTest.java` — kiểm tra Checkout Aop Proxy Gate.
- `order/service/CheckoutCommitFailureRequiresRollbackEvidenceTest.java` — kiểm tra Checkout Commit Failure Requires Rollback Evidence.
- `order/service/CheckoutCommitOutcomeEvidencePolicyTest.java` — kiểm tra Checkout Commit Outcome Evidence Policy.
- `order/service/CheckoutCommitTransportSignalPolicyTest.java` — kiểm tra Checkout Commit Transport Signal Policy.
- `order/service/CheckoutJpaTransactionAffinityGateTest.java` — kiểm tra Checkout Jpa Transaction Affinity Gate.
- `order/service/CheckoutMethodPointcutGateTest.java` — kiểm tra Checkout Method Pointcut Gate.
- `order/service/CheckoutMixedJdbcDiagnosticFailClosedTest.java` — kiểm tra Checkout Mixed Jdbc Diagnostic Fail Closed.
- `order/service/CheckoutPostRollbackRecoveryServiceTest.java` — kiểm tra Checkout Post Rollback Recovery Service.
- `order/service/CheckoutPostTransactionDispositionServiceTest.java` — kiểm tra Checkout Post Transaction Disposition Service.
- `order/service/CheckoutProgrammaticTransactionSupervisorTest.java` — kiểm tra Checkout Programmatic Transaction Supervisor.
- `order/service/CheckoutProxyDispatchTest.java` — kiểm tra Checkout Proxy Dispatch. Case tra cứu `actualAdviceRollsBackWhenSubmitRejectsNullPrincipal`, `rejectsSecondTransactionAdvisorBeforeBegin`.
- `order/service/CheckoutReplayServiceTest.java` — kiểm tra Checkout Replay Service.
- `order/service/CheckoutRollbackCompletionEvidenceTest.java` — kiểm tra Checkout Rollback Completion Evidence.
- `order/service/CheckoutSubmissionGuardTest.java` — kiểm tra Checkout Submission Guard.
- `order/service/CheckoutTransactionBoundaryStatePolicyTest.java` — kiểm tra Checkout Transaction Boundary State Policy.
- `order/service/CheckoutTransactionManagerWiringTest.java` — kiểm tra Checkout Transaction Manager Wiring.
- `order/service/CheckoutWireJsonDecoderTest.java` — kiểm tra Checkout Wire Json Decoder.
- `review/restController/CommunityRestControllerTest.java` — kiểm tra Community Rest Controller. Case tra cứu `reviewQueueAllowsManagersAndAdministrators`, `reviewModerationAllowsManagersAndAdministrators`.
- `security/SecurityApiErrorWriterTest.java` — kiểm tra Security Api Error Writer.
- `security/crypto/JwtRegisteredClaimsPolicyTest.java` — kiểm tra Jwt Registered Claims Policy.
- `security/crypto/NimbusRs256JwtVerifierIntegrationTest.java` — kiểm tra Nimbus Rs256 Jwt Verifier Integration.
- `security/crypto/RefreshTokenHmacTest.java` — kiểm tra Refresh Token Hmac.
- `security/decision/AccessSessionGuardPolicyTest.java` — kiểm tra Access Session Guard Policy.
- `security/decision/LogoutDecisionPolicyTest.java` — kiểm tra Logout Decision Policy.
- `security/decision/RefreshRotationDecisionPolicyTest.java` — kiểm tra Refresh Rotation Decision Policy.
- `security/integration/AccessRequestGateNimbusIntegrationTest.java` — kiểm tra Access Request Gate Nimbus Integration.
- `security/integration/JpaJoinedSessionSnapshotProviderTest.java` — kiểm tra Jpa Joined Session Snapshot Provider.
- `security/integration/JpaSessionSnapshotProviderTest.java` — kiểm tra Jpa Session Snapshot Provider.
- `security/web/SessionBoundCsrfTokensTest.java` — kiểm tra Session Bound Csrf Tokens.
- `warehouse/InventoryCatalogCohortConsistencyPolicyTest.java` — kiểm tra Inventory Catalog Cohort Consistency Policy.
- `warehouse/InventoryCatalogDriftPolicyTest.java` — kiểm tra Inventory Catalog Drift Policy.
- `warehouse/InventoryCatalogEvidencePolicyTest.java` — kiểm tra Inventory Catalog Evidence Policy.
- `warehouse/InventoryCatalogFreshnessReviewPolicyTest.java` — kiểm tra Inventory Catalog Freshness Review Policy.
- `warehouse/InventoryCatalogObservationSeriesTest.java` — kiểm tra Inventory Catalog Observation Series.
- `warehouse/InventoryCatalogReadSequenceReviewPolicyTest.java` — kiểm tra Inventory Catalog Read Sequence Review Policy.
- `warehouse/InventoryCatalogSkuCollationReviewPolicyTest.java` — kiểm tra Inventory Catalog Sku Collation Review Policy.
- `warehouse/InventoryTransitionIdempotencyPolicyTest.java` — kiểm tra Inventory Transition Idempotency Policy.
- `warehouse/InventoryTransitionReplayEvidencePolicyTest.java` — kiểm tra Inventory Transition Replay Evidence Policy.
- `warehouse/InventoryTransitionReviewCoordinatorTest.java` — kiểm tra Inventory Transition Review Coordinator.
- `warehouse/WarehouseLockPlanningPolicyTest.java` — kiểm tra Warehouse Lock Planning Policy.
- `warehouse/service/InventoryReservationTransitionPolicyTest.java` — kiểm tra Inventory Reservation Transition Policy.
- `warehouse/service/WarehousePageMetadataFailClosedTest.java` — kiểm tra Warehouse Page Metadata Fail Closed.
- `warehouse/service/WarehouseReadOnlyCandidateServiceTest.java` — kiểm tra Warehouse Read Only Candidate Service.

### Probe, kiểm tra chạy ngoài Maven và log

- `tests/DatabaseConfigPreflightProbe.java` — Công cụ hoặc probe cho Database Config Preflight Probe.
- `tests/audit_api_contracts.mjs` — Kiểm tĩnh mapping API giữa frontend và backend.
- `tests/code0072/S2CatalogBoundaryProbe.java` — Công cụ hoặc probe cho S2 Catalog Boundary Probe.
- `tests/code0072/S2SecurityBoundaryProbe.java` — Công cụ hoặc probe cho S2 Security Boundary Probe.
- `tests/code0072/verify_sprint2.py` — Công cụ hoặc probe cho verify sprint2.
- `tests/code0074/DiscountPolicyProbe.java` — Công cụ hoặc probe cho Discount Policy Probe.
- `tests/code0074/DiscountServiceProbe.java` — Công cụ hoặc probe cho Discount Service Probe.
- `tests/code0074/WarehouseReadBoundaryProbe.java` — Công cụ hoặc probe cho Warehouse Read Boundary Probe.
- `tests/code0077/S3WarehouseDraftProbe.java` — Công cụ hoặc probe cho S3 Warehouse Draft Probe.
- `tests/code0077/verify_sprint3_source.py` — Công cụ hoặc probe cho verify sprint3 source.
- `tests/code0078/Code0078WriterProbe.java` — Công cụ hoặc probe cho Code0078 Writer Probe.
- `tests/code0078/verify_code0078_source.py` — Công cụ hoặc probe cho verify code0078 source.
- `tests/code0079/verify_release_gates.py` — Công cụ hoặc probe cho verify release gates.
- `tests/code0079/verify_sql_entity_contract.py` — Công cụ hoặc probe cho verify sql entity contract.
- `tests/code0080/Code0080CancelProbe.java` — Công cụ hoặc probe cho Code0080 Cancel Probe.
- `tests/code0080/run-offline.sh` — Công cụ hoặc probe cho run offline.
- `tests/code0081/Code0081ReadProbe.java` — Công cụ hoặc probe cho Code0081 Read Probe.
- `tests/code0081/http_read_smoke.py` — Công cụ hoặc probe cho http read smoke.
- `tests/code0081/run-offline.sh` — Công cụ hoặc probe cho run offline.
- `tests/evidence/frontend_node_tests.log` — Log lưu từ lần chạy khi đóng gói hoặc mốc phát triển trước.
- `tests/evidence/frontend_s3_mutation.log` — Log lưu từ lần chạy khi đóng gói hoặc mốc phát triển trước.
- `tests/evidence/frontend_sfc_check.log` — Log lưu từ lần chạy khi đóng gói hoặc mốc phát triển trước.
- `tests/evidence/frontend_source_guard.log` — Log lưu từ lần chạy khi đóng gói hoặc mốc phát triển trước.
- `tests/evidence/java21_stub_compile.log` — Log lưu từ lần chạy khi đóng gói hoặc mốc phát triển trước.
- `tests/evidence/maven_attempt.log` — Log lưu từ lần chạy khi đóng gói hoặc mốc phát triển trước.
- `tests/evidence/namespace_check.log` — Log lưu từ lần chạy khi đóng gói hoặc mốc phát triển trước.
- `tests/evidence/npm_ci_online_attempt.log` — Log lưu từ lần chạy khi đóng gói hoặc mốc phát triển trước.
- `tests/evidence/offline_business_probes.log` — Log lưu từ lần chạy khi đóng gói hoặc mốc phát triển trước.
- `tests/evidence/offline_probes_compile.log` — Log lưu từ lần chạy khi đóng gói hoặc mốc phát triển trước.
- `tests/evidence/refactor_semantic_equivalence.json` — Tài liệu, ma trận hoặc ghi nhận cho refactor semantic equivalence.
- `tests/evidence/sprint_1_3_api_source_audit.json` — Tài liệu, ma trận hoặc ghi nhận cho sprint 1 3 api source audit.
- `tests/evidence/vite_build_attempt.log` — Log lưu từ lần chạy khi đóng gói hoặc mốc phát triển trước.
- `tests/smoke_backend.py` — Smoke các API backend trên môi trường đang chạy.
- `tests/verify_database_config.py` — Công cụ hoặc probe cho verify database config.
- `tests/verify_namespace.py` — Công cụ hoặc probe cho verify namespace.
- `tests/verify_package.py` — Công cụ hoặc probe cho verify package.
- `tests/verify_setup_contract.py` — Công cụ hoặc probe cho verify setup contract.
