/**
 * Task: S3-06 | Gia Anh
 */
package vn.cyberphone.discount.repository;




import vn.cyberphone.discount.entity.Discount;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/** Truy xuất dữ liệu Entity Discount thông qua Spring Data JPA. */
public interface AdminDiscountRepository extends JpaRepository<Discount, Long> {

    // [S3-06] Kiểm tra mã giảm trùng và tra mã tại checkout | Gia Anh
    Optional<Discount> findByCodeIgnoreCase(String code);

    // [S3-06] Tải bảng quản trị theo thứ tự mới nhất | Gia Anh
    List<Discount> findAllByOrderByIdDesc();
}
