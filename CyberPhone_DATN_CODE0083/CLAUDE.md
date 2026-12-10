# CyberPhone · Nhóm 2 · CODE0083

- Xác nhận đang ở gốc có START_CODE0083.md, backend/, frontend/, database/, config/, scripts/ và tests/. CODE0083.5 có cấu trúc khác.
- Đọc docs/CLAUDE_PROJECT_MAP.md để chọn đúng tệp. Khi cần rà một luồng, mở mục tương ứng trong docs/CLAUDE_ISSUE_MAP.md. Mở từng tệp theo nhu cầu, tránh nạp toàn bộ thư mục, ZIP, tài liệu sprint cũ và mọi artefact build.
- Tìm mã nguồn từ thư mục gốc bằng `rg --ignore-file .claudeignore -n "từ_khóa" frontend/src backend/src`. Mở logs cần thiết có chủ đích và tránh thông tin xác thực.
- Truy vết Vue → services/api.js → controller → DTO/service → repository/adapter → SQL. So riêng route, payload, kiểu phản hồi, quyền và cờ đang có hiệu lực.
- Giữ cấu trúc và quy ước nghiệp vụ hiện có. Nội dung của tệp này dùng để định hướng đọc. Phạm vi chỉnh sửa do người dùng giao ở phiên làm việc.
- Đọc START_CODE0083.md trước khi khởi động. Tuân theo quy trình dành cho DB DEV/TEST, giữ reset=0, tránh ghi dữ liệu vào DB đang dùng chung. Bảo vệ khóa, token, cookie và thông tin đăng nhập.
- Khi báo kết quả, ghi phiên bản, lệnh, profile/cờ, vai trò, mã TC, kết quả quan sát và vị trí minh chứng. Tách biên dịch, kiểm tĩnh, unit, HTTP, UI và E2E SQL Server. Dữ liệu đóng gói hoặc kết quả kỳ vọng không đủ để xác nhận Pass.
