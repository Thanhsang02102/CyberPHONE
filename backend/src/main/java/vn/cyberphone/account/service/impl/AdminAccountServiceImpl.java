/**
 * Task: S2-14 | Trí
 */
package vn.cyberphone.account.service.impl;




import vn.cyberphone.account.entity.Role;
import vn.cyberphone.account.entity.User;
import vn.cyberphone.account.repository.AdminRoleRepository;
import vn.cyberphone.account.repository.AdminUserRepository;
import vn.cyberphone.account.service.AdminAccountService;
import vn.cyberphone.exception.SharedApiException;
import java.util.*;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class AdminAccountServiceImpl implements AdminAccountService {
    private final AdminUserRepository users;
    private final AdminRoleRepository roles;

    // [S2-14] Khởi tạo và liên kết Repository/Service cho nghiệp vụ | Trí
    public AdminAccountServiceImpl(AdminUserRepository users, AdminRoleRepository roles) {
        this.users = users;
        this.roles = roles;
    }

    // [S2-14] Quản trị tài khoản | Trí
    private static SharedApiException invalid(String text) {
        return new SharedApiException(HttpStatus.BAD_REQUEST, text);
    }

    // [S2-14] Quản trị tài khoản | Trí
    private static SharedApiException missing(String text) {
        return new SharedApiException(HttpStatus.NOT_FOUND, text);
    }

    @Override
    @Transactional(readOnly = true)

    // [S2-14] Danh sách lựa chọn vai trò trên trang Quản trị tài khoản | Trí
    public List<Map<String, Object>> roles() {
        return roles.findAll(Sort.by("roleName")).stream()
        .map(r -> Map.<String, Object>of("id", r.id,"name", r.roleName)).toList();
    }

    @Override
    @Transactional(readOnly = true)

    // [S2-14] Ô tìm kiếm tài khoản theo tên hoặc email và bảng tài khoản | Trí
    public List<Map<String, Object>> users(String q) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (User u:users.findAll(Sort.by(Sort.Direction.DESC,"id"))) {
            if (q!=null && !q.isBlank() && !containsIgnoreCase(u.username, q) && !containsIgnoreCase(u.email, q))
            continue;
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", u.id);
            row.put("username", u.username);
            row.put("email", u.email);
            row.put("fullName", u.fullName);
            row.put("active", u.active);
            row.put("roles", u.roles.stream().map(r -> r.roleName).sorted().reduce((a, b) -> a+","+b).orElse(null));
            out.add(row);
            if (out.size()==200)break;
        }
        return out;
    }

    // [S2-14] Quản trị tài khoản | Trí
    private static boolean containsIgnoreCase(String value, String search) {
        return value!=null && value.toLowerCase(Locale.ROOT).contains(search.toLowerCase(Locale.ROOT));
    }

    @Override
    @Transactional

    // [S2-14] Nút Khóa/Mở khóa tài khoản | Trí
    public void active(long actor, long id, boolean enabled) {
        if (actor==id && !enabled)throw invalid("Không thể tự khóa tài khoản của mình");
        User user = users.findById(id).orElseThrow(() -> missing("Không tìm thấy tài khoản"));
        user.active = enabled;
        users.saveAndFlush(user);
    }

    @Override
    @Transactional

    // [S2-14] Nút Gán/Thu hồi vai trò của tài khoản | Trí
    public void role(long actor, long userId, long roleId, boolean grant) {
        if (actor==userId && !grant)throw invalid("Không tự rút vai trò của mình");
        User user = users.findById(userId).orElseThrow(() -> missing("Không tìm thấy tài khoản"));
        Role role = roles.findLockedById(roleId).orElseThrow(() -> missing("Không tìm thấy vai trò"));
        if (grant)user.roles.add(role);
        else user.roles.removeIf(r -> Objects.equals(r.id, roleId));
        users.saveAndFlush(user);
    }
}
