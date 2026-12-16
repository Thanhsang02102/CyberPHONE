/**
 * Task: S2-07 | Gia Anh
 */
package vn.cyberphone.catalog.service.impl;




import vn.cyberphone.catalog.dto.AdminDtos.CategoryRequest;
import vn.cyberphone.catalog.dto.CatalogDtos.CategoryResponse;
import vn.cyberphone.catalog.entity.Category;
import vn.cyberphone.catalog.repository.AdminCategoryRepository;
import vn.cyberphone.catalog.service.AdminCategoryService;
import vn.cyberphone.exception.SharedApiException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminCategoryServiceImpl implements AdminCategoryService {

    private final AdminCategoryRepository categories;

    // [S2-07] Khởi tạo và liên kết Repository/Service cho nghiệp vụ | Gia Anh
    public AdminCategoryServiceImpl(AdminCategoryRepository categories) {
        this.categories = categories;
    }

    @Override
    @Transactional(readOnly = true)

    // [S2-07] Bảng Danh mục và bộ lọc danh mục | Gia Anh
    public List<CategoryResponse> list() {
        return categories.findAllByOrderByIdDesc()
        .stream()
        .map(CustomerCatalogMapper::category)
        .toList();
    }

    @Override
    @Transactional

    // [S2-07] Nút Thêm danh mục | Gia Anh
    public CategoryResponse create(CategoryRequest request) {

        if (categories.existsByNameIgnoreCase(request.name().strip())) {
            throw new SharedApiException(
            HttpStatus.CONFLICT,
            "Tên danh mục đã tồn tại"
            );
        }

        Category category = new Category();
        apply(category, request);

        return CustomerCatalogMapper.category(
        categories.saveAndFlush(category)
        );
    }

    @Override
    @Transactional

    // [S2-07] Nút Lưu chỉnh sửa danh mục | Gia Anh
    public CategoryResponse update(Long id, CategoryRequest request) {

        Category category = find(id);

        if (!category.name.equalsIgnoreCase(request.name().strip())
        && categories.existsByNameIgnoreCase(request.name().strip())) {

            throw new SharedApiException(
            HttpStatus.CONFLICT,
            "Tên danh mục đã tồn tại"
            );
        }

        apply(category, request);

        return CustomerCatalogMapper.category(
        categories.saveAndFlush(category)
        );
    }

    @Override
    @Transactional

    // [S2-07] Nút Ẩn danh mục | Gia Anh
    public CategoryResponse hide(Long id) {
        return updateVisibility(id, false);
    }

    @Override
    @Transactional

    // [S2-07] Nút Ẩn/Hiện danh mục | Gia Anh
    public CategoryResponse updateVisibility(Long id, boolean active) {
        Category category = find(id);
        category.active = active;
        return CustomerCatalogMapper.category(categories.saveAndFlush(category));
    }

    // [S2-07] Tìm danh mục đang được chọn | Gia Anh
    private Category find(Long id) {
        return categories.findById(id)
        .orElseThrow(() -> new SharedApiException(
        HttpStatus.NOT_FOUND,
        "Không tìm thấy danh mục"
        ));
    }

    // [S2-07] Đọc các trường trong biểu mẫu danh mục | Gia Anh
    private void apply(Category c, CategoryRequest r) {
        c.name = r.name().strip();
        c.description = r.description();
        c.active = r.active();
    }
}
