/**
 * Task: S2-04 | Trí
 */
package vn.cyberphone.account.service.impl;




import static vn.cyberphone.common.util.SharedUtcTime.nowUtc;
import vn.cyberphone.account.entity.PasswordResetToken;
import vn.cyberphone.account.entity.User;
import vn.cyberphone.account.repository.AdminUserRepository;
import vn.cyberphone.account.repository.CustomerPasswordResetTokenRepository;
import vn.cyberphone.account.service.CustomerPasswordResetService;
import vn.cyberphone.exception.SharedApiException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.*;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Hashes reset tokens; locks token rows so concurrent uses cannot both succeed. */
@Service
public class CustomerPasswordResetServiceImpl implements CustomerPasswordResetService {
    private final CustomerPasswordResetTokenRepository resets;
    private final AdminUserRepository users;
    private final PasswordEncoder encoder;

    // [S2-04] Khởi tạo và liên kết Repository/Service cho nghiệp vụ | Trí
    public CustomerPasswordResetServiceImpl(CustomerPasswordResetTokenRepository resets,
    AdminUserRepository users, PasswordEncoder encoder) {
        this.resets = resets;
        this.users = users;
        this.encoder = encoder;
    }

    // [S2-04] Xử lý chức năng hash của CustomerPasswordReset | Trí
    private static String hash(String token) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
            .digest(token.getBytes(StandardCharsets.UTF_8)));
        }
        catch (Exception ex){
            throw new IllegalStateException(ex);
        }
    }

    @Override
    @Transactional

    // [S2-04] Tạo liên kết đặt lại mật khẩu | Trí
    public String issue(String email) {
        if (email==null || email.isBlank())
        throw new SharedApiException(HttpStatus.BAD_REQUEST,"Cần nhập email");
        Optional<User> found = users.findByEmailIgnoreCase(email.strip());
        if (found.isEmpty() || !found.get().active || !"LOCAL".equals(found.get().authProvider))return null;
        User account = users.findLockedById(found.get().id).orElseThrow();
        for (PasswordResetToken previous:resets.findByUserIdAndConsumedAtIsNull(account.id)) {
            previous.consumedAt = nowUtc();
            resets.save(previous);
        }
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        PasswordResetToken record = new PasswordResetToken();
        record.userId = account.id;
        record.tokenHash = hash(token);
        record.expiresAt = nowUtc().plusMinutes(15);
        record.createdAt = nowUtc();
        resets.saveAndFlush(record);
        return token;
    }

    @Override
    @Transactional

    // [S2-04] Xác nhận mật khẩu mới | Trí
    public void reset(String token, String password) {
        if (token==null || !token.matches("[A-Za-z0-9_-]{40,60}") ||
        password==null || password.length()<8 || password.length()>72)
        throw new SharedApiException(HttpStatus.BAD_REQUEST,"Token hoặc mật khẩu không hợp lệ (8–72 ký tự)");
        PasswordResetToken record = resets.findLockedByTokenHash(hash(token))
        .orElseThrow(() -> new SharedApiException(HttpStatus.BAD_REQUEST,
        "Liên kết đặt lại mật khẩu không hợp lệ hoặc đã hết hạn"));
        if (record.consumedAt!=null || !record.expiresAt.isAfter(nowUtc()))
        throw new SharedApiException(HttpStatus.BAD_REQUEST,"Liên kết đặt lại mật khẩu không hợp lệ hoặc đã hết hạn");
        User account = users.findLockedById(record.userId)
        .orElseThrow(() -> new SharedApiException(HttpStatus.BAD_REQUEST,"Tài khoản không hợp lệ"));
        if (!account.active || !"LOCAL".equals(account.authProvider))
        throw new SharedApiException(HttpStatus.BAD_REQUEST,"Tài khoản không hợp lệ");
        record.consumedAt = nowUtc();
        account.passwordHash = encoder.encode(password);
        resets.saveAndFlush(record);
        users.saveAndFlush(account);
    }
}
