package cyberphone.com.security.decision;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.UUID;
import cyberphone.com.security.decision.RefreshRotationDecisionPolicy.*;

/** Prepared JUnit; Maven/JUnit NOT_RUN (no dependencies in sandbox). */
class RefreshRotationDecisionPolicyTest {
    private final UUID sid=UUID.fromString("00000000-0000-4000-8000-000000000011");
    private final String hex="aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa";
    private final Instant now=Instant.parse("2026-11-19T00:00:00Z");
    private SessionView current() {return new SessionView(sid,7L,2,hex,now.plusSeconds(3600),false,true);}
    private VerifiedRefresh verified(int gen) {return new VerifiedRefresh(sid,7L,gen,hex);}
    @Test void currentGenerationRequiresAtomicCas() {
       var d=RefreshRotationDecisionPolicy.decide(verified(2),current(),now);
       assertEquals(Outcome.ROTATE_REQUIRED,d.outcome());
       assertEquals(MutationIntent.CAS_ROTATE_ONCE,d.mutation());
       assertFalse(d.canIssueNewRefreshBeforeCommit());
    }
    @Test void oldSignedGenerationRequiresRevokeAfterDbCommit() {
       var d=RefreshRotationDecisionPolicy.decide(verified(1),current(),now);
       assertEquals(Outcome.REPLAY_REVOKE_REQUIRED,d.outcome());
       assertEquals(MutationIntent.REVOKE_WITH_AUDIT,d.mutation());
       assertEquals(0,d.httpStatus());
    }
    @Test void revokedSessionNeverReRevoked() {
       var s=new SessionView(sid,7L,2,hex,now.plusSeconds(3600),true,true);
       assertEquals(MutationIntent.NONE,RefreshRotationDecisionPolicy.decide(verified(1),s,now).mutation());
    }
    @Test void exactAbsoluteExpiryDenied() {
       var s=new SessionView(sid,7L,2,hex,now,false,true);
       assertEquals(Outcome.DENY_NO_MUTATION,RefreshRotationDecisionPolicy.decide(verified(2),s,now).outcome());
    }
    @Test void otherSubjectDoesNotRevoke() {
       var t=new VerifiedRefresh(sid,8L,1,hex);
       assertEquals(MutationIntent.NONE,RefreshRotationDecisionPolicy.decide(t,current(),now).mutation());
    }
    @Test void sameGenerationDifferentHmacNeedsContract() {
       var t=new VerifiedRefresh(sid,7L,2,"bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb");
       assertEquals(Outcome.BLOCKED_NEEDS_CONTRACT,RefreshRotationDecisionPolicy.decide(t,current(),now).outcome());
    }
}
