/**
 * Task: S4-03 | Sang
 */
package vn.cyberphone.warehouse.entity;

import java.math.BigDecimal;

import jakarta.persistence.*;

/** JPA mapping for the existing SQL Server table. No schema creation by Hibernate. */
@Entity
@Table(name = "StockIssueDetail", schema = "dbo")
public class StockIssueDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    public Long id;

    @Column(name = "stock_issue_id", nullable = false)
    public Long stockIssueId;

    @Column(name = "product_variant_id", nullable = false)
    public Long productVariantId;

    @Column(name = "quantity", nullable = false)
    public Integer quantity;

    @Column(name = "unit_cost", nullable = false, precision = 18, scale = 2)
    public BigDecimal unitCost;

    @Column(name = "line_total", precision = 18, scale = 2, insertable = false, updatable = false)
    public BigDecimal lineTotal;

}
