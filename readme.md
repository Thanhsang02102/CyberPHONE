cd backend
Set-ExecutionPolicy -Scope Process Bypass
.\setup-local.ps1 -Reconfigure

mvn clean compile -DskipTests

.\run-backend.ps1

cd frontend
npm.cmd run dev

## Tích hợp chuyển khoản SePay

1. Sao lưu database, sau đó chạy `database/01_ADD_SEPAY_WEBHOOK.sql` trên `CyberPhoneDB` trước khi khởi động backend. Hibernate dùng `ddl-auto: validate`, nên không tự tạo bảng.
2. Cấu hình backend bằng biến môi trường (không commit secret): `BANK_NAME`, `BANK_CODE` (mã ngân hàng SePay/VietQR, ví dụ `Techcombank`), `BANK_ACCOUNT`, `BANK_OWNER` và `SEPAY_WEBHOOK_SECRET`.
3. Trong SePay, tạo webhook nhận giao dịch tiền vào, chọn xác thực HMAC-SHA256, cấu hình mã thanh toán bắt đầu bằng `CP`, và đặt URL công khai HTTPS là `https://<domain>/api/webhooks/sepay`. `SEPAY_PAYMENT_CODE_PREFIX` mặc định là `CP` nếu bạn muốn đổi prefix.
4. Đơn chuyển khoản sẽ hiển thị QR theo số tiền và mã `CP{id}`; backend chỉ đánh dấu đã thanh toán khi webhook hợp lệ, đúng tài khoản nhận, đúng đơn và đúng tổng tiền. Giao dịch khác/thiếu/thừa tiền được lưu để đối soát nhưng không tự xác nhận; nhân viên vẫn có thể xác nhận thủ công.
5. Dùng SePay Test mode trước khi nhận giao dịch thật. Bản cấu hình DEMO không bật tự xác nhận; không đưa webhook secret vào frontend hoặc Git.
