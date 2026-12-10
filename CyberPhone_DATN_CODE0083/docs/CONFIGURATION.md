# CyberPhone_DATN — hướng dẫn config backend trên Windows 11

## Quy trình setup giống V15

Từ thư mục gốc `CyberPhone_DATN_CODE0083` trong PowerShell:

```powershell
cd backend
Set-ExecutionPolicy -Scope Process Bypass
.\setup-local.ps1
.\run-backend.ps1
```

`run-backend.ps1` loads `config/backend.local.env`, checks the database/key configuration, and runs with JDK 21. Do not start Spring with `mvn spring-boot:run` directly: that command does not load the generated local config, so required datasource/JWT settings will be missing. To build explicitly, use `.\tools\run_backend_validation.ps1 -Mode Build`.

**Điểm khác V15 (bắt buộc giữ):** V15 dùng JWT secret đơn; backend V3.6 đang dùng **hai RSA PUBLIC KEY** và bắt buộc kiểm tra TLS. Script `setup-local.ps1` hỏi thông tin và (nếu bạn đồng ý) tự tạo hai cặp RSA-3072 DEV trong `.local/` bằng JDK 21. Không thay thế kiến trúc RSA bằng một JWT secret cho giống V15.

Script tạo `config/backend.local.env` trong thư mục gốc; mẫu `config/backend.local.env.example`. Tên biến `CYBERPHONE_V36_*` giữ nguyên để ứng dụng Spring đọc chính xác; CODE0083 chỉ chấp nhận database riêng `Cyberphone_DATN_CODE0083`/`Cyberphone_DATN_CODE0083_TEST`. Cấu hình thật có mật khẩu, đã được `.gitignore`; bản ZIP này chỉ mang file mẫu không chứa bí mật.

Nếu muốn sửa cấu hình đã có:

```powershell
cd backend
.\setup-local.ps1 -Reconfigure
```

Sau khi nhập, script che mật khẩu (Read-Host -AsSecureString), không echo password. Setup không tạo login SQL Server. Username mặc định `sa` chỉ hoạt động nếu SQL Authentication đã được bật và login được phép đăng nhập.

## SQL Server của bạn

Theo ảnh SSMS: Microsoft SQL Server **2025 (17.0.1155.3), Standard Developer Edition 64-bit**, tên server `phtri`, default instance `InstanceName=NULL`. Để xem lại trong SSMS:

```sql
SELECT @@VERSION AS FullVersion,
       SERVERPROPERTY('ProductVersion') AS ProductVersion,
       SERVERPROPERTY('Edition') AS Edition,
       SERVERPROPERTY('InstanceName') AS InstanceName,
       SERVERPROPERTY('ServerName') AS ServerName;
```

Phải kiểm tra **TCP/IP port** trong SQL Server Configuration Manager. `localhost:1433` là mặc định **gợi ý**, không được khẳng định là cổng máy bạn đang dùng. SSMS kết nối Windows Auth không có nghĩa SQL login `sa` hoạt động. Mặc định `setup-local.ps1` cấu hình `encrypt=true;trustServerCertificate=true` khi host là `localhost` hoặc `127.0.0.1`, giống V15: vẫn mã hóa, nhưng không xác minh chứng chỉ máy chủ. **Chỉ sử dụng trên máy DEV/TEST cục bộ; không dùng production.** Host khác tiếp tục yêu cầu `encrypt=true;trustServerCertificate=false` và chứng chỉ TLS hợp lệ. Nếu đang dùng `.env` của bản cũ, chạy `cd backend; .\setup-local.ps1 -Reconfigure` (giữ an toàn mật khẩu).

## Database

- DEV: `Cyberphone_DATN_CODE0083`. Dùng `database/sqlserver/00_CODE0083_SETUP_DEV.sql` trong SSMS để tạo schema.
- TEST: `Cyberphone_DATN_CODE0083_TEST`. Dùng `database/sqlserver/00_SETUP_ALL_TEST.sql` (không drop DB TEST).
- DEV **có lệnh DROP DATABASE** nhưng **mặc định tắt** (`DECLARE @RESET_EXISTING_DEV_DATABASE bit = 0`). Chỉ bật thành 1 nếu thực sự muốn xóa toàn bộ dữ liệu DEV sau khi backup.

## RSA keys & bảo mật

- Hai cặp khóa RSA DEV tạo trong `.local/`: `access-private.pem`, `access-public.pem`, `refresh-private.pem`, `refresh-public.pem`.
- Hai PRIVATE key chỉ dùng cho phía phát hành token DEV, **không dùng làm đường dẫn cho Spring verifier**, không chia sẻ, không gửi lên Git. Backend chỉ nhận hai PUBLIC paths tuyệt đối.
- Nếu bạn đã có cặp key DEV trong `.local/`, script sẽ không ghi đè; tránh đổi key giữa chừng làm vô hiệu token cũ.
- `backend/tools/GenerateDevRsaKeys.java` là chương trình Java độc lập chỉ phục vụ tạo key DEV; không được đóng gói/chạy trong ứng dụng production.
- Việc tạo RSA keys **không tự tạo API login/logout hoặc xác nhận Auth đã hoàn thiện**.
