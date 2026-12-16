/**
 * Task: S4-01 | Dũng
 */
package vn.cyberphone.report.service.impl;




import vn.cyberphone.order.entity.SalesOrder;
import vn.cyberphone.order.repository.SaleOrderRepository;
import vn.cyberphone.report.service.ManagerOrderDashboardService;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class ManagerOrderDashboardServiceImpl implements ManagerOrderDashboardService {
    private final SaleOrderRepository orders;

    // [S4-01] Khởi tạo và liên kết Repository/Service cho nghiệp vụ | Dũng
    public ManagerOrderDashboardServiceImpl(SaleOrderRepository orders) {
        this.orders = orders;
    }

    @Override
    @Transactional(readOnly = true)

    // [S5-03] Trang Tổng quan: thống kê đơn theo trạng thái | Tuấn
    public Map<String, Object> dashboard() {
        List<SalesOrder> data = orders.findAll();
        Map<String, long[]> counts = new TreeMap<>();
        Map<String, BigDecimal> amounts = new TreeMap<>();
        BigDecimal estimate = BigDecimal.ZERO;
        BigDecimal actual = BigDecimal.ZERO;
        long count = 0;
        for (SalesOrder order : data) {
            counts.computeIfAbsent(order.status, k -> new long[1])[0]++;
            amounts.merge(order.status, order.totalAmount, BigDecimal::add);
            if (!"CANCELLED".equals(order.status)) {
                count++;
                estimate = estimate.add(order.totalAmount);
                if ("PAID".equals(order.paymentStatus)) actual = actual.add(order.totalAmount);
            }
        }
        List<Map<String, Object>> statuses = new ArrayList<>();
        for (var entry : counts.entrySet()) {
            statuses.add(Map.<String, Object>of("status", entry.getKey(),
            "orders", entry.getValue()[0],"amount", amounts.get(entry.getKey())));
        }
        return Map.of("ordersByStatus", statuses,"estimatedRevenue", estimate,"paidRevenue", actual,
        "nonCancelledOrders", count,
        "definition","Doanh thu thực thu chỉ gồm đơn đã xác nhận PAID; giá vốn chưa đủ cơ sở tính lợi nhuận.");
    }
}
