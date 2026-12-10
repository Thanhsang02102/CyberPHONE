package cyberphone.com.security.integration;


import cyberphone.com.account.entity.AppUser;
import cyberphone.com.account.entity.AuthSession;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.*;
import java.time.LocalDateTime;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.repository.EntityGraph;
import cyberphone.com.account.repository.AuthSessionRepository;

/** SOURCE-ONLY in CODE0011 offline sandbox, requires Maven/JUnit to execute. */
class JpaJoinedSessionSnapshotProviderTest {
    private static final UUID SID = UUID.fromString("17171717-1717-4171-8171-171717171717");

    static <T> T make(Class<T> t) throws Exception {
        var c=t.getDeclaredConstructor(); c.setAccessible(true);return c.newInstance();
    }
    static AuthSession linked() throws Exception {
        AppUser u=make(AppUser.class);u.setId(42L);u.setStatus("ACTIVE");u.setRoleVersion(3);
        AuthSession s=make(AuthSession.class);s.setId(123L);s.setUserId(42L);s.setSessionPublicId(SID);
        s.setExpiresAt(LocalDateTime.parse("2026-11-20T00:00:00"));
        var f=AuthSession.class.getDeclaredField("userIdRef");f.setAccessible(true);f.set(s,u);
        return s;
    }
    static AuthSessionRepository repository(AuthSession session, int[] calls){
        return (AuthSessionRepository) Proxy.newProxyInstance(AuthSessionRepository.class.getClassLoader(),
            new Class[]{AuthSessionRepository.class}, (p,m,a)->{
              if (m.getName().equals("findForGuardBySessionPublicId")) { calls[0]++;return Optional.ofNullable(session); }
              if (m.getName().equals("toString")) return "repo";
              throw new AssertionError("unexpected extra query: "+m.getName());
            });
    }
    @Test void joinedReadsOnceAndReturnsCurrentRole() throws Exception {
        int[] calls={0};var result=new JpaJoinedSessionSnapshotProvider(repository(linked(),calls)).findCurrent(SID,42);
        assertNotNull(result);assertEquals(1,calls[0]);assertEquals(3,result.currentRoleVersion());
    }
    @Test void deniesOtherOwners() throws Exception {
        int[] calls={0};assertNull(new JpaJoinedSessionSnapshotProvider(repository(linked(),calls)).findCurrent(SID,999));
        assertEquals(1,calls[0]);
    }
    @Test void graphAttributeAndFetchModePresent() throws Exception {
        EntityGraph graph=AuthSessionRepository.class.getMethod("findForGuardBySessionPublicId",UUID.class)
            .getAnnotation(EntityGraph.class);
        assertNotNull(graph);assertArrayEquals(new String[]{"userIdRef"},graph.attributePaths());
        assertEquals(EntityGraph.EntityGraphType.FETCH,graph.type());
    }
    @Test void dbErrorDoesNotGrantPrincipal() {
        AuthSessionRepository bad=(AuthSessionRepository)Proxy.newProxyInstance(
            AuthSessionRepository.class.getClassLoader(),new Class[]{AuthSessionRepository.class},
            (p,m,a)->{ throw new IllegalStateException("DB down"); });
        assertThrows(IllegalStateException.class,()->new JpaJoinedSessionSnapshotProvider(bad).findCurrent(SID,42));
    }
}
