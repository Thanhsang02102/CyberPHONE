/**
 * Task: S4-05 | Dũng
 */
package vn.cyberphone.payment.restController;




import vn.cyberphone.payment.service.SalePaymentConfirmationService;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api")
public class SalePaymentConfirmationRestController {
    private final SalePaymentConfirmationService s;

    // [S4-05] Khởi tạo lớp và các phụ thuộc cần thiết | Dũng
    public SalePaymentConfirmationRestController(SalePaymentConfirmationService s) {
        this.s = s;
    }

    // [S4-05] Dữ liệu gửi từ giao diện | Dũng
    public record TransferBody(String note){
    }

    // [S4-05] Xác nhận chuyển khoản | Dũng
    private long uid(Authentication a){
        return Long.parseLong(a.getName());
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'PAYMENT_CONFIRM')")

    // [S4-05] Nút Xác nhận đã nhận chuyển khoản; POST /admin/orders/{id}/confirm-payment | Dũng
    @PostMapping("/admin/orders/{id}/confirm-payment") public Map<String, Object> paid(@PathVariable long id, @RequestBody TransferBody b, Authentication a){
        s.confirmTransfer(uid(a), id, b.note());
        return Map.of("saved", true);
    }
}
