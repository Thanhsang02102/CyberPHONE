# CODE0079 — Rà soát Sprint 1–3: backend, SQL Server, frontend

**21/11/2026 · T1 CyberPhone V3.6 · Đồ án tốt nghiệp cao đẳng**

## Phạm vi và nguyên tắc

- Baseline thực: **CODE0078**, không bắt đầu lại dự án. Đã mở mã Java, SQL DEV/TEST, Vue3/Vite, MasterPrompt v2.0 và lịch sử QA; không dùng ví dụ giả để khẳng định build runtime.
- Ưu tiên: chạy được local; sửa lỗi có căn cứ; giữ nguyên kiến trúc Spring Boot 3.5.x/JDK21, SQL Server, Vue3/Vite, `cyberphone.com`, `restController`; giữ Gate G3/G4/UAT của nhóm.
- **Không có Maven executable, không có SQL Server/sqlcmd/docker, không tải được registry do mạng DNS bị chặn** tại môi trường kiểm tra. `npm ci --offline` thiếu `vue-router-4.6.4.tgz`. Vì vậy không có Maven, Hibernate validate/JPA transaction, Vite build hay HTTP E2E thành công.

## Kết quả quan sát được

| Khu vực | Kết quả CODE0079 | Giới hạn |
|---|---|---|
| Backend REST mapping | 30/30 Sprint2; 25/25 Sprint3; +1 GET CSRF, không mapping trùng | SOURCE_ONLY; chưa xác nhận Spring MVC runtime |
| Security matcher | 54 URI/method entries; 56 route nguồn; 2 PUT/DELETE cart bị chặn có chủ đích, denyAll fallback và CSRF cấu hình | SOURCE_ONLY; không chứng minh JWT/session/CSRF thực chạy |
| JPA Entity ↔ SQL | 28/28 Entity–bảng; 328 cột type/nullability khớp; 60 FK; 18 sequence DEV/TEST; 14 sequence gọi bằng S2IdSequence + 4 @SequenceGenerator | STATIC ONLY; chưa chạy SQL Server, schema validate, migration, concurrency |
| Backend Java21 | Toàn bộ `src/main/java` compile với test-only Spring/JPA stubs | Không phải Maven compile, không kiểm tra Hibernate/JDBC thật |
| CODE0078 fake JPA | 41/41 PASS | Fake EntityManager; không kiểm chứng rollback/DB |
| Frontend Node | 108/108 PASS (tăng 2 route parity tests) | Node unit/source only, không phải Vite build/trình duyệt |
| Frontend mutation | 5/5 lỗi giả lập được phát hiện | Mutant chạy trên copy cô lập, không kiểm chứng UI browser |
| Static namespace/config/source | PASS sau sửa kỳ vọng số file cũ; SQL flags mặc định false | Không thay thế integration test |
| `mvn clean test` và `mvn package` | BLOCKED: `mvn: command not found` | Chưa có chứng cứ chạy Spring thực |
| `npm ci --offline` / Vite | BLOCKED: thiếu `vue-router` cache; Vite NOT_RUN | Cần npm registry ở máy người dùng |
| SQL migration/JPA startup/E2E | NOT_RUN | Cần TEST instance, giữ backup và log |

## Các lỗi/gap được xác nhận và đã xử lý

1. **FE-079-01 — MEDIUM:** `sprint3Contract.js` vẫn ghi toàn bộ #31–55 `NO_CONTROLLER` theo CODE0070, trong khi CODE0078 thực tế có source mappings. Chuyển thành `SOURCE_CANDIDATE`, bổ sung `sourceMapped=25`, `httpVerified=0`; **không mở generic S3 client**, toàn bộ pending contract và write gates vẫn giữ nguyên. Cập nhật UI để không hiển thị sai source readiness.
2. **FE-079-02 — MEDIUM:** router Vue chỉ cho ADMIN/MANAGER vào `/management/orders`/`pos`/`warehouse`/`inventory`, mâu thuẫn với các Controller backend cho SALES hoặc WAREHOUSE. Cho SALES vào orders/POS, WAREHOUSE vào receipt/inventory; ADMIN/MANAGER như cũ; CUSTOMER vẫn bị chặn. Sửa menu tab theo vai trò, thêm test role parity và unauthorized.
3. **QA-079-03 — MEDIUM:** `tests/verify_namespace.py` dùng số file cứng 202/67 từ bản cũ, gây false FAIL dù package/import đúng. Giữ kiểm tra package/import và sự tồn tại của hai cây source, bỏ số file cố định; số file được báo cáo như số đo, không phải điều kiện nghiệp vụ.
4. **QA-079-04 — MEDIUM:** `tests/audit_api_contracts.mjs` còn đòi 8 route Sprint2, 0 route Sprint3, 8 controllers — đã lỗi thời. Viết lại source mapping: có xét `@RequestMapping` class và `@GetMapping` không tham số; kiểm tra 30+25 route, GET CSRF riêng, security matcher + 2 cart deny-all. Không sửa bằng chứng QA cũ trong `tests/evidence`.
5. **QA-079-05 — LOW/MEDIUM:** `tests/smoke_backend.py` dự kiến GET `/api/v1/admin/users` không token trả `403`; khi request đến `S2RequestAccess`, Bearer thiếu được định nghĩa `401`. Sửa expected thành `401`; **chưa chạy HTTP smoke** nên chỉ là kết luận theo Controller/gate source.
6. **OPS-079-06:** Bổ sung SQL/Entity static analyzer `tests/code0079/verify_sql_entity_contract.py`, static flag gate `tests/code0079/verify_release_gates.py`, và script nhóm `scripts/code0079-verify-windows.ps1` + checklist chạy thật. Script không tự động đổi DB / bật flag.

## Các khoảng trống lớn chưa thể gọi là DONE

- **Backend Sprint 2**: hai cart mutation APIs vẫn `denyAll` theo thiết kế cũ, nên không thể tuyên bố đủ hành vi giỏ hàng ghi dữ liệu. Không tự mở khi chưa kiểm chứng transaction/CSRF/RBAC.
- **Backend Sprint 3**: 25/25 mapping source không đồng nghĩa runtime; 5 writer CODE0078 và các writer CODE0075 vẫn OFF. Các luồng POS/receipt/assign/void cần SQL Server thật (rollback/replay/concurrency) và review nhóm trước khi bật trên TEST.
- **Frontend**: 14 endpoint có client allowlist; frontend của 5 tác vụ mới hiện chỉ là bản nháp/hiển thị, không có form giao dịch thật. Điều này nhất quán với feature flags OFF nhưng **chưa phải chức năng đầy đủ end-to-end**.
- **Database**: mới so type/nullable và tên cấu trúc ở file DDL; SQL execution, exact CHECK/INDEX behavior, schema validate, sequence collision, deadlock/rollback không thể chứng minh tại đây.
- **G3/G4/PR review/UAT**: PENDING theo quyết định nhóm; Trí phải review mọi PR, PR Trí viết cần reviewer độc lập.

## Quyết định

- CODE0079 = **SOURCE AUDIT & FRONTEND/QA CORRECTIONS COMPLETED; RUNTIME INTEGRATION BLOCKED**.
- **NO-GO** bật các chức năng ghi mặc định hoặc tuyên bố Sprint 1–3 hoàn tất chạy thật.
- Bước tiếp: nhóm chạy `docs/CODE0079_WINDOWS_RUNTIME_CHECKLIST.md`; gửi lại **log đã xóa secrets** để CODE0080 sửa lỗi runtime, sau đó test giao dịch SQL Server/HTTP E2E. Ưu tiên hai cart writes đang deny-all và phần 5 tác vụ G3 frontend nếu nghiệp vụ được phê duyệt.
