# CyberPhone • Nhóm 2 | 09/12/2026

**Tiếp tục từ Claude_Fixed_2.** Maven đã biên dịch được backend và chạy đạt 272 test trên Windows lúc 17:42:09 GMT+7. Chưa có log khởi động Spring kết nối SQL Server trong bộ bằng chứng này. Ưu tiên xác minh AuditLog và Staff trước khi demo COD/QR.

Đọc [kết quả từng TC](01_KET_QUA_CODE0083.md), rồi [15 vấn đề](02_LOI_CODE0083.md), [7 đợt sửa](03_PLAN_FIX_CODE0083.md) và [prompt bắt đầu](04_CHAY_TIEP_CODE0083.md). Tra cứu [kiến trúc](CLAUDE_PROJECT_MAP.md) và [nhật ký Bước 4](00_Nhat_ky_ban_giao_Buoc_4.md). Log Maven mới thay thế các ghi chú cũ nói test Java chưa chạy.

## Lịch sử sửa mã của Claude

Bản Claude_Fixed sửa khóa checkout thành 32 ký tự hex hoa, giữ khóa khi thử lại. Đăng ký nhanh gửi đủ trường rồi gọi login. Staff tách trạng thái đơn, thanh toán và giao nhận. Backend bổ sung dòng hàng, ghi nhận người xác nhận COD, API thông tin QR và xác nhận thực thu thủ công. Có thêm test kho và đánh giá. Các luồng này còn cần nghiệm thu E2E.

Lúc 15:06, lần chạy Windows dừng ở 5 lỗi biên dịch. So sánh hai cây backend/src cho thấy Fixed_2 thay đổi đúng bốn tệp sau. frontend/src giữ nguyên giữa hai bản.

| Tệp dưới backend/src | Thay đổi |
|---|---|
| main/java/cyberphone/com/ops/entity/AuditLog.java | Thêm AuditLog.create(), giữ constructor protected. |
| main/java/cyberphone/com/order/service/impl/PaymentReconciliationServiceImpl.java | Import PaymentTransactionRepository từ payment.repository và dùng AuditLog.create(). Khắc phục ba lỗi thiếu kiểu và một lỗi truy cập. |
| main/java/cyberphone/com/order/service/impl/StaffOrderConfirmServiceImpl.java | Dùng AuditLog.create() khi xác nhận đơn, khắc phục lỗi truy cập còn lại. |
| test/java/cyberphone/com/warehouse/service/WarehouseInventoryMetadataFailClosedTest.java | Bổ sung import kiểu dòng, cho phép kế thừa CountingSource và trả Page đúng kiểu cho từng nguồn. |

## ChatGPT thực hiện trong phiên bàn giao

- So sánh hai bản nguồn, đọc hai văn bản đính kèm, cộng lại 77 XML Surefire và đối chiếu từng trạng thái Bảng 8.1 với Excel. Không chạy lại Maven, Spring hay SQL Server.
- Tạo ba tài liệu 00–02, trích kết quả từng lớp từ XML. Không sửa Java, Vue, SQL, Word hoặc Excel. Hồ sơ đi kèm là Bước 4 trong ZIP, chưa đối chiếu bản chỉnh ngoài ZIP.
- Gói nguồn chia sẻ dựng theo danh sách phân phối, bỏ config/backend.local.env, bản sao cấu hình, khóa riêng, target, node_modules và dist. Tạo lại CHECKSUMS_SHA256.txt vì bản nhận vào lệch Word, Excel và nhật ký. Gói tài liệu rời chỉ thêm ba tệp. Nếu ghép vào cây khác, cập nhật checksum riêng cho cây đó.
- ZIP gốc chứa bí mật. Không đưa ZIP gốc lên Git. Nếu đã chia sẻ ngoài phạm vi tin cậy, đổi mật khẩu SQL và thay cặp khóa RSA liên quan.

Phiên kế tiếp hãy ghi ngày, phiên bản, môi trường, lệnh, mã TC, kỳ vọng, thực tế, trạng thái và đường dẫn minh chứng đã che bí mật. Giữ lịch sử theo ngày. Chỉ đồng bộ Word, Excel và PDF khi có bằng chứng đúng cấp kiểm thử.

## Cập nhật kế hoạch

02_LOI thay cho 02_CHAY_TIEP. CODE0084–CODE0090 mới là kế hoạch. Chưa sửa mã. Bắt đầu từ 04_CHAY_TIEP. Khi ghép vào dự án, chuyển bản 02 cũ ra ngoài và cập nhật checksum sau khi rà soát thay đổi.
