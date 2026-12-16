/**
 * Task: S3-06 | Gia Anh
 */
package vn.cyberphone.discount.restController;




import vn.cyberphone.discount.service.AdminDiscountService;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/admin/discounts")
public class AdminDiscountRestController {
    private final AdminDiscountService s;

    // [S3-06] Khởi tạo lớp và các phụ thuộc cần thiết | Gia Anh
    public AdminDiscountRestController(AdminDiscountService s) {
        this.s = s;
    }

    // [S3-06] Dữ liệu gửi từ giao diện | Gia Anh
    public record DiscountBody(String code, String name, String scope, String discountType, BigDecimal value, BigDecimal maxAmount, String startDate, String endDate, List<Long> variantIds){
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'DISCOUNT_MANAGE')")

    // [S3-06] Ô chọn SKU áp dụng mã; GET /admin/discounts/variants | Gia Anh
    @GetMapping("/variants") public List<Map<String, Object>> discountVariantOptions(){
        return s.discountVariantOptions();
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'DISCOUNT_MANAGE')")

    // [S3-06] Danh sách và bộ lọc mã giảm giá; GET /admin/discounts | Gia Anh
    @GetMapping("") public List<Map<String, Object>> discounts(){
        return s.discounts();
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'DISCOUNT_MANAGE')")

    // [S3-06] Nút Thêm mã giảm giá; POST /admin/discounts | Gia Anh
    @PostMapping("") public Map<String, Long> addDiscount(@RequestBody DiscountBody b){
        return Map.of("id", s.discount(b.code(), b.name(), b.scope(), b.discountType(), b.value(), b.maxAmount(), b.startDate(), b.endDate(), b.variantIds()));
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'DISCOUNT_MANAGE')")

    // [S3-06] Nút Lưu mã giảm giá; PUT /admin/discounts/{id} | Gia Anh
    @PutMapping("/{id}") public Map<String, Object> updateDiscount(@PathVariable long id, @RequestBody DiscountBody b){
        s.updateDiscount(id, b.name(), b.scope(), b.discountType(), b.value(), b.maxAmount(), b.startDate(), b.endDate(), b.variantIds());
        return Map.of("saved", true);
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'DISCOUNT_MANAGE')")

    // [S3-06] Nút Ngừng mã giảm giá; POST /admin/discounts/{id}/stop | Gia Anh
    @PostMapping("/{id}/stop") public Map<String, Object> stop(@PathVariable long id){
        s.stopDiscount(id);
        return Map.of("saved", true);
    }
}
