/**
 * Task: S2-07 | Gia Anh
 */
package vn.cyberphone.catalog.repository;




import vn.cyberphone.catalog.entity.Category;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminCategoryRepository extends JpaRepository<Category, Long> {

    // [S2-07] Tải danh mục đang hiển thị cho bộ lọc cửa hàng | Gia Anh
    List<Category> findByActiveTrueOrderByNameAsc();

    // [S2-07] Tải bảng quản trị theo thứ tự mới nhất | Gia Anh
    List<Category> findAllByOrderByIdDesc();

    // [S2-07] Kiểm tra tên danh mục trùng khi nhấn Lưu | Gia Anh
    boolean existsByNameIgnoreCase(String name);
}
