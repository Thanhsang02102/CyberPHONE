# CODE0079 — Checklist chạy thực trên Windows 11 / SQL Server TEST

**Mục tiêu:** đủ bằng chứng thực để xác nhận Sprint 1–3 hoạt động; không coi static source check hoặc fake JPA là E2E. CODE0079 là ứng viên; flags writer vẫn OFF, nhóm nghiệm thu sau Sprint 6. Các bước bên dưới là hướng dẫn để **nhóm tự chạy**, không phải log PASS đã thực hiện.

## A. Build và khởi động

1. Giải nén bản mới nhất `ACTIVE_CODE_CANDIDATE_0079/CyberPhone_DATN`, giữ toàn bộ `reference/` và `database/`. Đảm bảo **JDK 21**, Maven **3.9+**, Node **22+**, npm và SQL Server TEST; vào PowerShell từ thư mục dự án.
2. Tạo database TEST mới bằng `database/sqlserver/00_SETUP_ALL_TEST.sql` trong SSMS; nếu TEST đang có dữ liệu thì **backup trước**, chỉ chạy migration 04, 05, 06, 07 TEST chưa áp dụng. **Không chạy lại script 00_SETUP trên DB có dữ liệu.** Không chạy SQL DEV hoặc chọn nhầm DB. Kiểm tra `02_VERIFY_SCHEMA_READONLY.sql` và `03_VERIFY_COLUMNS_FKS_READONLY.sql` trên TEST, lưu kết quả SSMS.
3. Tạo config local bằng `backend/setup-local.ps1` (không chia sẻ mật khẩu/private key), kiểm tra biến DB URL trỏ TEST, kiểm tra HTTPS/trust certificate chỉ đúng cho local; không bật các feature flag writer.
4. Chạy `powershell -ExecutionPolicy Bypass -File .\scripts\code0079-verify-windows.ps1` để có `code0079-local-evidence/CODE0079_RESULTS.txt` và log. Script KHÔNG chạy SQL migration hoặc làm ghi dữ liệu. Nếu có `FAIL/BLOCKED`, phải sửa trước khi tuyên bố PASS.
5. Nếu build thật đạt, chạy `cd backend; .\run-backend.ps1`, mở terminal riêng `cd frontend; npm.cmd run dev`, rồi chạy `python tests/smoke_backend.py --base http://localhost:8080` hoặc chạy lại script verify với `-HttpSmoke`. Smoke chỉ kiểm 6 yêu cầu HTTP đọc/unauthorized; không phải E2E toàn bộ.

## B. Kiểm tra từng luồng (khuyến nghị TEST với dữ liệu giả)

| Luồng | Positive | Negative/bảo mật | Quan sát dữ liệu |
|---|---|---|---|
| Sprint 1–2 catalog | GET categories/products/variants | size=0, ID sai, ẩn sản phẩm inactive | Không rò giá/tồn private |
| Sprint 2 auth | đăng ký → login → refresh → profile | token sai, logout/replay, user khác, CSRF thiếu | session/role hiện hành; cookie HttpOnly |
| Sprint 2 catalog quản trị | manager/admin thêm/sửa sản phẩm, SKU, ảnh | customer 403; CSRF thiếu; dữ liệu trùng | row mới, FK và unique đúng |
| Sprint 2 cart | GET của chính mình | PUT/DELETE bị chặn bởi denyAll | **Chưa hoàn chỉnh**; cần quyết định riêng trước khi mở |
| Sprint 3 discount/checkout | preview, validate, create/edit voucher | discount không hợp lệ, hết hạn/quá lượt, gán sai quyền | giá từ DB, usage_count, tránh replay |
| Sprint 3 order | checkout submit → staff confirm | double submit, QR chưa đối soát, cùng SKU giao dịch song song | stock.reserved, order_state, event log |
| Sprint 3 receipt | tạo draft → items → PUT IMEIs → confirm | trùng IMEI, sai SKU, confirm 2 lần, rollback | on_hand, receipt status, DeviceUnit |
| Sprint 3 void | xác nhận → void khi đủ tồn | đã bán/gán IMEI thì void phải bị chặn | stock và movement âm, status VOIDED |
| Sprint 3 POS | cashier xác nhận tiền mặt → hoàn tất | thiếu tiền, IMEI trùng, hết tồn, replay key | order COMPLETED, device SOLD, payment CASH |
| Sprint 3 roles | ADMIN/MANAGER/SALES/WAREHOUSE đúng tuyến | CUSTOMER/thiếu token/thiếu CSRF | 401/403 đúng, không vượt quyền |

**Đặc biệt:** kiểm thử rollback khi 1 thao tác trong transaction lỗi; 2 request đồng thời tranh tồn kho/IMEI; test bên trong Spring Boot + SQL Server, không phải fake `EntityManager`. Các writer CODE0075/0078 vẫn phải giữ OFF cho tới khi có TEST evidence được nhóm duyệt; nếu chỉ bật một phần, ghi rõ flag, môi trường, thời điểm và người phê duyệt (không đóng gói secrets).

## C. Trạng thái và bàn giao

- **Bằng chứng đã chạy ở môi trường trợ lý:** xem `CODE0079_HANDOFF/QA_LOGS` và `CODE0079_STATUS.json`.
- **Chưa chạy ở môi trường trợ lý:** Maven thật, Vite build, SQL Server `validate`/transaction, HTTP live, rollback/concurrency.
- **Không tự chuyển** G3/G4/PR review/UAT sang PASS. Reviewer Trí bắt buộc cho PR; PR do Trí viết cần reviewer độc lập khác tác giả.
- Nếu nhóm gửi `CODE0079_RESULTS.txt` kèm log đã xóa bí mật và ảnh lỗi/SSMS, CODE0080 có thể sửa lỗi runtime cụ thể dựa trên bằng chứng.
