/**
 * Task: S2-07 | Gia Anh
 */
package vn.cyberphone.catalog.restController;




import vn.cyberphone.catalog.dto.AdminDtos.CategoryRequest;
import vn.cyberphone.catalog.dto.CatalogDtos.CategoryResponse;
import vn.cyberphone.catalog.service.AdminCategoryService;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/categories")
public class AdminCategoryRestController {

    private final AdminCategoryService service;

    // [S2-07] Khởi tạo lớp và các phụ thuộc cần thiết | Gia Anh
    public AdminCategoryRestController(AdminCategoryService service) {
        this.service = service;
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'CATEGORY_VIEW')")
    @GetMapping

    // [S2-07] Bảng Danh mục và bộ lọc danh mục; API GET / | Gia Anh
    public List<CategoryResponse> list() {
        return service.list();
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'CATEGORY_CREATE')")
    @PostMapping

    // [S2-07] Nút Thêm danh mục; API POST / | Gia Anh
    public ResponseEntity<CategoryResponse> create(
    @Valid @RequestBody CategoryRequest body) {

        return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(service.create(body));
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'CATEGORY_UPDATE')")
    @PutMapping("/{id}")

    // [S2-07] Nút Lưu chỉnh sửa danh mục; API PUT /{id} | Gia Anh
    public CategoryResponse update(
    @PathVariable Long id,
    @Valid @RequestBody CategoryRequest body) {

        return service.update(id, body);
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'CATEGORY_UPDATE')")
    @PatchMapping("/{id}/visibility")

    // [S2-07] Nút Ẩn/Hiện danh mục; API PATCH /{id}/visibility | Gia Anh
    public CategoryResponse visibility(@PathVariable Long id, @RequestBody VisibilityRequest req) {
        return service.updateVisibility(id, req.active());
    }

    // [S2-07] Dữ liệu gửi từ giao diện| Gia Anh
    public record VisibilityRequest(boolean active) {
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'CATEGORY_UPDATE')")
    @PatchMapping("/{id}/hide")

    // [S2-07] Nút Ẩn danh mục; API PATCH /{id}/hide | Gia Anh
    public CategoryResponse hide(@PathVariable Long id) {
        return service.hide(id);
    }
}
