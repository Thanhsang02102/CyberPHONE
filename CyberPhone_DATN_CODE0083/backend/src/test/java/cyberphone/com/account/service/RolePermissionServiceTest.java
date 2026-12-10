package cyberphone.com.account.service;

import cyberphone.com.account.entity.Role;
import cyberphone.com.account.repository.RolePermissionRepository;
import cyberphone.com.account.repository.RoleRepository;
import cyberphone.com.account.repository.UserRoleRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RolePermissionServiceTest {
    private final RoleRepository roles = mock(RoleRepository.class);
    private final RolePermissionRepository grants = mock(RolePermissionRepository.class);
    private final UserRoleRepository assignments = mock(UserRoleRepository.class);
    private final RolePermissionService service = new RolePermissionService(roles, grants, assignments);

    @Test
    void adminCannotRevokePermissionManagement() {
        Role admin = mock(Role.class);
        when(admin.getCode()).thenReturn("ADMIN");
        when(roles.findById(1L)).thenReturn(Optional.of(admin));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.update(java.util.List.of(
                        new RolePermissionService.Change(1L, "PERMISSION_MANAGE", false))));

        assertEquals(409, error.getStatusCode().value());
        verify(grants, never()).saveAllAndFlush(org.mockito.ArgumentMatchers.anyList());
    }

    @Test
    void rejectsUnknownPermissionCodes() {
        Role manager = mock(Role.class);
        when(manager.getCode()).thenReturn("MANAGER");
        when(roles.findById(2L)).thenReturn(Optional.of(manager));

        assertThrows(ResponseStatusException.class, () -> service.update(java.util.List.of(
                new RolePermissionService.Change(2L, "NOT_A_PERMISSION", true))));
        verify(grants, never()).saveAllAndFlush(org.mockito.ArgumentMatchers.anyList());
    }
}
