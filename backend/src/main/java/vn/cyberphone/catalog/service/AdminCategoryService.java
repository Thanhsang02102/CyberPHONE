/**
 * Task: S2-07 | Gia Anh
 */
package vn.cyberphone.catalog.service;




import vn.cyberphone.catalog.dto.AdminDtos.CategoryRequest;
import vn.cyberphone.catalog.dto.CatalogDtos.CategoryResponse;
import java.util.List;

public interface AdminCategoryService {

    // [S2-07] Bảng danh mục; ô tìm kiếm và bộ lọc | Gia Anh
    List<CategoryResponse> list();

    // [S2-07] Nút Thêm danh mục | Gia Anh
    CategoryResponse create(CategoryRequest request);

    // [S2-07] Nút Sửa danh mục và Lưu | Gia Anh
    CategoryResponse update(Long id, CategoryRequest request);

    // [S2-07] Nút Ẩn danh mục | Gia Anh
    CategoryResponse hide(Long id);

    // [S2-07] Nút Ẩn/Hiện danh mục | Gia Anh
    CategoryResponse updateVisibility(Long id, boolean active);
}
