/**
 * Task: S2-08 | Gia Anh
 */
package vn.cyberphone.favorite.repository;




import vn.cyberphone.favorite.entity.ProductFavorite;
import vn.cyberphone.favorite.entity.ProductFavoriteId;
import java.util.*;

import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerProductFavoriteRepository extends JpaRepository<ProductFavorite, ProductFavoriteId> {

    // [S2-08] Trang Yêu thích: tải sản phẩm của tài khoản | Gia Anh
    List<ProductFavorite> findByIdUserIdOrderByCreatedAtDesc(Long userId);

    // [S2-08] Truy vấn dữ liệu phục vụ bảng và bộ lọc của màn hình | Gia Anh
    List<ProductFavorite> findAll();
}
