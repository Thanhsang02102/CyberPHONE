/**
 * Task: S2-04 | Trí
 */
package vn.cyberphone.account.service.impl;




import vn.cyberphone.account.dto.ProfileDtos.ProfileResponse;
import vn.cyberphone.account.dto.ProfileDtos.UpdateProfileRequest;
import vn.cyberphone.account.entity.Customer;
import vn.cyberphone.account.entity.User;
import vn.cyberphone.account.repository.AdminUserRepository;
import vn.cyberphone.account.repository.CustomerProfileRepository;
import vn.cyberphone.account.service.CustomerProfileService;
import vn.cyberphone.exception.SharedApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerProfileServiceImpl implements CustomerProfileService {

    private final AdminUserRepository users;
    private final CustomerProfileRepository customers;

    // [S2-04] Khởi tạo và liên kết Repository/Service cho nghiệp vụ | Trí
    public CustomerProfileServiceImpl(
    AdminUserRepository users,
    CustomerProfileRepository customers) {

        this.users = users;
        this.customers = customers;
    }

    @Override
    @Transactional(readOnly = true)

    // [S2-04] Đọc thông tin trong form Hồ sơ | Trí
    public ProfileResponse getMyProfile(Long id) {

        User u = users.findById(id)
        .orElseThrow(() -> new SharedApiException(
        HttpStatus.NOT_FOUND,
        "Tài khoản không tồn tại"
        ));

        Customer c = customers.findByUserId(id)
        .orElse(null);

        return response(u, c);
    }

    @Override
    @Transactional

    // [S2-04] Nút Lưu sửa hồ sơ | Trí
    public ProfileResponse updateMyProfile(
    Long id,
    UpdateProfileRequest request) {

        User u = users.findById(id)
        .orElseThrow(() -> new SharedApiException(
        HttpStatus.NOT_FOUND,
        "Tài khoản không tồn tại"
        ));

        Customer c = customers.findByUserId(id)
        .orElseGet(() -> {
            Customer created = new Customer();
            created.user = u;
            return created;
        }
        );

        u.fullName = request.fullName().strip();
        u.phone = request.phone().strip();

        c.fullName = u.fullName;
        c.phone = u.phone;
        c.address = request.address();

        users.save(u);
        customers.save(c);

        return response(u, c);
    }

    // [S2-04] Xử lý chức năng response của CustomerProfile | Trí
    private ProfileResponse response(User u, Customer c) {
        return new ProfileResponse(
        u.id,
        u.username,
        u.email,
        u.fullName,
        u.phone,
        c == null ? null : c.address
        );
    }
}
