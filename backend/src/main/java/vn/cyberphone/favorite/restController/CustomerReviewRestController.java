/**
 * Task: S5-07 | Tuấn
 */
package vn.cyberphone.favorite.restController;




import vn.cyberphone.favorite.service.CustomerReviewService;
import java.util.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api")
public class CustomerReviewRestController {
    private final CustomerReviewService s;

    // [S5-07] Khởi tạo lớp và các phụ thuộc cần thiết | Tuấn
    public CustomerReviewRestController(CustomerReviewService s) {
        this.s = s;
    }

    // [S5-07] Dữ liệu gửi từ giao diện | Tuấn
    public record ReviewBody(int rating, String comment){
    }

    // [S5-07] Đánh giá sản phẩm | Tuấn
    private static long uid(Authentication a){
        return Long.parseLong(a.getName());
    }

    // [S5-07] Khung Đánh giá trong chi tiết sản phẩm; GET /products/{product}/reviews | Tuấn
    @GetMapping("/products/{product}/reviews") public List<Map<String, Object>> reviews(@PathVariable long product){
        return s.publicReviews(product);
    }

    // [S5-07] Nút Gửi đánh giá; PUT /account/reviews/{product} | Tuấn
    @PutMapping("/account/reviews/{product}") public Map<String, Object> review(@PathVariable long product, @RequestBody ReviewBody b, Authentication a){
        s.upsertReview(uid(a), product, b.rating(), b.comment());
        return Map.of("status","PENDING");
    }

    // [S5-07] Nút Xóa đánh giá của tôi; DELETE /account/reviews/{product} | Tuấn
    @DeleteMapping("/account/reviews/{product}") public void removeReview(@PathVariable long product, Authentication a){
        s.deleteOwnReview(uid(a), product);
    }
}
