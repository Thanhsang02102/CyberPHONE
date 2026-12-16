/**
 * Task: S2-15 | Gia Anh
 */
package vn.cyberphone.catalog.restController;




import vn.cyberphone.catalog.service.CustomerProductSpecificationService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/products")
public class CustomerProductSpecificationRestController {
    private final CustomerProductSpecificationService s;

    // [S2-15] Khởi tạo lớp và các phụ thuộc cần thiết | Gia Anh
    public CustomerProductSpecificationRestController(CustomerProductSpecificationService s) {
        this.s = s;
    }

    // [S2-15] Tab Thông số kỹ thuật trang Chi tiết sản phẩm; GET /{id}/specifications | Gia Anh
    @GetMapping("/{id}/specifications") public List<Map<String, Object>> specifications(@PathVariable long id){
        return s.specifications(id);
    }
}
