/**
 * Task: S4-01 | Dũng
 */
package vn.cyberphone.order.restController;




import vn.cyberphone.exception.SharedApiException;
import vn.cyberphone.order.dto.OrderDtos.StatusRequest;
import vn.cyberphone.order.dto.OrderDtos;
import vn.cyberphone.order.service.SaleOrderService;
import vn.cyberphone.security.PermissionGuard;
import java.util.List;
import java.util.Map;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/staff/orders")
public class SaleOrderRestController {
    private final SaleOrderService orders;
    private final PermissionGuard permissions;
    // [S4-01] Khởi tạo lớp và các phụ thuộc cần thiết | Dũng
    public SaleOrderRestController(SaleOrderService orders, PermissionGuard permissions) {
        this.orders = orders;
        this.permissions = permissions;
    }

    // [S4-01] Dữ liệu gửi từ giao diện | Dũng
    private static Long userId(Authentication a) {
        if (a == null || !a.isAuthenticated() || "anonymousUser".equals(a.getPrincipal())) return null;
        return Long.valueOf(a.getName());
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'ORDER_VIEW')")
    @GetMapping("")

    // [S4-01] Bảng Danh sách đơn hàng và bộ lọc trạng thái | Dũng
    public List<Map<String, Object>> staffList(@RequestParam(required = false) String status) {
        return orders.staffOrders(status);
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'ORDER_VIEW')")
    @GetMapping("/{id}")

    // [S4-01] Nút Xem chi tiết đơn | Dũng
    public Map<String, Object> staffDetail(@PathVariable long id) {
        return orders.detail(id, null, true, null);
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/{id}/status")

    // [S4-01] Nút Xác nhận/Chuẩn bị/Giao/Hoàn thành/Hủy đơn | Dũng
    public Map<String, Object> status(@PathVariable long id,
    @Valid @RequestBody OrderDtos.StatusRequest req, Authentication auth) {
        String action = req.action().trim().toUpperCase(java.util.Locale.ROOT);
        String code = switch (action){
            case "CONFIRM" -> "ORDER_CONFIRM";
            case "PREPARE" -> "ORDER_PREPARE";
            case "FULFILL" -> "ORDER_FULFILL";
            case "COMPLETE" -> "ORDER_COMPLETE";
            case "CANCEL" -> "ORDER_CANCEL";
            default -> throw new SharedApiException(HttpStatus.BAD_REQUEST,"Thao tác không hợp lệ");
        }
        ;
        if (!permissions.has(auth, code))
        throw new SharedApiException(HttpStatus.FORBIDDEN,"Không có quyền "+code);
        return orders.transition(id, req.action(), req.note(), userId(auth));
    }
}
