/**
 * Task: S4-01 | Dũng
 */
package vn.cyberphone.report.restController;




import vn.cyberphone.report.service.ManagerOrderDashboardService;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api")
public class ManagerOrderDashboardRestController {
    private final ManagerOrderDashboardService orders;
    // [S4-01] Khởi tạo lớp và các phụ thuộc cần thiết | Dũng
    public ManagerOrderDashboardRestController(ManagerOrderDashboardService orders) {
        this.orders = orders;
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'DASHBOARD_VIEW')")
    @GetMapping("/admin/dashboard")

    // [S5-03] Thẻ thống kê trạng thái đơn trên trang Tổng quan | Tuấn
    public Map<String, Object> dashboard() {
        return orders.dashboard();
    }
}
