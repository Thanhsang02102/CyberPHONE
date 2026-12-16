/**
 * Task: S3-03 | Dũng
 */
package vn.cyberphone.order.repository;




import vn.cyberphone.order.entity.CheckoutIdempotency;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/** Truy xuất dữ liệu Entity CheckoutIdempotency thông qua Spring Data JPA. */
public interface CustomerCheckoutIdempotencyRepository extends JpaRepository<CheckoutIdempotency, String> {

    // [S3-03] Tìm kết quả checkout đã lưu để chống gửi trùng | Dũng
    Optional<CheckoutIdempotency> findByRequestKey(String key);
}
