# Kiểm thử CODE0083 | 09/12/2026

Nguồn gồm Pasted text.txt (Windows, mvn clean test, 04 phút 29 giây), XML Surefire trong ZIP và hồ sơ Bước 4. Pasted text (2).txt là diễn biến làm việc của Claude.

**BUILD SUCCESS** • 294 tệp main và 77 tệp test, release 21. Tổng 272 test, 0 thất bại, 0 lỗi, 0 bỏ qua. Excel quản lý 41 kịch bản nghiệp vụ, gồm 2 đạt cấp unit và 39 chưa chạy. Word trích 16 ca, khớp 16/16 trạng thái.

- TC-REV-01 có 2 test create/update trả ngoại lệ 503 khi cờ tắt. Chưa đo HTTP qua xác thực và CSRF.
- TC-WH-03 có 5 test mới và 4 test metadata cũ. Phân biệt thiếu metadata nguồn với bỏ page/size trên HTTP vì controller có mặc định. Hai test movement riêng không thay cho ca này.
- TC-UAT-01 vẫn chưa chạy. Không suy diễn kết quả tạo đơn, giỏ trống hoặc PENDING/UNPAID từ Maven.

| Mã | Tình huống Excel | Trạng thái Excel | Bảng 8.1 |
|---|---|---|---|
| TC-AUTH-00 | Đăng ký tài khoản hợp lệ | Chưa chạy | Ngoài bảng trích |
| TC-AUTH-01 | Đăng nhập đúng mật khẩu | Chưa chạy | Khớp |
| TC-AUTH-02 | Refresh token cũ bị dùng lại (phát lại) | Chưa chạy | Khớp |
| TC-AUTH-03 | Đặt lại mật khẩu bằng token hợp lệ | Chưa chạy | Ngoài bảng trích |
| TC-PROF-01 | Cập nhật hồ sơ chính chủ | Chưa chạy | Ngoài bảng trích |
| TC-CAT-01 | Danh sách sản phẩm chỉ trả ACTIVE | Chưa chạy | Ngoài bảng trích |
| TC-CART-01 | Thêm SKU vào giỏ và giữ qua đăng nhập lại | Chưa chạy | Khớp |
| TC-CART-02 | PUT giỏ thiếu CSRF header | Chưa chạy | Khớp |
| TC-CHK-01 | Gửi trùng checkout cùng khóa idempotency | Chưa chạy | Khớp |
| TC-CHK-02 | Checkout khi cờ ghi tắt (mặc định) | Chưa chạy | Khớp |
| TC-CHK-03 | Thiếu tồn khi checkout | Chưa chạy | Khớp |
| TC-ORD-01 | Khách xem đơn của người khác bằng cách đổi ID | Chưa chạy | Ngoài bảng trích |
| TC-ORD-02 | Xác nhận đơn COD | Chưa chạy | Ngoài bảng trích |
| TC-RBAC-01 | CUSTOMER gọi /admin/users | Chưa chạy | Khớp |
| TC-RBAC-02 | ADMIN tự thu hồi PERMISSION_MANAGE | Chưa chạy | Khớp |
| TC-RBAC-03 | Phiên cũ hết hiệu lực sau khi đổi vai trò | Chưa chạy | Khớp |
| TC-USR-01 | Admin tự khóa/hạ quyền tài khoản mình | Chưa chạy | Ngoài bảng trích |
| TC-WH-01 | Xác nhận phiếu nhập hai lần | Chưa chạy | Khớp |
| TC-WH-02 | IMEI trùng khi gắn vào phiếu | Chưa chạy | Khớp |
| TC-WH-03 | Màn kho chỉ đọc fail-closed khi metadata thiếu | Pass (Unit test, lần mới 2026-12-09) | Khớp |
| TC-REV-01 | Endpoint đánh giá trả 503 khi cờ cộng đồng tắt | Pass (Unit test, lần mới 2026-12-09) | Khớp |
| TC-RET-01 | Yêu cầu trả hàng quá 14 ngày từ ngày nhận | Chưa chạy | Khớp |
| TC-DIS-01 | Mã giảm giá hết hạn không áp dụng | Chưa chạy | Ngoài bảng trích |
| TC-REP-01 | Dashboard KPI chỉ tính trên 50 đơn mới nhất | Chưa chạy | Ngoài bảng trích |
| TC-PAY-01 | Đọc lịch sử giao dịch thanh toán | Chưa chạy | Ngoài bảng trích |
| TC-UAT-01 | Hành trình mua end-to-end trên trình duyệt | Chưa chạy | Khớp |
| TC-WH-05 | Gán IMEI và bàn giao không giảm tồn hai lần | Chưa chạy | Ngoài bảng trích |
| TC-CUST-01 | Tra cứu khách hàng đúng quyền và cờ | Chưa chạy | Ngoài bảng trích |
| TC-INV-01 | Đọc tồn SKU và movement | Chưa chạy | Ngoài bảng trích |
| TC-UI-QR-01 | QR chưa cấu hình | Chưa chạy | Ngoài bảng trích |
| TC-WH-04 | Nhà cung cấp trùng mã | Chưa chạy | Ngoài bảng trích |
| TC-CHK-04 | QR hạn thanh toán ở backend | Chưa chạy | Ngoài bảng trích |
| TC-CAT-02 | Giá snapshot không đổi khi cập nhật SKU | Chưa chạy | Ngoài bảng trích |
| TC-CAT-03 | Slug danh mục trùng | Chưa chạy | Ngoài bảng trích |
| TC-ORD-03 | Quản lý xác nhận QR chưa PAID | Chưa chạy | Ngoài bảng trích |
| TC-ORD-05 | Hủy đơn đủ điều kiện | Chưa chạy | Ngoài bảng trích |
| TC-POS-01 | POS tiền mặt, chống tạo trùng | Chưa chạy | Ngoài bảng trích |
| TC-UI-KEY-01 | Kiểm hợp đồng checkout key | Chưa chạy | Ngoài bảng trích |
| TC-UI-REG-01 | Đăng ký nhanh checkout-account | Chưa chạy | Ngoài bảng trích |
| TC-RET-02 | Giao thất bại nhận lại hàng | Chưa chạy | Ngoài bảng trích |
| TC-UI-STAFF-01 | Ánh xạ status và action FE/BE | Chưa chạy | Ngoài bảng trích |

## Trích báo cáo Surefire theo lớp

| Lớp | Test | Fail | Error | Skip |
|---|---:|---:|---:|---:|
| cyberphone.com.RestControllerNamingContractTest | 1 | 0 | 0 | 0 |
| cyberphone.com.account.restController.MeProfileRestControllerTest | 4 | 0 | 0 | 0 |
| cyberphone.com.account.service.MeProfileServiceTest | 4 | 0 | 0 | 0 |
| cyberphone.com.account.service.RequestAccessPermissionTest | 2 | 0 | 0 | 0 |
| cyberphone.com.account.service.RolePermissionServiceTest | 2 | 0 | 0 | 0 |
| cyberphone.com.account.service.TokenIssuerRealNimbusTest | 2 | 0 | 0 | 0 |
| cyberphone.com.cart.repository.adapter.JpaCurrentCustomerRoleCheckerTest | 3 | 0 | 0 | 0 |
| cyberphone.com.cart.service.CartPutWireInputPolicyTest | 2 | 0 | 0 | 0 |
| cyberphone.com.cart.service.CartVariantIdPolicyTest | 2 | 0 | 0 | 0 |
| cyberphone.com.cart.service.SelfCartDeleteServiceContractTest | 6 | 0 | 0 | 0 |
| cyberphone.com.cart.service.SelfCartPutPreflightServiceTest | 3 | 0 | 0 | 0 |
| cyberphone.com.cart.service.SelfCartPutRequestPolicyTest | 3 | 0 | 0 | 0 |
| cyberphone.com.cart.service.SelfCartPutServiceContractTest | 4 | 0 | 0 | 0 |
| cyberphone.com.cart.service.SelfCartPutWireJsonDecoderTest | 5 | 0 | 0 | 0 |
| cyberphone.com.cart.service.SelfCartReadServiceContractTest | 5 | 0 | 0 | 0 |
| cyberphone.com.catalog.PublicProductDetailContractTest | 8 | 0 | 0 | 0 |
| cyberphone.com.catalog.PublicProductListContractTest | 7 | 0 | 0 | 0 |
| cyberphone.com.catalog.restController.PublicCategoryRestControllerTest | 3 | 0 | 0 | 0 |
| cyberphone.com.catalog.service.BoundedPublicProductPagerTest | 4 | 0 | 0 | 0 |
| cyberphone.com.catalog.service.PublicCategoryServiceTest | 5 | 0 | 0 | 0 |
| cyberphone.com.catalog.service.PublicVariantServiceTest | 4 | 0 | 0 | 0 |
| cyberphone.com.common.GlobalRestExceptionHandlerTest | 1 | 0 | 0 | 0 |
| cyberphone.com.config.CartDeleteSecurityBoundaryMockMvcTest | 2 | 0 | 0 | 0 |
| cyberphone.com.config.CartPutSecurityBoundaryMockMvcTest | 2 | 0 | 0 | 0 |
| cyberphone.com.config.HttpSecurityBoundaryMockMvcTest | 6 | 0 | 0 | 0 |
| cyberphone.com.discount.DiscountFormPolicyTest | 4 | 0 | 0 | 0 |
| cyberphone.com.discount.service.DiscountQuoteEvaluationPolicyTest | 2 | 0 | 0 | 0 |
| cyberphone.com.ops.BackendEnvironmentPreflightTest | 10 | 0 | 0 | 0 |
| cyberphone.com.order.CheckoutSqlServerDuplicateKeyPolicyTest | 1 | 0 | 0 | 0 |
| cyberphone.com.order.restController.CheckoutSubmitRestControllerTest | 2 | 0 | 0 | 0 |
| cyberphone.com.order.service.CheckoutAfterCommitObservationTest | 2 | 0 | 0 | 0 |
| cyberphone.com.order.service.CheckoutAopProxyGateTest | 1 | 0 | 0 | 0 |
| cyberphone.com.order.service.CheckoutCommitFailureRequiresRollbackEvidenceTest | 3 | 0 | 0 | 0 |
| cyberphone.com.order.service.CheckoutCommitOutcomeEvidencePolicyTest | 3 | 0 | 0 | 0 |
| cyberphone.com.order.service.CheckoutCommitTransportSignalPolicyTest | 2 | 0 | 0 | 0 |
| cyberphone.com.order.service.CheckoutJpaTransactionAffinityGateTest | 2 | 0 | 0 | 0 |
| cyberphone.com.order.service.CheckoutMethodPointcutGateTest | 1 | 0 | 0 | 0 |
| cyberphone.com.order.service.CheckoutMixedJdbcDiagnosticFailClosedTest | 3 | 0 | 0 | 0 |
| cyberphone.com.order.service.CheckoutPostRollbackRecoveryServiceTest | 4 | 0 | 0 | 0 |
| cyberphone.com.order.service.CheckoutPostTransactionDispositionServiceTest | 5 | 0 | 0 | 0 |
| cyberphone.com.order.service.CheckoutProgrammaticTransactionSupervisorTest | 2 | 0 | 0 | 0 |
| cyberphone.com.order.service.CheckoutProxyDispatchTest | 4 | 0 | 0 | 0 |
| cyberphone.com.order.service.CheckoutReplayServiceTest | 3 | 0 | 0 | 0 |
| cyberphone.com.order.service.CheckoutRollbackCompletionEvidenceTest | 3 | 0 | 0 | 0 |
| cyberphone.com.order.service.CheckoutSubmissionGuardTest | 5 | 0 | 0 | 0 |
| cyberphone.com.order.service.CheckoutTransactionBoundaryStatePolicyTest | 3 | 0 | 0 | 0 |
| cyberphone.com.order.service.CheckoutTransactionManagerWiringTest | 1 | 0 | 0 | 0 |
| cyberphone.com.order.service.CheckoutWireJsonDecoderTest | 4 | 0 | 0 | 0 |
| cyberphone.com.review.restController.CommunityRestControllerTest | 2 | 0 | 0 | 0 |
| cyberphone.com.review.service.impl.ReviewServiceImplDisabledFlagTest | 2 | 0 | 0 | 0 |
| cyberphone.com.security.SecurityApiErrorWriterTest | 1 | 0 | 0 | 0 |
| cyberphone.com.security.crypto.JwtRegisteredClaimsPolicyTest | 2 | 0 | 0 | 0 |
| cyberphone.com.security.crypto.NimbusRs256JwtVerifierIntegrationTest | 12 | 0 | 0 | 0 |
| cyberphone.com.security.crypto.RefreshTokenHmacTest | 3 | 0 | 0 | 0 |
| cyberphone.com.security.decision.AccessSessionGuardPolicyTest | 3 | 0 | 0 | 0 |
| cyberphone.com.security.decision.LogoutDecisionPolicyTest | 11 | 0 | 0 | 0 |
| cyberphone.com.security.decision.RefreshRotationDecisionPolicyTest | 6 | 0 | 0 | 0 |
| cyberphone.com.security.integration.AccessRequestGateNimbusIntegrationTest | 6 | 0 | 0 | 0 |
| cyberphone.com.security.integration.JpaJoinedSessionSnapshotProviderTest | 4 | 0 | 0 | 0 |
| cyberphone.com.security.integration.JpaSessionSnapshotProviderTest | 10 | 0 | 0 | 0 |
| cyberphone.com.security.web.SessionBoundCsrfTokensTest | 2 | 0 | 0 | 0 |
| cyberphone.com.warehouse.InventoryCatalogCohortConsistencyPolicyTest | 5 | 0 | 0 | 0 |
| cyberphone.com.warehouse.InventoryCatalogDriftPolicyTest | 3 | 0 | 0 | 0 |
| cyberphone.com.warehouse.InventoryCatalogEvidencePolicyTest | 2 | 0 | 0 | 0 |
| cyberphone.com.warehouse.InventoryCatalogFreshnessReviewPolicyTest | 2 | 0 | 0 | 0 |
| cyberphone.com.warehouse.InventoryCatalogObservationSeriesTest | 3 | 0 | 0 | 0 |
| cyberphone.com.warehouse.InventoryCatalogReadSequenceReviewPolicyTest | 3 | 0 | 0 | 0 |
| cyberphone.com.warehouse.InventoryCatalogSkuCollationReviewPolicyTest | 4 | 0 | 0 | 0 |
| cyberphone.com.warehouse.InventoryTransitionIdempotencyPolicyTest | 1 | 0 | 0 | 0 |
| cyberphone.com.warehouse.InventoryTransitionReplayEvidencePolicyTest | 3 | 0 | 0 | 0 |
| cyberphone.com.warehouse.InventoryTransitionReviewCoordinatorTest | 3 | 0 | 0 | 0 |
| cyberphone.com.warehouse.WarehouseLockPlanningPolicyTest | 3 | 0 | 0 | 0 |
| cyberphone.com.warehouse.service.InventoryReservationTransitionPolicyTest | 4 | 0 | 0 | 0 |
| cyberphone.com.warehouse.service.WarehouseInventoryMetadataFailClosedTest | 5 | 0 | 0 | 0 |
| cyberphone.com.warehouse.service.WarehouseMovementParamValidationTest | 2 | 0 | 0 | 0 |
| cyberphone.com.warehouse.service.WarehousePageMetadataFailClosedTest | 4 | 0 | 0 | 0 |
| cyberphone.com.warehouse.service.WarehouseReadOnlyCandidateServiceTest | 1 | 0 | 0 | 0 |
