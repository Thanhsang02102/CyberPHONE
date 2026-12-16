/**
 * Task: S4-01 | Dũng
 */
package vn.cyberphone.order.repository;




import vn.cyberphone.order.entity.OrderStatusHistory;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/** Truy xuất dữ liệu Entity OrderStatusHistory thông qua Spring Data JPA. */
public interface SaleOrderStatusHistoryRepository extends JpaRepository<OrderStatusHistory, Long> {

    // [S4-01] Tải các dòng chi tiết của một đơn hàng | Dũng
    List<OrderStatusHistory> findByOrderIdOrderByIdAsc(Long id);
}
