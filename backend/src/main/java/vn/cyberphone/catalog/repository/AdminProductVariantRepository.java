/**
 * Task: S2-08 | Gia Anh
 */
package vn.cyberphone.catalog.repository;




import vn.cyberphone.catalog.entity.Product;
import vn.cyberphone.catalog.entity.ProductVariant;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

/**
 * Truy vấn SKU và cập nhật tồn kho nguyên tử bằng JPQL.
 * Giữ năm truy vấn cập nhật có điều kiện để tránh bán vượt tồn khi xử lý đồng thời.
 * Repository thuộc nhóm sản phẩm nhưng được các nghiệp vụ đặt hàng và kho sử dụng chung.
 */
public interface AdminProductVariantRepository extends JpaRepository<ProductVariant, Long> {

    // [S2-08] Tải các SKU thuộc sản phẩm khi mở chi tiết | Gia Anh
    List<ProductVariant> findByProductIdOrderByIdAsc(Long productId);

    // [S2-08] Kiểm tra mã SKU trùng khi nhấn Lưu SKU | Gia Anh
    boolean existsBySkuIgnoreCase(String sku);

    // [S2-08] Khóa bản ghi trong giao dịch để chống cập nhật đồng thời | Gia Anh
    @Lock(LockModeType.PESSIMISTIC_WRITE)

    Optional<ProductVariant> findLockedById(Long id);

    @Modifying(flushAutomatically = true)
    @Query("""
        update ProductVariant v
           set v.reservedQuantity = v.reservedQuantity + :qty
         where v.id = :id
           and v.status = 'ACTIVE'
           and v.stockQuantity - v.reservedQuantity >= :qty
           and exists (
               select p.id from Product p join p.category c
                where p.id = v.product.id
                  and p.active = true
                  and c.active = true
           )
        """)

    // [S3-03] Nút Đặt hàng: giữ tồn SKU có điều kiện | Dũng (phối hợp Gia Anh)
    int reserveAvailable(long id, int qty);

    @Modifying(flushAutomatically = true)
    @Query("""
        update ProductVariant v
           set v.reservedQuantity = v.reservedQuantity - :qty
         where v.id = :id and v.reservedQuantity >= :qty
        """)

    // [S4-01] Nút Hủy đơn: giải phóng tồn đã giữ | Dũng (phối hợp Gia Anh)
    int releaseReservation(long id, int qty);

    @Modifying(flushAutomatically = true)
    @Query("""
        update ProductVariant v
           set v.stockQuantity = v.stockQuantity + :qty
         where v.id = :id and v.stockQuantity <= 2147483647 - :qty
        """)

    // [S4-03] Nút Xác nhận nhập kho: cộng tồn SKU | Sang (phối hợp Gia Anh)
    int receiveStock(long id, int qty);

    @Modifying(flushAutomatically = true)
    @Query("""
        update ProductVariant v
           set v.stockQuantity = v.stockQuantity - :qty
         where v.id = :id
           and v.stockQuantity - v.reservedQuantity >= :qty
        """)

    // [S4-03] Nút Xác nhận xuất kho: trừ tồn khả dụng | Sang (phối hợp Gia Anh)
    int issueUnreserved(long id, int qty);

    @Modifying(flushAutomatically = true)
    @Query("""
        update ProductVariant v
           set v.stockQuantity = v.stockQuantity - :qty,
               v.reservedQuantity = v.reservedQuantity - :qty
         where v.id = :id
           and v.stockQuantity >= :qty
           and v.reservedQuantity >= :qty
        """)

    // [S4-03] Giao đơn: trừ tồn vật lý và số lượng đã giữ | Sang (phối hợp Gia Anh)
    int issueReserved(long id, int qty);
}
