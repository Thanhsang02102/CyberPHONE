package cyberphone.com.security.integration;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import cyberphone.com.account.entity.AppUser;
import cyberphone.com.account.entity.AuthSession;
import cyberphone.com.account.repository.AppUserRepository;
import cyberphone.com.account.repository.AuthSessionRepository;
import cyberphone.com.security.decision.AccessSessionGuardPolicy;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Source-only JUnit 5 / Mockito tests; NOT_RUN pending actual Maven dependencies. */
class JpaSessionSnapshotProviderTest {
    private static final UUID SID = UUID.fromString("aaaaaaaa-aaaa-4aaa-8aaa-aaaaaaaaaaaa");
    private final AuthSessionRepository sessions = mock(AuthSessionRepository.class);
    private final AppUserRepository users = mock(AppUserRepository.class);
    private final JpaSessionSnapshotProvider adapter = new JpaSessionSnapshotProvider(sessions, users);

    private AuthSession session() {
        AuthSession s = mock(AuthSession.class);
        when(s.getSessionPublicId()).thenReturn(SID);
        when(s.getUserId()).thenReturn(42L);
        when(s.getExpiresAt()).thenReturn(LocalDateTime.parse("2026-11-20T07:00:00"));
        return s;
    }
    private AppUser user() {
        AppUser u = mock(AppUser.class);
        when(u.getId()).thenReturn(42L);
        when(u.getStatus()).thenReturn("ACTIVE");
        when(u.getRoleVersion()).thenReturn(7);
        return u;
    }
    @Test void validSnapshotHasCurrentRoleVersionAndUtcExpiry() {
        AuthSession session = session();
        AppUser user = user();
        when(sessions.findBySessionPublicId(SID)).thenReturn(Optional.of(session));
        when(users.findById(42L)).thenReturn(Optional.of(user));
        var snap = adapter.findCurrent(SID,42L);
        assertEquals(42L,snap.userId());
        assertEquals(Instant.parse("2026-11-20T07:00:00Z"), snap.sessionExpiresAt());
        assertEquals(7,snap.currentRoleVersion());
        assertTrue(snap.userActive());
        verify(sessions).findBySessionPublicId(SID);
        verify(users).findById(42L);
    }
    @Test void missingSessionDoesNotReadAccount() {
        when(sessions.findBySessionPublicId(SID)).thenReturn(Optional.empty());
        assertNull(adapter.findCurrent(SID,42L));
        verifyNoInteractions(users);
    }
    @Test void wrongOwnerDoesNotReadAccount() {
        AuthSession s=session(); when(s.getUserId()).thenReturn(99L);
        when(sessions.findBySessionPublicId(SID)).thenReturn(Optional.of(s));
        assertNull(adapter.findCurrent(SID,42L));
        verifyNoInteractions(users);
    }
    @Test void missingAccountFailsClosed() {
        AuthSession session = session();
        when(sessions.findBySessionPublicId(SID)).thenReturn(Optional.of(session));
        when(users.findById(42L)).thenReturn(Optional.empty());
        assertNull(adapter.findCurrent(SID,42L));
    }
    @Test void lockedAccountIsNotActive() {
        AuthSession session = session();
        when(sessions.findBySessionPublicId(SID)).thenReturn(Optional.of(session));
        AppUser u=user(); when(u.getStatus()).thenReturn("LOCKED");
        when(users.findById(42L)).thenReturn(Optional.of(u));
        assertFalse(adapter.findCurrent(SID,42L).userActive());
    }
    @Test void roleChangeDeniesPreviousAccess() {
        AuthSession session = session();
        when(sessions.findBySessionPublicId(SID)).thenReturn(Optional.of(session));
        AppUser u=user(); when(u.getRoleVersion()).thenReturn(8);
        when(users.findById(42L)).thenReturn(Optional.of(u));
        var snapshot=adapter.findCurrent(SID,42L);
        var verified=new AccessSessionGuardPolicy.VerifiedAccess(SID,42L,7);
        assertEquals(AccessSessionGuardPolicy.Outcome.DENY_401,
                AccessSessionGuardPolicy.decide(verified,snapshot,Instant.parse("2026-11-19T07:00:00Z")));
    }
    @Test void revokedSessionIsRejectedByGuard() {
        AuthSession s=session();when(s.getRevokedAt()).thenReturn(LocalDateTime.parse("2026-11-19T06:00:00"));
        when(sessions.findBySessionPublicId(SID)).thenReturn(Optional.of(s));
        AppUser user = user();
        when(users.findById(42L)).thenReturn(Optional.of(user));
        var snapshot=adapter.findCurrent(SID,42L);
        assertTrue(snapshot.sessionRevoked());
    }
    @Test void nullRoleVersionIsDatabaseFaultNotAuthorization() {
        AuthSession session = session();
        when(sessions.findBySessionPublicId(SID)).thenReturn(Optional.of(session));
        AppUser u=user();when(u.getRoleVersion()).thenReturn(null);
        when(users.findById(42L)).thenReturn(Optional.of(u));
        assertThrows(IllegalStateException.class,()->adapter.findCurrent(SID,42L));
    }
    @Test void databaseFailureIsNotConvertedToMissingSession() {
        when(sessions.findBySessionPublicId(SID)).thenThrow(new IllegalStateException("database down"));
        assertThrows(IllegalStateException.class,()->adapter.findCurrent(SID,42L));
        verifyNoInteractions(users);
    }
    @Test void invalidVerifiedUserNeverReadsDatabase() {
        assertNull(adapter.findCurrent(SID,0));
        verifyNoInteractions(sessions,users);
    }
}
