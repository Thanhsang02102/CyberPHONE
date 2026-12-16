/**
 * Task: S2-15 | Gia Anh
 */
package vn.cyberphone.catalog.repository;




import vn.cyberphone.catalog.entity.ProductVariantImage;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/** Truy xuất dữ liệu Entity ProductVariantImage thông qua Spring Data JPA. */
public interface AdminProductVariantImageRepository extends JpaRepository<ProductVariantImage, Long> {

    // [S2-15] Tải ảnh của SKU theo thứ tự trong thư viện | Gia Anh
    List<ProductVariantImage> findByProductVariantIdOrderBySortOrderAscIdAsc(Long id);

    // [S2-15] Ưu tiên ảnh đại diện trong danh sách ảnh SKU | Gia Anh
    List<ProductVariantImage> findByProductVariantIdOrderByPrimaryDescSortOrderAscIdAsc(Long id);
}
