/**
 * Task: S2-08 | Gia Anh
 */
package vn.cyberphone.catalog.restController;




import vn.cyberphone.catalog.dto.AdminDtos.ProductRequest;
import vn.cyberphone.catalog.dto.AdminDtos.VariantRequest;
import vn.cyberphone.catalog.dto.CatalogDtos.ProductDetailResponse;
import vn.cyberphone.catalog.dto.CatalogDtos.VariantResponse;
import vn.cyberphone.catalog.service.AdminProductService;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
public class AdminProductRestController {

    private final AdminProductService service;

    // [S2-08] Khởi tạo lớp và các phụ thuộc cần thiết | Gia Anh
    public AdminProductRestController(AdminProductService service) {
        this.service = service;
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'PRODUCT_VIEW')")
    @GetMapping("/products")

    // [S2-08] Bảng Quản lý sản phẩm; ô tìm kiếm và bộ lọc; API GET /products | Gia Anh
    public List<ProductDetailResponse> list() {
        return service.list();
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'PRODUCT_VIEW')")
    @GetMapping("/products/{id}")

    // [S2-08] Mở chi tiết sản phẩm để sửa; API GET /products/{id} | Gia Anh
    public ProductDetailResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'PRODUCT_CREATE')")
    @PostMapping("/products")

    // [S2-08] Nút Thêm sản phẩm; API POST /products | Gia Anh
    public ResponseEntity<ProductDetailResponse> create(
    @Valid @RequestBody ProductRequest body) {

        return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(service.create(body));
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'PRODUCT_UPDATE')")
    @PutMapping("/products/{id}")

    // [S2-08] Nút Lưu sản phẩm; API PUT /products/{id} | Gia Anh
    public ProductDetailResponse update(
    @PathVariable Long id,
    @Valid @RequestBody ProductRequest body) {

        return service.update(id, body);
    }

    // [S2-08] Dữ liệu gửi từ giao diện| Gia Anh
    public record VisibilityRequest(boolean active) {
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'PRODUCT_UPDATE')")
    @PatchMapping("/products/{id}/visibility")

    // [S2-08] Nút Ẩn/Hiện sản phẩm; API PATCH /products/{id}/visibility | Gia Anh
    public ProductDetailResponse visibility(@PathVariable Long id, @RequestBody VisibilityRequest req) {
        return service.updateVisibility(id, req.active());
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'PRODUCT_UPDATE')")
    @PatchMapping("/products/{id}/hide")

    // [S2-08] Nút Ẩn sản phẩm; API PATCH /products/{id}/hide | Gia Anh
    public ProductDetailResponse hide(@PathVariable Long id) {
        return service.hide(id);
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'PRODUCT_CREATE')")
    @PostMapping("/products/{id}/variants")

    // [S2-08] Nút Thêm SKU/biến thể; API POST /products/{id}/variants | Gia Anh
    public ResponseEntity<VariantResponse> createVariant(
    @PathVariable Long id,
    @Valid @RequestBody VariantRequest body) {

        return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(service.createVariant(id, body));
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'PRODUCT_UPDATE')")
    @PutMapping("/variants/{id}")

    // [S2-08] Nút Lưu chỉnh sửa SKU; API PUT /variants/{id} | Gia Anh
    public VariantResponse updateVariant(
    @PathVariable Long id,
    @Valid @RequestBody VariantRequest body) {

        return service.updateVariant(id, body);
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'PRODUCT_UPDATE')")
    @PatchMapping("/variants/{id}/visibility")

    // [S2-08] Nút Ẩn/Hiện biến thể SKU; API PATCH /variants/{id}/visibility | Gia Anh
    public VariantResponse variantVisibility(@PathVariable Long id, @RequestBody VisibilityRequest req) {
        return service.updateVariantVisibility(id, req.active());
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'PRODUCT_UPDATE')")
    @PatchMapping("/variants/{id}/hide")

    // [S2-08] Nút Ẩn biến thể SKU; API PATCH /variants/{id}/hide | Gia Anh
    public VariantResponse hideVariant(@PathVariable Long id) {
        return service.hideVariant(id);
    }
}
