/**
 * Task: S2-12 | Trí
 */
package vn.cyberphone.account.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

/** JPA mapping for the existing SQL Server table. No schema creation by Hibernate. */
@Entity
@Table(name = "PermissionAudit", schema = "dbo")
public class PermissionAudit {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    public Long id;

    @Column(name = "actor_user_id")
    public Long actorUserId;

    @Column(name = "role_id", nullable = false)
    public Long roleId;

    @Column(name = "permission_id", nullable = false)
    public Long permissionId;

    @Column(name = "granted", nullable = false)
    public Boolean granted;

    @Column(name = "created_at", nullable = false)
    public LocalDateTime createdAt;

}
