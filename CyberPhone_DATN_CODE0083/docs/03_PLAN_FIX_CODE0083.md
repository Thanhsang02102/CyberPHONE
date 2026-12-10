# 03 · Kế hoạch sửa CyberPhone | CODE0084–CODE0090

[Danh sách lỗi](02_LOI_CODE0083.md) · [Prompt khởi động](04_CHAY_TIEP_CODE0083.md)

CODE0083 là mốc gốc. Bảy mã sau là phiên bản dự kiến, chưa triển khai. Mỗi đợt một mã. Không đổi tên package, database, biến môi trường hoặc thay hàng loạt chuỗi CODE0083. Không gộp với nhánh refactor CODE0083.5.

| Đợt | Phiên bản | Phạm vi | Trạng thái |
|---|---|---|---|
| 1 | CODE0084 | Nền tảng DEV và AuditLog | Chưa bắt đầu |
| 2 | CODE0085 | Kho, phân trang và IMEI | Chưa bắt đầu |
| 3 | CODE0086 | Staff và dữ liệu đơn hàng | Chưa bắt đầu |
| 4 | CODE0087 | Thực thu COD và đối soát QR | Chưa bắt đầu |
| 5 | CODE0088 | Rà soát giao diện và thông báo | Chưa bắt đầu |
| 6 | CODE0089 | Kiểm thử hồi quy tự động | Chưa bắt đầu |
| 7 | CODE0090 | Nghiệm thu E2E và bàn giao | Chưa bắt đầu |

Lưu mốc trước khi sửa, xem thay đổi của thành viên khác, chỉ chỉnh tệp liên quan. Viết test hồi quy ngay khi sửa từng lỗi. Đợt 6 kiểm tra chéo. Đợt 7 nghiệm thu. Nếu thiếu môi trường, ghi Bị chặn kèm lệnh và nguyên nhân, làm tiếp phần độc lập trong đợt. Không tuyên bố hoàn tất khi thiếu kiểm chứng bắt buộc.

## Đợt 1 · CODE0084 · Nền tảng DEV và AuditLog

**Phạm vi** — L07. Bắt đầu từ Claude_Fixed_2.

**Công việc** — Đối chiếu DDL với DB đang dùng, cấu hình Hibernate và cơ chế cấp ID của dự án. Xác minh profile khi chạy launcher. Ghi bảng cờ theo use case, tách cấu hình DEV khỏi mặc định. Nếu cần sequence, chuẩn bị migration tương thích DB đã có dữ liệu và hướng dẫn khôi phục riêng. Sửa cả hai nơi ghi log.

**Điều kiện nghiệm thu** — Kiểm Save/flush thành công, đúng actor, action, target, ID duy nhất, rollback khi lỗi. Chạy song song hai đơn khác nhau. Nếu chưa có SQL, giữ trạng thái chờ xác minh ghi DB.

**Khi gặp lỗi** — Không reset DB. Nếu migration lỗi, dừng ghi, giữ dữ liệu và quay lại phiên bản ứng dụng tương thích.

**Bàn giao** — Ghi vào docs/00_Nhat_ky_ban_giao_Buoc_4.md dưới mục CODE0084. Kèm danh sách file, log, ID lỗi, kết quả và điểm dừng.

## Đợt 2 · CODE0085 · Kho, phân trang và IMEI

**Phạm vi** — L01, L02, L03. Dùng kết quả đã xác minh của CODE0084.

**Công việc** — Lập mẫu phản hồi inventory, suppliers, receipts, devices và movements. Chuẩn hóa tại adapter, phân biệt trang kho bắt đầu từ 1 và API Spring bắt đầu từ 0 theo controller. Bổ sung SKU, xử lý trang sau, lỗi quyền và dữ liệu rỗng.

**Điều kiện nghiệm thu** — UC26 và TC-INV-01 hiển thị 10/2/8. Mở đủ tab không lỗi filter/reduce. Thiết bị trang 2 tìm được. Kiểm thiếu quyền trả lỗi rõ. Chưa kết luận TC-WH-03 HTTP từ unit.

**Khi gặp lỗi** — Giữ adapter cũ cho endpoint chưa chuyển. Hoàn tác adapter và view cùng nhau.

**Bàn giao** — Ghi vào docs/00_Nhat_ky_ban_giao_Buoc_4.md dưới mục CODE0085. Kèm danh sách file, log, ID lỗi, kết quả và điểm dừng.

## Đợt 3 · CODE0086 · Staff và dữ liệu đơn hàng

**Phạm vi** — L04, L05, L06, L13, L14, L15. Dùng kết quả đã xác minh của CODE0085.

**Công việc** — Dựa trên schema thiết bị đợt 2. Bổ sung method và loại sản phẩm vào DTO, cập nhật constructor, mapper và fixture. Giữ ID dòng, tách bộ lọc. Đồng bộ Summary, Detail, phí giao hàng và cờ thao tác khách hàng. Chuyển dữ liệu cờ sang đợt 4.

**Điều kiện nghiệm thu** — Kiểm TC-UI-STAFF-01 và TC-WH-05. Chạy ma trận PICKUP/DELIVERY × điện thoại/phụ kiện/hỗn hợp. So sánh giá giữa lịch sử, chi tiết và Staff. Không trừ kho hai lần.

**Khi gặp lỗi** — Hoàn tác đồng bộ DTO, adapter và view. Không tự đảo giao dịch tồn kho đã commit.

**Bàn giao** — Ghi vào docs/00_Nhat_ky_ban_giao_Buoc_4.md dưới mục CODE0086. Kèm danh sách file, log, ID lỗi, kết quả và điểm dừng.

## Đợt 4 · CODE0087 · Thực thu COD và đối soát QR

**Phạm vi** — L08, L09, L10, L11, L12. Dùng kết quả đã xác minh của CODE0086.

**Công việc** — Dựa trên AuditLog và Staff. Chốt nghiệp vụ thu COD, trạng thái hợp lệ, hợp đồng gọi lại, QR tĩnh hay theo đơn và vai trò được phép. Khóa đơn trước khi kiểm tra trạng thái. Nối ảnh, nút báo chuyển và queue theo SRS. Giữ xác thực, quyền và CSRF.

**Điều kiện nghiệm thu** — Kiểm TC-ORD-02, TC-ORD-03, TC-CHK-04, TC-PAY-01, TC-UI-QR-01 và ca bổ sung. Thử hủy tranh chấp với xác nhận, gọi lặp, sai tham chiếu, sai quyền. Đối chiếu SalesOrder, PaymentTransaction, AuditLog và tồn kho.

**Khi gặp lỗi** — Tắt cờ ghi liên quan trên DEV khi có sai lệch. Giữ bằng chứng, không xóa giao dịch để chạy lại.

**Bàn giao** — Ghi vào docs/00_Nhat_ky_ban_giao_Buoc_4.md dưới mục CODE0087. Kèm danh sách file, log, ID lỗi, kết quả và điểm dừng.

## Đợt 5 · CODE0088 · Rà soát giao diện và thông báo

**Phạm vi** — L01–L06, L08, L11–L15. Dùng kết quả đã xác minh của CODE0087.

**Công việc** — Kiểm lại các sửa đổi đợt 2–4 trên màn hình thật. Rà trạng thái tải, trống, 403, 409, 503, nút bị khóa khi đang gửi và sau timeout. Kiểm bộ lọc trên 50 đơn, số tiền và QR demo. Đợt này chỉ xử lý phần hiển thị còn tồn tại.

**Điều kiện nghiệm thu** — Chụp trước/sau tại cùng mã đơn. Đổi vai trò khách, Staff, kho và quản lý. Kiểm trên màn hình 1440px. Không có thao tác sai quyền, tiền thiếu không bị biến thành 0.

**Khi gặp lỗi** — Hoàn tác thay đổi view độc lập, giữ kiểm soát tại server.

**Bàn giao** — Ghi vào docs/00_Nhat_ky_ban_giao_Buoc_4.md dưới mục CODE0088. Kèm danh sách file, log, ID lỗi, kết quả và điểm dừng.

## Đợt 6 · CODE0089 · Kiểm thử hồi quy tự động

**Phạm vi** — L01–L15. Dùng kết quả đã xác minh của CODE0088.

**Công việc** — Tập hợp test đã thêm mỗi đợt. Viết fixture đúng Envelope, rows, content và DTO. Kiểm cả dữ liệu thiếu/sai, hai yêu cầu đồng thời, rollback, đăng ký 201 rồi login và retry checkout cùng khóa. Tách unit, mock HTTP và tích hợp SQL.

**Điều kiện nghiệm thu** — Chạy Maven, build Vite, kiểm API và script Python. So kết quả với mốc 272, giải thích số tăng giảm và skipped. Gắn từng L01–L15 với test hoặc kịch bản thủ công. Không sửa kỳ vọng chỉ để xanh.

**Khi gặp lỗi** — Nếu có hồi quy, xác định thay đổi gây lỗi và trả về đợt tương ứng. Giữ log thất bại.

**Bàn giao** — Ghi vào docs/00_Nhat_ky_ban_giao_Buoc_4.md dưới mục CODE0089. Kèm danh sách file, log, ID lỗi, kết quả và điểm dừng.

## Đợt 7 · CODE0090 · Nghiệm thu E2E và bàn giao

**Phạm vi** — L01–L15 và 41 TC. Dùng kết quả đã xác minh của CODE0089.

**Công việc** — Chạy trên SQL Server DEV/TEST thật. Thực hiện đăng ký, giỏ, checkout, COD, QR, gán IMEI, giao hàng, nhận tại quầy, hủy và đối chiếu kho. Chạy lại 41 TC theo Excel kể cả ca cũ. Ghi kết quả riêng từng lần.

**Điều kiện nghiệm thu** — Có ảnh UI, request/response và SQL cùng mã đơn cho các luồng chính. Đối chiếu 41 TC với 16 dòng trích và TC-UAT-01. Chỉ chốt hồ sơ khi có đủ bằng chứng theo phạm vi. Cập nhật nhật ký và checksum cuối.

**Khi gặp lỗi** — Giữ bản trước, báo cáo ca chưa đạt hoặc bị chặn. Không thay thế hồ sơ nộp nếu chưa được giao.

**Bàn giao** — Ghi vào docs/00_Nhat_ky_ban_giao_Buoc_4.md dưới mục CODE0090. Kèm danh sách file, log, ID lỗi, kết quả và điểm dừng.

## Lệnh tham khảo tại gốc dự án trong PowerShell

    mvn -f backend/pom.xml clean test
    npm --prefix frontend ci
    npm --prefix frontend run build
    node tests/audit_api_contracts.mjs
    python tests/verify_namespace.py
    python tests/verify_setup_contract.py
    python tests/verify_database_config.py
    python tests/verify_package.py

npm ci cài lại node_modules theo lockfile. Chỉ chạy khi cần chuẩn bị thư viện. Kiểm tra hash lệch trước khi cập nhật manifest, không băm tệp bí mật. Chạy backend và frontend ở hai terminal riêng sau khi kiểm tra DB, profile và cờ.

    .\backend\run-backend.ps1

    npm --prefix frontend run dev

## Mẫu ghi nhận từng lần

| Phiên bản | ID lỗi/TC | Môi trường, ngày giờ | Lệnh hoặc bước | Kỳ vọng | Thực tế | Trạng thái | Bằng chứng |
|---|---|---|---|---|---|---|---|
| | | | | | | | |

Phân biệt Đạt, Không đạt, Bị chặn và Chưa chạy. Ghi cấp kiểm thử. Che token, cookie, khóa, mật khẩu và thông tin cá nhân. Dùng dữ liệu demo, không chuyển tiền thật.