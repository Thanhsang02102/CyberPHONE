/**
 * Task: S4-03 | Sang
 */
package vn.cyberphone.warehouse.repository;




import vn.cyberphone.warehouse.entity.StockIssueDetail;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/** Truy xuất dữ liệu Entity StockIssueDetail thông qua Spring Data JPA. */
public interface WarehouseStockIssueDetailRepository extends JpaRepository<StockIssueDetail, Long> {

    // [S4-03] Tải các SKU trong chi tiết phiếu xuất | Sang
    List<StockIssueDetail> findByStockIssueIdOrderByProductVariantIdAsc(Long id);
}
