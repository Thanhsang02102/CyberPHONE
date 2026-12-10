package cyberphone.com.security.decision;

import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static cyberphone.com.security.decision.LogoutDecisionPolicy.*;

/**
 * RC-03 unit contract tests. Requires actual JUnit 5 through Maven to execute.
 * The identical core behaviors are exercised by qa/java/RepositoryLogoutProbe.java
 * using javac/java 21 in the offline environment.
 */
class LogoutDecisionPolicyTest {
    private static final UUID A = UUID.fromString("00000000-0000-4000-8000-000000000001");
    private static final UUID B = UUID.fromString("00000000-0000-4000-8000-000000000002");

    @Test void sidMismatchMustReturn401AndNeverRevoke() {
        var actual = decide(Credential.verified(A), Credential.verified(B), true, false);
        assertEquals(Outcome.REJECT_SID_MISMATCH_401, actual.outcome());
        assertEquals(401, actual.httpStatus());
        assertFalse(actual.mayRevokeCookieSession());
    }

    @Test void csrfFailureAlwaysRejectsWith403BeforeRevocation() {
        var actual = decide(Credential.verified(A), Credential.verified(A), false, false);
        assertEquals(Outcome.REJECT_CSRF_403, actual.outcome());
        assertEquals(403, actual.httpStatus());
        assertFalse(actual.mayRevokeCookieSession());
    }

    @Test void validCookieAndMatchingBearerMayRevokeExactlyOneSession() {
        var actual = decide(Credential.verified(A), Credential.verified(A), true, false);
        assertEquals(Outcome.ACCEPT_REVOKE_204, actual.outcome());
        assertEquals(204, actual.httpStatus());
        assertTrue(actual.mayRevokeCookieSession());
    }

    @Test void validCookieAndExpiredAccessMayRevoke() {
        var actual = decide(Credential.expired(), Credential.verified(A), true, false);
        assertEquals(Outcome.ACCEPT_REVOKE_204, actual.outcome());
        assertTrue(actual.mayRevokeCookieSession());
    }

    @Test void validCookieAndAbsentBearerMayRevoke() {
        var actual = decide(Credential.absent(), Credential.verified(A), true, false);
        assertEquals(Outcome.ACCEPT_REVOKE_204, actual.outcome());
        assertTrue(actual.mayRevokeCookieSession());
    }

    @Test void retryOfAlreadyRevokedSessionIsIdempotent() {
        var actual = decide(Credential.verified(A), Credential.verified(A), true, true);
        assertEquals(Outcome.ACCEPT_IDEMPOTENT_204, actual.outcome());
        assertEquals(204, actual.httpStatus());
        assertFalse(actual.mayRevokeCookieSession());
    }

    @Test void invalidRefreshIsNotSilentlyTreatedAsVerified() {
        var actual = decide(Credential.verified(A), Credential.invalid(), true, false);
        assertEquals(Outcome.BLOCKED_NEEDS_CONTRACT, actual.outcome());
        assertFalse(actual.mayRevokeCookieSession());
    }

    @Test void missingRefreshIsNotSilentlyTreatedAsVerified() {
        var actual = decide(Credential.absent(), Credential.absent(), true, false);
        assertEquals(Outcome.BLOCKED_NEEDS_CONTRACT, actual.outcome());
        assertFalse(actual.mayRevokeCookieSession());
    }

    @Test void invalidAccessCannotBeUpgradedToExpiredAccess() {
        var actual = decide(Credential.invalid(), Credential.verified(A), true, false);
        assertEquals(Outcome.BLOCKED_NEEDS_CONTRACT, actual.outcome());
        assertFalse(actual.mayRevokeCookieSession());
    }

    @Test void aVerifiedCredentialAlwaysRequiresASid() {
        assertThrows(NullPointerException.class, () -> Credential.verified(null));
        assertThrows(IllegalArgumentException.class, () -> new Credential(State.ABSENT, A));
    }

    @Test void errorDecisionMustNotBecomeRevocationPermission() {
        assertThrows(IllegalArgumentException.class,
                () -> new Decision(Outcome.REJECT_SID_MISMATCH_401, 401, true));
        assertThrows(IllegalArgumentException.class,
                () -> new Decision(Outcome.REJECT_SID_MISMATCH_401, 204, false));
    }
}
