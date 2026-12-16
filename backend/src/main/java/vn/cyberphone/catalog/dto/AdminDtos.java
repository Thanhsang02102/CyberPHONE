/**
 * Task: S2-14 | Trí
 */
package vn.cyberphone.catalog.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.*;
public final class AdminDtos {

    // [S2-14] Khởi tạo lớp và các phụ thuộc cần thiết | Trí
    private AdminDtos() {
    }

    public record CategoryRequest(
    @NotBlank
    @Size(max = 150)
    String name,

    @Size(max = 4000)
    String description,

    boolean active
    ) {
    }

    public record ProductRequest(
    @NotNull
    Long categoryId,

    @NotBlank
    @Size(max = 200)
    String name,

    @Size(max = 100)
    String brand,

    @Size(max = 4000)
    String description,

    boolean active
    ) {
    }

    public record VariantRequest(
    @NotBlank
    @Size(max = 100)
    String sku,

    @Size(max = 100)
    String color,

    @Size(max = 50)
    String storage,

    @Size(max = 50)
    String ram,

    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 16, fraction = 2)
    BigDecimal price,

    @Size(max = 1000)
    String imageUrl,

    @Pattern(regexp = "ACTIVE|HIDDEN")
    String status
    ) {
    }
}
