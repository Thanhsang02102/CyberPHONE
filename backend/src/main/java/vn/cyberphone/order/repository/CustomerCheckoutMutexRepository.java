/**
 * Task: S3-03 | Dũng
 */
package vn.cyberphone.order.repository;




import vn.cyberphone.order.entity.CheckoutMutex;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.*;

public interface CustomerCheckoutMutexRepository extends JpaRepository<CheckoutMutex, Integer> {
    // [S3-03] Khóa bản ghi trong giao dịch để chống cập nhật đồng thời | Dũng
    @Lock(LockModeType.PESSIMISTIC_WRITE)

    Optional<CheckoutMutex> findLockedById(Integer id);
}
