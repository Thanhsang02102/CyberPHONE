/**
 * Task: S4-03 | Sang
 */
package vn.cyberphone.warehouse.restController;




import vn.cyberphone.warehouse.dto.WarehouseDtos.SupplierRequest;
import vn.cyberphone.warehouse.dto.WarehouseDtos;
import vn.cyberphone.warehouse.service.WarehouseSupplierService;
import java.util.List;
import java.util.Map;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/warehouse/suppliers")
public class WarehouseSupplierRestController {
    private final WarehouseSupplierService s;

    // [S4-03] Khởi tạo lớp và các phụ thuộc cần thiết | Sang
    public WarehouseSupplierRestController(WarehouseSupplierService s) {
        this.s = s;
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'WAREHOUSE_VIEW')")
    @GetMapping("")

    // [S4-03] Tab Nhà cung cấp: danh sách, tìm kiếm; GET /suppliers | Sang
    public List<Map<String, Object>> suppliers() {
        return s.suppliers();
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'WAREHOUSE_CREATE')")
    @PostMapping("")

    // [S4-03] Nút Thêm nhà cung cấp; POST /suppliers | Sang
    public ResponseEntity<Map<String, Long>> addSupplier(@Valid @RequestBody WarehouseDtos.SupplierRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", s.addSupplier(req)));
    }
}
