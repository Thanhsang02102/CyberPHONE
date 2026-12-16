/**
 * Task: S2-15 | Gia Anh
 */
package vn.cyberphone.catalog.repository;




import vn.cyberphone.catalog.entity.ProductSpecification;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminProductSpecificationRepository extends JpaRepository<ProductSpecification, Long> {

    // [S2-15] Tải các thông số sản phẩm theo thứ tự hiển thị | Gia Anh
    List<ProductSpecification> findByProductIdOrderBySortOrderAscIdAsc(Long productId);
}
