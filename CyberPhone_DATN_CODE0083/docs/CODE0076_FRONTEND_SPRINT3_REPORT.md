# CODE0076 — Frontend Sprint 3 (CyberPhone DATN V3.6)

**Tình trạng:** giao diện *source candidate* với dữ liệu API thật thay vì mock. Chưa nghiệm thu Vite build, browser, SQL, auth end-to-end. Không giả lập tạo đơn/kho/POS đã thành công.

## Các file thay đổi mới

- `frontend/src/core/sprint3LivePolicy.js`: whitelist 14 endpoint có xử lý read hoặc discount; kiểm tra ID, phân trang và tổng tiền. **Không** xuất các API ghi kho, tạo đơn, POS và xác nhận đơn chưa được mở.
- `frontend/src/services/sprint3Live.js`: Axios `http`, unwrap envelope `data`, CSRF trước POST/PATCH, JWT in-memory hiện hành.
- `frontend/src/views/DiscountDraftView.vue`: gọi backend #32 để báo giá voucher, có loading/error/retry, không tự xác định tiền phải thu.
- `frontend/src/views/CheckoutDraftView.vue`: đọc giỏ hàng, thực hiện backend #31 preview, hiển thị blockers; KHÔNG gửi #36.
- `frontend/src/views/Sprint3BackofficeView.vue`: danh sách voucher, đơn hàng, nhà cung cấp, phiếu nhập, IMEI, tồn kho, biến động; chi tiết đơn/phiếu/lịch sử; trang tiếp/trước; tạo và bật/tắt voucher (#34/35) có CSRF.
- `frontend/src/views/Sprint3HubView.vue`, `frontend/src/components/Sprint3ContractGate.vue`: điều chỉnh mô tả về controller source != E2E.
- `frontend/src/management.css`: các kiểu bảng và form mới.
- `frontend/tests/sprint3LivePolicy.test.mjs`: 4 trường hợp offline mới kiểm tra allowlist, chống ID xấu, phân trang, định dạng báo giá.

## Kết quả chạy thực tế

| Mục | Kết quả |
|---|---|
| `npm test` | **PASS_OBSERVED — 106/106**, gồm 102 bài kế thừa + 4 mới |
| `npm run audit:source` | **PASS_OBSERVED — 47 JS/Vue source** trong guard |
| `node scripts/verify-sfc.mjs` | **PASS_OBSERVED — 23 Vue files** về import và cấu trúc đơn giản; **không phải Vue compiler** |
| `npm ci --offline` | **BLOCKED — ENOTCACHED** do thiếu dependency trong môi trường |
| `npm run build` | **NOT_RUN/BLOCKED** do chưa cài được dependencies |
| Browser/API/SQL E2E | **NOT_RUN** |

**Quan trọng:** UI có form thao tác dự kiến (bản nháp validation) không đồng nghĩa đã lưu database. 11 mapping ghi/khóa mặc định ở backend không thể dùng để chứng minh frontend CRUD hoàn tất.

## Người dùng chạy trên Windows 11

`cd frontend` rồi lần lượt `npm.cmd ci`, `npm.cmd test`, `npm.cmd run build`, `npm.cmd run dev`. Sau đó đăng nhập, kiểm tra Admin + Customer và test dữ liệu thật theo `CODE0077_SPRINT1_3_INTEGRATION_AUDIT.md`.
