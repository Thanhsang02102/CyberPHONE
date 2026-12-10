package cyberphone.com.account.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cyberphone.com.account.entity.Role;
import cyberphone.com.account.entity.UserRole;
import cyberphone.com.account.repository.RolePermissionRepository;
import cyberphone.com.account.repository.UserRoleRepository;
import cyberphone.com.security.crypto.JwtRegisteredClaimsPolicy;
import cyberphone.com.security.decision.AccessSessionGuardPolicy;
import cyberphone.com.security.integration.AccessRequestGate;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

class RequestAccessPermissionTest {
    private static final UUID SID = UUID.fromString("11111111-2222-4333-8444-555555555555");

    private RequestAccess access(String roleCode, boolean granted) {
        Instant now = Instant.now();
        AccessRequestGate gate = new AccessRequestGate(
                (jwt, serverNow) -> "access.token.value".equals(jwt)
                        ? Optional.of(new JwtRegisteredClaimsPolicy.ParsedClaims("access", 42L, SID, "jti",
                                "issuer", "audience", serverNow.minusSeconds(1), serverNow.plusSeconds(300), 2, null))
                        : Optional.empty(),
                (sid, userId) -> new AccessSessionGuardPolicy.GuardSnapshot(
                        SID, 42L, now.plusSeconds(600), false, true, 2),
                "issuer", "audience");

        Role role = mock(Role.class);
        when(role.getCode()).thenReturn(roleCode);
        UserRole assignment = mock(UserRole.class);
        when(assignment.getRoleId()).thenReturn(7L);
        when(assignment.getRoleIdRef()).thenReturn(role);
        UserRoleRepository roles = mock(UserRoleRepository.class);
        when(roles.findAllByUserId(42L)).thenReturn(List.of(assignment));
        RolePermissionRepository permissions = mock(RolePermissionRepository.class);
        when(permissions.existsByRoleIdInAndPermissionCodeAndGrantedTrue(List.of(7L), "ORDER_CREATE"))
                .thenReturn(granted);
        return new RequestAccess(gate, roles, permissions);
    }

    @Test
    void customerAndManagementRoleCanUseGrantedCheckoutPermission() {
        for (String role : List.of("CUSTOMER", "MANAGER", "ADMIN", "SALES")) {
            assertEquals(42L, access(role, true)
                    .requirePermissionPrincipal("Bearer access.token.value", "ORDER_CREATE").userId());
        }
    }

    @Test
    void missingCheckoutGrantIsForbidden() {
        ResponseStatusException denied = assertThrows(ResponseStatusException.class,
                () -> access("CUSTOMER", false)
                        .requirePermissionPrincipal("Bearer access.token.value", "ORDER_CREATE"));
        assertEquals(403, denied.getStatusCode().value());
    }
}
