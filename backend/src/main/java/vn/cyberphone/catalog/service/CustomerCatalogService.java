/**
 * Task: S2-05 | Gia Anh
 */
package vn.cyberphone.catalog.service;




import vn.cyberphone.catalog.dto.CatalogDtos.CategoryResponse;
import vn.cyberphone.catalog.dto.CatalogDtos.ProductDetailResponse;
import vn.cyberphone.catalog.dto.CatalogDtos.ProductSearchCriteria;
import vn.cyberphone.catalog.dto.CatalogDtos.ProductSummaryResponse;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CustomerCatalogService {

    // [S2-05] Trang Cửa hàng: tìm kiếm, lọc giá/danh mục, sắp xếp và phân trang | Gia Anh
    Page<ProductSummaryResponse> searchProducts(
    ProductSearchCriteria criteria,
    String sort,
    Pageable pageable
    );

    // [S2-05] Trang Chi tiết sản phẩm | Gia Anh
    ProductDetailResponse getProductDetail(Long productId);

    // [S2-05] Dropdown lọc danh mục sản phẩm | Gia Anh
    List<CategoryResponse> getCategories();
}
