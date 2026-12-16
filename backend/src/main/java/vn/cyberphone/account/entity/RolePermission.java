/**
 * Task: S2-12 | Trí
 */
package vn.cyberphone.account.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "RolePermission", schema = "dbo")
public class RolePermission {
    @EmbeddedId
    public RolePermissionId id;

    /** Read-only navigation; embedded ID remains the only source for writes. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "permission_id", insertable = false, updatable = false)
    public Permission permission;

    // [S2-12] Khởi tạo lớp và các phụ thuộc cần thiết | Trí
    public RolePermission() {
    }

    // [S2-12] Khởi tạo lớp và các phụ thuộc cần thiết | Trí
    public RolePermission(Long roleId, Long permissionId) {
        this.id = new RolePermissionId(roleId, permissionId);
    }
}
