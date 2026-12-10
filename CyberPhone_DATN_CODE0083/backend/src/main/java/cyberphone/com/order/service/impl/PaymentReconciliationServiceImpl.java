package cyberphone.com.order.service.impl;

import cyberphone.com.common.service.IdSequence;
import cyberphone.com.common.service.IdSequence.Table;
import cyberphone.com.order.entity.SalesOrder;
import cyberphone.com.payment.repository.PaymentTransactionRepository;
import cyberphone.com.order.repository.SalesOrderRepository;
import cyberphone.com.order.service.PaymentReconciliationService;
import cyberphone.com.payment.entity.PaymentTransaction;
import cyberphone.com.ops.entity.AuditLog;
import cyberphone.com.ops.repository.AuditLogRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * Staff manual reconciliation for QR/bank-transfer orders. One PaymentTransaction per
 * order: repeating the call is idempotent and never writes a second transaction.
 * Lock order: SalesOrder -> PaymentTransaction lookup -> insert, matching POS.
 */
@Service
public class PaymentReconciliationServiceImpl implements PaymentReconciliationService {
    private final SalesOrderRepository orders;
    private final PaymentTransactionRepository transactions;
    private final AuditLogRepository audit;
    private final IdSequence ids;
    private final EntityManager em;
    private final boolean enabled;

    public PaymentReconciliationServiceImpl(SalesOrderRepository orders,
            PaymentTransactionRepository transactions, AuditLogRepository audit,
            IdSequence ids, EntityManager em,
            @Value("${cyberphone.sprint4.payment-reconcile-enabled:false}") boolean enabled) {
        this.orders=orders;this.transactions=transactions;this.audit=audit;this.ids=ids;
        this.em=em;this.enabled=enabled;
    }

    @Override
    @Transactional
    public ConfirmedOrder confirmReceived(long actorUserId, long orderId, String evidenceReference) {
        if (!enabled) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Payment reconciliation writes are disabled pending SQL transaction review");
        if (actorUserId <= 0 || orderId <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        SalesOrder order = em.find(SalesOrder.class, orderId, LockModeType.PESSIMISTIC_WRITE);
        if (order == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        if (!"BANK_TRANSFER".equals(order.getPaymentMethod()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "only bank-transfer orders are reconciled here");
        if ("CANCELLED".equals(order.getOrderStatus()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "cancelled order cannot be reconciled");
        String transactionCode = "QR-CONFIRM-" + order.getId();
        Optional<PaymentTransaction> existing = transactions.findAllByOrderId(order.getId()).stream()
                .filter(tx -> transactionCode.equals(tx.getTransactionCode())).findFirst();
        if (existing.isPresent()) {
            return replay(order, existing.get(), evidenceReference);
        }
        requireConfirmableOrder(order);
        if (!"UNPAID".equals(order.getPaymentStatus()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "order is not awaiting payment reconciliation");
        validateEvidence(evidenceReference);

        BigDecimal amount = order.getGrandTotal();
        if (amount == null || amount.signum() < 0)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "order amount is invalid");
        LocalDateTime now = LocalDateTime.now();
        PaymentTransaction tx = new PaymentTransaction();
        tx.setId(ids.next(Table.PAYMENT_TRANSACTION));
        tx.setTransactionCode(transactionCode);
        tx.setOrderId(order.getId());
        tx.setPaymentMethod("BANK_TRANSFER");
        tx.setPaymentSource("STAFF_RECONCILIATION");
        tx.setExternalReference(evidenceReference == null || evidenceReference.isBlank()
                ? null : evidenceReference.strip());
        tx.setEvidenceReference(evidenceReference == null || evidenceReference.isBlank()
                ? null : evidenceReference.strip());
        tx.setAmount(amount);
        tx.setAppliedAmount(amount);
        tx.setStatus("SUCCESS");
        tx.setReconciliationStatus("MANUAL_CONFIRMED");
        tx.setReconciliationReason("Manually confirmed received amount by staff reconciliation");
        tx.setConfirmedBy(actorUserId);
        tx.setConfirmedAt(now);
        tx.setCreatedAt(now);
        tx.setUpdatedAt(now);
        em.persist(tx);

        String previousStatus = order.getPaymentStatus();
        order.setPaymentStatus("PAID");
        order.setPaymentReviewStatus("VERIFIED");
        order.setUpdatedAt(now);
        orders.saveAndFlush(order);

        AuditLog log = AuditLog.create();
        log.setId(ids.next(Table.AUDIT_LOG));
        log.setActorUserId(actorUserId);
        log.setAction("PAYMENT_CONFIRM_RECEIVED");
        log.setTargetType("SalesOrder");
        log.setTargetId(order.getId());
        log.setOldValue(previousStatus);
        log.setNewValue("PAID");
        log.setReason("Manual bank-transfer reconciliation; transaction " + transactionCode);
        log.setCorrelationId(transactionCode);
        log.setCreatedAt(now);
        em.persist(log);
        em.flush();
        return confirmed(order, tx);
    }

    @Override
    @Transactional
    public ConfirmedOrder confirmCodReceived(long actorUserId, long orderId, String evidenceReference) {
        if (!enabled) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Payment confirmation writes are disabled pending SQL transaction review");
        if (actorUserId <= 0 || orderId <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        SalesOrder order = em.find(SalesOrder.class, orderId, LockModeType.PESSIMISTIC_WRITE);
        if (order == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        if (!"COD".equals(order.getPaymentMethod()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "only COD orders can use COD collection");
        String transactionCode = "COD-CONFIRM-" + order.getId();
        Optional<PaymentTransaction> existing = transactions.findAllByOrderId(order.getId()).stream()
                .filter(tx -> transactionCode.equals(tx.getTransactionCode())).findFirst();
        if (existing.isPresent()) return replay(order, existing.get(), evidenceReference);
        if (!"CONFIRMED".equals(order.getOrderStatus()) || "CANCELLED".equals(order.getOrderStatus())
                || !(("DELIVERY".equals(order.getFulfillmentMethod())
                        && "IN_TRANSIT".equals(order.getFulfillmentStatus()))
                    || ("PICKUP".equals(order.getFulfillmentMethod())
                        && "READY_FOR_PICKUP".equals(order.getFulfillmentStatus()))))
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "COD can be recorded only at delivery or when pickup is ready");
        if (!"UNPAID".equals(order.getPaymentStatus()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "COD order is not awaiting collection");
        validateEvidence(evidenceReference);
        return recordReceived(order, actorUserId, transactionCode, evidenceReference,
                "COD", "STAFF_COD_COLLECTION", "COD_COLLECTED");
    }

    private ConfirmedOrder recordReceived(SalesOrder order, long actorUserId, String transactionCode,
            String evidenceReference, String method, String source, String auditAction) {
        BigDecimal amount = order.getGrandTotal();
        if (amount == null || amount.signum() < 0)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "order amount is invalid");
        LocalDateTime now = LocalDateTime.now();
        PaymentTransaction tx = new PaymentTransaction();
        tx.setId(ids.next(Table.PAYMENT_TRANSACTION)); tx.setTransactionCode(transactionCode);
        tx.setOrderId(order.getId()); tx.setPaymentMethod(method); tx.setPaymentSource(source);
        tx.setExternalReference(trimToNull(evidenceReference)); tx.setEvidenceReference(trimToNull(evidenceReference));
        tx.setAmount(amount); tx.setAppliedAmount(amount); tx.setStatus("SUCCESS");
        tx.setReconciliationStatus("MANUAL_CONFIRMED"); tx.setReconciliationReason("Staff recorded money actually received");
        tx.setConfirmedBy(actorUserId); tx.setConfirmedAt(now); tx.setCreatedAt(now); tx.setUpdatedAt(now);
        em.persist(tx);
        String previous = order.getPaymentStatus();
        order.setPaymentStatus("PAID"); order.setPaymentReviewStatus("VERIFIED"); order.setUpdatedAt(now);
        orders.saveAndFlush(order);
        AuditLog log = AuditLog.create(); log.setId(ids.next(Table.AUDIT_LOG));
        log.setActorUserId(actorUserId); log.setAction(auditAction); log.setTargetType("SalesOrder");
        log.setTargetId(order.getId()); log.setOldValue(previous); log.setNewValue("PAID");
        log.setReason("Staff recorded actual money received; transaction " + transactionCode);
        log.setCorrelationId(transactionCode); log.setCreatedAt(now); em.persist(log); em.flush();
        return confirmed(order, tx);
    }

    private ConfirmedOrder replay(SalesOrder order, PaymentTransaction tx, String suppliedEvidence) {
        String normalized = trimToNull(suppliedEvidence);
        if (!"SUCCESS".equals(tx.getStatus()) || !"PAID".equals(order.getPaymentStatus())
                || !java.util.Objects.equals(trimToNull(tx.getEvidenceReference()), normalized))
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "payment already confirmed with different evidence or inconsistent state");
        return confirmed(order, tx);
    }

    private static void requireConfirmableOrder(SalesOrder order) {
        if (!"PENDING".equals(order.getOrderStatus())
                || !"NOT_STARTED".equals(order.getFulfillmentStatus()))
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "bank transfer can be reconciled only for an open, not-yet-fulfilled order");
    }

    private static void validateEvidence(String evidence) {
        if (evidence != null && (evidence.strip().length() > 150
                || evidence.chars().anyMatch(Character::isISOControl)))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "evidence reference is invalid");
    }

    private static String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }

    private ConfirmedOrder confirmed(SalesOrder order, PaymentTransaction tx) {
        return new ConfirmedOrder(Long.toString(order.getId()), order.getOrderCode(),
                order.getOrderStatus(), order.getPaymentStatus(), order.getPaymentReviewStatus(),
                tx.getTransactionCode(), tx.getAmount(), tx.getConfirmedAt());
    }
}
