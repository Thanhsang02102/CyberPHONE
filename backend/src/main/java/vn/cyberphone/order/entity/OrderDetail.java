/**
 * Task: S4-01 | Dũng
 */
package vn.cyberphone.order.entity;

import java.math.BigDecimal;

import jakarta.persistence.*;

import org.hibernate.annotations.Nationalized;

/** JPA mapping for the existing SQL Server table. No schema creation by Hibernate. */
@Entity
@Table(name = "OrderDetail", schema = "dbo")
public class OrderDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    public Long id;

    @Column(name = "order_id", nullable = false)
    public Long orderId;

    /** Read-only association, keeping the existing orderId field as write source. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", insertable = false, updatable = false)
    public SalesOrder salesOrder;

    @Column(name = "product_variant_id", nullable = false)
    public Long productVariantId;

    @Column(name = "unit_price", nullable = false, precision = 18, scale = 2)
    public BigDecimal unitPrice;

    @Column(name = "quantity", nullable = false)
    public Integer quantity;

    @Column(name = "line_total", precision = 18, scale = 2, insertable = false, updatable = false)
    public BigDecimal lineTotal;

    @Column(name = "snapshot_sku", length = 100)
    public String snapshotSku;

    @Nationalized
    @Column(name = "snapshot_product_name", length = 200)
    public String snapshotProductName;

}
