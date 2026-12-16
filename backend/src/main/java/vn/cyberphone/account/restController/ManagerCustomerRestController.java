/**
 * Task: S5-04 | Tuấn
 */
package vn.cyberphone.account.restController;




import vn.cyberphone.account.service.ManagerCustomerService;
import java.util.List;
import java.util.Map;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/management/customers")
public class ManagerCustomerRestController {
    private final ManagerCustomerService service;
    // [S5-04] Khởi tạo lớp và các phụ thuộc cần thiết | Tuấn
    public ManagerCustomerRestController(ManagerCustomerService service){
        this.service = service;
    }
    @PreAuthorize("@permissionGuard.has(authentication, 'CUSTOMER_VIEW')")
    @GetMapping

    // [S5-04] Trang Khách hàng: danh sách và tìm kiếm; API GET / | Tuấn
    public List<Map<String, Object>> list(){
        return service.customers();
    }
    @PreAuthorize("@permissionGuard.has(authentication, 'CUSTOMER_VIEW')")
    @GetMapping("/{id}")

    // [S5-04] Nút Xem hồ sơ và đơn hàng của khách; API GET /{id} | Tuấn
    public Map<String, Object> detail(@PathVariable long id){
        return service.customer(id);
    }
}
