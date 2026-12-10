package cyberphone.com.security.decision;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.time.Instant;
import java.util.UUID;
import cyberphone.com.security.decision.AccessSessionGuardPolicy.*;
/** Prepared only: JUnit NOT_RUN until Maven dependencies available. */
class AccessSessionGuardPolicyTest {
  private final UUID sid=UUID.randomUUID();
  private final Instant t=Instant.parse("2026-11-19T00:00:00Z");
  @Test void acceptsMatchingLiveSessionOnlyAsPreRbACStep() {
    assertEquals(Outcome.ALLOW_TO_RBAC,AccessSessionGuardPolicy.decide(
      new VerifiedAccess(sid,7L,1),new GuardSnapshot(sid,7L,t.plusSeconds(30),false,true,1),t));
  }
  @Test void rejectsStaleRoleVersion() {
    assertEquals(Outcome.DENY_401,AccessSessionGuardPolicy.decide(
      new VerifiedAccess(sid,7L,1),new GuardSnapshot(sid,7L,t.plusSeconds(30),false,true,2),t));
  }
  @Test void rejectsRevokedOrExpiredSession() {
    var a=new VerifiedAccess(sid,7L,1);
    assertEquals(Outcome.DENY_401,AccessSessionGuardPolicy.decide(a,
      new GuardSnapshot(sid,7L,t.plusSeconds(30),true,true,1),t));
    assertEquals(Outcome.DENY_401,AccessSessionGuardPolicy.decide(a,
      new GuardSnapshot(sid,7L,t,false,true,1),t));
  }
}
