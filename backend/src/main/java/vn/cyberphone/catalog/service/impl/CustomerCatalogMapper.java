/**
 * Task: S2-05 | Gia Anh
 */
package vn.cyberphone.catalog.service.impl;




import vn.cyberphone.catalog.dto.CatalogDtos.CategoryResponse;
import vn.cyberphone.catalog.dto.CatalogDtos.ProductDetailResponse;
import vn.cyberphone.catalog.dto.CatalogDtos.ProductSummaryResponse;
import vn.cyberphone.catalog.dto.CatalogDtos.VariantResponse;
import vn.cyberphone.catalog.entity.Category;
import vn.cyberphone.catalog.entity.Product;
import vn.cyberphone.catalog.entity.ProductVariant;
import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

public final class CustomerCatalogMapper {

    // [S2-05] Khởi tạo và liên kết Repository/Service cho nghiệp vụ | Gia Anh
    private CustomerCatalogMapper() {
    }

    // [S2-05] Xử lý chức năng category của CustomerCatalogMapper | Gia Anh
    public static CategoryResponse category(Category c) {
        return new CategoryResponse(
        c.id,
        c.name,
        c.description,
        c.active
        );
    }

    // [S2-05] Xử lý chức năng variant của CustomerCatalogMapper | Gia Anh
    public static VariantResponse variant(ProductVariant v) {
        return new VariantResponse(
        v.id,
        v.sku,
        v.color,
        v.storage,
        v.ram,
        v.price,
        v.stockQuantity,
        v.stockQuantity == null ? 0 :
        Math.max(0, v.stockQuantity - (v.reservedQuantity == null ? 0 : v.reservedQuantity)),
        v.imageUrl,
        v.status
        );
    }

    // [S2-05] Trang Chi tiết sản phẩm | Gia Anh
    public static ProductDetailResponse detail(
    Product p,
    boolean publicOnly) {

        List<VariantResponse> vs = p.variants.stream()
        .filter(v -> !publicOnly || "ACTIVE".equals(v.status))
        .sorted(Comparator.comparing(v -> v.id))
        .map(CustomerCatalogMapper::variant)
        .toList();

        return new ProductDetailResponse(
        p.id,
        p.getCategory().getId(),
        p.getCategory().getName(),
        p.name,
        p.brand,
        p.description,
        p.active,
        vs
        );
    }

    // [S2-05] Xử lý chức năng summary của CustomerCatalogMapper | Gia Anh
    public static ProductSummaryResponse summary(Product p) {

        List<ProductVariant> available = p.variants.stream()
        .filter(v -> "ACTIVE".equals(v.status))
        .sorted(Comparator.comparing(v -> v.price))
        .toList();

        BigDecimal min = available.isEmpty()
        ? null
        : available.get(0).price;

        String image = available.stream()
        .map(v -> v.imageUrl)
        .filter(s -> s != null && !s.isBlank())
        .findFirst()
        .orElse(null);

        return new ProductSummaryResponse(
        p.id,
        p.getCategory().getId(),
        p.getCategory().getName(),
        p.name,
        p.brand,
        min,
        image
        );
    }
}
