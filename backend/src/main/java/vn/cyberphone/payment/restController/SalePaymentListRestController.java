/**
 * Task: S4-05 | Dũng
 */
package vn.cyberphone.payment.restController;




import vn.cyberphone.payment.service.SalePaymentListService;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/management")
public class SalePaymentListRestController {
    private final SalePaymentListService s;

    // [S4-05] Khởi tạo lớp và các phụ thuộc cần thiết | Dũng
    public SalePaymentListRestController(SalePaymentListService s) {
        this.s = s;
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'PAYMENT_VIEW')")
    @GetMapping("/payments")

    // [S4-05] Trang Thanh toán: danh sách và lọc trạng thái; GET /payments | Dũng
    public List<Map<String, Object>> payments(@RequestParam(required = false) String status) {
        return s.payments(status);
    }
}
