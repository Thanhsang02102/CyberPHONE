/**
 * Task: S5-03 | Tuấn
 */
package vn.cyberphone.report.service.impl;




import vn.cyberphone.account.repository.AdminUserRepository;
import vn.cyberphone.catalog.entity.ProductVariant;
import vn.cyberphone.catalog.repository.AdminProductVariantRepository;
import vn.cyberphone.chat.repository.CustomerChatConversationRepository;
import vn.cyberphone.discount.repository.AdminDiscountRepository;
import vn.cyberphone.favorite.repository.CustomerProductReviewRepository;
import vn.cyberphone.order.entity.SalesOrder;
import vn.cyberphone.order.repository.SaleOrderRepository;
import vn.cyberphone.report.service.ManagerDashboardService;
import vn.cyberphone.security.PermissionGuard;
import vn.cyberphone.warehouse.repository.WarehouseStockIssueRepository;
import vn.cyberphone.warehouse.repository.WarehouseStockReceiptRepository;
import vn.cyberphone.warehouse.repository.WarehouseSupplierRepository;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class ManagerDashboardServiceImpl implements ManagerDashboardService {
    private final SaleOrderRepository orders;
    private final AdminProductVariantRepository variants;
    private final CustomerProductReviewRepository reviews;
    private final CustomerChatConversationRepository chats;
    private final PermissionGuard guard;
    private final AdminUserRepository users;
    private final AdminDiscountRepository discounts;
    private final WarehouseSupplierRepository suppliers;
    private final WarehouseStockReceiptRepository receipts;
    private final WarehouseStockIssueRepository issues;

    // [S5-03] Khởi tạo và liên kết Repository/Service cho nghiệp vụ | Tuấn
    public ManagerDashboardServiceImpl(SaleOrderRepository orders, AdminProductVariantRepository variants, CustomerProductReviewRepository reviews, CustomerChatConversationRepository chats, PermissionGuard guard, AdminUserRepository users, AdminDiscountRepository discounts, WarehouseSupplierRepository suppliers, WarehouseStockReceiptRepository receipts, WarehouseStockIssueRepository issues) {
        this.orders = orders;
        this.variants = variants;
        this.reviews = reviews;
        this.chats = chats;
        this.guard = guard;
        this.users = users;
        this.discounts = discounts;
        this.suppliers = suppliers;
        this.receipts = receipts;
        this.issues = issues;
    }

    @Override
    @Transactional(readOnly = true)

    // [S5-03] Màn hình Tổng quan: thẻ KPI, đơn gần đây, tồn thấp theo quyền | Tuấn
    public Map<String, Object> overview(Authentication auth) {
        Map<String, Object> out = new LinkedHashMap<>();
        boolean canSeeOrders = guard.has(auth,"ORDER_VIEW")||guard.has(auth,"DASHBOARD_VIEW");
        boolean canSeeRevenue = guard.has(auth,"DASHBOARD_VIEW")||guard.has(auth,"REPORT_VIEW");
        boolean canSeeStock = guard.has(auth,"WAREHOUSE_VIEW");
        if (canSeeOrders) {
            out.put("pendingOrders", orders.countByStatus("PENDING"));
            long processing = 0;
            for (String status:List.of("CONFIRMED","PREPARING","SHIPPED","PICKUP_READY"))
            processing+=orders.countByStatus(status);
            out.put("processingOrders", processing);
            List<Map<String, Object>> recents = new ArrayList<>();
            for (SalesOrder o:orders.findTop8ByOrderByCreatedAtDescIdDesc()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id", o.id);
                row.put("customer", o.contactName);
                row.put("status", o.status);
                row.put("total", o.totalAmount);
                row.put("createdAt", o.createdAt);
                recents.add(row);
            }
            out.put("recentOrders", recents);
        }
        if (canSeeRevenue) {
            BigDecimal paid = BigDecimal.ZERO;
            long count = 0;
            for (SalesOrder o:orders.findAll()) {
                if ("PAID".equals(o.paymentStatus) && !"CANCELLED".equals(o.status)) {
                    paid = paid.add(o.totalAmount);
                    count++;
                }
            }
            out.put("paidRevenue", paid);
            out.put("paidCount", count);
        }
        if (canSeeStock) {
            List<ProductVariant> low = variants.findAll().stream()
            .filter(v -> "ACTIVE".equals(v.status) && v.stockQuantity-v.reservedQuantity<=5)
            .sorted(Comparator.comparingInt(v -> v.stockQuantity-v.reservedQuantity))
            .limit(10).toList();
            List<Map<String, Object>> rows = new ArrayList<>();
            for (ProductVariant v:low) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id", v.id);
                row.put("sku", v.sku);
                row.put("productName", v.getProduct().getName());
                row.put("stockQuantity", v.stockQuantity);
                row.put("availableQuantity", v.stockQuantity-v.reservedQuantity);
                rows.add(row);
            }
            out.put("lowStock", rows);
        }
        if (guard.has(auth,"PAYMENT_VIEW")) {
            out.put("unpaidTransfers", orders.findAll().stream()
            .filter(o -> "BANK_TRANSFER".equals(o.paymentMethod)
            && "UNPAID".equals(o.paymentStatus) && !"CANCELLED".equals(o.status)).count());
        }
        if (guard.has(auth,"REVIEW_MODERATE"))out.put("reviewsPending", reviews.countByStatus("PENDING"));
        if (guard.has(auth,"CHAT_SUPPORT"))out.put("activeChats", chats.countByStatus("OPEN"));
        // Separate actor workspaces: authorization is enforced by live permission checks above.
        List<Map<String, Object>> insights = new ArrayList<>();
        Set<String> actorRoles = new HashSet<>();
        if (auth!=null) auth.getAuthorities().forEach(a -> actorRoles.add(a.getAuthority()));
        if (actorRoles.contains("ROLE_ADMIN") && guard.has(auth,"USER_MANAGE")) {
            insights.add(Map.of("label","Tài khoản hệ thống","value", users.count(),"to","/management/features?tab=users"));
            insights.add(Map.of("label","Mã ưu đãi đang lưu","value", discounts.count(),"to","/management/features?tab=discounts"));
        }
        if (actorRoles.contains("ROLE_MANAGER") && guard.has(auth,"REPORT_VIEW")) {
            insights.add(Map.of("label","Đơn hàng toàn hệ thống","value", orders.count(),"to","/management/reports"));
            insights.add(Map.of("label","Đơn đã hoàn tất","value", orders.countByStatus("COMPLETED"),"to","/management/reports"));
        }
        if (actorRoles.contains("ROLE_SALES") && guard.has(auth,"ORDER_VIEW")) {
            insights.add(Map.of("label","Đơn mới cần xác nhận","value", orders.countByStatus("PENDING"),"to","/management/orders"));
            insights.add(Map.of("label","Đơn đang chuẩn bị","value", orders.countByStatus("PREPARING"),"to","/management/orders"));
        }
        if (actorRoles.contains("ROLE_WAREHOUSE") && guard.has(auth,"WAREHOUSE_VIEW")) {
            insights.add(Map.of("label","Nhà cung cấp","value", suppliers.count(),"to","/management/warehouse?tab=supplier"));
            insights.add(Map.of("label","Phiếu nhập kho","value", receipts.count(),"to","/management/warehouse?tab=receipt"));
            insights.add(Map.of("label","Phiếu xuất kho","value", issues.count(),"to","/management/warehouse?tab=issue"));
        }
        out.put("roleInsights", insights);
        return out;
    }
}
