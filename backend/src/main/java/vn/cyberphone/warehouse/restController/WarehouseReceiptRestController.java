/**
 * Task: S4-03 | Sang
 */
package vn.cyberphone.warehouse.restController;




import vn.cyberphone.warehouse.dto.WarehouseDtos.ReceiptRequest;
import vn.cyberphone.warehouse.dto.WarehouseDtos;
import vn.cyberphone.warehouse.service.WarehouseReceiptService;
import java.util.List;
import java.util.Map;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/warehouse/receipts")
public class WarehouseReceiptRestController {
    private final WarehouseReceiptService s;

    // [S4-03] Khởi tạo lớp và các phụ thuộc cần thiết | Sang
    public WarehouseReceiptRestController(WarehouseReceiptService s) {
        this.s = s;
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'WAREHOUSE_VIEW')")
    @GetMapping("")

    // [S4-03] Tab Nhập kho: danh sách phiếu và lọc trạng thái; GET /receipts | Sang
    public List<Map<String, Object>> receipts() {
        return s.receipts();
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'WAREHOUSE_VIEW')")

    // [S4-03] Nút Xem chi tiết phiếu nhập; GET /receipts/{id} | Sang
    @GetMapping("/{id}") public Map<String, Object> receiptDetail(@PathVariable long id) {
        return s.receiptDetail(id);
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'WAREHOUSE_CREATE')")
    @PostMapping("")

    // [S4-03] Nút Tạo phiếu nhập; POST /receipts | Sang
    public ResponseEntity<Map<String, Long>> newReceipt(@Valid @RequestBody WarehouseDtos.ReceiptRequest req,
    Authentication a) {
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("id", s.createReceipt(req, Long.parseLong(a.getName()))));
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'WAREHOUSE_CONFIRM')")
    @PostMapping("/{id}/confirm")

    // [S4-03] Nút Xác nhận nhập kho; POST /receipts/{id}/confirm | Sang
    public Map<String, Object> confirmReceipt(@PathVariable long id) {
        s.confirmReceipt(id);
        return Map.of("id", id,"status","CONFIRMED");
    }
}
