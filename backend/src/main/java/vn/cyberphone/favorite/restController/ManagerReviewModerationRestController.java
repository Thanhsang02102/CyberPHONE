/**
 * Task: S5-07 | Tuấn
 */
package vn.cyberphone.favorite.restController;




import vn.cyberphone.favorite.service.CustomerReviewService;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/admin/reviews")
public class ManagerReviewModerationRestController {
    private final CustomerReviewService s;

    // [S5-07] Khởi tạo lớp và các phụ thuộc cần thiết | Tuấn
    public ManagerReviewModerationRestController(CustomerReviewService s) {
        this.s = s;
    }

    // [S5-07] Thông tin đổi trạng thái | Tuấn
    public record StatusBody(String status){
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'REVIEW_MODERATE')")

    // [S5-07] Bảng và lọc đánh giá chờ duyệt; GET /admin/reviews | Tuấn
    @GetMapping("") public List<Map<String, Object>> adminReviews(){
        return s.adminReviews();
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'REVIEW_MODERATE')")

    // [S5-07] Nút Duyệt/Ẩn đánh giá; PUT /admin/reviews/{id}/status | Tuấn
    @PutMapping("/{id}/status") public Map<String, Object> moderate(@PathVariable long id, @RequestBody StatusBody b){
        s.moderateReview(id, b.status());
        return Map.of("updated", true);
    }
}
