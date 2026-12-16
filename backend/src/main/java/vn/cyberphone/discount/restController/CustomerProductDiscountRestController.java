/**
 * Task: S3-06 | Gia Anh
 */
package vn.cyberphone.discount.restController;




import vn.cyberphone.discount.service.CustomerProductDiscountService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/products")
public class CustomerProductDiscountRestController {
    private final CustomerProductDiscountService s;

    // [S3-06] Khởi tạo lớp và các phụ thuộc cần thiết | Gia Anh
    public CustomerProductDiscountRestController(CustomerProductDiscountService s) {
        this.s = s;
    }

    // [S3-06] Khối Ưu đãi ở trang Chi tiết sản phẩm; GET /{id}/discounts | Gia Anh
    @GetMapping("/{id}/discounts") public List<Map<String, Object>> discounts(@PathVariable long id){
        return s.discounts(id);
    }
}
