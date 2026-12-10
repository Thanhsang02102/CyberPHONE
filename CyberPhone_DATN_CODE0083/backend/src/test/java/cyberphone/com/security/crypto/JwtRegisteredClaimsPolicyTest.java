package cyberphone.com.security.crypto;

import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static cyberphone.com.security.crypto.JwtRegisteredClaimsPolicy.*;

/** JUnit 5 source only: NOT_RUN until real JOSE verifier + Maven/JUnit exist. */
class JwtRegisteredClaimsPolicyTest {
    @Test void accessMaxFifteenMinutesAndExactExpiry() {
        Instant start=Instant.parse("2026-11-19T00:00:00Z");
        ParsedClaims a=new ParsedClaims("access",5L,UUID.randomUUID(),"jti","issuer","aud",start,start.plusSeconds(900),0,null);
        assertEquals(Code.CLAIMS_VALID_NOT_SIGNATURE_PROOF, validate(Kind.ACCESS,a,"issuer","aud",start.plusSeconds(899)));
        assertEquals(Code.INVALID_TIME,validate(Kind.ACCESS,a,"issuer","aud",start.plusSeconds(900)));
    }
    @Test void wrongIssuerAndTypeFailClosed() {
        Instant start=Instant.parse("2026-11-19T00:00:00Z");
        ParsedClaims a=new ParsedClaims("refresh",5L,UUID.randomUUID(),"jti","evil","aud",start,start.plusSeconds(600),2,null);
        assertEquals(Code.WRONG_TYPE, validate(Kind.ACCESS,a,"issuer","aud",start.plusSeconds(30)));
        assertEquals(Code.WRONG_ISSUER, validate(Kind.REFRESH,a,"issuer","aud",start.plusSeconds(30)));
    }
}
