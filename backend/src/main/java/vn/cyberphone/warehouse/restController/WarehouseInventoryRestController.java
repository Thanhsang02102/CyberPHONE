/**
 * Task: S4-06 | Sang
 */
package vn.cyberphone.warehouse.restController;




import vn.cyberphone.warehouse.service.WarehouseInventoryService;
import java.util.List;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/warehouse")
public class WarehouseInventoryRestController {
    private final WarehouseInventoryService s;

    // [S4-06] Khởi tạo lớp và các phụ thuộc cần thiết | Sang
    public WarehouseInventoryRestController(WarehouseInventoryService s) {
        this.s = s;
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'WAREHOUSE_VIEW')")
    @GetMapping("/stock")

    // [S4-06] Tab Tồn kho: bảng số tồn, ô tìm kiếm và bộ lọc SKU; GET /stock | Sang
    public List<Map<String, Object>> stock() {
        return s.inventory();
    }
}
