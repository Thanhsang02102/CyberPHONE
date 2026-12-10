# Đổi tên dự án và kiểm tra tương thích

| Thành phần | Trước | Sau |
|---|---|---|
| Project folder | `T1_CyberPhone_V36_CODE0071_RUN_PROJECT` | `CyberPhone_DATN` |
| Java package main + test | `vn.cyberphone.v36` | `cyberphone.com` |
| Java source folders | `backend/src/{main,test}/java/vn/cyberphone/v36` | `backend/src/{main,test}/java/cyberphone/com` |
| Module HTTP package | `*.RestController` | `*.restController` |
| Boot application | `CyberPhoneV36Application` | `CyberPhoneDatnApplication` |
| Maven groupId / artifactId | `vn.cyberphone` / `cyberphone-v36` | `cyberphone.com` / `CyberPhone_DATN` |
| npm package | `t1-cyberphone-v36-frontend` | `cyberphone-datn-frontend` |

Không thay tên class REST (ví dụ `SelfCartReadRestController`) hoặc annotation `@RestController` của Spring; không đổi REST path, DTO, logic nghiệp vụ, Entity mapping, SQL hoặc JWT security. Các file Java test được chuyển package đồng bộ. Assertion cũ trong `RestControllerNamingContractTest` được cập nhật để kiểm tra package `.restController` mới.

**Tương thích bảo toàn cố ý trong CODE0071:** Tên môi trường `CYBERPHONE_V36_*`, tên database `Cyberphone_DATN/TEST`, đường dẫn REST `/api/v1` được giữ nguyên. Thông tin này mô tả bản lịch sử, không áp dụng cho cấu hình chạy CODE0083.

**Giới hạn bằng chứng:** `javac` với test stubs và offline probe chỉ chứng minh các lớp đã kiểm thử trong môi trường độc lập. Chưa có bằng chứng Maven/Spring Boot/SQL runtime trên bản package mới; phải kiểm chứng trên máy có đủ Maven, registry npm và SQL Server.

## Điều chỉnh cấu hình database và lệnh chạy sau lần đổi tên

CODE0083 chỉ chấp nhận database DEV **`Cyberphone_DATN_CODE0083`** và TEST **`Cyberphone_DATN_CODE0083_TEST`**. DEV setup có reset theo cờ `@RESET_EXISTING_DEV_DATABASE=1` nhưng mặc định **0** để chống xóa ngoài ý muốn. `BackendEnvironmentPreflight` từ chối tên DB của bản cũ; kết nối vẫn bắt buộc TLS validation.

Đã bổ sung `backend/run-backend.ps1`, `backend/setup-local.ps1` và `config/backend.local.env` dạng mẫu không có mật khẩu để chạy lệnh tương tự V15. Vẫn giữ nguyên tên biến `CYBERPHONE_V36_*` vì Spring/JWT config hiện hành phụ thuộc các tên biến này. **Các ghi chú phía trên mô tả lịch sử refactor CODE0071; nội dung mới tại mục này có hiệu lực cao hơn.**
