/**
 * Task: S3-06 | Gia Anh
 */
package vn.cyberphone.discount.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;

import org.hibernate.annotations.Nationalized;

/** JPA mapping for the existing SQL Server table. No schema creation by Hibernate. */
@Entity
@Table(name = "Discount", schema = "dbo")
public class Discount {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    public Long id;

    @Column(name = "code", nullable = false, length = 50)
    public String code;

    @Nationalized
    @Column(name = "name", nullable = false, length = 200)
    public String name;

    @Column(name = "scope", nullable = false, length = 30)
    public String scope;

    @Column(name = "discount_type", nullable = false, length = 30)
    public String discountType;

    @Column(name = "discount_value", nullable = false, precision = 18, scale = 2)
    public BigDecimal discountValue;

    @Column(name = "max_discount_amount", precision = 18, scale = 2)
    public BigDecimal maxDiscountAmount;

    @Column(name = "start_date", nullable = false)
    public LocalDateTime startDate;

    @Column(name = "end_date", nullable = false)
    public LocalDateTime endDate;

}
