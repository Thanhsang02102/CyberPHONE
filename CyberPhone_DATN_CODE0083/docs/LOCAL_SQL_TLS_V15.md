# Kết nối SQL Server local giống V15

- V15 gốc dùng `encrypt=true;trustServerCertificate=true` trong `backend/setup-local.ps1`.
- CyberPhone_DATN áp dụng tương tự **chỉ với `localhost` hoặc `127.0.0.1`** khi cài DEV/TEST trên máy cá nhân.
- `encrypt=true` vẫn mã hóa kết nối, nhưng `trustServerCertificate=true` bỏ kiểm tra tính xác thực của chứng chỉ SQL Server. Không dùng cho host từ xa, triển khai production hoặc mạng không đáng tin.
- JWT RSA và quyền truy cập giữ nguyên; riêng CODE0083 dùng DB DEV `Cyberphone_DATN_CODE0083` và TEST `Cyberphone_DATN_CODE0083_TEST`.
- Cấu hình cũ có `trustServerCertificate=false` cần chạy `cd backend; .\setup-local.ps1 -Reconfigure` để tạo lại, hoặc tự sửa **một giá trị** trong `config/backend.local.env` nếu dùng `localhost` mà không muốn nhập lại mật khẩu. Đừng gửi file này cho người khác.
- Sau đó chạy `mvn clean compile` và `.\run-backend.ps1`. Nếu lỗi tiếp theo là schema mismatch / login / TCP thì đó là lỗi độc lập cần đọc log.
- Bản này chưa được chạy trực tiếp với SQL Server của nhóm; các kiểm thử offline không chứng minh kết nối DB thực.

- Bản ZIP này cũng bảo lưu cách sửa lỗi truyền tham số `javac` trong `backend/tools/run_backend_validation.ps1`, là lỗi được phát hiện khi chạy bản trước trên Windows 11.
