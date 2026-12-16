# 03 — Kết quả kiểm tra

## Build / test

| Kiểm tra | Kết quả | Bằng chứng / ghi chú |
|---|---|---|
| Frontend build trước refactor | **PASS** | `npm run build`, Vite hoàn tất, 112 modules transformed. |
| Backend test trước refactor | **FAIL — lỗi tồn tại trước** | 24 tests; 23 passed, 1 error do `unitPrice == null` trong `CustomerCancellationV4Test`; compiler không báo lỗi production/test source tại baseline. |
| Backend production compile sau refactor | **PASS** | `mvn -DskipTests compile`; 175 file Java compiled thành công. |
| Backend full test sau refactor | **FAIL — cùng lỗi baseline** | 24 tests; 23 passed, 1 error. Test compile 7 file thành công; lỗi cùng test/method/NPE `line.unitPrice` như trước khi refactor. |
| Frontend build sau refactor | **PASS** | `npm run build`; Vite hoàn tất, 112 modules transformed, output JS/CSS bundle được tạo. |
| Backend package | **NOT RUN** | Chưa chạy riêng `mvn package`; compile và test đã được thực thi. |

Các cảnh báo Java agent/Mockito trong Maven là cảnh báo runtime của test tool, không phải compilation issue.

## Kiểm tra cấu trúc / hợp đồng

- **PASS:** package Java production và test cập nhật; `mvn compile` và test compilation xác nhận các liên kết class/import.
- **PASS:** Spring Boot application giữ root `vn.cyberphone`; mọi module mới vẫn nằm dưới root component/repository/entity scan.
- **PASS:** frontend route/import graph được Vite build resolve; Router chuyển thành `src/router/index.js` và các import view/shared được cập nhật.
- **PASS:** một Axios API client duy nhất; session/interceptor/storage logic giữ nguyên; một cart store duy nhất.
- **PASS:** các static check `python tools/check_v15.py`, `python tools/check_permissions_v14.py`, `python tools/check_repository_v11.py` và `python tools/check_structure_v9.py` đều chạy thành công sau khi cập nhật các đường dẫn/giả định version V15.
- **PASS:** kiểm tra các đường dẫn tương đối JS/Vue bằng script kiểm tra độc lập: 33 file scan, không có import tương đối chưa resolve.
- **PASS:** không sửa `pom.xml`, `package.json`, `package-lock.json`, `API_CONTRACT.yaml`, SQL hoặc `application.yml`; không thay endpoint hay schema.
- **NOT RUN:** không có diff kiểm thử tự động cho payload API/DB; không chạy SQL hoặc migration/seed.

## Kiểm tra cổng và chạy ứng dụng

- Kiểm tra listener trước khi build: `8080` và `5173` không có listener. `5174` đang LISTEN bởi Node PID **7796**; không xác định/không can thiệp và tuyệt đối không sử dụng.
- Backend **NOT RUN**: không khởi động vì cần xác minh kết nối database cấu hình thật và không cần thiết cho xác nhận package/compile; tránh tạo tải/side effect lên DB CyberPhoneDB. `ddl-auto: validate` chỉ đọc mapping khi khởi động, nhưng chưa thực hiện kết nối.
- Frontend dev server/browser smoke **NOT RUN**: production build đã thành công; không cần chiếm cổng trong lúc 5174 đang được phiên khác sử dụng, và không có browser automation đã cấu hình.
- SQL Server connectivity, application context/bean startup, DB validation và API E2E: **NOT RUN**.

## Smoke checklist nghiệp vụ

| Chức năng | Kết quả |
|---|---|
| Trang chủ/danh mục, chi tiết/tìm kiếm/lọc | NOT RUN (browser/server chưa chạy) |
| Đăng nhập/đăng ký/khôi phục, profile | NOT RUN |
| Cart, checkout, khuyến mãi | NOT RUN |
| Orders, payment, favorites | NOT RUN |
| Catalog management, account/permission | NOT RUN |
| Warehouse, reports/dashboard | NOT RUN |
| Chatbox, review, các tab AdminFeatures | NOT RUN |

Build không thay thế kiểm thử runtime. Lỗi test baseline được ghi nhận riêng và không tự sửa ngoài phạm vi tái cấu trúc.
