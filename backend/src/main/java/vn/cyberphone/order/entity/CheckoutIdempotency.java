/**
 * Task: S3-03 | Dũng
 */
package vn.cyberphone.order.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

/** JPA mapping for the existing SQL Server table. No schema creation by Hibernate. */
@Entity
@Table(name = "CheckoutIdempotency", schema = "dbo")
public class CheckoutIdempotency {
    @Id
    @Column(name = "request_key", nullable = false, length = 100)
    public String requestKey;

    @Column(name = "request_hash", nullable = false, length = 64)
    public String requestHash;

    @Column(name = "order_id", nullable = false)
    public Long orderId;

    @Column(name = "created_at", nullable = false)
    public LocalDateTime createdAt;

}
