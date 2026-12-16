/**
 * Task: S2-04 | Trí
 */
package vn.cyberphone.account.service;

/** Single-use password reset contract. */
public interface CustomerPasswordResetService {

    // [S2-04] Form Quên mật khẩu: phát hành mã đặt lại | Trí
    String issue(String email);

    // [S2-04] Nút Đặt lại mật khẩu bằng mã hợp lệ | Trí
    void reset(String token, String password);
}
