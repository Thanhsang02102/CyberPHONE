# 00 — Phân tích hiện trạng

## Phạm vi và cách khảo sát

Chỉ đọc cây V15 JPA. Mã nguồn tham khảo CODE0083 không được sửa/di chuyển/xóa; không đọc dự án tham khảo trong quá trình thực hiện refactor. SQL chỉ được đọc để hiểu lược đồ; không chạy script database. Không đọc/ghi thông tin bí mật của `backend/config/application-local.properties`.

Khảo sát gồm toàn bộ cây Java dưới `backend/src`, toàn bộ cây Vue/JS/CSS dưới `frontend/src`, cấu hình Maven/Vite, Router/API/session/store, bảy lớp kiểm thử Java, tài liệu smoke test, hợp đồng API, và SQL định nghĩa/các truy vấn kiểm tra. Trước khi đổi mã nguồn đã chạy build frontend và Maven test để ghi nhận baseline.

## Hiện trạng và phân nhóm backend

- Trước refactor, Java nằm chủ yếu trong các package tầng kỹ thuật `dto`, `entity`, `repository`, `restController`, `service`, `service.impl`, kèm `security`, `config`, `exception`, `util`.
- Có 31 JPA entity và 3 lớp khóa/ID liên quan. Các quan hệ JPA đáng chú ý: User–Role, Customer–User, Product–Category/ProductVariant, OrderDetail–SalesOrder, StockReceiptDetail–StockReceipt, RolePermission–Permission. Các entity vẫn ánh xạ `dbo` và các khóa/cột hiện hữu. Các quan hệ JPA đáng chú ý: User–Role, Customer–User, Product–Category/ProductVariant, OrderDetail–SalesOrder, StockReceiptDetail–StockReceipt, RolePermission–Permission. Các entity vẫn ánh xạ `dbo` và các khóa/cột hiện hữu.
- Các miền xác định từ code thực tế: account/permission, catalog, discount, order/checkout, payment, warehouse, favorite/review, chat và report. `AdminDiagnosticsRestController` là endpoint chẩn đoán tổng hợp nhiều module nên được xếp `common` thay vì tạo domain giả.
- Security JWT/stateless, PermissionGuard, cấu hình bảo mật, bootstrap dev, exception handling và ứng dụng gốc được giữ ở các package dùng chung; không đổi URL, phân quyền hay Spring bean name.
- Coupling chính: checkout/order gọi warehouse và catalog; account/user repository được dùng chéo; dashboard/diagnostics tổng hợp nhiều nghiệp vụ; DTO dùng nested record. Do đó phân chia package theo module nhưng không viết lại service, không di chuyển logic qua abstraction mới.

## Hiện trạng và phân nhóm frontend

- Trước refactor toàn bộ view ở `views/`, các view quản trị phần lớn ở `views/management/`; shared component/layout/API/store/utility nằm riêng các thư mục kỹ thuật.
- Nghiệp vụ hiện hữu: account/auth/profile, catalog, cart, order/checkout, payment, favorite/review, warehouse, report và management. `AdminFeatures.vue` thực tế chứa các tab users/roles, discount, review, favorites, chat và image; giữ nguyên một view dưới `modules/management` vì đây là trang tổng hợp và giữ nguyên query `tab`.
- `StaffOrders.vue`, `Warehouse.vue` là management route dù nằm cạnh storefront views; đã đưa vào `order`/`warehouse` nhưng không sửa route URL, route meta hay workflow.
- Một Axios client duy nhất đang gom adapter API nhiều miền cùng session/token/permission; giữ tại `shared/services/api.js` để tránh thay hành vi và tránh sinh nhiều client. Cart store vẫn duy nhất, chuyển nguyên trạng sang `modules/cart/stores/cart.js`, không đổi key `localStorage`.
- Component dùng toàn ứng dụng hoặc quản trị được chuyển vào `shared`; Router chuyển sang `router/index.js`. CSS, hình ảnh public và cấu hình Vite không đổi giao diện hoặc đường dẫn public.

## Database, API và rủi ro di chuyển

- SQL Server database cấu hình là `CyberPhoneDB`; JPA `ddl-auto: validate`, physical naming strategy explicit. Script setup có câu lệnh tạo/sửa schema và seed nên không được chạy. SQL được giữ nguyên.
- API client dùng `/api`, Vite proxy sang `localhost:8080`, frontend mặc định chạy `5173`. `API_CONTRACT.yaml` là mô tả một phần, không phải kiểm chứng E2E.
- Rủi ro chính đã kiểm tra/giải quyết: package/import nội bộ và nested DTO imports, test dùng qualified class cũ, tên `Supplier` gây trùng với `java.util.function.Supplier`, helper SharedUtcTime và package root Spring scan. Không có đổi tên class, entity/table/column, query, method endpoint hay dependency.

## Baseline trước refactor

- Frontend `npm run build`: **PASS**, Vite build hoàn tất (112 modules transformed).
- Backend `mvn test`: main/test sources đã được compiler nhận dạng; **1 lỗi test có sẵn** trong `CustomerCancellationV4Test.cancelPendingReleasesReservedQuantityAndWritesReason`: NPE vì `line.unitPrice` null tại `SaleOrderServiceImpl.rawDetail`. Lỗi quan sát trước khi chuyển package, không sửa nghiệp vụ ngoài phạm vi.
- Ports được kiểm tra: 8080, 5173 và 8081 trống; 5174 đang LISTEN bởi một tiến trình Node PID 7796. Không can thiệp tiến trình đó và không dùng cổng 5174.

## Tệp hiện trạng

### `account` (35 file Java)
- `dto/`: `AuthDtos.java`, `ProfileDtos.java`
- `entity/`: `Customer.java`, `PasswordResetToken.java`, `Permission.java`, `PermissionAudit.java`, `Role.java`, `RolePermission.java`, `RolePermissionId.java`, `User.java`
- `repository/`: `AdminPermissionAuditRepository.java`, `AdminPermissionRepository.java`, `AdminRolePermissionRepository.java`, `AdminRoleRepository.java`, `AdminUserRepository.java`, `CustomerPasswordResetTokenRepository.java`, `CustomerProfileRepository.java`
- `restController/`: `AdminAccountRestController.java`, `AdminPermissionRestController.java`, `CustomerAuthRestController.java`, `CustomerPasswordResetRestController.java`, `CustomerProfileRestController.java`, `ManagerCustomerRestController.java`
- `service/`: `AdminAccountService.java`, `AdminPermissionService.java`, `CustomerAuthService.java`, `CustomerPasswordResetService.java`, `CustomerProfileService.java`, `ManagerCustomerService.java`
- `service/impl/`: `AdminAccountServiceImpl.java`, `AdminPermissionServiceImpl.java`, `CustomerAuthServiceImpl.java`, `CustomerPasswordResetServiceImpl.java`, `CustomerProfileServiceImpl.java`, `ManagerCustomerServiceImpl.java`

### `catalog` (28 file Java)
- `dto/`: `AdminDtos.java`, `CatalogDtos.java`
- `entity/`: `Category.java`, `Product.java`, `ProductSpecification.java`, `ProductVariant.java`, `ProductVariantImage.java`
- `repository/`: `AdminCategoryRepository.java`, `AdminProductRepository.java`, `AdminProductSpecificationRepository.java`, `AdminProductVariantImageRepository.java`, `AdminProductVariantRepository.java`
- `restController/`: `AdminCategoryRestController.java`, `AdminImageRestController.java`, `AdminProductRestController.java`, `CustomerCatalogRestController.java`, `CustomerProductSpecificationRestController.java`
- `service/`: `AdminCategoryService.java`, `AdminImageService.java`, `AdminProductService.java`, `CustomerCatalogService.java`, `CustomerProductSpecificationService.java`
- `service/impl/`: `AdminCategoryServiceImpl.java`, `AdminImageServiceImpl.java`, `AdminProductServiceImpl.java`, `CustomerCatalogMapper.java`, `CustomerCatalogServiceImpl.java`, `CustomerProductSpecificationServiceImpl.java`

### `chat` (8 file Java)
- `entity/`: `ChatConversation.java`, `ChatMessage.java`
- `repository/`: `CustomerChatConversationRepository.java`, `CustomerChatMessageRepository.java`
- `restController/`: `CustomerChatRestController.java`, `SaleChatSupportRestController.java`
- `service/`: `CustomerChatService.java`
- `service/impl/`: `CustomerChatServiceImpl.java`

### `common` (2 file Java)
- `restController/`: `AdminDiagnosticsRestController.java`
- `util/`: `SharedUtcTime.java`

### `config` (1 file Java)
- `./`: `DevAdminBootstrap.java`

### `discount` (11 file Java)
- `entity/`: `Discount.java`, `DiscountVariant.java`, `DiscountVariantId.java`
- `repository/`: `AdminDiscountRepository.java`, `AdminDiscountVariantRepository.java`
- `restController/`: `AdminDiscountRestController.java`, `CustomerProductDiscountRestController.java`
- `service/`: `AdminDiscountService.java`, `CustomerProductDiscountService.java`
- `service/impl/`: `AdminDiscountServiceImpl.java`, `CustomerProductDiscountServiceImpl.java`

### `exception` (2 file Java)
- `./`: `SharedApiException.java`, `SharedGlobalExceptionHandler.java`

### `favorite` (13 file Java)
- `entity/`: `ProductFavorite.java`, `ProductFavoriteId.java`, `ProductReview.java`
- `repository/`: `CustomerProductFavoriteRepository.java`, `CustomerProductReviewRepository.java`
- `restController/`: `CustomerFavoriteRestController.java`, `CustomerReviewRestController.java`, `ManagerFavoriteStatsRestController.java`, `ManagerReviewModerationRestController.java`
- `service/`: `CustomerFavoriteService.java`, `CustomerReviewService.java`
- `service/impl/`: `CustomerFavoriteServiceImpl.java`, `CustomerReviewServiceImpl.java`

### `order` (18 file Java)
- `dto/`: `OrderDtos.java`
- `entity/`: `CheckoutIdempotency.java`, `CheckoutMutex.java`, `OrderDetail.java`, `OrderStatusHistory.java`, `SalesOrder.java`
- `repository/`: `CustomerCheckoutIdempotencyRepository.java`, `CustomerCheckoutMutexRepository.java`, `SaleOrderDetailRepository.java`, `SaleOrderRepository.java`, `SaleOrderStatusHistoryRepository.java`
- `restController/`: `CustomerCheckoutRestController.java`, `CustomerOrderRestController.java`, `SaleOrderRestController.java`
- `service/`: `CustomerCheckoutService.java`, `SaleOrderService.java`
- `service/impl/`: `CustomerCheckoutServiceImpl.java`, `SaleOrderServiceImpl.java`

### `payment` (9 file Java)
- `entity/`: `PaymentHistory.java`
- `repository/`: `SalePaymentHistoryRepository.java`
- `restController/`: `CustomerPaymentInfoRestController.java`, `SalePaymentConfirmationRestController.java`, `SalePaymentListRestController.java`
- `service/`: `SalePaymentConfirmationService.java`, `SalePaymentListService.java`
- `service/impl/`: `SalePaymentConfirmationServiceImpl.java`, `SalePaymentListServiceImpl.java`

### `report` (9 file Java)
- `restController/`: `ManagerDashboardRestController.java`, `ManagerOrderDashboardRestController.java`, `ManagerReportRestController.java`
- `service/`: `ManagerDashboardService.java`, `ManagerOrderDashboardService.java`, `ManagerReportService.java`
- `service/impl/`: `ManagerDashboardServiceImpl.java`, `ManagerOrderDashboardServiceImpl.java`, `ManagerReportServiceImpl.java`

### `security` (5 file Java)
- `./`: `AccountUserDetailsService.java`, `JwtFilter.java`, `JwtService.java`, `PermissionGuard.java`, `SecurityConfig.java`

### `warehouse` (33 file Java)
- `dto/`: `WarehouseDtos.java`
- `entity/`: `DeviceAssignment.java`, `DeviceUnit.java`, `StockIssue.java`, `StockIssueDetail.java`, `StockReceipt.java`, `StockReceiptDetail.java`, `Supplier.java`
- `repository/`: `WarehouseDeviceAssignmentRepository.java`, `WarehouseDeviceUnitRepository.java`, `WarehouseStockIssueDetailRepository.java`, `WarehouseStockIssueRepository.java`, `WarehouseStockReceiptDetailRepository.java`, `WarehouseStockReceiptRepository.java`, `WarehouseSupplierRepository.java`
- `restController/`: `WarehouseDeviceRestController.java`, `WarehouseInventoryRestController.java`, `WarehouseIssueRestController.java`, `WarehouseReceiptRestController.java`, `WarehouseReconciliationRestController.java`, `WarehouseSupplierRestController.java`
- `service/`: `WarehouseDeviceService.java`, `WarehouseInventoryService.java`, `WarehouseIssueService.java`, `WarehouseReceiptService.java`, `WarehouseReconciliationService.java`, `WarehouseSupplierService.java`
- `service/impl/`: `WarehouseDeviceServiceImpl.java`, `WarehouseInventoryServiceImpl.java`, `WarehouseIssueServiceImpl.java`, `WarehouseReceiptServiceImpl.java`, `WarehouseReconciliationServiceImpl.java`, `WarehouseSupplierServiceImpl.java`

### Các package dùng chung được giữ

- `config/DevAdminBootstrap.java`
- `security/` (5 class)
- `exception/` (2 class)
- `CyberPhoneApplication.java`

## Kết luận phân tích

Di chuyển cấu trúc package/thư mục là đủ để tạo Feature-based Architecture; không cần tách lại giao diện tổng hợp, tạo module không có code, API client thứ hai, abstraction mới hoặc thay đổi database/nghiệp vụ.
