# Bản đồ đọc mã nguồn CyberPhone CODE0083

## Đọc theo mục đích

| Mục đích | Điểm vào | Mở tiếp khi cần |
|---|---|---|
| Xác nhận phiên bản và cách chạy | START_CODE0083.md | docs/CODE0083_INTEGRATION_STATUS.md, docs/CONFIGURATION.md |
| Kiểm giao diện và API | frontend/src/router.js → views/ → services/api.js | stores/, components/, layouts/, vite.config.js |
| Kiểm backend và hợp đồng | backend/pom.xml, backend/src/main/java/cyberphone/com/ | Gói theo nghiệp vụ, xem bảng dưới |
| Kiểm profile và cờ | backend/src/main/resources/application.properties và application-local.properties | @Value tại controller/service, backend/setup-local.ps1 và backend/run-backend.ps1 |
| Kiểm bảng, dữ liệu mẫu và quyền | database/sqlserver/00_SETUP_ALL_DEV.sql, 01_SETUP_ALL_DEV.sql, 08_SETUP_ROLE_PERMISSIONS_DEV.sql | 00_SETUP_ALL_TEST.sql, 02_VERIFY_SCHEMA_READONLY.sql, 03_VERIFY_COLUMNS_FKS_READONLY.sql |
| Kiểm quy trình test | backend/src/test/java/, scripts/run-tests.ps1 | tests/audit_api_contracts.mjs, verify_namespace.py, verify_setup_contract.py và verify_database_config.py |

## Các gói Java

Đường dẫn trong bảng tính từ backend/src/main/java/cyberphone/com/.

| Nghiệp vụ | Gói | Điểm truy vết |
|---|---|---|
| Tài khoản, phiên và quyền ứng dụng | account/, security/, config/ | AuthRestController, AuthService, RequestAccess, cấu hình Spring Security |
| Catalog và giỏ hàng | catalog/, cart/ | Controller đọc sản phẩm, API giỏ chính chủ, service và DTO |
| Checkout và vận hành đơn | order/ | CheckoutSubmitRestController, CheckoutWireRequest, StaffOrderRestController, FulfillmentTransitionRestController |
| Thanh toán và đối soát | payment/, order/ | PaymentReadRestController, BankTransferReportRestController, StaffOrderConfirmServiceImpl |
| Kho, SKU và IMEI | warehouse/, order/ | WarehouseReadRestController, WarehouseDetailReadRestController, FulfillmentTransitionService |
| Khuyến mãi, cộng đồng, trả hàng | discount/, favorite/, review/, returns/ | Đi theo route tại controller và điều kiện cờ ở service |

Controller mô tả route và đặt điều kiện truy cập. DTO mô tả hình dạng dữ liệu. Service chứa quy tắc nghiệp vụ và ranh giới giao dịch. Repository/adapter nối service với các truy vấn và cơ chế lưu trữ thực tế. Cần đọc hợp đồng từng endpoint vì các endpoint đọc và ghi cùng nghiệp vụ có thể dùng DTO khác nhau.

## Hồ sơ đối chiếu mở theo yêu cầu

| Tài liệu | Khi cần đọc |
|---|---|
| CyberPhone_CODE0083_Ra_soat_Buoc_1_den_3.md | Cần đối chiếu đầu vào, 41 ca kiểm thử và 28 request Postman |
| DATN_Quan_Ly_Cyberphone.xlsx | Kiểm tiêu chí từng mã ở sheet Kiểm thử, nguồn truy vết UC ở Danh mục 26 UC và SRS chi tiết |
| CyberPhone_CODE0083.postman_collection.json, CyberPhone_Local.postman_environment.json | Kiểm HTTP độc lập với trình duyệt |
| HUONG_DAN_CHAY_POSTMAN.md, MINH_CHUNG_API.md | Chuẩn bị môi trường và ghi kết quả thực chạy |
| DATN_CyberPhone_Buoc_3.docx | Đối chiếu sau khi có kết quả mã nguồn và kiểm thử mới, ưu tiên Chương 7–9 |

Các tệp hồ sơ trên được bàn giao riêng. Báo cáo Word là bản chỉnh sửa. PDF dùng để so bố cục và mục lục. Chỉ đọc tài liệu sprint cũ hoặc tests/evidence/ theo câu hỏi cụ thể về lịch sử.

## Các phép kiểm và giới hạn đã biết

- JDK 21, Maven, Node/npm và SQL Server Database Engine là bộ công cụ của dự án. SSMS dùng để kết nối SQL Server. Dùng các tệp pom.xml và package-lock.json của phiên bản đang mở.
- Trong phiên rà soát, mã Java chính biên dịch được bằng JDK 21 với thư viện trích từ JAR. Vue compiler xử lý được 30 tệp. Build Vite Linux bị chặn do thiếu dependency native Rollup. Không suy ra lỗi ứng dụng từ tình trạng này.
- Bộ Postman đã kiểm tĩnh 28 request và cú pháp 56 script. Chưa có kết quả chạy HTTP/SQL/E2E mới. 263 lượt trong Surefire là dấu vết đã lưu trong ZIP. Excel ghi 39 ca chưa chạy và 2 ca Unit test pass cần kiểm lại tiêu chí.
