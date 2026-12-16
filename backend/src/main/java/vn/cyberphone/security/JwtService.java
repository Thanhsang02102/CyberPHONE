/**
 * Task: S1-06 | Trí
 */
package vn.cyberphone.security;




import vn.cyberphone.account.entity.User;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
@Service
public class JwtService {

    private final SecretKey key;
    private final long ttlMinutes;

    // [S1-06] Đọc và kiểm tra khóa ký JWT, thời hạn token từ cấu hình | Trí
    public JwtService(
    @Value("${cyberphone.jwt-secret-base64}") String secret,
    @Value("${cyberphone.jwt-ttl-minutes}") long ttlMinutes) {

        if (ttlMinutes < 1 || ttlMinutes > 1440) {
            throw new IllegalArgumentException(
            "JWT TTL must be 1..1440 minutes"
            );
        }

        if (secret.isBlank()) {
            throw new IllegalArgumentException(
            "JWT_SECRET_BASE64 must be configured"
            );
        }

        byte[] bytes = Decoders.BASE64.decode(secret);

        if (bytes.length < 32) {
            throw new IllegalArgumentException(
            "JWT key requires at least 32 random bytes"
            );
        }

        this.key = Keys.hmacShaKeyFor(bytes);
        this.ttlMinutes = ttlMinutes;
    }

    // [S1-06] Phát hành JWT khi Đăng nhập/Đăng ký nhanh | Trí
    public String issue(User user) {
        Date now = new Date();

        return Jwts.builder()
        .subject(user.id.toString())
        .issuedAt(now)
        .expiration(
        new Date(now.getTime() + ttlMinutes * 60_000)
        )
        .signWith(key)
        .compact();
    }

    // [S1-06] Xác minh chữ ký, hạn dùng và lấy User ID từ JWT | Trí
    public Long verifyAndGetUserId(String token) {
        return Long.valueOf(
        Jwts.parser()
        .verifyWith(key)
        .build()
        .parseSignedClaims(token)
        .getPayload()
        .getSubject()
        );
    }

    // [S1-06] Cung cấp thời gian hết hạn JWT | Trí
    public long expiresInSeconds() {
        return ttlMinutes * 60;
    }
}
