/**
 * Task: S4-03 | Sang
 */
package vn.cyberphone.warehouse.repository;




import vn.cyberphone.warehouse.entity.StockReceiptDetail;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
/** Truy vấn chi tiết phiếu nhập và giá vốn xác nhận gần nhất bằng Spring Data JPA. */
public interface WarehouseStockReceiptDetailRepository extends JpaRepository<StockReceiptDetail, Long> {

    // [S4-03] Tải các SKU trong chi tiết phiếu nhập | Sang
    List<StockReceiptDetail> findByStockReceiptIdOrderByProductVariantIdAsc(Long id);

    // [S4-03] Tìm giá vốn theo SKU trong phiếu nhập đã xác nhận | Sang
    List<StockReceiptDetail> findByProductVariantIdAndStockReceipt_Status(
            Long variantId,
            String status,
            Pageable pageable
    );

    /** Sắp xếp ngày nhập rồi ID phiếu giảm dần để xác định giá vốn gần nhất. */

    // [S4-03] Nút Xuất kho: lấy giá vốn nhập gần nhất | Sang
    default Optional<BigDecimal> findLatestConfirmedUnitCost(Long variantId) {
        Sort newestReceiptFirst = Sort.by(
                Sort.Order.desc("stockReceipt.receiptDate"),
                Sort.Order.desc("stockReceipt.id")
        );
        return findByProductVariantIdAndStockReceipt_Status(
                variantId, "CONFIRMED", PageRequest.of(0, 1, newestReceiptFirst))
                .stream()
                .findFirst()
                .map(line -> line.unitCost);
    }
}
