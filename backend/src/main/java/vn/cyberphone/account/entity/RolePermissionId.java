/**
 * Task: S2-12 | Trí
 */
package vn.cyberphone.account.entity;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.*;

@Embeddable
public class RolePermissionId implements Serializable {
    @Column(name = "role_id") public Long roleId;
    @Column(name = "permission_id") public Long permissionId;
    // [S2-12] Khởi tạo lớp và các phụ thuộc cần thiết | Trí
    public RolePermissionId() {
    }
    // [S2-12] Khởi tạo lớp và các phụ thuộc cần thiết | Trí
    public RolePermissionId(Long roleId, Long permissionId) {
        this.roleId = roleId;
        this.permissionId = permissionId;
    }

    // [S2-12] Quản lý thuộc tính và quan hệ Entity JPA | Trí
    @Override public boolean equals(Object other) {
        return other instanceof RolePermissionId x && Objects.equals(roleId, x.roleId) && Objects.equals(permissionId, x.permissionId);
    }

    // [S2-12] Quản lý thuộc tính và quan hệ Entity JPA | Trí
    @Override public int hashCode() {
        return Objects.hash(roleId, permissionId);
    }
}
