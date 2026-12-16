/**
 * Task: S2-08 | Gia Anh
 */
package vn.cyberphone.favorite.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

import org.hibernate.annotations.Nationalized;

/** JPA mapping for the existing SQL Server table. No schema creation by Hibernate. */
@Entity
@Table(name = "ProductReview", schema = "dbo")
public class ProductReview {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    public Long id;

    @Column(name = "product_id", nullable = false)
    public Long productId;

    @Column(name = "user_id", nullable = false)
    public Long userId;

    // Java Integer maps naturally to SQL Server INT.
    @Column(name = "rating", nullable = false)
    public Integer rating;

    @Nationalized
    @Column(name = "comment", nullable = false, length = 2000)
    public String comment;

    @Column(name = "status", nullable = false, length = 20)
    public String status;

    @Column(name = "created_at", nullable = false)
    public LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    public LocalDateTime updatedAt;

}
