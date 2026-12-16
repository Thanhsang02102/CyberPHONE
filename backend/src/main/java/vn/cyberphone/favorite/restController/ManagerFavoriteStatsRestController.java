/**
 * Task: S5-08 | Tuấn
 */
package vn.cyberphone.favorite.restController;




import vn.cyberphone.favorite.service.CustomerFavoriteService;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api")
public class ManagerFavoriteStatsRestController {
    private final CustomerFavoriteService s;

    // [S5-08] Khởi tạo lớp và các phụ thuộc cần thiết | Tuấn
    public ManagerFavoriteStatsRestController(CustomerFavoriteService s) {
        this.s = s;
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'FAVORITE_STATS')")

    // [S5-08] Bảng thống kê yêu thích sản phẩm; GET /admin/favorites/stats | Tuấn
    @GetMapping("/admin/favorites/stats") public List<Map<String, Object>> favoriteStats(){
        return s.favoriteStats();
    }
}
