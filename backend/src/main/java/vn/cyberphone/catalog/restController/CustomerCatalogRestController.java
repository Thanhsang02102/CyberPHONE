/**
 * Task: S2-05 | Gia Anh
 */
package vn.cyberphone.catalog.restController;




import vn.cyberphone.catalog.dto.CatalogDtos.CategoryResponse;
import vn.cyberphone.catalog.dto.CatalogDtos.ProductDetailResponse;
import vn.cyberphone.catalog.dto.CatalogDtos.ProductSearchCriteria;
import vn.cyberphone.catalog.dto.CatalogDtos.ProductSummaryResponse;
import vn.cyberphone.catalog.service.CustomerCatalogService;
import vn.cyberphone.exception.SharedApiException;
import java.math.BigDecimal;
import java.util.List;

import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class CustomerCatalogRestController {

    private final CustomerCatalogService service;

    // [S2-05] Khởi tạo lớp và các phụ thuộc cần thiết | Gia Anh
    public CustomerCatalogRestController(CustomerCatalogService service) {
        this.service = service;
    }

    @GetMapping("/categories")

    // [S2-05] Dropdown lọc Danh mục sản phẩm; API GET /categories | Gia Anh
    public List<CategoryResponse> categories() {
        return service.getCategories();
    }

    @GetMapping("/products")

    // [S2-05] Ô tìm kiếm; bộ lọc giá, danh mục, trạng thái và phân trang; API GET /products | Gia Anh
    public Page<ProductSummaryResponse> products(
    @RequestParam(required = false) String q,
    @RequestParam(required = false) Long categoryId,
    @RequestParam(required = false) BigDecimal minPrice,
    @RequestParam(required = false) BigDecimal maxPrice,
    @RequestParam(defaultValue = "newest") String sort,
    @RequestParam(defaultValue = "0") int page,
    @RequestParam(defaultValue = "12") int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new SharedApiException(
            HttpStatus.BAD_REQUEST,
            "Trang hoặc kích thước trang không hợp lệ"
            );
        }

        return service.searchProducts(
        new ProductSearchCriteria(q, categoryId, minPrice, maxPrice),
        sort,
        PageRequest.of(page, size)
        );
    }

    @GetMapping("/products/{id}")

    // [S2-05] Trang Chi tiết sản phẩm; API GET /products/{id} | Gia Anh
    public ProductDetailResponse detail(@PathVariable Long id) {
        return service.getProductDetail(id);
    }
}
