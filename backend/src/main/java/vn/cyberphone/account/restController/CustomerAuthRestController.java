/**
 * Task: S2-02 | Trí
 */
package vn.cyberphone.account.restController;




import vn.cyberphone.account.dto.AuthDtos.LoginRequest;
import vn.cyberphone.account.dto.AuthDtos.QuickRegisterRequest;
import vn.cyberphone.account.dto.AuthDtos.RegisterRequest;
import vn.cyberphone.account.dto.AuthDtos.TokenResponse;
import vn.cyberphone.account.dto.AuthDtos.UserResponse;
import vn.cyberphone.account.service.CustomerAuthService;
import jakarta.validation.Valid;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class CustomerAuthRestController {

    private final CustomerAuthService service;

    // [S2-02] Khởi tạo lớp và các phụ thuộc cần thiết | Trí
    public CustomerAuthRestController(CustomerAuthService service) {
        this.service = service;
    }

    @PostMapping("/register")

    // [S2-02] Nút Đăng ký tài khoản; API POST /register | Trí
    public ResponseEntity<UserResponse> register(
    @Valid @RequestBody RegisterRequest request) {

        return ResponseEntity
        .status(HttpStatus.CREATED)
        .body(service.register(request));
    }

    @PostMapping("/quick-register")

    // [S2-02] Nút Đăng ký nhanh ở Checkout; API POST /quick-register | Trí
    public ResponseEntity<TokenResponse> quickRegister(
    @Valid @RequestBody QuickRegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.quickRegister(request));
    }

    @PostMapping("/login")

    // [S2-02] Nút Đăng nhập; API POST /login | Trí
    public TokenResponse login(
    @Valid @RequestBody LoginRequest request) {

        return service.login(request);
    }
}
