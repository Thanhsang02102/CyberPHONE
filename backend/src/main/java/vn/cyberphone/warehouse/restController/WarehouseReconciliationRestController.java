/**
 * Task: S4-09 | Sang
 */
package vn.cyberphone.warehouse.restController;




import vn.cyberphone.warehouse.service.WarehouseReconciliationService;
import java.util.List;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/warehouse")
public class WarehouseReconciliationRestController {
    private final WarehouseReconciliationService s;

    // [S4-09] Khởi tạo lớp và các phụ thuộc cần thiết | Sang
    public WarehouseReconciliationRestController(WarehouseReconciliationService s) {
        this.s = s;
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'WAREHOUSE_VIEW')")
    @GetMapping("/reconciliation")

    // [S4-09] Tab Đối chiếu: bảng chênh lệch tồn đã giữ; GET /reconciliation | Sang
    public List<Map<String, Object>> reconcile() {
        return s.reconcile();
    }
}
