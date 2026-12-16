/**
 * Task: S2-05 | Gia Anh
 */
package vn.cyberphone.catalog.dto;

import java.math.BigDecimal;
import java.util.List;
public final class CatalogDtos {

    // [S2-05] Khởi tạo lớp và các phụ thuộc cần thiết | Gia Anh
    private CatalogDtos() {
    }

    public record CategoryResponse(
    Long id,
    String name,
    String description,
    boolean active
    ) {
    }

    public record VariantResponse(
    Long id,
    String sku,
    String color,
    String storage,
    String ram,
    BigDecimal price,
    Integer stockQuantity,
    Integer availableQuantity,
    String imageUrl,
    String status
    ) {
    }

    public record ProductSummaryResponse(
    Long id,
    Long categoryId,
    String categoryName,
    String name,
    String brand,
    BigDecimal minPrice,
    String imageUrl
    ) {
    }

    public record ProductDetailResponse(
    Long id,
    Long categoryId,
    String categoryName,
    String name,
    String brand,
    String description,
    boolean active,
    List<VariantResponse> variants
    ) {
    }

    public record ProductSearchCriteria(
    String q,
    Long categoryId,
    BigDecimal minPrice,
    BigDecimal maxPrice
    ) {
    }
}
