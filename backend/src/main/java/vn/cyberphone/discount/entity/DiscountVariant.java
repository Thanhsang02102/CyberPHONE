/**
 * Task: S3-06 | Gia Anh
 */
package vn.cyberphone.discount.entity;

import jakarta.persistence.*;

@Entity @Table(name = "DiscountVariant", schema = "dbo") @IdClass(DiscountVariantId.class)
public class DiscountVariant {
    @Id @Column(name = "discount_id", nullable = false) public Long discountId;
    @Id @Column(name = "product_variant_id", nullable = false) public Long productVariantId;
}
