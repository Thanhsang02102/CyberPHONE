/**
 * Task: S4-07 | Dũng
 */
package vn.cyberphone.order.restController;




import vn.cyberphone.exception.SharedApiException;
import vn.cyberphone.order.dto.OrderDtos.CancelRequest;
import vn.cyberphone.order.dto.OrderDtos;
import vn.cyberphone.order.service.SaleOrderService;
import java.util.List;
import java.util.Map;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api")
public class CustomerOrderRestController {
    private final SaleOrderService orders;
    // [S4-07] Khởi tạo lớp và các phụ thuộc cần thiết | Dũng
    public CustomerOrderRestController(SaleOrderService orders) {
        this.orders = orders;
    }

    // [S4-07] Dữ liệu gửi từ giao diện | Dũng
    private static Long userId(Authentication a) {
        if (a == null || !a.isAuthenticated() || "anonymousUser".equals(a.getPrincipal())) return null;
        return Long.valueOf(a.getName());
    }

    @GetMapping("/orders/guest/{id}")

    // [S4-07] Mở đơn bằng mã truy cập khách | Dũng
    public Map<String, Object> guest(@PathVariable long id,
    @RequestHeader("X-Order-Token") String token) {
        return orders.detail(id, null, false, token);
    }

    @GetMapping("/account/orders")

    // [S4-07] Trang Đơn hàng của tôi | Dũng
    public List<Map<String, Object>> mine(Authentication auth) {
        return orders.mine(userId(auth));
    }

    @GetMapping("/account/orders/{id}")

    // [S4-07] Nút Xem chi tiết đơn hàng | Dũng
    public Map<String, Object> mineDetail(@PathVariable long id, Authentication auth) {
        return orders.detail(id, userId(auth), false, null);
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/account/orders/{id}/cancel")

    // [S4-07] Nút Hủy đơn và nhập lý do | Dũng
    public Map<String, Object> cancelMine(@PathVariable long id,
    @Valid @RequestBody OrderDtos.CancelRequest body, Authentication auth) {
        Long uid = userId(auth);
        if (uid==null) throw new SharedApiException(HttpStatus.UNAUTHORIZED,"Cần đăng nhập");
        return orders.cancelMine(id, uid, body.reason());
    }
}
