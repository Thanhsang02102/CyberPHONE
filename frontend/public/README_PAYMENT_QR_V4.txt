CyberPhone — cấu hình QR chuyển khoản
1. QR ảnh tĩnh cấu hình bằng cyberphone.payment-qr-url vẫn cần nhân viên kiểm tra tiền thực nhận và xác nhận trong Quản lý Thanh toán.
2. Để dùng SePay tự động, chạy database/01_ADD_SEPAY_WEBHOOK.sql và cấu hình BANK_NAME, BANK_CODE, BANK_ACCOUNT, BANK_OWNER, SEPAY_WEBHOOK_SECRET ở backend; không lưu secret trong frontend hoặc Git.
3. Tạo webhook SePay nhận tiền vào, chọn HMAC-SHA256, cấu hình mã thanh toán tiền tố CP, rồi dùng URL công khai HTTPS https://<domain>/api/webhooks/sepay.
4. Khi cấu hình SePay đầy đủ, trang đơn tạo QR động chứa đúng số tiền và mã CP{id}; đơn chỉ tự chuyển PAID nếu giao dịch vào đúng tài khoản, đúng mã và đúng số tiền.
5. Dùng SePay Test mode trước khi nhận giao dịch thật. Không đặt QR không được kiểm chứng/QR giả làm dữ liệu mẫu.
