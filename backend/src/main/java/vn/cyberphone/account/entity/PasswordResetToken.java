/**
 * Task: S2-04 | Trí
 */
package vn.cyberphone.account.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

/** JPA mapping for the existing SQL Server table. No schema creation by Hibernate. */
@Entity
@Table(name = "PasswordResetToken", schema = "dbo")
public class PasswordResetToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    public Long id;

    @Column(name = "user_id", nullable = false)
    public Long userId;

    @Column(name = "token_hash", nullable = false, length = 64)
    public String tokenHash;

    @Column(name = "expires_at", nullable = false)
    public LocalDateTime expiresAt;

    @Column(name = "consumed_at")
    public LocalDateTime consumedAt;

    @Column(name = "created_at", nullable = false)
    public LocalDateTime createdAt;

}
