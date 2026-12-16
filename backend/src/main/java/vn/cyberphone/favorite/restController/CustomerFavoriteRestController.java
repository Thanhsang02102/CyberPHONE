/**
 * Task: S5-08 | Tuấn
 */
package vn.cyberphone.favorite.restController;




import vn.cyberphone.account.entity.User;
import vn.cyberphone.favorite.service.CustomerFavoriteService;
import java.util.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/account/favorites")
public class CustomerFavoriteRestController {
    private final CustomerFavoriteService s;

    // [S5-08] Khởi tạo lớp và các phụ thuộc cần thiết | Tuấn
    public CustomerFavoriteRestController(CustomerFavoriteService s) {
        this.s = s;
    }

    // [S5-08] Lấy User ID từ tài khoản đăng nhập để thao tác yêu thích | Tuấn
    private static long uid(Authentication a){
        return Long.parseLong(a.getName());
    }

    // [S5-08] Trang Yêu thích; GET /account/favorites | Tuấn
    @GetMapping("") public List<Map<String, Object>> favorites(Authentication a){
        return s.favorites(uid(a));
    }

    // [S5-08] Nút trái tim Thêm yêu thích; PUT /account/favorites/{product} | Tuấn
    @PutMapping("/{product}") public Map<String, Object> addFavorite(@PathVariable long product, Authentication a){
        s.favorite(uid(a), product, true);
        return Map.of("favorite", true);
    }

    // [S5-08] Nút trái tim Bỏ yêu thích; DELETE /account/favorites/{product} | Tuấn
    @DeleteMapping("/{product}") public Map<String, Object> removeFavorite(@PathVariable long product, Authentication a){
        s.favorite(uid(a), product, false);
        return Map.of("favorite", false);
    }
}
