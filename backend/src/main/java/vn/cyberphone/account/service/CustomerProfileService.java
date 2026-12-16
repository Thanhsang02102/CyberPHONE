/**
 * Task: S2-04 | Trí
 */
package vn.cyberphone.account.service;




import vn.cyberphone.account.dto.ProfileDtos.ProfileResponse;
import vn.cyberphone.account.dto.ProfileDtos.UpdateProfileRequest;
public interface CustomerProfileService {

    // [S2-04] Trang Hồ sơ cá nhân: đọc thông tin | Trí
    ProfileResponse getMyProfile(Long userId);

    // [S2-04] Nút Lưu chỉnh sửa hồ sơ | Trí
    ProfileResponse updateMyProfile(
    Long userId,
    UpdateProfileRequest request
    );
}
