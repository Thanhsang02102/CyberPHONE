package vn.cyberphone.payment.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.hibernate.annotations.Nationalized;

/** Durable SePay webhook record; the unique provider ID makes retries idempotent. */
@Entity
@Table(name = "SePayWebhookTransaction", schema = "dbo")
public class SePayWebhookTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    public Long id;

    @Column(name = "sepay_transaction_id", nullable = false)
    public Long sepayTransactionId;

    @Column(name = "order_id")
    public Long orderId;

    @Column(name = "gateway", length = 80)
    public String gateway;

    @Column(name = "account_number", length = 80)
    public String accountNumber;

    @Column(name = "transfer_type", nullable = false, length = 10)
    public String transferType;

    @Column(name = "transfer_amount", nullable = false, precision = 18, scale = 2)
    public BigDecimal transferAmount;

    @Column(name = "payment_code", length = 100)
    public String paymentCode;

    @Nationalized
    @Column(name = "content", length = 500)
    public String content;

    @Column(name = "reference_code", length = 120)
    public String referenceCode;

    @Column(name = "processing_status", nullable = false, length = 20)
    public String processingStatus;

    @Nationalized
    @Column(name = "processing_note", length = 300)
    public String processingNote;

    @Nationalized
    @Column(name = "raw_payload", nullable = false, columnDefinition = "nvarchar(max)")
    public String rawPayload;

    @Column(name = "created_at", nullable = false)
    public LocalDateTime createdAt;
}