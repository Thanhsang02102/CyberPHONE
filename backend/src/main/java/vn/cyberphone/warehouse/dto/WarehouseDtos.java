/**
 * Task: S4-03 | Sang
 */
package vn.cyberphone.warehouse.dto;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public final class WarehouseDtos {
    // [S4-03] Khởi tạo lớp và các phụ thuộc cần thiết | Sang
    private WarehouseDtos() {
    }

    public record StockLine(@NotNull @Positive Long variantId,
    @Min(1) @Max(100000) int quantity,
    @NotNull @DecimalMin("0.00") BigDecimal unitCost) {
    }

    public record ReceiptRequest(@NotNull @Positive Long supplierId,
    @NotEmpty @Size(max = 100) List<@Valid StockLine> items) {
    }

    public record ManualIssueRequest(@NotEmpty @Size(max = 100) List<@Valid StockLine> items) {
    }

    public record SupplierRequest(@NotBlank @Size(max = 200) String name,
    @Size(max = 20) String phone, @Size(max = 500) String address,
    @Email @Size(max = 254) String email) {
    }
}
