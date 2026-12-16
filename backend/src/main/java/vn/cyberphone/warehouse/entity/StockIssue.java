/**
 * Task: S4-03 | Sang
 */
package vn.cyberphone.warehouse.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;

import org.hibernate.annotations.Nationalized;

/** JPA mapping for the existing SQL Server table. No schema creation by Hibernate. */
@Entity
@Table(name = "StockIssue", schema = "dbo")
public class StockIssue {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    public Long id;

    @Column(name = "order_id")
    public Long orderId;

    @Column(name = "created_by_user_id", nullable = false)
    public Long createdByUserId;

    @Column(name = "issue_date", nullable = false)
    public LocalDateTime issueDate;

    @Column(name = "total_cost", nullable = false, precision = 18, scale = 2)
    public BigDecimal totalCost;

    @Nationalized
    @Column(name = "status", nullable = false, length = 30)
    public String status;

}
