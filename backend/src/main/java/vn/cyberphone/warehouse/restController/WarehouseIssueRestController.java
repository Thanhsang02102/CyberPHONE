/**
 * Task: S4-03 | Sang
 */
package vn.cyberphone.warehouse.restController;




import vn.cyberphone.warehouse.service.WarehouseIssueService;
import java.util.List;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/warehouse/issues")
public class WarehouseIssueRestController {
    private final WarehouseIssueService s;

    // [S4-03] Khởi tạo lớp và các phụ thuộc cần thiết | Sang
    public WarehouseIssueRestController(WarehouseIssueService s) {
        this.s = s;
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'WAREHOUSE_VIEW')")
    @GetMapping("")

    // [S4-03] Tab Xuất kho: danh sách phiếu và lọc trạng thái; GET /issues | Sang
    public List<Map<String, Object>> issues() {
        return s.issues();
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'WAREHOUSE_VIEW')")

    // [S4-03] Nút Xem chi tiết phiếu xuất; GET /issues/{id} | Sang
    @GetMapping("/{id}") public Map<String, Object> issueDetail(@PathVariable long id) {
        return s.issueDetail(id);
    }

}
