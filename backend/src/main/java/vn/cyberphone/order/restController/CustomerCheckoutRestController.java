/**
 * Task: S3-03 | Dũng
 */
package vn.cyberphone.order.restController;




import vn.cyberphone.order.dto.OrderDtos.CheckoutRequest;
import vn.cyberphone.order.dto.OrderDtos;
import vn.cyberphone.order.service.CustomerCheckoutService;
import java.util.Map;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api")
public class CustomerCheckoutRestController {
    private final CustomerCheckoutService orders;
    // [S3-03] Khởi tạo lớp và các phụ thuộc cần thiết | Dũng
    public CustomerCheckoutRestController(CustomerCheckoutService orders) {
        this.orders = orders;
    }

    // [S3-03] Dữ liệu gửi từ giao diện | Dũng
    private static Long userId(Authentication a) {
        if (a == null || !a.isAuthenticated() || "anonymousUser".equals(a.getPrincipal())) return null;
        return Long.valueOf(a.getName());
    }

    @PreAuthorize("isAuthenticated()")
    @PostMapping("/orders/checkout")

    // [S3-03] Nút Đặt hàng ở trang Checkout | Dũng
    public ResponseEntity<Map<String, Object>> checkout(
    @Valid @RequestBody OrderDtos.CheckoutRequest body,
    @RequestHeader(value = "Idempotency-Key", required = false) String key,
    Authentication auth) {
        Map<String, Object> result = orders.checkout(body, key, userId(auth));
        return ResponseEntity.status(Boolean.TRUE.equals(result.get("replayed")) ? HttpStatus.OK : HttpStatus.CREATED)
        .body(result);
    }
}
