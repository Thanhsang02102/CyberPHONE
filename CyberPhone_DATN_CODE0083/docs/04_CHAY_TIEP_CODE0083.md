# 04 · Prompt tiếp tục CyberPhone

Sao chép phần bên dưới vào phiên code mới tại thư mục gốc dự án. Prompt mặc định chỉ giao đợt 1.

---

Hãy thực hiện trực tiếp ĐỢT 1 — CODE0084 của CyberPhone Nhóm 2 trên bản CODE0083 Claude_Fixed_2. Dừng sau đợt 1.

1. Xác nhận thư mục có backend/pom.xml, frontend và database/sqlserver. Đọc CLAUDE.md, docs/00_DOC_TRUOC_CODE0083.md, mục L07 và cấu hình trong docs/02_LOI_CODE0083.md, đợt 1 trong docs/03_PLAN_FIX_CODE0083.md. Đọc docs/01_KET_QUA_CODE0083.md khi cần so kết quả. Kiểm tra nhật ký mới nhất để tránh làm lại việc đã xong.
2. Kiểm tra git status nếu có Git. Bảo toàn sửa đổi của nhóm. Ghi mốc trước sửa. Không push, không reset DB, không thay cấu trúc thư mục, không sửa báo cáo Word/Excel/PDF. Không đọc ra hoặc ghi vào log mật khẩu, khóa RSA và token.
3. Xác minh L07 trong AuditLog.java, AuditLogRepository, IdSequence, StaffOrderConfirmServiceImpl, PaymentReconciliationServiceImpl và DDL AuditLog. Tìm cơ chế cấp ID hiện hữu kể cả cấu hình JPA. Nếu đã có, chứng minh bằng test. Nếu thiếu, sửa tại cả hai luồng bằng cách cấp ID an toàn khi ghi đồng thời. Giữ actor, target, trạng thái cũ/mới và tính nguyên tử. Nếu cần migration, chuẩn bị script riêng có kiểm tra chạy lại, dữ liệu đã tồn tại và hướng dẫn rollback. Không tự chạy migration trên CSDL dùng chung.
4. Kiểm tra đường chạy backend/run-backend.ps1 → scripts/start-backend.ps1 → backend/tools/run_backend_validation.ps1 và các file application*.properties. Xác định profile thực sự được dùng. Lập bảng cờ checkout, xác nhận đơn, fulfillment, kho, báo chuyển khoản, đối soát và đánh giá. Chỉ cấu hình cần thiết cho DEV/TEST tách biệt. Giữ mặc định an toàn, quyền và CSRF. Không bật toàn bộ cờ để né 503.
5. Thêm test cho ID log, actor, không ghi log thành công khi bị từ chối. Chạy mvn -f backend/pom.xml clean test. Nếu có SQL Server TEST biệt lập và quyền phù hợp, xác minh commit, rollback và hai giao dịch đồng thời. Không dùng dữ liệu thật. Nếu bị chặn, ghi rõ công cụ thiếu, lệnh, lỗi và bước chạy lại Windows. Không dùng kết quả 272 test cũ thay cho lần chạy mới.
6. Ghi mục CODE0084 vào docs/00_Nhat_ky_ban_giao_Buoc_4.md, cập nhật trạng thái ở 00_DOC_TRUOC, 02_LOI và 03_PLAN_FIX. Giữ lịch sử, ghi tệp đã sửa, bằng chứng, phần chưa đạt và nguyên nhân. Kiểm tra lại manifest theo quy ước dự án, không thêm tệp bí mật. Trả lời tiếng Việt, nêu kết quả từng lệnh, số test và hướng dẫn chạy lại. Kết thúc bằng prompt cho CODE0085 nếu đủ điều kiện, nếu chưa thì ghi prompt tiếp tục CODE0084. Không tự chuyển sang đợt 2.

---

## Mẫu dùng cho các đợt sau

Thực hiện duy nhất đợt [số] phiên bản [CODE] theo docs/03_PLAN_FIX_CODE0083.md. Đọc mục tương ứng trong docs/02_LOI_CODE0083.md và nhật ký phiên gần nhất. Xác minh điều kiện đầu vào, sửa đúng phạm vi, chạy kiểm thử, ghi kết quả thật và cập nhật nhật ký. Bảo toàn thay đổi của nhóm, không push hoặc reset dữ liệu. Dừng sau đợt đã giao và bàn giao prompt kế tiếp.