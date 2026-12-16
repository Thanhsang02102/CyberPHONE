/**
 * Task: S2-02 | Trí
 */
package vn.cyberphone.account.service.impl;




import vn.cyberphone.account.dto.AuthDtos.LoginRequest;
import vn.cyberphone.account.dto.AuthDtos.QuickRegisterRequest;
import vn.cyberphone.account.dto.AuthDtos.RegisterRequest;
import vn.cyberphone.account.dto.AuthDtos.TokenResponse;
import vn.cyberphone.account.dto.AuthDtos.UserResponse;
import vn.cyberphone.account.entity.Customer;
import vn.cyberphone.account.entity.Role;
import vn.cyberphone.account.entity.User;
import vn.cyberphone.account.repository.AdminRoleRepository;
import vn.cyberphone.account.repository.AdminUserRepository;
import vn.cyberphone.account.repository.CustomerProfileRepository;
import vn.cyberphone.account.service.CustomerAuthService;
import vn.cyberphone.exception.SharedApiException;
import vn.cyberphone.security.JwtService;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerAuthServiceImpl implements CustomerAuthService {

    private final AdminUserRepository users;
    private final AdminRoleRepository roles;
    private final CustomerProfileRepository customers;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    // [S2-02] Khởi tạo và liên kết Repository/Service cho nghiệp vụ | Trí
    public CustomerAuthServiceImpl(
    AdminUserRepository users,
    AdminRoleRepository roles,
    CustomerProfileRepository customers,
    PasswordEncoder encoder,
    JwtService jwt) {

        this.users = users;
        this.roles = roles;
        this.customers = customers;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @Override
    @Transactional

    // [S2-02] Nút Đăng ký tài khoản | Trí
    public UserResponse register(RegisterRequest request) {

        String username = request.username()
        .strip()
        .toLowerCase(Locale.ROOT);

        String email = request.email()
        .strip()
        .toLowerCase(Locale.ROOT);

        if (users.existsByUsernameIgnoreCase(username)
        || users.existsByEmailIgnoreCase(email)) {

            throw new SharedApiException(
            HttpStatus.CONFLICT,
            "Tên đăng nhập hoặc email đã tồn tại"
            );
        }

        Role customerRole = roles.findByRoleName("CUSTOMER")
        .orElseThrow(() -> new SharedApiException(
        HttpStatus.SERVICE_UNAVAILABLE,
        "Chưa cấu hình vai trò CUSTOMER"
        ));

        User user = new User();

        user.username = username;
        user.email = email;
        user.fullName = request.fullName().strip();
        user.phone = request.phone().strip();
        user.passwordHash = encoder.encode(request.password());
        user.roles.add(customerRole);

        // DB filtered unique indexes remain the final
        // race-condition guard.
        users.saveAndFlush(user);

        Customer customer = new Customer();

        customer.user = user;
        customer.fullName = user.fullName;
        customer.phone = user.phone;

        customers.saveAndFlush(customer);

        return toUser(user);
    }

    @Override
    @Transactional

    // [S2-02] Nút Đăng ký nhanh ở Checkout | Trí
    public TokenResponse quickRegister(QuickRegisterRequest request) {
        String login = request.login().strip().toLowerCase(Locale.ROOT);
        boolean byEmail = login.contains("@");
        if (byEmail && !login.matches("^[a-z0-9._%+-]+@[a-z0-9.-]+[.][a-z]{2,}$")) {
            throw new SharedApiException(HttpStatus.BAD_REQUEST, "Email không hợp lệ");
        }
        if (!byEmail && !login.matches("^[a-z0-9_][a-z0-9_.-]{2,99}$")) {
            throw new SharedApiException(HttpStatus.BAD_REQUEST, "Tên đăng nhập chỉ gồm chữ thường, số, dấu chấm, gạch dưới hoặc gạch ngang (3–100 ký tự)");
        }
        if (byEmail && users.existsByEmailIgnoreCase(login) || !byEmail && users.existsByUsernameIgnoreCase(login)) {
            throw new SharedApiException(HttpStatus.CONFLICT, "Tên đăng nhập hoặc email đã tồn tại. Hãy đăng nhập.");
        }
        Role role = roles.findByRoleName("CUSTOMER")
        .orElseThrow(() -> new SharedApiException(HttpStatus.SERVICE_UNAVAILABLE, "Chưa có vai trò CUSTOMER"));
        User u = new User();
        if (byEmail) {
            u.email = login;
            // Avoid colliding with usernames while keeping a reproducible, editable name.
            String stem = login.substring(0, login.indexOf('@')).replaceAll("[^a-z0-9]", "");
            if (stem.length()<3) stem = "customer" + stem;
            String candidate = stem.substring(0, Math.min(stem.length(), 50));
            while (users.existsByUsernameIgnoreCase(candidate)) {
                candidate = "customer" + java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 12);
            }
            u.username = candidate;
        }
        else {
            u.username = login;
            u.email = null;
        }
        // This is a temporary display label, NOT an invented recipient name.
        u.fullName = u.username;
        u.phone = null;
        u.passwordHash = encoder.encode(request.password());
        u.roles.add(role);
        users.saveAndFlush(u);
        // Customer needs a real phone. It is created on the first successful checkout.
        return new TokenResponse(jwt.issue(u), "Bearer", jwt.expiresInSeconds(), toUser(u));
    }

    @Override
    @Transactional(readOnly = true)

    // [S2-02] Nút Đăng nhập | Trí
    public TokenResponse login(LoginRequest request) {

        String login = request.login().strip();

        User u = users.findByUsernameIgnoreCaseOrEmailIgnoreCase(
        login,
        login
        ).orElseThrow(() -> new SharedApiException(
        HttpStatus.UNAUTHORIZED,
        "Thông tin đăng nhập không đúng"
        ));

        if (!u.active
        || !"LOCAL".equals(u.authProvider)
        || u.passwordHash == null
        || !encoder.matches(request.password(), u.passwordHash)) {

            throw new SharedApiException(
            HttpStatus.UNAUTHORIZED,
            "Thông tin đăng nhập không đúng"
            );
        }

        return new TokenResponse(
        jwt.issue(u),
        "Bearer",
        jwt.expiresInSeconds(),
        toUser(u)
        );
    }

    // [S2-02] Trả thông tin tài khoản sau xác thực | Trí
    private UserResponse toUser(User user) {

        return new UserResponse(
        user.id,
        user.username,
        user.email,
        user.fullName,
        user.roles.stream()
        .map(r -> r.roleName)
        .sorted()
        .toList()
        );
    }
}
