/**
 * Task: S2-12 | Trí
 */
package vn.cyberphone.account.service.impl;




import vn.cyberphone.account.entity.Permission;
import vn.cyberphone.account.entity.PermissionAudit;
import vn.cyberphone.account.entity.Role;
import vn.cyberphone.account.entity.RolePermission;
import vn.cyberphone.account.entity.RolePermissionId;
import vn.cyberphone.account.repository.AdminPermissionAuditRepository;
import vn.cyberphone.account.repository.AdminPermissionRepository;
import vn.cyberphone.account.repository.AdminRolePermissionRepository;
import vn.cyberphone.account.repository.AdminRoleRepository;
import vn.cyberphone.account.repository.AdminUserRepository;
import vn.cyberphone.account.service.AdminPermissionService;
import vn.cyberphone.exception.SharedApiException;
import java.util.*;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lưu ma trận phân quyền theo vai trò bằng Spring Data JPA.
 * Cung cấp dữ liệu checkbox và cập nhật hàng loạt trong một giao dịch.
 */
@Service
public class AdminPermissionServiceImpl implements AdminPermissionService {
    private final AdminUserRepository users;
    private final AdminRoleRepository roles;
    private final AdminPermissionRepository permissions;
    private final AdminRolePermissionRepository grants;
    private final AdminPermissionAuditRepository audits;

    // [S2-12] Khởi tạo và liên kết Repository/Service cho nghiệp vụ | Trí
    public AdminPermissionServiceImpl(AdminUserRepository users, AdminRoleRepository roles,
            AdminPermissionRepository permissions, AdminRolePermissionRepository grants,
            AdminPermissionAuditRepository audits) {
        this.users = users;
        this.roles = roles;
        this.permissions = permissions;
        this.grants = grants;
        this.audits = audits;
    }

    /**
     * [S2-12] Trang Ma trận phân quyền: tải vai trò, quyền và trạng thái checkbox.
     * Một lần đọc dữ liệu tránh gọi API riêng cho từng vai trò.
     */
    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> matrix() {
        List<Map<String, Object>> roleRows = roles();
        List<Map<String, Object>> permissionRows = permissions();
        List<Map<String, Object>> grantedPairs = grants.findAll().stream()
                .map(grant -> Map.<String, Object>of(
                        "roleId", grant.id.roleId,
                        "permissionId", grant.id.permissionId))
                .toList();
        return Map.of(
                "roles", roleRows,
                "permissions", permissionRows,
                "grants", grantedPairs);
    }

    @Override
    @Transactional(readOnly = true)

    // [S2-12] Dropdown vai trò trong ma trận phân quyền | Trí
    public List<Map<String, Object>> roles() {
        return roles.findAll(org.springframework.data.domain.Sort.by("roleName")).stream()
        .map(r -> Map.<String, Object>of("id", r.id, "name", r.roleName))
        .toList();
    }

    @Override
    @Transactional(readOnly = true)

    // [S2-12] Danh sách quyền có thể cấp | Trí
    public List<Map<String, Object>> permissions() {
        return permissions.findAllByOrderByModuleAscCodeAsc().stream()
        .map(p -> Map.<String, Object>of(
        "id", p.id, "code", p.code, "name", p.name, "module", p.module))
        .toList();
    }

    @Override
    @Transactional(readOnly = true)

    // [S2-12] Kiểm tra quyền cho menu theo vai trò | Trí
    public List<String> mine(long userId) {
        return users.findById(userId)
                .filter(user -> user.active)
                .map(user -> user.roles.stream()
                        .map(role -> role.id)
                        .collect(Collectors.toSet()))
                .filter(roleIds -> !roleIds.isEmpty())
                .map(roleIds -> grants.findById_RoleIdIn(roleIds).stream()
                        .map(grant -> grant.permission.code)
                        .distinct()
                        .sorted()
                        .toList())
                .orElseGet(List::of);
    }

    @Override
    @Transactional(readOnly = true)

    // [S2-12] Bảng quyền của vai trò đang chọn | Trí
    public List<Map<String, Object>> grants(long roleId) {
        Set<Long> grantedIds = new HashSet<>();
        for (RolePermission grant : grants.findById_RoleId(roleId)) {
            grantedIds.add(grant.id.permissionId);
        }
        return permissions.findAllByOrderByModuleAscCodeAsc().stream()
        .map(p -> Map.<String, Object>of(
        "id", p.id, "code", p.code, "granted", grantedIds.contains(p.id)))
        .toList();
    }

    @Override
    @Transactional

    // [S2-12] Cấp/thu hồi một quyền | Trí
    public void update(long actor, long roleId, long permissionId, boolean granted) {
        Role role = roles.findLockedById(roleId)
        .orElseThrow(() -> new SharedApiException(HttpStatus.NOT_FOUND, "Vai trò không tồn tại"));
        Permission permission = permissions.findById(permissionId)
        .orElseThrow(() -> new SharedApiException(HttpStatus.NOT_FOUND, "Quyền không tồn tại"));
        if (!granted && "ADMIN".equals(role.roleName)
        && "PERMISSION_MANAGE".equals(permission.code)) {
            throw new SharedApiException(HttpStatus.BAD_REQUEST,
            "Không được xóa quyền quản lý phân quyền khỏi ADMIN");
        }

        RolePermissionId key = new RolePermissionId(roleId, permissionId);
        boolean exists = grants.existsById(key);
        if (granted && !exists) {
            grants.saveAndFlush(new RolePermission(roleId, permissionId));
        }
        else if (!granted && exists) {
            grants.deleteById(key);
            grants.flush();
        }

        // Ghi lịch sử mỗi yêu cầu cấp hoặc thu hồi quyền, kể cả khi trạng thái không đổi.
        PermissionAudit audit = new PermissionAudit();
        audit.actorUserId = actor;
        audit.roleId = roleId;
        audit.permissionId = permissionId;
        audit.granted = granted;
        audit.createdAt = java.time.LocalDateTime.now(java.time.ZoneOffset.UTC);
        audits.save(audit);
    }

    @Override
    @Transactional

    // [S2-12] Lưu nhiều thay đổi quyền | Trí
    public void updateBatch(long actor, List<GrantChange> changes) {
        if (changes == null || changes.isEmpty() || changes.size() > 300) {
            throw new SharedApiException(HttpStatus.BAD_REQUEST, "Danh sách thay đổi không hợp lệ (1–300 ô)");
        }
        if (changes.stream().anyMatch(c -> c == null || c.roleId() == null || c.permissionId() == null)) {
            throw new SharedApiException(HttpStatus.BAD_REQUEST, "Thiếu role hoặc permission");
        }
        // Deterministic lock order across different Role columns reduces deadlocks.
        List<GrantChange> ordered = new ArrayList<>(changes);
        ordered.sort(Comparator.comparing(GrantChange::roleId).thenComparing(GrantChange::permissionId));
        for (GrantChange change : ordered) {
            // Toàn bộ thay đổi checkbox dùng chung một giao dịch; có lỗi thì hoàn tác tất cả.
            update(actor, change.roleId(), change.permissionId(), change.granted());
        }
        grants.flush();
        audits.flush();
    }
}
