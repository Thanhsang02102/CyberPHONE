# CyberPhone_DATN — SQL Server database

## Kiểm tra phiên bản SQL Server

Trong SSMS chạy `SELECT @@VERSION;` hoặc `SELECT SERVERPROPERTY('ProductVersion'), SERVERPROPERTY('Edition'), SERVERPROPERTY('InstanceName');`. Đây là SQL Server **Database Engine**, không phải phiên bản SSMS.

## DEV: Cyberphone_DATN_CODE0083

- Mở `sqlserver/00_SETUP_ALL_DEV.sql` trong SSMS; kết nối đúng **server DEV** và nhấn F5.
- Khi chưa có database, script tạo `Cyberphone_DATN_CODE0083` và schema. **Khi database đã tồn tại, MẶC ĐỊNH DỪNG để tránh mất dữ liệu.**
- Sau khi tạo schema thành công, chạy tiếp `sqlserver/01_SETUP_ALL_DEV.sql` trên database `Cyberphone_DATN_CODE0083` để thêm tài khoản, danh mục, sản phẩm, biến thể, ảnh, tồn kho và dữ liệu demo cơ bản. Script seed có thể chạy lại an toàn.
- Tài khoản DEV (mật khẩu chung `Demo@123`): `admin.demo`, `manager.demo`, `staff.demo`, `customer.demo`, `customer2.demo`. Đây là tài khoản mẫu, không dùng ngoài môi trường DEV.
- Lệnh xóa database đã được bổ sung theo yêu cầu:

```sql
DECLARE @RESET_EXISTING_DEV_DATABASE bit = 0;
-- Đặt = 1 ở đầu 00_SETUP_ALL_DEV.sql CHỈ SAU KHI SAO LƯU VÀ MUỐN XÓA TOÀN BỘ
-- Script sẽ chạy:
-- ALTER DATABASE [Cyberphone_DATN_CODE0083] SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
-- DROP DATABASE [Cyberphone_DATN_CODE0083];
```

**Đây là thao tác xóa toàn bộ**, không phải migration hay cập nhật schema. Không bao giờ bật reset trong production, hoặc trên database chứa dữ liệu cần giữ. Sau khi chạy reset, trả cờ về `0`.

## TEST: Cyberphone_DATN_CODE0083_TEST

Dùng `sqlserver/00_SETUP_ALL_TEST.sql` cho database TEST riêng. Script TEST KHÔNG có lệnh xóa database, từ chối ghi đè các bảng đã có.

## Đối chiếu

Sau khi setup, chọn đúng database và chạy `sqlserver/02_VERIFY_SCHEMA_READONLY.sql` và `sqlserver/03_VERIFY_COLUMNS_FKS_READONLY.sql`. Các truy vấn xác minh không thay thế kết quả Spring Boot/JPA integration hoặc xác nhận nghiệp vụ. Script SQL vẫn là candidate, chưa được thực thi trên SQL Server thật trong môi trường tạo ZIP.
