# CODE0072 — BACKEND SPRINT 2 / TECHNICAL STATUS (21/11/2026)

**Đầu vào:** `CyberPhone_DATN_LOCALDEV_V15.zip` sau CODE0071; nguồn Java `cyberphone.com`, SQL `Cyberphone_DATN`. **Chỉ triển khai CODE0072**, chưa thực hiện CODE0073–0076.

**Mục tiêu:** 30 API Sprint 2, gồm Auth, RBAC, Catalog Management, Profile và Cart; áp dụng mức độ vừa phải cho đồ án cao đẳng, bảo toàn security/transaction/ownership. Căn cứ MasterPrompt v2.0 trong `reference/` (TDD, governance, test evidence, handoff, không PASS giả).

## Kết quả thực tế

- **30/30 HTTP REST method/path có mapping trong SOURCE**; trong đó 22 mapping mới, 8 mapping đã tồn tại.
- **26 mapping candidate có thể đi đến controller** khi cấu hình/auth/CSRF hợp lệ; **2 Cart PUT/DELETE tiếp tục DENY theo gate kế thừa**; 2 API reset chỉ vận hành khi đã cấu hình SMTP.
- Không coi mapping hoặc `javac` với shim là Maven build hay SQL integration.
- **14 Java main mới** và các class entity/repository/config cần chỉnh sửa. Test JUnit bổ sung cho JWT signing sử dụng Nimbus thật (COMPILE_ONLY ở môi trường hiện tại).
- Không thêm REST API Sprint 3, không đổi package/namespace, không mở Warehouse atomic writer.

## Nghiệp vụ triển khai

1. **Auth:** Register tạo AppUser, Customer, CUSTOMER role; BCrypt; Login phát hành access JWT RSA RS256 và refresh JWT HttpOnly cookie, ghi SHA-256 refresh token trong AuthSession; Refresh rotation/strict replay, Logout thu hồi phiên; Forgot tạo reset token một lần và gửi SMTP nếu cấu hình, Reset thay mật khẩu và revoke phiên. Hai API reset cần SMTP/Frontend.
2. **RBAC:** 5 API role/user/status/role-assignment; chỉ ADMIN; kiểm tra JWT + AuthSession + Role hiện hành; tăng roleVersion khi thay đổi status/role; không cho admin tự vô hiệu hóa hoặc tự đổi quyền.
3. **Catalog Management:** 10 API Category/Product/Variant/Attributes/ProductImage; DTO allowlist, kiểm tra ID và SKU ownership, validate giá và URL, transaction và sequence ID.
4. **Profile:** PATCH `/me` bằng userId xác thực từ JWT; không cho caller chọn user khác.
5. **Cart:** Giữ nguyên đọc giỏ hàng; PUT/DELETE đã có source nhưng vẫn DENY để giữ quyết định an toàn trước đó.

## Kiểm thử và giới hạn

| Test | Kết quả | Bằng chứng |
|---|---|---|
| API30 method/path source audit | 30/30 MAPPED | `tests/code0072/verify_sprint2.py` |
| Source / security / SQL guards | 22/22 PASS | raw log trong `CODE0072_HANDOFF/QA_RAW_LOGS` |
| Direct JVM security boundary (framework stubs) | 15/15 PASS | `S2SecurityBoundaryProbe.java`, raw JVM log |
| Direct JVM catalog validation (fake JPA repositories) | 22/22 PASS | `S2CatalogBoundaryProbe.java`, raw JVM log |
| Static mutation tests | 4/4 DETECTED | `mutation_results.json` |
| Java 21 compile (test-only Spring/JPA/Nimbus shims) | PASS; 216 main | `javac.log` — NOT real Maven |
| JUnit JWT/Nimbus real integration test | COMPILE_ONLY | `S2TokenIssuerRealNimbusTest.java` |
| Frontend regression Node | 85/85 PASS | `frontend_node.log` |
| Frontend source guard | PASS | `frontend_guard.log` |
| Maven build/test with real dependencies | NOT_RUN/BLOCKED | No Maven/remote dependency registry in this runtime |
| Spring ApplicationContext/SQL Server/HTTP E2E | NOT_RUN | Requires group Windows 11 + SQL Server |

## Governance, SECURITY, DEV SQL

- Warehouse G3 `PENDING_NOT_APPROVED`; G4 `NO-GO`; 8 OPS `OPEN`; team review and Sprint 6 UAT `PENDING`. **Không tự chuyển về GO.**
- CSRF: sử dụng CookieCsrfTokenRepository và header `X-XSRF-TOKEN`. Các controller ADMIN/MANAGEMENT tự gọi AccessRequestGate + current RBAC. `anyRequest().denyAll()` vẫn có hiệu lực.
- DEV/TEST SQL mới: 7 sequence IDs và role codes CUSTOMER/ADMIN/MANAGER/SALES/WAREHOUSE, **không seed sẵn username/password admin**.
- Nếu DB DEV đã tạo: chạy `04_CODE0072_SPRINT2_SEQUENCE_MIGRATION_DEV.sql` **không xóa DB**, sau khi sao lưu. Tránh chạy lại `00_SETUP_ALL_DEV.sql` như migration.
- Local admin bootstrap chỉ bật thủ công qua `backend/bootstrap-local-admin.ps1`, từ chối nếu đã có ADMIN; không dùng trên production.
- Password reset mail chưa được kiểm tra với SMTP. Không có bằng chứng private RSA / password / SQL connection thực ở môi trường này.
- Trạng thái tổng: **Backend Sprint 2 chưa DONE theo integration/UAT**, dù danh mục API đã được điền mapping và có nhiều phần nghiệp vụ candidate.

## Tồn đọng ưu tiên và CODE0073

- Chạy `mvn clean test` trên Windows 11 có Maven và dependencies thật; sửa mọi lỗi Maven/JUnit trước khi tuyên bố compile/test thực.
- Chạy SQL migration, kiểm tra schema/sequence, đăng ký/đăng nhập, RBAC, Catalog CRUD bằng SQL Server DEV/TEST. Kiểm tra thực CSRF, refresh rotation/replay, optimistic locking, entity graph.
- Kiểm tra SMTP/reset và các case lỗi unique key/FK; map HTTP 400/401/403/404/409; bảo đảm không leak secret.
- **CODE0073**: hoàn thiện frontend Sprint 2, Vite same-origin proxy, Auth/CSRF/session memory, form catalog/admin và kết nối 30 API (phân loại DENY/SMTP).
- **CODE0074–0075**: backend Sprint 3. **CODE0076**: tích hợp và kiểm toán Sprint 1–3.
- Reviewer: Trí là reviewer bắt buộc của các PR; nếu Trí là tác giả phải có reviewer độc lập. Nhóm thực hiện review và UAT sau Sprint 6, AI không tự approve.
