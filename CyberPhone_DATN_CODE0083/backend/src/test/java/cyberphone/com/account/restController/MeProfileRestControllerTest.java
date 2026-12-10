package cyberphone.com.account.restController;


import cyberphone.com.account.service.MeProfileService;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import cyberphone.com.security.crypto.JwtRegisteredClaimsPolicy;
import cyberphone.com.security.decision.AccessSessionGuardPolicy;
import cyberphone.com.security.integration.AccessRequestGate;

/** Future Maven/Spring MVC dependency test source; tests NOT_RUN. */
class MeProfileRestControllerTest {
    private static final Instant TIME=Instant.parse("2026-11-19T08:00:00Z");
    private static final UUID SID=UUID.fromString("11111111-2222-4333-8444-555555555555");
    private MeProfileRestController controller(boolean revoked) {
        var access = new AccessRequestGate(
            (jwt,now)->"sig.test.token".equals(jwt)
                ? Optional.of(new JwtRegisteredClaimsPolicy.ParsedClaims("access",42L,SID,"jti",
                    "issuer","audience",now.minusSeconds(1),now.plusSeconds(400),2,null)) : Optional.empty(),
            (sid,id)->new AccessSessionGuardPolicy.GuardSnapshot(SID,42L,TIME.plusSeconds(500),revoked,true,2),
            "issuer","audience");
        MeProfileService profiles = principal -> new MeProfileService.ProfileData(
                Long.toString(principal.userId()), "user", "user@example.test",
                "User", null, List.of("CUSTOMER"));
        return new MeProfileRestController(access,profiles,Clock.fixed(TIME,ZoneOffset.UTC));
    }
    @Test void missingBearerCannotReadProfile() {
        assertEquals(401,controller(false).getMe(null).getStatusCode().value());
    }
    @Test void unverifiedTokenCannotReadProfile() {
        assertEquals(401,controller(false).getMe("Bearer other.test.token").getStatusCode().value());
    }
    @Test void revokedSessionCannotReadProfile() {
        assertEquals(401,controller(true).getMe("Bearer sig.test.token").getStatusCode().value());
    }
    @Test void verifiedSelfReturnsOnlyPublicFields() {
        var response=controller(false).getMe("Bearer sig.test.token");
        assertEquals(200,response.getStatusCode().value());
        var envelope=(MeProfileRestController.Success)response.getBody();
        assertNotNull(envelope);
        assertEquals("42",envelope.data().id());
        assertNotNull(UUID.fromString(envelope.meta().requestId()));
    }
}
