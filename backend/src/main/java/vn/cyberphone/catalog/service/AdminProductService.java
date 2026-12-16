/**
 * Task: S2-08 | Gia Anh
 */
package vn.cyberphone.catalog.service;




import vn.cyberphone.catalog.dto.AdminDtos.ProductRequest;
import vn.cyberphone.catalog.dto.AdminDtos.VariantRequest;
import vn.cyberphone.catalog.dto.CatalogDtos.ProductDetailResponse;
import vn.cyberphone.catalog.dto.CatalogDtos.VariantResponse;
import java.util.List;

public interface AdminProductService {

    // [S2-08] Bảng sản phẩm; ô tìm kiếm và bộ lọc | Gia Anh
    List<ProductDetailResponse> list();

    // [S2-08] Xem chi tiết sản phẩm trong form Sửa | Gia Anh
    ProductDetailResponse get(Long id);

    // [S2-08] Nút Thêm sản phẩm | Gia Anh
    ProductDetailResponse create(ProductRequest request);

    // [S2-08] Nút Sửa sản phẩm và Lưu | Gia Anh
    ProductDetailResponse update(Long id, ProductRequest request);

    // [S2-08] Nút Ẩn sản phẩm | Gia Anh
    ProductDetailResponse hide(Long id);

    // [S2-08] Nút Ẩn/Hiện sản phẩm | Gia Anh
    ProductDetailResponse updateVisibility(Long id, boolean active);

    // [S2-08] Nút + SKU để thêm biến thể | Gia Anh
    VariantResponse createVariant(
    Long productId,
    VariantRequest request
    );

    // [S2-08] Nút Sửa thông tin SKU | Gia Anh
    VariantResponse updateVariant(
    Long id,
    VariantRequest request
    );

    // [S2-08] Nút Ẩn biến thể SKU | Gia Anh
    VariantResponse hideVariant(Long id);

    // [S2-08] Nút Ẩn/Hiện biến thể SKU | Gia Anh
    VariantResponse updateVariantVisibility(Long id, boolean active);
}
