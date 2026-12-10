# Đặt bộ tệp hỗ trợ Claude vào CODE0083

1. Giải nén gói vào thư mục chứa START_CODE0083.md. Giữ nguyên tên CLAUDE.md, .claudeignore và đường dẫn .claude/settings.json. Nếu dự án đã có một trong các tệp này, hợp nhất nội dung với quy tắc đang dùng.
2. Với Claude Code trên CLI hoặc IDE, mở đúng thư mục gốc. Dùng /status để kiểm tra nguồn cấu hình và /memory để kiểm tra hướng dẫn dự án. Tệp .claudeignore là mẫu cho lệnh rg --ignore-file, còn permissions.deny quy định quyền Read trong Claude Code. Tài liệu chính thức về [quyền](https://code.claude.com/docs/en/permissions) và [hướng dẫn dự án](https://code.claude.com/docs/en/memory).
3. Với Claude trên web, đính kèm CLAUDE.md và hai tệp trong docs/. Khi chuẩn bị bản sao để gửi, tự loại node_modules/, dist/, target/, .local/, cấu hình cá nhân, khóa riêng và tệp nặng. Cấu hình CLI không lọc nội dung của tệp ZIP đã tải lên. Chỉ gửi mã nguồn, script và tài liệu cần thiết cho nhiệm vụ.
4. Mở CLAUDE.md trước. Dùng bản đồ cấu trúc để tìm module rồi mở đúng dòng trong bản đồ lỗi. Tệp hiện tại là tài liệu định hướng. Nội dung giao việc cụ thể được soạn riêng sau khi người dùng duyệt.
