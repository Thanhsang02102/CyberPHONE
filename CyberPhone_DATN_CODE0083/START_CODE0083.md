# Bắt đầu và tiếp tục CyberPhone DATN — CODE0083

Thư mục làm việc hiện tại là `CyberPhone_DATN_CODE0083`. Chỉ sửa mã nguồn trong bản này; không chép thay đổi ngược sang CODE0082 hoặc `CyberPhone_DATN(old)`.

## Yêu cầu môi trường

- JDK 21, Maven, Node.js/npm và SQL Server Database Engine.
- Dùng đúng SQL Server DEV dự định chạy. SSMS chỉ là công cụ kết nối, không phải Database Engine.
- Trong PowerShell, kiểm tra Java đang dùng: `java -version` và `mvn -version`. Cả hai cần nhận JDK 21; nếu chưa đúng, đặt `JAVA_HOME` tới thư mục JDK 21 và thêm `bin` vào `PATH`.

## Tạo database DEV lần đầu

Mở SSMS, kết nối đúng SQL Server DEV rồi chạy theo thứ tự:

1. `database/sqlserver/00_SETUP_ALL_DEV.sql` — tạo database `Cyberphone_DATN_CODE0083` và schema.
2. `database/sqlserver/01_SETUP_ALL_DEV.sql` — thêm dữ liệu mẫu; có thể chạy lại an toàn.
3. `database/sqlserver/08_SETUP_ROLE_PERMISSIONS_DEV.sql` — tạo bảng quyền và grant mặc định (bao gồm `ORDER_CREATE` cho `CUSTOMER`, `SALES`, `MANAGER`, `ADMIN`); chạy sau schema và seed. Script có thể chạy lại an toàn và không reset dữ liệu.

`00_CODE0083_SETUP_DEV.sql` là alias của script setup DEV. Script setup dừng nếu database CODE0083 đã tồn tại; cờ reset mặc định là `0`. Không đổi cờ reset thành `1` trừ khi chủ ý xóa toàn bộ database sau khi sao lưu. Không chạy script DEV lên database khác.

Tài khoản demo DEV (mật khẩu chung `Demo@123`): `admin.demo`, `manager.demo`, `staff.demo`, `customer.demo`, `customer2.demo`. Chỉ dùng các tài khoản này ở môi trường DEV.

Sau khi setup, có thể chạy `02_VERIFY_SCHEMA_READONLY.sql` và `03_VERIFY_COLUMNS_FKS_READONLY.sql` để kiểm tra cấu trúc. Đây không phải bằng chứng backend đã kết nối hoặc kiểm thử nghiệp vụ thành công.

## Cấu hình và chạy backend

Trong PowerShell:

```powershell
cd backend
.\setup-local.ps1
```

Nhập host, cổng và thông tin đăng nhập SQL Server cùng thiết lập JWT. Script tạo `config/backend.local.env` và các khóa DEV cần thiết. Đây là tệp riêng tư, không gửi, chụp màn hình, đóng gói hoặc commit. Với SQL Server localhost, script cấu hình TLS cho môi trường DEV cục bộ; máy chủ từ xa cần chứng chỉ TLS hợp lệ.

Chạy backend:

```powershell
.\run-backend.ps1
```

Backend dùng `ddl-auto=validate`: database và schema phải được tạo trước; backend không tự tạo bảng. Dự án yêu cầu JDK 21. Tính năng ghi đơn checkout bị tắt mặc định; chỉ thử bật bằng profile `local` trên database DEV CODE0083 riêng, sau khi hiểu rõ các thao tác ghi phát sinh.

## Chạy frontend

Mở PowerShell thứ hai:

```powershell
cd frontend
npm.cmd ci
npm.cmd run dev
```

Mở `http://localhost:5173`. Vite chuyển tiếp `/api` tới backend `http://localhost:8080`. Nếu đổi origin hoặc deploy khác origin, cần cấu hình CORS và cookie phù hợp trước khi thử đăng nhập.

## Trạng thái và thứ tự công việc frontend

Ưu tiên hiện tại là hoàn thiện phân quyền trước, rồi xử lý các trang quản lý:

1. **Ma trận phân quyền:** API/backend đã có bảng `RolePermission`, API đọc/lưu quyền và các endpoint quản trị/vận hành kiểm tra quyền theo dữ liệu hiện hành. Checkout yêu cầu quyền `ORDER_CREATE`, được cấp mặc định cho `CUSTOMER`, `SALES`, `MANAGER`, `ADMIN`. Phải chạy `08_SETUP_ROLE_PERMISSIONS_DEV.sql` sau setup database trước khi khởi động backend; quyền quản trị `PERMISSION_MANAGE` của vai trò ADMIN không thể bị thu hồi. Kiểm tra SQL Server thật vẫn cần thiết.
2. **Quản lý tài khoản, duyệt đánh giá, yêu thích và ảnh sản phẩm:** đã nối các API backend hiện có và quyền tương ứng. Ghi đánh giá vẫn có thể trả về 503 khi `cyberphone.sprint5.community-writes-enabled` bị tắt; API tìm khách hàng cũng mặc định tắt.
3. **Các trang quản lý còn lại:** một số chức năng như chat hỗ trợ, xác nhận thanh toán và lịch sử khách hàng chưa được backend cung cấp; giao diện cần tiếp tục phản ánh đúng giới hạn này.

Không bỏ qua kiểm tra quyền phía backend để làm trang trông như hoạt động. Xem `docs/CODE0083_INTEGRATION_STATUS.md` để biết giới hạn API và mức xác minh hiện tại.

## Kiểm tra

Frontend:

```powershell
cd frontend
npm.cmd run build
```

Kiểm tra tổng hợp theo script dự án từ thư mục gốc:

```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\run-tests.ps1
```

Script tổng hợp có bước Maven và cần JDK 21. Build hoặc kiểm tra source không chứng minh SQL Server, HTTP, trình duyệt hay UAT đã chạy thành công. Tình trạng tích hợp CODE0083 hiện chưa được xác minh end-to-end trên SQL Server thật.
