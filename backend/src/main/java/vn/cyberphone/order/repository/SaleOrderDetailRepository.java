/**
 * Task: S4-01 | Dũng
 */
package vn.cyberphone.order.repository;




import vn.cyberphone.order.entity.OrderDetail;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/** Order lines and database-side aggregate for active inventory reservations. */
public interface SaleOrderDetailRepository extends JpaRepository<OrderDetail, Long> {

    // [S4-01] Tải các dòng chi tiết của một đơn hàng | Dũng
    List<OrderDetail> findByOrderIdOrderByIdAsc(Long id);

    /** Typed projection avoids brittle Object[] indexes in WarehouseServiceImpl. */
    interface ActiveReservationTotal {

        // [S4-01] Chiếu mã SKU từ kết quả tổng hợp tồn giữ | Dũng
        Long getProductVariantId();

        // [S4-01] Chiếu tổng số lượng đã giữ của SKU | Dũng
        Long getReservedQuantity();
    }

    /** Aggregate in SQL Server, not in Java heap, for all active orders. */
    // [S4-01] Tổng hợp số SKU đang giữ trong các đơn hoạt động | Dũng
    @Query("""
        select d.productVariantId as productVariantId,
               sum(d.quantity) as reservedQuantity
        from OrderDetail d join d.salesOrder o
        where o.status in ('PENDING', 'CONFIRMED', 'PREPARING')
        group by d.productVariantId
        """)

    List<ActiveReservationTotal> activeReservations();
}
