package cyberphone.com.security.web;

import java.time.Instant;
import java.time.Duration;
import java.util.Arrays;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** JUnit source only; no Maven/JUnit runtime in this environment. */
class SessionBoundCsrfTokensTest {
    @Test void distinctIssuanceAndSessionGenerationBinding() {
        byte[] key=new byte[32];Arrays.fill(key,(byte)7);
        Instant now=Instant.parse("2026-11-19T07:00:00Z");
        UUID sid=UUID.randomUUID();
        var s=new SessionBoundCsrfTokens.TrustedSessionScope(sid,2,now.plus(Duration.ofDays(7)));
        var a=SessionBoundCsrfTokens.issue(key,s,now,now.plusSeconds(300));
        var b=SessionBoundCsrfTokens.issue(key,s,now,now.plusSeconds(300));
        assertNotEquals(a.value(),b.value());
        assertEquals(SessionBoundCsrfTokens.Verification.VALID_CSRF_ONLY_CONTINUE_AUTH_ORIGIN_CHECKS,
                    SessionBoundCsrfTokens.verify(key,s,now,a.value()));
        assertEquals(SessionBoundCsrfTokens.Verification.STALE_GENERATION,
                    SessionBoundCsrfTokens.verify(key,new SessionBoundCsrfTokens.TrustedSessionScope(sid,3,s.absoluteExpiresAt()),now,a.value()));
        assertEquals(SessionBoundCsrfTokens.Verification.EXPIRED_OR_OUT_OF_SESSION,
                    SessionBoundCsrfTokens.verify(key,s,now.plusSeconds(300),a.value()));
    }
    @Test void tamperAndCrossSessionAreDenied() {
        byte[] key=new byte[32];Arrays.fill(key,(byte)8);
        Instant now=Instant.parse("2026-11-19T07:00:00Z");
        var scope=new SessionBoundCsrfTokens.TrustedSessionScope(UUID.randomUUID(),0,now.plusSeconds(600));
        String t=SessionBoundCsrfTokens.issue(key,scope,now,now.plusSeconds(300)).value();
        assertEquals(SessionBoundCsrfTokens.Verification.WRONG_SESSION,
            SessionBoundCsrfTokens.verify(key,new SessionBoundCsrfTokens.TrustedSessionScope(UUID.randomUUID(),0,scope.absoluteExpiresAt()),now,t));
        assertEquals(SessionBoundCsrfTokens.Verification.MALFORMED,
            SessionBoundCsrfTokens.verify(key,scope,now,t+"="));
        byte[] wrong=key.clone();wrong[0]++;
        assertEquals(SessionBoundCsrfTokens.Verification.INVALID_MAC,
            SessionBoundCsrfTokens.verify(wrong,scope,now,t));
    }
}
