/**
 * Task: S6-03 | Trí
 */
package vn.cyberphone.security;




import vn.cyberphone.account.entity.User;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Base64;

import org.junit.jupiter.api.Test;

class JwtServiceTest {
    // [S6-03] Xử lý bước xác thực hoặc phân quyền của API | Trí
    @Test void signedTokenRoundTripAndTamperRejection() {
        byte[] secret = new byte[32];
        java.util.Arrays.fill(secret, (byte)17);
        JwtService jwt = new JwtService(Base64.getEncoder().encodeToString(secret), 60);
        User u = new User();
        u.id = 45L;
        String token = jwt.issue(u);
        assertEquals(45L, jwt.verifyAndGetUserId(token));
        String[] parts = token.split("\\.");
        char altered = parts[1].charAt(0)=='A'?'B':'A';
        String tampered = parts[0]+"."+altered+parts[1].substring(1)+"."+parts[2];
        assertThrows(RuntimeException.class, () -> jwt.verifyAndGetUserId(tampered));
    }
    // [S6-03] Xử lý bước xác thực hoặc phân quyền của API | Trí
    @Test void rejectsShortSecret() {
        assertThrows(IllegalArgumentException.class, () ->         new JwtService(Base64.getEncoder().encodeToString(new byte[8]), 60));
    }
}
