/**
 * Task: S3-06 | Gia Anh
 */
package vn.cyberphone.discount.repository;




import vn.cyberphone.discount.entity.DiscountVariant;
import vn.cyberphone.discount.entity.DiscountVariantId;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminDiscountVariantRepository extends JpaRepository<DiscountVariant, DiscountVariantId> {

    // [S3-06] Tìm các SKU đang gắn mã giảm giá | Gia Anh
    List<DiscountVariant> findByDiscountId(Long discountId);
}
