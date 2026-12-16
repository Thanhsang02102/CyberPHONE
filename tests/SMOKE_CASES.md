# Smoke test theo API sau khi khởi chạy DB và backend DEV

| ID | Bước / endpoint | Expected |
| --- | --- | --- |
| TC01 | POST /api/auth/register username/email/phone/password hợp lệ | HTTP 201; role CUSTOMER; không trả password hash |
| TC02 | Gửi lại username/email đã đăng ký | 409 |
| TC03 | POST /api/auth/login sai mật khẩu | 401 |
| TC04 | POST /api/auth/login đúng | 200 + Bearer JWT có expiry |
| TC05 | GET /api/account/me không Bearer | 401 |
| TC06 | PUT /api/account/me bằng JWT hợp lệ | 200; hồ sơ chính mình; không tham số userId phía client |
| TC07 | GET /api/products?sort=priceAsc&page=0&size=12 | 200 Page JSON có content/totalPages |
| TC08 | GET /api/products?minPrice=100&maxPrice=1 | 400 |
| TC09 | GET /api/products/999999999 | 404 |
| TC10 | POST /api/admin/products không Bearer | 401 |
| TC11 | POST /api/admin/products với CUSTOMER JWT | 403 |
| TC12 | POST /api/admin/categories bằng ADMIN JWT | 201 |
| TC13 | POST /api/admin/products, rồi POST /api/admin/products/{id}/variants | 201, SKU/giá lưu DB |
| TC14 | POST SKU trùng với SKU hiện có | 409 (DB unique là rào cuối) |
| TC15 | PATCH /api/admin/products/{id}/hide rồi GET public detail | 200 PATCH, 404 public GET |
| TC16 | PATCH /api/admin/categories/{id}/hide, GET public list | Product của category không xuất hiện |
| TC17 | PATCH /api/admin/variants/{id}/hide, GET public detail | Variant ẩn không xuất hiện |
| TC18 | Token JWT sửa chữ ký hoặc hết hạn | 401 trên protected API |
| TC19 | Bấm filter nhanh liên tiếp ở FE | Kết quả mới nhất, không bị request cũ ghi đè |
| TC20 | Vite build, chuyển route và refresh page | Không lỗi import/JS, có trạng thái loading/error/empty |

**Kết quả:** Tất cả API integration/DB/E2E là **NOT RUN**, vì chưa có SQL Server/backend chạy được trong môi trường hiện tại. Những expected ở trên là tiêu chí nghiệm thu, **không phải kết quả thực tế**.
