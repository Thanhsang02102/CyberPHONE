/**
 * Task: S2-08 | Gia Anh
 */
package vn.cyberphone.favorite.repository;




import vn.cyberphone.favorite.entity.ProductReview;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/** Truy xuất dữ liệu Entity ProductReview thông qua Spring Data JPA. */
public interface CustomerProductReviewRepository extends JpaRepository<ProductReview, Long> {

    // [S2-08] Tìm đánh giá trước khi tạo/sửa đánh giá của tôi | Gia Anh
    Optional<ProductReview> findByUserIdAndProductId(Long userId, Long productId);

    // [S2-08] Tải đánh giá đã duyệt tại Chi tiết sản phẩm | Gia Anh
    List<ProductReview> findByProductIdAndStatusOrderByCreatedAtDesc(Long productId, String status);

    // [S2-08] Bảng Duyệt đánh giá: tải danh sách mới nhất | Gia Anh
    List<ProductReview> findAllByOrderByCreatedAtDesc();

    // [S2-08] Đếm dữ liệu theo trạng thái phục vụ bảng thống kê | Gia Anh
    long countByStatus(String status);
}
