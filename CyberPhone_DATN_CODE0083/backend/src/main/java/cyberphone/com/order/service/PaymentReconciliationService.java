package cyberphone.com.order.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Staff manual confirmation of a QR/bank-transfer payment. This records verified money
 * received (not a customer notification) and moves the order to PAID. Distinct from
 * BankTransferReportService, which only records the customer's "I have transferred" claim.
 */
public interface PaymentReconciliationService {

    record ConfirmedOrder(String orderId, String orderCode, String orderStatus,
            String paymentStatus, String paymentReviewStatus, String transactionCode,
            BigDecimal amount, LocalDateTime confirmedAt) {}

    ConfirmedOrder confirmReceived(long actorUserId, long orderId, String evidenceReference);

    /** Staff records COD actually collected at the handover point; replay is idempotent. */
    ConfirmedOrder confirmCodReceived(long actorUserId, long orderId, String evidenceReference);
}
