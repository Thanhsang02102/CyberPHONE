/**
 * Task: S2-04 | Trí
 */
package vn.cyberphone.account.restController;




import vn.cyberphone.account.dto.ProfileDtos.ProfileResponse;
import vn.cyberphone.account.dto.ProfileDtos.UpdateProfileRequest;
import vn.cyberphone.account.service.CustomerProfileService;
import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/account/me")
public class CustomerProfileRestController {

    private final CustomerProfileService service;

    // [S2-04] Khởi tạo lớp và các phụ thuộc cần thiết | Trí
    public CustomerProfileRestController(CustomerProfileService service) {
        this.service = service;
    }

    @GetMapping("")

    // [S2-04] Trang Hồ sơ cá nhân; API GET /me | Trí
    public ProfileResponse me(Authentication authentication) {
        return service.getMyProfile(
        Long.valueOf(authentication.getName())
        );
    }

    @PutMapping("")

    // [S2-04] Nút Lưu thông tin cá nhân; API PUT /me | Trí
    public ProfileResponse update(
    Authentication authentication,
    @Valid @RequestBody UpdateProfileRequest body) {

        return service.updateMyProfile(
        Long.valueOf(authentication.getName()),
        body
        );
    }
}
