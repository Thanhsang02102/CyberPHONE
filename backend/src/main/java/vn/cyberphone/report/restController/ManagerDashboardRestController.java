/**
 * Task: S5-03 | Tuấn
 */
package vn.cyberphone.report.restController;




import vn.cyberphone.report.service.ManagerDashboardService;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/management")
public class ManagerDashboardRestController {
    private final ManagerDashboardService s;

    // [S5-03] Khởi tạo lớp và các phụ thuộc cần thiết | Tuấn
    public ManagerDashboardRestController(ManagerDashboardService s) {
        this.s = s;
    }

    @PreAuthorize("@permissionGuard.any(authentication, 'DASHBOARD_VIEW','ORDER_VIEW','WAREHOUSE_VIEW')")
    @GetMapping("/overview")

    // [S5-03] Trang Tổng quan: thẻ KPI, đơn gần đây và tồn kho; GET /overview | Tuấn
    public Map<String, Object> overview(Authentication auth) {
        return s.overview(auth);
    }
}
