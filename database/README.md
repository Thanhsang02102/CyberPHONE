# Database cho CyberPhone V9 (SQL Server)

- **00_SETUP_ALL_DEV.sql**: script tổng duy nhất để chạy F5 trong SSMS trên môi trường DEV. Tạo bảng khi chưa có, cập nhật phần được định nghĩa trong script và nạp dữ liệu demo. Không dùng trên production.
- **VERIFY_SCHEMA_READ_ONLY.sql**: truy vấn kiểm tra, không ghi dữ liệu.
- **01_ADD_SEPAY_WEBHOOK.sql**: migration idempotent tạo bảng lưu webhook SePay và chống trùng ID giao dịch; chạy một lần trên database hiện có trước khi khởi động backend mới.

Các script baseline, migration, seed rời từ V2–V8 đã được gom thành một ZIP lịch sử riêng khi đóng gói V9, **không cần chạy lại** sau script tổng. Tránh chạy nhầm các script cũ lên database mới.

**An toàn**: sao lưu CyberPhoneDB trước F5; script có dữ liệu seed và có thể đặt lại mật khẩu 5 tài khoản demo. Nếu database hiện tại đã chạy tốt, không cần F5 lại chỉ vì nâng cấp Java/Vue lên V9. Giữ `spring.jpa.hibernate.ddl-auto=validate`.
