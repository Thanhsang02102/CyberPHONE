/**
 * Task: S2-04 | Trí
 */
package vn.cyberphone.account.repository;




import vn.cyberphone.account.entity.Customer;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerProfileRepository extends JpaRepository<Customer, Long> {

    // [S2-04] Tải hồ sơ khách theo tài khoản đăng nhập | Trí
    Optional<Customer> findByUserId(Long userId);
}
