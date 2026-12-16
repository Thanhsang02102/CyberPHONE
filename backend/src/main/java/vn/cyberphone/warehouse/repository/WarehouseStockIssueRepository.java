/**
 * Task: S4-03 | Sang
 */
package vn.cyberphone.warehouse.repository;




import vn.cyberphone.warehouse.entity.StockIssue;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

/** Truy xuất dữ liệu Entity StockIssue thông qua Spring Data JPA. */
public interface WarehouseStockIssueRepository extends JpaRepository<StockIssue, Long> {
    // [S4-03] Khóa bản ghi trong giao dịch để chống cập nhật đồng thời | Sang
    @Lock(LockModeType.PESSIMISTIC_WRITE)

    Optional<StockIssue> findLockedById(Long id);

    // [S4-03] Tải tối đa 100 dòng lịch sử hoặc chứng từ mới nhất | Sang
    List<StockIssue> findTop100ByOrderByIdDesc();

    // [S4-03] Kiểm tra đơn đã có phiếu xuất chưa bị hủy | Sang
    boolean existsByOrderIdAndStatusNot(Long orderId, String status);
}
