/**
 * Task: S2-08 | Gia Anh
 */
package vn.cyberphone.catalog.service.impl;




import vn.cyberphone.catalog.dto.AdminDtos.ProductRequest;
import vn.cyberphone.catalog.dto.AdminDtos.VariantRequest;
import vn.cyberphone.catalog.dto.CatalogDtos.ProductDetailResponse;
import vn.cyberphone.catalog.dto.CatalogDtos.VariantResponse;
import vn.cyberphone.catalog.entity.Product;
import vn.cyberphone.catalog.entity.ProductVariant;
import vn.cyberphone.catalog.repository.AdminCategoryRepository;
import vn.cyberphone.catalog.repository.AdminProductRepository;
import vn.cyberphone.catalog.repository.AdminProductVariantRepository;
import vn.cyberphone.catalog.service.AdminProductService;
import vn.cyberphone.exception.SharedApiException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminProductServiceImpl implements AdminProductService {

    private final AdminProductRepository products;
    private final AdminProductVariantRepository variants;
    private final AdminCategoryRepository categories;

    // [S2-08] Khởi tạo và liên kết Repository/Service cho nghiệp vụ | Gia Anh
    public AdminProductServiceImpl(
    AdminProductRepository products,
    AdminProductVariantRepository variants,
    AdminCategoryRepository categories) {

        this.products = products;
        this.variants = variants;
        this.categories = categories;
    }

    @Override
    @Transactional(readOnly = true)

    // [S2-08] Bảng Quản lý sản phẩm; ô tìm kiếm và bộ lọc | Gia Anh
    public List<ProductDetailResponse> list() {
        return products.findAll(
        org.springframework.data.domain.Sort.by(
        org.springframework.data.domain.Sort.Direction.DESC,
        "id"
        )
        )
        .stream()
        .map(p -> CustomerCatalogMapper.detail(p, false))
        .toList();
    }

    @Override
    @Transactional(readOnly = true)

    // [S2-08] Mở chi tiết sản phẩm để sửa | Gia Anh
    public ProductDetailResponse get(Long id) {
        return CustomerCatalogMapper.detail(findProduct(id), false);
    }

    @Override
    @Transactional

    // [S2-08] Nút Thêm sản phẩm | Gia Anh
    public ProductDetailResponse create(ProductRequest request) {

        Product p = new Product();
        apply(p, request);

        products.saveAndFlush(p);

        return CustomerCatalogMapper.detail(p, false);
    }

    @Override
    @Transactional

    // [S2-08] Nút Lưu sản phẩm | Gia Anh
    public ProductDetailResponse update(Long id, ProductRequest request) {

        Product p = findProduct(id);
        apply(p, request);

        products.saveAndFlush(p);

        return CustomerCatalogMapper.detail(p, false);
    }

    @Override
    @Transactional

    // [S2-08] Nút Ẩn sản phẩm | Gia Anh
    public ProductDetailResponse hide(Long id) {
        return updateVisibility(id, false);
    }

    @Override
    @Transactional

    // [S2-08] Nút Ẩn/Hiện sản phẩm | Gia Anh
    public ProductDetailResponse updateVisibility(Long id, boolean active) {
        Product p = findProduct(id);
        p.active = active;
        products.saveAndFlush(p);
        return CustomerCatalogMapper.detail(p, false);
    }

    @Override
    @Transactional

    // [S2-08] Nút Thêm SKU/biến thể | Gia Anh
    public VariantResponse createVariant(
    Long productId,
    VariantRequest request) {

        if (variants.existsBySkuIgnoreCase(request.sku().strip())) {
            throw new SharedApiException(
            HttpStatus.CONFLICT,
            "SKU đã tồn tại"
            );
        }

        ProductVariant v = new ProductVariant();
        v.product = findProduct(productId);

        apply(v, request);
        variants.saveAndFlush(v);

        // Stock quantity comes from the SQL DEFAULT 0;
        // read from DB in a new request if needed.
        return CustomerCatalogMapper.variant(v);
    }

    @Override
    @Transactional

    // [S2-08] Nút Lưu chỉnh sửa SKU | Gia Anh
    public VariantResponse updateVariant(
    Long id,
    VariantRequest request) {

        ProductVariant v = findVariant(id);

        if (!v.sku.equalsIgnoreCase(request.sku().strip())
        && variants.existsBySkuIgnoreCase(request.sku().strip())) {

            throw new SharedApiException(
            HttpStatus.CONFLICT,
            "SKU đã tồn tại"
            );
        }

        apply(v, request);
        variants.saveAndFlush(v);

        return CustomerCatalogMapper.variant(v);
    }

    @Override
    @Transactional

    // [S2-08] Nút Ẩn biến thể SKU | Gia Anh
    public VariantResponse hideVariant(Long id) {
        return updateVariantVisibility(id, false);
    }

    @Override
    @Transactional

    // [S2-08] Nút Ẩn/Hiện biến thể SKU | Gia Anh
    public VariantResponse updateVariantVisibility(Long id, boolean active) {
        ProductVariant v = findVariant(id);
        v.status = active ? "ACTIVE" : "HIDDEN";
        variants.saveAndFlush(v);
        return CustomerCatalogMapper.variant(v);
    }

    // [S2-08] Lấy sản phẩm cha khi chỉnh sửa SKU | Gia Anh
    private Product findProduct(Long id) {
        return products.findById(id)
        .orElseThrow(() -> new SharedApiException(
        HttpStatus.NOT_FOUND,
        "Không tìm thấy sản phẩm"
        ));
    }

    // [S2-08] Lấy SKU đang chỉnh sửa | Gia Anh
    private ProductVariant findVariant(Long id) {
        return variants.findById(id)
        .orElseThrow(() -> new SharedApiException(
        HttpStatus.NOT_FOUND,
        "Không tìm thấy SKU"
        ));
    }

    // [S2-08] Cập nhật thông tin từ form sản phẩm/SKU | Gia Anh
    private void apply(Product p, ProductRequest r) {

        p.category = categories.findById(r.categoryId())
        .orElseThrow(() -> new SharedApiException(
        HttpStatus.BAD_REQUEST,
        "Danh mục không tồn tại"
        ));

        p.name = r.name().strip();
        p.brand = r.brand();
        p.description = r.description();
        p.active = r.active();
    }

    // [S2-08] Cập nhật thông tin từ form sản phẩm/SKU | Gia Anh
    private void apply(ProductVariant v, VariantRequest r) {

        v.sku = r.sku().strip();
        v.color = r.color();
        v.storage = r.storage();
        v.ram = r.ram();
        v.price = r.price();
        v.imageUrl = r.imageUrl();
        v.status = r.status() == null ? "ACTIVE" : r.status();
    }
}
