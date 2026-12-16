/**
 * Task: S2-15 | Gia Anh
 */
package vn.cyberphone.catalog.entity;

import jakarta.persistence.*;

import org.hibernate.annotations.Nationalized;

/** Read-only catalog technical specifications. */
@Entity @Table(name = "ProductSpecification", schema = "dbo")
public class ProductSpecification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "id") public Long id;
    @Column(name = "product_id", nullable = false) public Long productId;
    @Nationalized @Column(name = "spec_label", nullable = false, length = 100) public String label;
    @Nationalized @Column(name = "spec_value", nullable = false, length = 500) public String value;
    @Column(name = "sort_order", nullable = false) public Integer sortOrder;
}
