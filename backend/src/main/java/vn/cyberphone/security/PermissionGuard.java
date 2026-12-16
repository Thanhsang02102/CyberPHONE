/**
 * Task: S2-12 | Trí
 */
package vn.cyberphone.security;




import vn.cyberphone.account.entity.RolePermission;
import vn.cyberphone.account.entity.User;
import vn.cyberphone.account.repository.AdminRolePermissionRepository;
import vn.cyberphone.account.repository.AdminUserRepository;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Đọc quyền theo vai trò trực tiếp từ database, không tin vào quyền lưu cũ trong JWT. */
@Component("permissionGuard")
public class PermissionGuard {

    private final AdminUserRepository users;
    private final AdminRolePermissionRepository grants;

    // [S2-12] Kết nối Repository User và RolePermission để kiểm tra quyền | Trí
    public PermissionGuard(AdminUserRepository users, AdminRolePermissionRepository grants) {
        this.users = users;
        this.grants = grants;
    }

    // [S2-12] Kiểm tra quyền bắt buộc tại @PreAuthorize của REST API | Trí
    @Transactional(readOnly = true)

    public boolean has(Authentication authentication, String code) {
        if (authentication == null || !authentication.isAuthenticated() || code == null) {
            return false;
        }
        try {
            long userId = Long.parseLong(authentication.getName());
            return users.findById(userId)
                    .filter(user -> user.active)
                    .map(user -> {
                        Set<Long> roleIds = user.roles.stream()
                                .map(role -> role.id)
                                .collect(Collectors.toSet());
                        return !roleIds.isEmpty()
                                && grants.existsById_RoleIdInAndPermission_Code(roleIds, code);
                    })
                    .orElse(false);
        } catch (NumberFormatException ex) {
            return false;
        }
    }

    // [S2-12] Cho truy cập khi tài khoản có ít nhất một quyền yêu cầu | Trí
    @Transactional(readOnly = true)

    public boolean any(Authentication auth, String... codes) {
        return Arrays.stream(codes).anyMatch(code -> has(auth, code));
    }
}
