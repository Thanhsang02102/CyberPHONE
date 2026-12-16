/**
 * Task: S4-01 | Dũng
 */
package vn.cyberphone.order.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;

import org.hibernate.annotations.Nationalized;

/** JPA mapping for the existing SQL Server table. No schema creation by Hibernate. */
@Entity
@Table(name = "SalesOrder", schema = "dbo")
public class SalesOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    public Long id;

    @Column(name = "customer_id", nullable = false)
    public Long customerId;

    @Column(name = "created_by_user_id")
    public Long createdByUserId;

    @Column(name = "discount_id")
    public Long discountId;

    @Nationalized
    @Column(name = "contact_name", length = 150)
    public String contactName;

    @Column(name = "contact_phone", nullable = false, length = 20)
    public String contactPhone;

    @Nationalized
    @Column(name = "shipping_address", length = 500)
    public String shippingAddress;

    @Column(name = "fulfillment_method", nullable = false, length = 20)
    public String fulfillmentMethod;

    @Nationalized
    @Column(name = "payment_method", nullable = false, length = 50)
    public String paymentMethod;

    @Nationalized
    @Column(name = "status", nullable = false, length = 30)
    public String status;

    @Column(name = "subtotal", nullable = false, precision = 18, scale = 2)
    public BigDecimal subtotal;

    @Column(name = "order_discount_total", nullable = false, precision = 18, scale = 2)
    public BigDecimal orderDiscountTotal;

    @Column(name = "total_amount", nullable = false, precision = 18, scale = 2)
    public BigDecimal totalAmount;

    @Column(name = "created_at", nullable = false)
    public LocalDateTime createdAt;

    @Column(name = "guest_access_hash", length = 64)
    public String guestAccessHash;

    @Column(name = "payment_status", nullable = false, length = 25)
    public String paymentStatus;

    @Column(name = "paid_at")
    public LocalDateTime paidAt;

    @Nationalized
    @Column(name = "payment_note", length = 300)
    public String paymentNote;

    @Column(name = "shipping_fee", nullable = false, precision = 18, scale = 2)
    public BigDecimal shippingFee;

}
