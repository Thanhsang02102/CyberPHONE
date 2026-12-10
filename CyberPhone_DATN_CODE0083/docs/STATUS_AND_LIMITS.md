# Trạng thái vận hành — ghi chú lịch sử CODE0071

Tài liệu này mô tả package CODE0071 và không phải trạng thái phát hành hiện tại. CODE0083 dùng database riêng `Cyberphone_DATN_CODE0083`/`Cyberphone_DATN_CODE0083_TEST`; xem `CODE0083_INTEGRATION_STATUS.md` trước khi setup hoặc đánh giá tích hợp.

| Thành phần | Đã có trong ZIP | Mức xác minh khi đóng gói |
|---|---|---|
| Backend Java/JPA + Maven | Source hiện hành từ CODE0070, JUnit sources | Chưa chạy Maven Spring Boot runtime trong môi trường này |
| Database SQL Server DEV/TEST | F5 one-shot + scripts chỉ đọc | NOT_RUN SQL Server thực; không tự import |
| Frontend Vue 3/Vite | Source V3.6, lockfile, 23 Vue file | 85/85 Node tests PASS; source guard PASS; static SFC PASS |
| npm ci / Vite build | Lệnh chuẩn và lockfile | BLOCKED do npm cache thiếu `vue-router`; build NOT_RUN |
| Backend/front integration | Vite proxy và các GET API public | HTTP E2E NOT_RUN |
| Frontend Sprint 2–3 | Màn hình, biểu mẫu, trạng thái block | Auth/Cart write/Order/POS/Warehouse APIs chưa đủ backend |
| Backend Sprint 3 | Service/policy candidate | Kiểm toán CODE0067: 0/25 API HTTP Sprint 3; chưa DONE |
| G3/G4 | Giữ nguyên | Warehouse G3 PENDING_NOT_APPROVED; G4 NO-GO |

**Đặc biệt:** `backend/src/main/java/.../HttpSecurityBoundaryConfiguration.java` vẫn `denyAll()` cho endpoint chưa triển khai; không sửa security để làm UI hoạt động giả. Không dùng bộ V15 để thay đổi Auth, DTO, DB hay API hiện hành.

Đây là **dự án nguồn có cấu trúc chạy và các công cụ chạy thử**, **không phải** bản đã chứng minh vận hành đủ nghiệp vụ trên SQL Server. Khi nhóm chạy thành công trên máy riêng, mới đánh dấu từng lớp kiểm thử PASS kèm log. Trí reviewer bắt buộc; các PR do Trí tạo cần reviewer độc lập. Không thay thế review/UAT cuối Sprint 6.

## Cập nhật sau đổi tên

Java main/test hiện ở `cyberphone/com`, Controller package `restController`; `CyberPhoneDatnApplication` là entrypoint. Xem `docs/SPRINT_1_3_AUDIT.md` để đọc các con số Sprint 1–3 được kiểm tra lại, không nâng cấp trạng thái từ source-only thành runtime PASS.

## Cập nhật database / cách chạy (CODE0071, lịch sử)

DEV được đổi thành `Cyberphone_DATN`, TEST thành `Cyberphone_DATN_TEST`; preflight và hướng dẫn được cập nhật. SQL DEV có lệnh xóa DB cũ **chỉ khi bật cờ reset trong script**. File env có sẵn chỉ chứa cấu hình mẫu không có secret; backend chạy qua `backend/run-backend.ps1` theo workflow giống V15. Chưa có kiểm chứng SQL Server hoặc Maven/Vite runtime thực; giữ `NOT_RUN`/`BLOCKED` như kết quả kiểm tra hiện hành.
