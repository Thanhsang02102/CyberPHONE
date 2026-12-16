/**
 * Task: S2-15 | Gia Anh
 */
package vn.cyberphone.catalog.entity;

import jakarta.persistence.*;

import org.hibernate.annotations.Nationalized;

/** JPA mapping for the existing SQL Server table. No schema creation by Hibernate. */
@Entity
@Table(name = "ProductVariantImage", schema = "dbo")
public class ProductVariantImage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    public Long id;

    @Column(name = "product_variant_id", nullable = false)
    public Long productVariantId;

    @Nationalized
    @Column(name = "image_url", nullable = false, length = 1000)
    public String imageUrl;

    @Column(name = "is_primary", nullable = false)
    public Boolean primary;

    @Column(name = "sort_order", nullable = false)
    public Integer sortOrder;

}
