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
@Table(name = "StockReceipt", schema = "dbo")
public class StockReceipt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    public Long id;

    @Column(name = "supplier_id", nullable = false)
    public Long supplierId;

    @Column(name = "created_by_user_id", nullable = false)
    public Long createdByUserId;

    @Column(name = "receipt_date", nullable = false)
    public LocalDateTime receiptDate;

    @Column(name = "total_amount", nullable = false, precision = 18, scale = 2)
    public BigDecimal totalAmount;

    @Nationalized
    @Column(name = "status", nullable = false, length = 30)
    public String status;

}
