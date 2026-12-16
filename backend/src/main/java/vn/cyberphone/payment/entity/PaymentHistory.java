/**
 * Task: S3-08 | Dũng
 */
package vn.cyberphone.payment.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

import org.hibernate.annotations.Nationalized;

/** JPA mapping for the existing SQL Server table. No schema creation by Hibernate. */
@Entity
@Table(name = "PaymentHistory", schema = "dbo")
public class PaymentHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    public Long id;

    @Column(name = "order_id", nullable = false)
    public Long orderId;

    @Column(name = "actor_user_id")
    public Long actorUserId;

    @Column(name = "event", nullable = false, length = 30)
    public String event;

    @Nationalized
    @Column(name = "note", length = 300)
    public String note;

    @Column(name = "created_at", nullable = false)
    public LocalDateTime createdAt;

}
