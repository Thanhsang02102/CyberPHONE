/**
 * Task: S2-02 | Trí
 */
package vn.cyberphone.account.repository;




import vn.cyberphone.account.entity.User;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface AdminUserRepository extends JpaRepository<User, Long> {

    // [S2-02] Tìm tài khoản đăng nhập theo username hoặc email | Trí
    Optional<User> findByUsernameIgnoreCaseOrEmailIgnoreCase(
    String username,
    String email
    );

    // [S2-02] Kiểm tra trùng tên đăng nhập lúc đăng ký | Trí
    boolean existsByUsernameIgnoreCase(String username);

    // [S2-02] Kiểm tra trùng email lúc đăng ký | Trí
    boolean existsByEmailIgnoreCase(String email);

    // [S2-02] Tìm tài khoản theo email để đặt lại mật khẩu | Trí
    Optional<User> findByEmailIgnoreCase(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)

    // [S2-02] Quản trị tài khoản: khóa bản ghi khi đổi vai trò | Trí
    Optional<User> findLockedById(Long id);
}
