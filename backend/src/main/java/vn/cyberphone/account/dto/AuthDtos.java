/**
 * Task: S2-02 | Trí
 */
package vn.cyberphone.account.dto;

import java.util.List;

import jakarta.validation.constraints.*;
public final class AuthDtos {

    // [S2-02] Khởi tạo lớp và các phụ thuộc cần thiết | Trí
    private AuthDtos() {
    }

    public record RegisterRequest(
    @NotBlank
    @Size(min = 3, max = 100)
    String username,

    @NotBlank
    @Email
    @Size(max = 254)
    String email,

    @NotBlank
    @Size(min = 2, max = 150)
    String fullName,

    @NotBlank
    @Size(min = 8, max = 72)
    String password,

    @NotBlank
    @Pattern(regexp = "^[0-9+() .-]{8,20}$")
    String phone
    ) {
    }

    /** Minimal pre-checkout signup: email OR username, password. No synthetic contact details. */

    public record QuickRegisterRequest(
    @NotBlank @Size(min = 3, max = 254) String login,
    @NotBlank @Size(min = 8, max = 72) String password
    ) {
    }

    public record LoginRequest(
    @NotBlank
    String login,

    @NotBlank
    String password
    ) {
    }

    public record UserResponse(
    Long id,
    String username,
    String email,
    String fullName,
    List<String> roles
    ) {
    }

    public record TokenResponse(
    String accessToken,
    String tokenType,
    long expiresInSeconds,
    UserResponse user
    ) {
    }
}
