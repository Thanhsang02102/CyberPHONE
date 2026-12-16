/**
 * Task: S4-01 | Dũng
 */
package vn.cyberphone.order.dto;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public final class OrderDtos {
    // [S4-01] Khởi tạo lớp và các phụ thuộc cần thiết | Dũng
    private OrderDtos() {
    }

    public record CartLine(@NotNull @Positive Long variantId,
    @Min(1) @Max(100) int quantity) {
    }

    public record CheckoutRequest(
    @NotBlank @Size(max = 150) String fullName,
    @NotBlank @Pattern(regexp = "^[0-9+() .-]{8,20}$") String phone,
    @Size(max = 500) String address,
    @NotBlank String fulfillment,
    @NotBlank String paymentMethod,
    @Size(max = 50) String discountCode,
    @NotEmpty @Size(max = 40) List<@NotNull @Valid CartLine> items) {
    }

    public record CancelRequest(@NotBlank @Size(min = 5, max = 500) String reason) {
    }

    public record StatusRequest(@NotBlank String action, @Size(max = 500) String note) {
    }
}
