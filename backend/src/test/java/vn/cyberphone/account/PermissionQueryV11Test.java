/**
 * Task: S6-03 | Trí
 */
package vn.cyberphone.account;




import vn.cyberphone.account.entity.Permission;
import vn.cyberphone.account.entity.Role;
import vn.cyberphone.account.entity.RolePermission;
import vn.cyberphone.account.entity.User;
import vn.cyberphone.account.repository.AdminPermissionAuditRepository;
import vn.cyberphone.account.repository.AdminPermissionRepository;
import vn.cyberphone.account.repository.AdminRolePermissionRepository;
import vn.cyberphone.account.repository.AdminRoleRepository;
import vn.cyberphone.account.repository.AdminUserRepository;
import vn.cyberphone.account.service.impl.AdminPermissionServiceImpl;
import vn.cyberphone.security.PermissionGuard;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

class PermissionQueryV11Test {

    // [S6-03] Xử lý thành phần dùng chung của ứng dụng | Trí
    @Test
    void inactiveUserHasNoPermissions() {
        User user = new User();
        user.id = 10L;
        user.active = false;
        AdminUserRepository users = mock(AdminUserRepository.class);
        AdminRolePermissionRepository grants = mock(AdminRolePermissionRepository.class);
        when(users.findById(10L)).thenReturn(Optional.of(user));

        PermissionGuard guard = new PermissionGuard(users, grants);
        var auth = new UsernamePasswordAuthenticationToken("10", "", List.of());
        assertFalse(guard.has(auth, "ORDER_CONFIRM"));
        verifyNoInteractions(grants);
    }

    // [S6-03] Xử lý thành phần dùng chung của ứng dụng | Trí
    @Test
    void rolePermissionCheckUsesDerivedExistenceQuery() {
        User user = new User();
        user.id = 10L;
        Role role = new Role();
        role.id = 2L;
        user.roles = Set.of(role);
        AdminUserRepository users = mock(AdminUserRepository.class);
        AdminRolePermissionRepository grants = mock(AdminRolePermissionRepository.class);
        when(users.findById(10L)).thenReturn(Optional.of(user));
        when(grants.existsById_RoleIdInAndPermission_Code(Set.of(2L), "ORDER_CONFIRM"))
                .thenReturn(true);

        PermissionGuard guard = new PermissionGuard(users, grants);
        var auth = new UsernamePasswordAuthenticationToken("10", "", List.of());
        assertTrue(guard.has(auth, "ORDER_CONFIRM"));
    }

    // [S6-03] Xử lý thành phần dùng chung của ứng dụng | Trí
    @Test
    void mineDeduplicatesAndSortsCodes() {
        User user = new User();
        user.id = 10L;
        Role role = new Role();
        role.id = 2L;
        user.roles = Set.of(role);
        AdminUserRepository users = mock(AdminUserRepository.class);
        AdminRolePermissionRepository grants = mock(AdminRolePermissionRepository.class);
        when(users.findById(10L)).thenReturn(Optional.of(user));
        when(grants.findById_RoleIdIn(Set.of(2L))).thenReturn(List.of(
                grant(2, 11, "WAREHOUSE_RECEIVE"),
                grant(2, 12, "ORDER_CONFIRM"),
                grant(2, 13, "ORDER_CONFIRM")));

        var service = new AdminPermissionServiceImpl(users, mock(AdminRoleRepository.class),
                mock(AdminPermissionRepository.class), grants, mock(AdminPermissionAuditRepository.class));
        assertEquals(List.of("ORDER_CONFIRM", "WAREHOUSE_RECEIVE"), service.mine(10L));
    }

    // [S6-03] Xử lý chức năng grant của PermissionQueryV11Test | Trí
    private static RolePermission grant(long roleId, long permissionId, String code) {
        RolePermission grant = new RolePermission(roleId, permissionId);
        Permission permission = new Permission();
        permission.id = permissionId;
        permission.code = code;
        grant.permission = permission;
        return grant;
    }
}
