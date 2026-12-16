/**
 * Task: S2-14 | Trí
 */
package vn.cyberphone.account.restController;




import vn.cyberphone.account.service.AdminAccountService;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/admin")
public class AdminAccountRestController {
    private final AdminAccountService s;

    // [S2-14] Khởi tạo lớp và các phụ thuộc cần thiết | Trí
    public AdminAccountRestController(AdminAccountService s) {
        this.s = s;
    }

    // [S2-14] Thông tin đổi trạng thái | Trí
    public record Toggle(boolean enabled){
    }

    // [S2-14] Dữ liệu gửi từ biểu mẫu | Trí
    public record RoleGrant(long roleId, boolean grant){
    }

    // [S2-14] Quản trị tài khoản | Trí
    private long uid(Authentication a){
        return Long.parseLong(a.getName());
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'USER_MANAGE')")

    // [S2-14] Danh sách vai trò trong trang quản trị; GET /admin/roles | Trí
    @GetMapping("/roles") public List<Map<String, Object>> roles(){
        return s.roles();
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'USER_MANAGE')")

    // [S2-14] Ô tìm kiếm và bảng tài khoản; GET /admin/users | Trí
    @GetMapping("/users") public List<Map<String, Object>> users(@RequestParam(required = false) String q){
        return s.users(q);
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'USER_MANAGE')")

    // [S2-14] Nút Khóa/Mở khóa tài khoản; PATCH /admin/users/{id}/active | Trí
    @PatchMapping("/users/{id}/active") public Map<String, Object> active(@PathVariable long id, @RequestBody Toggle b, Authentication a){
        s.active(uid(a), id, b.enabled());
        return Map.of("saved", true);
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'USER_MANAGE')")

    // [S2-14] Nút Gán/Thu hồi vai trò; PUT /admin/users/{id}/roles | Trí
    @PutMapping("/users/{id}/roles") public Map<String, Object> role(@PathVariable long id, @RequestBody RoleGrant b, Authentication a){
        s.role(uid(a), id, b.roleId(), b.grant());
        return Map.of("saved", true);
    }
}
