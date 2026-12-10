# CyberPhone_DATN — hướng dẫn config backend trên Windows 11

## Quy trình setup giống V15

Từ thư mục gốc `CyberPhone_DATN_CODE0083` trong PowerShell:

```powershell
cd backend
Set-ExecutionPolicy -Scope Process Bypass
.\setup-local.ps1
.\run-backend.ps1
```

`run-backend.ps1` loads the env file for the selected `-DbMode`, validates its database and keys, then runs the JDK 21 preflight and Spring. Do not start Spring with `mvn spring-boot:run` directly: it does not load mode configuration, so required datasource/JWT settings will be missing. To build explicitly, use `.\tools\run_backend_validation.ps1 -Mode Build`.

**Điểm khác V15 (bắt buộc giữ):** V15 dùng JWT secret đơn; backend V3.6 đang dùng **hai RSA PUBLIC KEY** và bắt buộc kiểm tra TLS. Script `setup-local.ps1` hỏi thông tin và (nếu bạn đồng ý) tự tạo hai cặp RSA-3072 DEV trong `.local/` bằng JDK 21. Không thay thế kiến trúc RSA bằng một JWT secret cho giống V15.

Script tạo `config/backend.local.env` trong thư mục gốc; mẫu `config/backend.local.env.example`. Tên biến `CYBERPHONE_V36_*` giữ nguyên để ứng dụng Spring đọc chính xác; CODE0083 chỉ chấp nhận database riêng `Cyberphone_DATN_CODE0083`/`Cyberphone_DATN_CODE0083_TEST`. Cấu hình thật có mật khẩu, đã được `.gitignore`; bản ZIP này chỉ mang file mẫu không chứa bí mật.

Nếu muốn sửa cấu hình đã có:

```powershell
cd backend
.\setup-local.ps1 -Reconfigure
```

Sau khi nhập, script che mật khẩu (Read-Host -AsSecureString), không echo password. Setup không tạo login SQL Server. Username mặc định `sa` chỉ hoạt động nếu SQL Authentication đã được bật và login được phép đăng nhập.

## Chạy DEV và TEST song song trong cùng checkout

Mỗi backend nạp env riêng, đặt profile/cổng riêng và từ chối khởi động nếu JDBC `databaseName` hoặc `CYBERPHONE_V36_DB_NAME_EXPECTED` không khớp mode:

- DEV: `config/backend.local.env` → `Cyberphone_DATN_CODE0083`, profile `local`, HTTP 8080.
- TEST: `config/backend.test.local.env` → `Cyberphone_DATN_CODE0083_TEST`, profile `local-test`, HTTP 8081.
- TEST không fallback sang DEV. Tạo file local từ `config/backend.test.local.env.example`, sau đó điền thông tin DB và hai cặp RSA TEST riêng trên máy. File thật bị `.gitignore`; không chép khóa DEV sang TEST.
- Profile TEST giữ các cờ ghi tắt nếu không được bật rõ ràng. Launcher xóa các biến DB/Spring cũ khỏi process trước khi nạp mode được chọn.

Kiểm tra mode mà chưa chạy Spring:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\backend\run-backend.ps1 -DbMode Dev -PreflightOnly
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\backend\run-backend.ps1 -DbMode Test -PreflightOnly
```

Mở bốn terminal tại gốc project để chạy đồng thời:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\backend\run-backend.ps1 -DbMode Dev
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\backend\run-backend.ps1 -DbMode Test
npm.cmd --prefix frontend run dev
npm.cmd --prefix frontend run dev:test
```

DEV chạy ở `http://localhost:5173` qua proxy tới `localhost:8080`; TEST chạy ở `http://127.0.0.1:5174` qua proxy tới `127.0.0.1:8081`. Hai Vite mode dùng URL API tương đối, nên `VITE_API_ORIGIN` trong shell không làm lệch proxy local. Khác hostname giúp tách cookie trình duyệt. `strictPort` làm server dừng rõ ràng nếu cổng đã được dùng.

Các launcher không reset/ghi dữ liệu SQL. Với fixture CODE0085, gọi GET inventory và kiểm UI bằng tài khoản TEST có `WAREHOUSE_VIEW` sau khi backend TEST khởi động.

### Kết quả kiểm tra local run modes — 10/12/2026

- PowerShell parser cho hai launcher và `run_backend_validation.ps1`: PASS. DEV mode preflight: PASS, đúng database DEV/profile `local`/8080.
- Test mode không có `config/backend.test.local.env`: launcher dừng với đúng tên file, không fallback. Fixture tạm trỏ JDBC về DEV khi chọn Test cũng bị từ chối trước preflight; fixture đã xóa.
- DEV Vite `localhost:5173` và TEST Vite `127.0.0.1:5174` đã cùng phản hồi UI 200. API unauthenticated qua DEV trả 403. TEST proxy báo `ECONNREFUSED 127.0.0.1:8081` do backend TEST chưa thể chạy khi thiếu env/key file; không có tài khoản TEST để đăng nhập.
- Truy vấn SQL chỉ đọc trên `Cyberphone_DATN_CODE0083_TEST`: SKU `C0085-TEST-001`, on_hand 10, reserved 2, available 8. Đây là xác minh cấp database; API inventory và UI Tồn kho TEST vẫn chưa xác minh.
- Chạy `npm run dev` lần đầu phát hiện Vite dành riêng mode `local`; script DEV đã đổi thành `local-dev`. Sau đó cổng 5173 đã có Vite DEV hiện hữu nên không khởi chạy bản thứ hai; server hiện tại phục vụ source mode `local-dev`. `strictPort` từ chối dùng trùng cổng.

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
