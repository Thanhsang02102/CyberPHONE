/**
 * Task: S2-14 | Trí
 */
package vn.cyberphone.security;




import vn.cyberphone.account.entity.Role;
import vn.cyberphone.account.entity.User;
import vn.cyberphone.account.repository.AdminUserRepository;
import java.util.List;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AccountUserDetailsService implements UserDetailsService {

    private final AdminUserRepository users;

    // [S2-14] Khởi tạo dịch vụ đọc User và các Role trong database | Trí
    public AccountUserDetailsService(AdminUserRepository users) {
        this.users = users;
    }

    // [S2-14] Nạp tài khoản và vai trò để xác thực Spring Security | Trí
    @Override
    @Transactional(readOnly = true)

    public UserDetails loadUserByUsername(String id)
    throws UsernameNotFoundException {

        try {
            User u = users.findById(Long.valueOf(id))
            .orElseThrow(() ->             new UsernameNotFoundException("Account not found")
            );

            List<SimpleGrantedAuthority> authorities = u.roles.stream()
            .map(r -> new SimpleGrantedAuthority("ROLE_" + r.roleName))
            .toList();

            return new org.springframework.security.core.userdetails.User(
            id,
            u.passwordHash == null ? "" : u.passwordHash,
            u.active,
            true,
            true,
            true,
            authorities
            );

        }
        catch (NumberFormatException ex) {
            throw new UsernameNotFoundException("Invalid account");
        }
    }
}
