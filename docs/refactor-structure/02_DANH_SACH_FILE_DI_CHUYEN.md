# 02 — Danh sách file di chuyển

Backend Java production: **166 file**; backend test: **7 file**; frontend: **32 file**. Các file không nằm trong danh sách này không di chuyển.

## Backend production

| Đường dẫn cũ | Đường dẫn mới |
|---|---|
| `backend/src/main/java/vn/cyberphone/dto/AdminDtos.java` | `backend/src/main/java/vn/cyberphone/catalog/dto/AdminDtos.java` |
| `backend/src/main/java/vn/cyberphone/dto/AuthDtos.java` | `backend/src/main/java/vn/cyberphone/account/dto/AuthDtos.java` |
| `backend/src/main/java/vn/cyberphone/dto/CatalogDtos.java` | `backend/src/main/java/vn/cyberphone/catalog/dto/CatalogDtos.java` |
| `backend/src/main/java/vn/cyberphone/dto/OrderDtos.java` | `backend/src/main/java/vn/cyberphone/order/dto/OrderDtos.java` |
| `backend/src/main/java/vn/cyberphone/dto/ProfileDtos.java` | `backend/src/main/java/vn/cyberphone/account/dto/ProfileDtos.java` |
| `backend/src/main/java/vn/cyberphone/dto/WarehouseDtos.java` | `backend/src/main/java/vn/cyberphone/warehouse/dto/WarehouseDtos.java` |
| `backend/src/main/java/vn/cyberphone/entity/Category.java` | `backend/src/main/java/vn/cyberphone/catalog/entity/Category.java` |
| `backend/src/main/java/vn/cyberphone/entity/ChatConversation.java` | `backend/src/main/java/vn/cyberphone/chat/entity/ChatConversation.java` |
| `backend/src/main/java/vn/cyberphone/entity/ChatMessage.java` | `backend/src/main/java/vn/cyberphone/chat/entity/ChatMessage.java` |
| `backend/src/main/java/vn/cyberphone/entity/CheckoutIdempotency.java` | `backend/src/main/java/vn/cyberphone/order/entity/CheckoutIdempotency.java` |
| `backend/src/main/java/vn/cyberphone/entity/CheckoutMutex.java` | `backend/src/main/java/vn/cyberphone/order/entity/CheckoutMutex.java` |
| `backend/src/main/java/vn/cyberphone/entity/Customer.java` | `backend/src/main/java/vn/cyberphone/account/entity/Customer.java` |
| `backend/src/main/java/vn/cyberphone/entity/DeviceAssignment.java` | `backend/src/main/java/vn/cyberphone/warehouse/entity/DeviceAssignment.java` |
| `backend/src/main/java/vn/cyberphone/entity/DeviceUnit.java` | `backend/src/main/java/vn/cyberphone/warehouse/entity/DeviceUnit.java` |
| `backend/src/main/java/vn/cyberphone/entity/Discount.java` | `backend/src/main/java/vn/cyberphone/discount/entity/Discount.java` |
| `backend/src/main/java/vn/cyberphone/entity/DiscountVariant.java` | `backend/src/main/java/vn/cyberphone/discount/entity/DiscountVariant.java` |
| `backend/src/main/java/vn/cyberphone/entity/DiscountVariantId.java` | `backend/src/main/java/vn/cyberphone/discount/entity/DiscountVariantId.java` |
| `backend/src/main/java/vn/cyberphone/entity/OrderDetail.java` | `backend/src/main/java/vn/cyberphone/order/entity/OrderDetail.java` |
| `backend/src/main/java/vn/cyberphone/entity/OrderStatusHistory.java` | `backend/src/main/java/vn/cyberphone/order/entity/OrderStatusHistory.java` |
| `backend/src/main/java/vn/cyberphone/entity/PasswordResetToken.java` | `backend/src/main/java/vn/cyberphone/account/entity/PasswordResetToken.java` |
| `backend/src/main/java/vn/cyberphone/entity/PaymentHistory.java` | `backend/src/main/java/vn/cyberphone/payment/entity/PaymentHistory.java` |
| `backend/src/main/java/vn/cyberphone/entity/Permission.java` | `backend/src/main/java/vn/cyberphone/account/entity/Permission.java` |
| `backend/src/main/java/vn/cyberphone/entity/PermissionAudit.java` | `backend/src/main/java/vn/cyberphone/account/entity/PermissionAudit.java` |
| `backend/src/main/java/vn/cyberphone/entity/Product.java` | `backend/src/main/java/vn/cyberphone/catalog/entity/Product.java` |
| `backend/src/main/java/vn/cyberphone/entity/ProductFavorite.java` | `backend/src/main/java/vn/cyberphone/favorite/entity/ProductFavorite.java` |
| `backend/src/main/java/vn/cyberphone/entity/ProductFavoriteId.java` | `backend/src/main/java/vn/cyberphone/favorite/entity/ProductFavoriteId.java` |
| `backend/src/main/java/vn/cyberphone/entity/ProductReview.java` | `backend/src/main/java/vn/cyberphone/favorite/entity/ProductReview.java` |
| `backend/src/main/java/vn/cyberphone/entity/ProductSpecification.java` | `backend/src/main/java/vn/cyberphone/catalog/entity/ProductSpecification.java` |
| `backend/src/main/java/vn/cyberphone/entity/ProductVariant.java` | `backend/src/main/java/vn/cyberphone/catalog/entity/ProductVariant.java` |
| `backend/src/main/java/vn/cyberphone/entity/ProductVariantImage.java` | `backend/src/main/java/vn/cyberphone/catalog/entity/ProductVariantImage.java` |
| `backend/src/main/java/vn/cyberphone/entity/Role.java` | `backend/src/main/java/vn/cyberphone/account/entity/Role.java` |
| `backend/src/main/java/vn/cyberphone/entity/RolePermission.java` | `backend/src/main/java/vn/cyberphone/account/entity/RolePermission.java` |
| `backend/src/main/java/vn/cyberphone/entity/RolePermissionId.java` | `backend/src/main/java/vn/cyberphone/account/entity/RolePermissionId.java` |
| `backend/src/main/java/vn/cyberphone/entity/SalesOrder.java` | `backend/src/main/java/vn/cyberphone/order/entity/SalesOrder.java` |
| `backend/src/main/java/vn/cyberphone/entity/StockIssue.java` | `backend/src/main/java/vn/cyberphone/warehouse/entity/StockIssue.java` |
| `backend/src/main/java/vn/cyberphone/entity/StockIssueDetail.java` | `backend/src/main/java/vn/cyberphone/warehouse/entity/StockIssueDetail.java` |
| `backend/src/main/java/vn/cyberphone/entity/StockReceipt.java` | `backend/src/main/java/vn/cyberphone/warehouse/entity/StockReceipt.java` |
| `backend/src/main/java/vn/cyberphone/entity/StockReceiptDetail.java` | `backend/src/main/java/vn/cyberphone/warehouse/entity/StockReceiptDetail.java` |
| `backend/src/main/java/vn/cyberphone/entity/Supplier.java` | `backend/src/main/java/vn/cyberphone/warehouse/entity/Supplier.java` |
| `backend/src/main/java/vn/cyberphone/entity/User.java` | `backend/src/main/java/vn/cyberphone/account/entity/User.java` |
| `backend/src/main/java/vn/cyberphone/repository/AdminCategoryRepository.java` | `backend/src/main/java/vn/cyberphone/catalog/repository/AdminCategoryRepository.java` |
| `backend/src/main/java/vn/cyberphone/repository/AdminDiscountRepository.java` | `backend/src/main/java/vn/cyberphone/discount/repository/AdminDiscountRepository.java` |
| `backend/src/main/java/vn/cyberphone/repository/AdminDiscountVariantRepository.java` | `backend/src/main/java/vn/cyberphone/discount/repository/AdminDiscountVariantRepository.java` |
| `backend/src/main/java/vn/cyberphone/repository/AdminPermissionAuditRepository.java` | `backend/src/main/java/vn/cyberphone/account/repository/AdminPermissionAuditRepository.java` |
| `backend/src/main/java/vn/cyberphone/repository/AdminPermissionRepository.java` | `backend/src/main/java/vn/cyberphone/account/repository/AdminPermissionRepository.java` |
| `backend/src/main/java/vn/cyberphone/repository/AdminProductRepository.java` | `backend/src/main/java/vn/cyberphone/catalog/repository/AdminProductRepository.java` |
| `backend/src/main/java/vn/cyberphone/repository/AdminProductSpecificationRepository.java` | `backend/src/main/java/vn/cyberphone/catalog/repository/AdminProductSpecificationRepository.java` |
| `backend/src/main/java/vn/cyberphone/repository/AdminProductVariantImageRepository.java` | `backend/src/main/java/vn/cyberphone/catalog/repository/AdminProductVariantImageRepository.java` |
| `backend/src/main/java/vn/cyberphone/repository/AdminProductVariantRepository.java` | `backend/src/main/java/vn/cyberphone/catalog/repository/AdminProductVariantRepository.java` |
| `backend/src/main/java/vn/cyberphone/repository/AdminRolePermissionRepository.java` | `backend/src/main/java/vn/cyberphone/account/repository/AdminRolePermissionRepository.java` |
| `backend/src/main/java/vn/cyberphone/repository/AdminRoleRepository.java` | `backend/src/main/java/vn/cyberphone/account/repository/AdminRoleRepository.java` |
| `backend/src/main/java/vn/cyberphone/repository/AdminUserRepository.java` | `backend/src/main/java/vn/cyberphone/account/repository/AdminUserRepository.java` |
| `backend/src/main/java/vn/cyberphone/repository/CustomerChatConversationRepository.java` | `backend/src/main/java/vn/cyberphone/chat/repository/CustomerChatConversationRepository.java` |
| `backend/src/main/java/vn/cyberphone/repository/CustomerChatMessageRepository.java` | `backend/src/main/java/vn/cyberphone/chat/repository/CustomerChatMessageRepository.java` |
| `backend/src/main/java/vn/cyberphone/repository/CustomerCheckoutIdempotencyRepository.java` | `backend/src/main/java/vn/cyberphone/order/repository/CustomerCheckoutIdempotencyRepository.java` |
| `backend/src/main/java/vn/cyberphone/repository/CustomerCheckoutMutexRepository.java` | `backend/src/main/java/vn/cyberphone/order/repository/CustomerCheckoutMutexRepository.java` |
| `backend/src/main/java/vn/cyberphone/repository/CustomerPasswordResetTokenRepository.java` | `backend/src/main/java/vn/cyberphone/account/repository/CustomerPasswordResetTokenRepository.java` |
| `backend/src/main/java/vn/cyberphone/repository/CustomerProductFavoriteRepository.java` | `backend/src/main/java/vn/cyberphone/favorite/repository/CustomerProductFavoriteRepository.java` |
| `backend/src/main/java/vn/cyberphone/repository/CustomerProductReviewRepository.java` | `backend/src/main/java/vn/cyberphone/favorite/repository/CustomerProductReviewRepository.java` |
| `backend/src/main/java/vn/cyberphone/repository/CustomerProfileRepository.java` | `backend/src/main/java/vn/cyberphone/account/repository/CustomerProfileRepository.java` |
| `backend/src/main/java/vn/cyberphone/repository/SaleOrderDetailRepository.java` | `backend/src/main/java/vn/cyberphone/order/repository/SaleOrderDetailRepository.java` |
| `backend/src/main/java/vn/cyberphone/repository/SaleOrderRepository.java` | `backend/src/main/java/vn/cyberphone/order/repository/SaleOrderRepository.java` |
| `backend/src/main/java/vn/cyberphone/repository/SaleOrderStatusHistoryRepository.java` | `backend/src/main/java/vn/cyberphone/order/repository/SaleOrderStatusHistoryRepository.java` |
| `backend/src/main/java/vn/cyberphone/repository/SalePaymentHistoryRepository.java` | `backend/src/main/java/vn/cyberphone/payment/repository/SalePaymentHistoryRepository.java` |
| `backend/src/main/java/vn/cyberphone/repository/WarehouseDeviceAssignmentRepository.java` | `backend/src/main/java/vn/cyberphone/warehouse/repository/WarehouseDeviceAssignmentRepository.java` |
| `backend/src/main/java/vn/cyberphone/repository/WarehouseDeviceUnitRepository.java` | `backend/src/main/java/vn/cyberphone/warehouse/repository/WarehouseDeviceUnitRepository.java` |
| `backend/src/main/java/vn/cyberphone/repository/WarehouseStockIssueDetailRepository.java` | `backend/src/main/java/vn/cyberphone/warehouse/repository/WarehouseStockIssueDetailRepository.java` |
| `backend/src/main/java/vn/cyberphone/repository/WarehouseStockIssueRepository.java` | `backend/src/main/java/vn/cyberphone/warehouse/repository/WarehouseStockIssueRepository.java` |
| `backend/src/main/java/vn/cyberphone/repository/WarehouseStockReceiptDetailRepository.java` | `backend/src/main/java/vn/cyberphone/warehouse/repository/WarehouseStockReceiptDetailRepository.java` |
| `backend/src/main/java/vn/cyberphone/repository/WarehouseStockReceiptRepository.java` | `backend/src/main/java/vn/cyberphone/warehouse/repository/WarehouseStockReceiptRepository.java` |
| `backend/src/main/java/vn/cyberphone/repository/WarehouseSupplierRepository.java` | `backend/src/main/java/vn/cyberphone/warehouse/repository/WarehouseSupplierRepository.java` |
| `backend/src/main/java/vn/cyberphone/restController/AdminAccountRestController.java` | `backend/src/main/java/vn/cyberphone/account/restController/AdminAccountRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/AdminCategoryRestController.java` | `backend/src/main/java/vn/cyberphone/catalog/restController/AdminCategoryRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/AdminDiagnosticsRestController.java` | `backend/src/main/java/vn/cyberphone/common/restController/AdminDiagnosticsRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/AdminDiscountRestController.java` | `backend/src/main/java/vn/cyberphone/discount/restController/AdminDiscountRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/AdminImageRestController.java` | `backend/src/main/java/vn/cyberphone/catalog/restController/AdminImageRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/AdminPermissionRestController.java` | `backend/src/main/java/vn/cyberphone/account/restController/AdminPermissionRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/AdminProductRestController.java` | `backend/src/main/java/vn/cyberphone/catalog/restController/AdminProductRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/CustomerAuthRestController.java` | `backend/src/main/java/vn/cyberphone/account/restController/CustomerAuthRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/CustomerCatalogRestController.java` | `backend/src/main/java/vn/cyberphone/catalog/restController/CustomerCatalogRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/CustomerChatRestController.java` | `backend/src/main/java/vn/cyberphone/chat/restController/CustomerChatRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/CustomerCheckoutRestController.java` | `backend/src/main/java/vn/cyberphone/order/restController/CustomerCheckoutRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/CustomerFavoriteRestController.java` | `backend/src/main/java/vn/cyberphone/favorite/restController/CustomerFavoriteRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/CustomerOrderRestController.java` | `backend/src/main/java/vn/cyberphone/order/restController/CustomerOrderRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/CustomerPasswordResetRestController.java` | `backend/src/main/java/vn/cyberphone/account/restController/CustomerPasswordResetRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/CustomerPaymentInfoRestController.java` | `backend/src/main/java/vn/cyberphone/payment/restController/CustomerPaymentInfoRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/CustomerProductDiscountRestController.java` | `backend/src/main/java/vn/cyberphone/discount/restController/CustomerProductDiscountRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/CustomerProductSpecificationRestController.java` | `backend/src/main/java/vn/cyberphone/catalog/restController/CustomerProductSpecificationRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/CustomerProfileRestController.java` | `backend/src/main/java/vn/cyberphone/account/restController/CustomerProfileRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/CustomerReviewRestController.java` | `backend/src/main/java/vn/cyberphone/favorite/restController/CustomerReviewRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/ManagerCustomerRestController.java` | `backend/src/main/java/vn/cyberphone/account/restController/ManagerCustomerRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/ManagerDashboardRestController.java` | `backend/src/main/java/vn/cyberphone/report/restController/ManagerDashboardRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/ManagerFavoriteStatsRestController.java` | `backend/src/main/java/vn/cyberphone/favorite/restController/ManagerFavoriteStatsRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/ManagerOrderDashboardRestController.java` | `backend/src/main/java/vn/cyberphone/report/restController/ManagerOrderDashboardRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/ManagerReportRestController.java` | `backend/src/main/java/vn/cyberphone/report/restController/ManagerReportRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/ManagerReviewModerationRestController.java` | `backend/src/main/java/vn/cyberphone/favorite/restController/ManagerReviewModerationRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/SaleChatSupportRestController.java` | `backend/src/main/java/vn/cyberphone/chat/restController/SaleChatSupportRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/SaleOrderRestController.java` | `backend/src/main/java/vn/cyberphone/order/restController/SaleOrderRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/SalePaymentConfirmationRestController.java` | `backend/src/main/java/vn/cyberphone/payment/restController/SalePaymentConfirmationRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/SalePaymentListRestController.java` | `backend/src/main/java/vn/cyberphone/payment/restController/SalePaymentListRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/WarehouseDeviceRestController.java` | `backend/src/main/java/vn/cyberphone/warehouse/restController/WarehouseDeviceRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/WarehouseInventoryRestController.java` | `backend/src/main/java/vn/cyberphone/warehouse/restController/WarehouseInventoryRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/WarehouseIssueRestController.java` | `backend/src/main/java/vn/cyberphone/warehouse/restController/WarehouseIssueRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/WarehouseReceiptRestController.java` | `backend/src/main/java/vn/cyberphone/warehouse/restController/WarehouseReceiptRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/WarehouseReconciliationRestController.java` | `backend/src/main/java/vn/cyberphone/warehouse/restController/WarehouseReconciliationRestController.java` |
| `backend/src/main/java/vn/cyberphone/restController/WarehouseSupplierRestController.java` | `backend/src/main/java/vn/cyberphone/warehouse/restController/WarehouseSupplierRestController.java` |
| `backend/src/main/java/vn/cyberphone/service/AdminAccountService.java` | `backend/src/main/java/vn/cyberphone/account/service/AdminAccountService.java` |
| `backend/src/main/java/vn/cyberphone/service/AdminCategoryService.java` | `backend/src/main/java/vn/cyberphone/catalog/service/AdminCategoryService.java` |
| `backend/src/main/java/vn/cyberphone/service/AdminDiscountService.java` | `backend/src/main/java/vn/cyberphone/discount/service/AdminDiscountService.java` |
| `backend/src/main/java/vn/cyberphone/service/AdminImageService.java` | `backend/src/main/java/vn/cyberphone/catalog/service/AdminImageService.java` |
| `backend/src/main/java/vn/cyberphone/service/AdminPermissionService.java` | `backend/src/main/java/vn/cyberphone/account/service/AdminPermissionService.java` |
| `backend/src/main/java/vn/cyberphone/service/AdminProductService.java` | `backend/src/main/java/vn/cyberphone/catalog/service/AdminProductService.java` |
| `backend/src/main/java/vn/cyberphone/service/CustomerAuthService.java` | `backend/src/main/java/vn/cyberphone/account/service/CustomerAuthService.java` |
| `backend/src/main/java/vn/cyberphone/service/CustomerCatalogService.java` | `backend/src/main/java/vn/cyberphone/catalog/service/CustomerCatalogService.java` |
| `backend/src/main/java/vn/cyberphone/service/CustomerChatService.java` | `backend/src/main/java/vn/cyberphone/chat/service/CustomerChatService.java` |
| `backend/src/main/java/vn/cyberphone/service/CustomerCheckoutService.java` | `backend/src/main/java/vn/cyberphone/order/service/CustomerCheckoutService.java` |
| `backend/src/main/java/vn/cyberphone/service/CustomerFavoriteService.java` | `backend/src/main/java/vn/cyberphone/favorite/service/CustomerFavoriteService.java` |
| `backend/src/main/java/vn/cyberphone/service/CustomerPasswordResetService.java` | `backend/src/main/java/vn/cyberphone/account/service/CustomerPasswordResetService.java` |
| `backend/src/main/java/vn/cyberphone/service/CustomerProductDiscountService.java` | `backend/src/main/java/vn/cyberphone/discount/service/CustomerProductDiscountService.java` |
| `backend/src/main/java/vn/cyberphone/service/CustomerProductSpecificationService.java` | `backend/src/main/java/vn/cyberphone/catalog/service/CustomerProductSpecificationService.java` |
| `backend/src/main/java/vn/cyberphone/service/CustomerProfileService.java` | `backend/src/main/java/vn/cyberphone/account/service/CustomerProfileService.java` |
| `backend/src/main/java/vn/cyberphone/service/CustomerReviewService.java` | `backend/src/main/java/vn/cyberphone/favorite/service/CustomerReviewService.java` |
| `backend/src/main/java/vn/cyberphone/service/ManagerCustomerService.java` | `backend/src/main/java/vn/cyberphone/account/service/ManagerCustomerService.java` |
| `backend/src/main/java/vn/cyberphone/service/ManagerDashboardService.java` | `backend/src/main/java/vn/cyberphone/report/service/ManagerDashboardService.java` |
| `backend/src/main/java/vn/cyberphone/service/ManagerOrderDashboardService.java` | `backend/src/main/java/vn/cyberphone/report/service/ManagerOrderDashboardService.java` |
| `backend/src/main/java/vn/cyberphone/service/ManagerReportService.java` | `backend/src/main/java/vn/cyberphone/report/service/ManagerReportService.java` |
| `backend/src/main/java/vn/cyberphone/service/SaleOrderService.java` | `backend/src/main/java/vn/cyberphone/order/service/SaleOrderService.java` |
| `backend/src/main/java/vn/cyberphone/service/SalePaymentConfirmationService.java` | `backend/src/main/java/vn/cyberphone/payment/service/SalePaymentConfirmationService.java` |
| `backend/src/main/java/vn/cyberphone/service/SalePaymentListService.java` | `backend/src/main/java/vn/cyberphone/payment/service/SalePaymentListService.java` |
| `backend/src/main/java/vn/cyberphone/service/WarehouseDeviceService.java` | `backend/src/main/java/vn/cyberphone/warehouse/service/WarehouseDeviceService.java` |
| `backend/src/main/java/vn/cyberphone/service/WarehouseInventoryService.java` | `backend/src/main/java/vn/cyberphone/warehouse/service/WarehouseInventoryService.java` |
| `backend/src/main/java/vn/cyberphone/service/WarehouseIssueService.java` | `backend/src/main/java/vn/cyberphone/warehouse/service/WarehouseIssueService.java` |
| `backend/src/main/java/vn/cyberphone/service/WarehouseReceiptService.java` | `backend/src/main/java/vn/cyberphone/warehouse/service/WarehouseReceiptService.java` |
| `backend/src/main/java/vn/cyberphone/service/WarehouseReconciliationService.java` | `backend/src/main/java/vn/cyberphone/warehouse/service/WarehouseReconciliationService.java` |
| `backend/src/main/java/vn/cyberphone/service/WarehouseSupplierService.java` | `backend/src/main/java/vn/cyberphone/warehouse/service/WarehouseSupplierService.java` |
| `backend/src/main/java/vn/cyberphone/service/impl/AdminAccountServiceImpl.java` | `backend/src/main/java/vn/cyberphone/account/service/impl/AdminAccountServiceImpl.java` |
| `backend/src/main/java/vn/cyberphone/service/impl/AdminCategoryServiceImpl.java` | `backend/src/main/java/vn/cyberphone/catalog/service/impl/AdminCategoryServiceImpl.java` |
| `backend/src/main/java/vn/cyberphone/service/impl/AdminDiscountServiceImpl.java` | `backend/src/main/java/vn/cyberphone/discount/service/impl/AdminDiscountServiceImpl.java` |
| `backend/src/main/java/vn/cyberphone/service/impl/AdminImageServiceImpl.java` | `backend/src/main/java/vn/cyberphone/catalog/service/impl/AdminImageServiceImpl.java` |
| `backend/src/main/java/vn/cyberphone/service/impl/AdminPermissionServiceImpl.java` | `backend/src/main/java/vn/cyberphone/account/service/impl/AdminPermissionServiceImpl.java` |
| `backend/src/main/java/vn/cyberphone/service/impl/AdminProductServiceImpl.java` | `backend/src/main/java/vn/cyberphone/catalog/service/impl/AdminProductServiceImpl.java` |
| `backend/src/main/java/vn/cyberphone/service/impl/CustomerAuthServiceImpl.java` | `backend/src/main/java/vn/cyberphone/account/service/impl/CustomerAuthServiceImpl.java` |
| `backend/src/main/java/vn/cyberphone/service/impl/CustomerCatalogMapper.java` | `backend/src/main/java/vn/cyberphone/catalog/service/impl/CustomerCatalogMapper.java` |
| `backend/src/main/java/vn/cyberphone/service/impl/CustomerCatalogServiceImpl.java` | `backend/src/main/java/vn/cyberphone/catalog/service/impl/CustomerCatalogServiceImpl.java` |
| `backend/src/main/java/vn/cyberphone/service/impl/CustomerChatServiceImpl.java` | `backend/src/main/java/vn/cyberphone/chat/service/impl/CustomerChatServiceImpl.java` |
| `backend/src/main/java/vn/cyberphone/service/impl/CustomerCheckoutServiceImpl.java` | `backend/src/main/java/vn/cyberphone/order/service/impl/CustomerCheckoutServiceImpl.java` |
| `backend/src/main/java/vn/cyberphone/service/impl/CustomerFavoriteServiceImpl.java` | `backend/src/main/java/vn/cyberphone/favorite/service/impl/CustomerFavoriteServiceImpl.java` |
| `backend/src/main/java/vn/cyberphone/service/impl/CustomerPasswordResetServiceImpl.java` | `backend/src/main/java/vn/cyberphone/account/service/impl/CustomerPasswordResetServiceImpl.java` |
| `backend/src/main/java/vn/cyberphone/service/impl/CustomerProductDiscountServiceImpl.java` | `backend/src/main/java/vn/cyberphone/discount/service/impl/CustomerProductDiscountServiceImpl.java` |
| `backend/src/main/java/vn/cyberphone/service/impl/CustomerProductSpecificationServiceImpl.java` | `backend/src/main/java/vn/cyberphone/catalog/service/impl/CustomerProductSpecificationServiceImpl.java` |
| `backend/src/main/java/vn/cyberphone/service/impl/CustomerProfileServiceImpl.java` | `backend/src/main/java/vn/cyberphone/account/service/impl/CustomerProfileServiceImpl.java` |
| `backend/src/main/java/vn/cyberphone/service/impl/CustomerReviewServiceImpl.java` | `backend/src/main/java/vn/cyberphone/favorite/service/impl/CustomerReviewServiceImpl.java` |
| `backend/src/main/java/vn/cyberphone/service/impl/ManagerCustomerServiceImpl.java` | `backend/src/main/java/vn/cyberphone/account/service/impl/ManagerCustomerServiceImpl.java` |
| `backend/src/main/java/vn/cyberphone/service/impl/ManagerDashboardServiceImpl.java` | `backend/src/main/java/vn/cyberphone/report/service/impl/ManagerDashboardServiceImpl.java` |
| `backend/src/main/java/vn/cyberphone/service/impl/ManagerOrderDashboardServiceImpl.java` | `backend/src/main/java/vn/cyberphone/report/service/impl/ManagerOrderDashboardServiceImpl.java` |
| `backend/src/main/java/vn/cyberphone/service/impl/ManagerReportServiceImpl.java` | `backend/src/main/java/vn/cyberphone/report/service/impl/ManagerReportServiceImpl.java` |
| `backend/src/main/java/vn/cyberphone/service/impl/SaleOrderServiceImpl.java` | `backend/src/main/java/vn/cyberphone/order/service/impl/SaleOrderServiceImpl.java` |
| `backend/src/main/java/vn/cyberphone/service/impl/SalePaymentConfirmationServiceImpl.java` | `backend/src/main/java/vn/cyberphone/payment/service/impl/SalePaymentConfirmationServiceImpl.java` |
| `backend/src/main/java/vn/cyberphone/service/impl/SalePaymentListServiceImpl.java` | `backend/src/main/java/vn/cyberphone/payment/service/impl/SalePaymentListServiceImpl.java` |
| `backend/src/main/java/vn/cyberphone/service/impl/WarehouseDeviceServiceImpl.java` | `backend/src/main/java/vn/cyberphone/warehouse/service/impl/WarehouseDeviceServiceImpl.java` |
| `backend/src/main/java/vn/cyberphone/service/impl/WarehouseInventoryServiceImpl.java` | `backend/src/main/java/vn/cyberphone/warehouse/service/impl/WarehouseInventoryServiceImpl.java` |
| `backend/src/main/java/vn/cyberphone/service/impl/WarehouseIssueServiceImpl.java` | `backend/src/main/java/vn/cyberphone/warehouse/service/impl/WarehouseIssueServiceImpl.java` |
| `backend/src/main/java/vn/cyberphone/service/impl/WarehouseReceiptServiceImpl.java` | `backend/src/main/java/vn/cyberphone/warehouse/service/impl/WarehouseReceiptServiceImpl.java` |
| `backend/src/main/java/vn/cyberphone/service/impl/WarehouseReconciliationServiceImpl.java` | `backend/src/main/java/vn/cyberphone/warehouse/service/impl/WarehouseReconciliationServiceImpl.java` |
| `backend/src/main/java/vn/cyberphone/service/impl/WarehouseSupplierServiceImpl.java` | `backend/src/main/java/vn/cyberphone/warehouse/service/impl/WarehouseSupplierServiceImpl.java` |
| `backend/src/main/java/vn/cyberphone/util/SharedUtcTime.java` | `backend/src/main/java/vn/cyberphone/common/util/SharedUtcTime.java` |

## Backend test

| Đường dẫn cũ | Đường dẫn mới |
|---|---|
| `backend/src/test/java/vn/cyberphone/order/CustomerCancellationV4Test.java` | `backend/src/test/java/vn/cyberphone/order/CustomerCancellationV4Test.java` |
| `backend/src/test/java/vn/cyberphone/order/OrderValidationTest.java` | `backend/src/test/java/vn/cyberphone/order/OrderValidationTest.java` |
| `backend/src/test/java/vn/cyberphone/permission/PermissionJpaServiceTest.java` | `backend/src/test/java/vn/cyberphone/account/PermissionJpaServiceTest.java` |
| `backend/src/test/java/vn/cyberphone/permission/PermissionQueryV11Test.java` | `backend/src/test/java/vn/cyberphone/account/PermissionQueryV11Test.java` |
| `backend/src/test/java/vn/cyberphone/security/JwtServiceTest.java` | `backend/src/test/java/vn/cyberphone/security/JwtServiceTest.java` |
| `backend/src/test/java/vn/cyberphone/service/QuickRegisterV8Test.java` | `backend/src/test/java/vn/cyberphone/account/QuickRegisterV8Test.java` |
| `backend/src/test/java/vn/cyberphone/warehouse/WarehouseJpaServiceTest.java` | `backend/src/test/java/vn/cyberphone/warehouse/WarehouseJpaServiceTest.java` |

## Frontend

| Đường dẫn cũ | Đường dẫn mới |
|---|---|
| `frontend/src/views/Login.vue` | `frontend/src/modules/account/views/Login.vue` |
| `frontend/src/views/Register.vue` | `frontend/src/modules/account/views/Register.vue` |
| `frontend/src/views/ForgotPassword.vue` | `frontend/src/modules/account/views/ForgotPassword.vue` |
| `frontend/src/views/Profile.vue` | `frontend/src/modules/account/views/Profile.vue` |
| `frontend/src/views/CheckoutAccount.vue` | `frontend/src/modules/account/views/CheckoutAccount.vue` |
| `frontend/src/views/Catalog.vue` | `frontend/src/modules/catalog/views/Catalog.vue` |
| `frontend/src/views/ProductDetail.vue` | `frontend/src/modules/catalog/views/ProductDetail.vue` |
| `frontend/src/views/management/ManagementProducts.vue` | `frontend/src/modules/catalog/views/ManagementProducts.vue` |
| `frontend/src/views/management/ManagementCategories.vue` | `frontend/src/modules/catalog/views/ManagementCategories.vue` |
| `frontend/src/views/Cart.vue` | `frontend/src/modules/cart/views/Cart.vue` |
| `frontend/src/stores/cart.js` | `frontend/src/modules/cart/stores/cart.js` |
| `frontend/src/views/Checkout.vue` | `frontend/src/modules/order/views/Checkout.vue` |
| `frontend/src/views/OrderDetail.vue` | `frontend/src/modules/order/views/OrderDetail.vue` |
| `frontend/src/views/OrderHistory.vue` | `frontend/src/modules/order/views/OrderHistory.vue` |
| `frontend/src/views/StaffOrders.vue` | `frontend/src/modules/order/views/StaffOrders.vue` |
| `frontend/src/views/Favorites.vue` | `frontend/src/modules/favorite/views/Favorites.vue` |
| `frontend/src/views/Warehouse.vue` | `frontend/src/modules/warehouse/views/Warehouse.vue` |
| `frontend/src/views/management/ManagementHome.vue` | `frontend/src/modules/report/views/ManagementHome.vue` |
| `frontend/src/views/management/ManagementReports.vue` | `frontend/src/modules/report/views/ManagementReports.vue` |
| `frontend/src/views/management/ManagementPayments.vue` | `frontend/src/modules/payment/views/ManagementPayments.vue` |
| `frontend/src/views/management/ManagementCustomers.vue` | `frontend/src/modules/account/views/ManagementCustomers.vue` |
| `frontend/src/views/management/ManagementPermissions.vue` | `frontend/src/modules/account/views/ManagementPermissions.vue` |
| `frontend/src/views/AdminFeatures.vue` | `frontend/src/modules/management/views/AdminFeatures.vue` |
| `frontend/src/components/ChatWidget.vue` | `frontend/src/shared/components/ChatWidget.vue` |
| `frontend/src/components/ManagementTableToolbar.vue` | `frontend/src/shared/components/ManagementTableToolbar.vue` |
| `frontend/src/components/StatusTag.vue` | `frontend/src/shared/components/StatusTag.vue` |
| `frontend/src/components/TablePagination.vue` | `frontend/src/shared/components/TablePagination.vue` |
| `frontend/src/layouts/ManagementLayout.vue` | `frontend/src/shared/layouts/ManagementLayout.vue` |
| `frontend/src/services/api.js` | `frontend/src/shared/services/api.js` |
| `frontend/src/utils/printDocuments.js` | `frontend/src/shared/utils/printDocuments.js` |
| `frontend/src/router.js` | `frontend/src/router/index.js` |
| `frontend/src/management.css` | `frontend/src/shared/assets/management.css` |

## File được giữ nguyên vị trí

- Backend: `CyberPhoneApplication.java`, `config/DevAdminBootstrap.java`, `security/*`, `exception/*` và tài nguyên dưới `backend/src/main/resources`.
- Frontend: `App.vue`, `main.js`, `style.css`, toàn bộ `frontend/public/*`, `index.html`, `vite.config.js`, package files và lockfile. `management.css` đã chuyển vào `shared/assets` và import được cập nhật.
- SQL, API contract, cấu hình kết nối, dependency và database không bị sửa. Bốn script kiểm tra tĩnh hiện có (`tools/check_v15.py`, `tools/check_permissions_v14.py`, `tools/check_repository_v11.py`, `tools/check_structure_v9.py`) được cập nhật các đường dẫn/giả định cấu trúc để tiếp tục kiểm tra được V15; không thay đổi nghiệp vụ.
