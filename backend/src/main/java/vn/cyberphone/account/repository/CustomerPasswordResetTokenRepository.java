/**
 * Task: S2-04 | Trí
 */
package vn.cyberphone.account.repository;




import vn.cyberphone.account.entity.PasswordResetToken;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

/** Truy xuất dữ liệu Entity PasswordResetToken thông qua Spring Data JPA. */
public interface CustomerPasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

    // [S2-04] Tìm mã đặt lại mật khẩu còn hiệu lực của tài khoản | Trí
    List<PasswordResetToken> findByUserIdAndConsumedAtIsNull(Long userId);
    // [S2-04] Khóa mã đặt lại mật khẩu khi xác nhận dùng | Trí
    @Lock(LockModeType.PESSIMISTIC_WRITE)

    Optional<PasswordResetToken> findLockedByTokenHash(String hash);
}
