/**
 * Task: S4-03 | Sang
 */
package vn.cyberphone.warehouse.entity;

import java.math.BigDecimal;

import jakarta.persistence.*;

/** JPA mapping for the existing SQL Server table. No schema creation by Hibernate. */
@Entity
@Table(name = "StockReceiptDetail", schema = "dbo")
public class StockReceiptDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    public Long id;

    @Column(name = "stock_receipt_id", nullable = false)
    public Long stockReceiptId;

    /** Read-only navigation to the receipt; writes continue to use stockReceiptId. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stock_receipt_id", insertable = false, updatable = false)
    public StockReceipt stockReceipt;

    @Column(name = "product_variant_id", nullable = false)
    public Long productVariantId;

    @Column(name = "quantity", nullable = false)
    public Integer quantity;

    @Column(name = "unit_cost", nullable = false, precision = 18, scale = 2)
    public BigDecimal unitCost;

    @Column(name = "line_total", precision = 18, scale = 2, insertable = false, updatable = false)
    public BigDecimal lineTotal;

}
