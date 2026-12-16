/**
 * Task: S6-03 | Trí
 */
package vn.cyberphone.account;




import vn.cyberphone.account.entity.Permission;
import vn.cyberphone.account.entity.Role;
import vn.cyberphone.account.entity.RolePermission;
import vn.cyberphone.account.entity.RolePermissionId;
import vn.cyberphone.account.repository.AdminPermissionAuditRepository;
import vn.cyberphone.account.repository.AdminPermissionRepository;
import vn.cyberphone.account.repository.AdminRolePermissionRepository;
import vn.cyberphone.account.repository.AdminRoleRepository;
import vn.cyberphone.account.repository.AdminUserRepository;
import vn.cyberphone.account.service.impl.AdminPermissionServiceImpl;
import vn.cyberphone.exception.SharedApiException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

/** Unit checks for JPA permission rules; SQL Server transaction test is separate. */
@ExtendWith(MockitoExtension.class)
class PermissionJpaServiceTest {
    @Mock AdminUserRepository users;
    @Mock AdminRoleRepository roles;
    @Mock AdminPermissionRepository permissions;
    @Mock AdminRolePermissionRepository grants;
    @Mock AdminPermissionAuditRepository audits;
    @InjectMocks AdminPermissionServiceImpl service;

    // [S6-03] Xử lý thành phần dùng chung của ứng dụng | Trí
    @Test
    void permissionMatrixReturnsGrantsWithOneRepositoryRead() {
        Role admin = new Role();
        admin.id = 1L;
        admin.roleName = "ADMIN";
        Permission manage = new Permission();
        manage.id = 4L;
        manage.code = "PERMISSION_MANAGE";
        manage.name = "Quản lý phân quyền";
        manage.module = "SECURITY";
        when(roles.findAll(org.springframework.data.domain.Sort.by("roleName")))
                .thenReturn(List.of(admin));
        when(permissions.findAllByOrderByModuleAscCodeAsc())
                .thenReturn(List.of(manage));
        when(grants.findAll())
                .thenReturn(List.of(new RolePermission(1L, 4L)));

        Map<String, Object> snapshot = service.matrix();
        assertEquals(1, ((List<?>) snapshot.get("roles")).size());
        assertEquals(1, ((List<?>) snapshot.get("permissions")).size());
        assertEquals(List.of(Map.of("roleId", 1L, "permissionId", 4L)),
                snapshot.get("grants"));
        verify(grants, times(1)).findAll();
        verify(grants, never()).findById_RoleId(anyLong());
    }

    // [S6-03] Xử lý thành phần dùng chung của ứng dụng | Trí
    @Test
    void cannotRevokeCoreAdminPermission() {
        Role admin = new Role();
        admin.id = 1L;
        admin.roleName = "ADMIN";
        Permission p = new Permission();
        p.id = 4L;
        p.code = "PERMISSION_MANAGE";
        when(roles.findLockedById(1L)).thenReturn(Optional.of(admin));
        when(permissions.findById(4L)).thenReturn(Optional.of(p));
        SharedApiException err = assertThrows(SharedApiException.class, () -> service.update(1, 1, 4, false));
        assertEquals(HttpStatus.BAD_REQUEST, err.status());
        verifyNoInteractions(grants, audits);
    }

    // [S6-03] Xử lý thành phần dùng chung của ứng dụng | Trí
    @Test
    void grantUsesJpaRepositoryAndWritesAudit() {
        Role sales = new Role();
        sales.id = 3L;
        sales.roleName = "SALES";
        Permission p = new Permission();
        p.id = 8L;
        p.code = "ORDER_CONFIRM";
        when(roles.findLockedById(3L)).thenReturn(Optional.of(sales));
        when(permissions.findById(8L)).thenReturn(Optional.of(p));
        when(grants.existsById(new RolePermissionId(3L, 8L))).thenReturn(false);
        service.update(1, 3, 8, true);
        verify(grants).saveAndFlush(argThat(g -> g.id.roleId==3L && g.id.permissionId==8L));
        verify(audits).save(argThat(a -> a.granted && a.actorUserId==1L));
    }

    // [S6-03] Xử lý thành phần dùng chung của ứng dụng | Trí
    @Test
    void missingPermissionBlocksUpdate() {
        Role sales = new Role();
        sales.id = 3L;
        sales.roleName = "SALES";
        when(roles.findLockedById(3L)).thenReturn(Optional.of(sales));
        when(permissions.findById(999L)).thenReturn(Optional.empty());
        assertThrows(SharedApiException.class, () -> service.update(1, 3, 999, true));
        verifyNoInteractions(grants, audits);
    }
}
