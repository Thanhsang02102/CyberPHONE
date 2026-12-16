/**
 * Task: S4-01 | Dũng
 */
package vn.cyberphone.order.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

import org.hibernate.annotations.Nationalized;

/** JPA mapping for the existing SQL Server table. No schema creation by Hibernate. */
@Entity
@Table(name = "OrderStatusHistory", schema = "dbo")
public class OrderStatusHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    public Long id;

    @Column(name = "order_id", nullable = false)
    public Long orderId;

    @Nationalized
    @Column(name = "from_status", length = 30)
    public String fromStatus;

    @Nationalized
    @Column(name = "to_status", nullable = false, length = 30)
    public String toStatus;

    @Column(name = "changed_by_user_id")
    public Long changedByUserId;

    @Nationalized
    @Column(name = "note", length = 500)
    public String note;

    @Column(name = "changed_at", nullable = false)
    public LocalDateTime changedAt;

}
