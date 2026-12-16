/**
 * Task: S2-04 | Trí
 */
package vn.cyberphone.account.dto;

import jakarta.validation.constraints.*;
public final class ProfileDtos {

    // [S2-04] Khởi tạo lớp và các phụ thuộc cần thiết | Trí
    private ProfileDtos() {
    }

    public record ProfileResponse(
    Long id,
    String username,
    String email,
    String fullName,
    String phone,
    String address
    ) {
    }

    public record UpdateProfileRequest(
    @NotBlank
    @Size(min = 2, max = 150)
    String fullName,

    @NotBlank
    @Pattern(regexp = "^[0-9+() .-]{8,20}$")
    String phone,

    @Size(max = 500)
    String address
    ) {
    }
}
