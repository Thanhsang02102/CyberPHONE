/**
 * Task: S2-02 | Trí
 */
package vn.cyberphone.account.service;




import vn.cyberphone.account.dto.AuthDtos.LoginRequest;
import vn.cyberphone.account.dto.AuthDtos.QuickRegisterRequest;
import vn.cyberphone.account.dto.AuthDtos.RegisterRequest;
import vn.cyberphone.account.dto.AuthDtos.TokenResponse;
import vn.cyberphone.account.dto.AuthDtos.UserResponse;
public interface CustomerAuthService {

    // [S2-02] Form Đăng ký tài khoản | Trí
    UserResponse register(RegisterRequest request);

    // [S2-02] Nút Đăng nhập | Trí
    TokenResponse login(LoginRequest request);

    // [S2-02] Đăng ký nhanh khi thanh toán | Trí
    TokenResponse quickRegister(QuickRegisterRequest request);
}
