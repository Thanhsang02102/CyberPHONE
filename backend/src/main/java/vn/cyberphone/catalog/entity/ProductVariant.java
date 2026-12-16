/**
 * Task: S2-08 | Gia Anh
 */
package vn.cyberphone.catalog.entity;

import java.math.BigDecimal;

import jakarta.persistence.*;

import org.hibernate.annotations.Nationalized;
@Entity
@Table(name = "ProductVariant", schema = "dbo")
public class ProductVariant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    public Product product;

    @Column(name = "sku", nullable = false, length = 100)
    public String sku;

    @Nationalized
    @Column(name = "color", length = 100)
    public String color;

    @Nationalized
    @Column(name = "storage", length = 50)
    public String storage;

    @Nationalized
    @Column(name = "ram", length = 50)
    public String ram;

    @Column(name = "price", nullable = false, precision = 18, scale = 2)
    public BigDecimal price;

    // Inventory mutations belong to Sprint 4;
    // admin SKU editor never changes stock.
    @Column(
    name = "stock_quantity",
    nullable = false,
    insertable = false,
    updatable = false
    )
    public Integer stockQuantity;
    @Column(name = "reserved_quantity", nullable = false, insertable = false, updatable = false)
    public Integer reservedQuantity;

    @Nationalized
    @Column(name = "img_url", length = 1000)
    public String imageUrl;

    @Nationalized
    @Column(name = "status", nullable = false, length = 30)
    public String status = "ACTIVE";

    // [S2-08] Quản lý thuộc tính và quan hệ Entity JPA | Gia Anh
    public Product getProduct() {
        return product;
    }
}
