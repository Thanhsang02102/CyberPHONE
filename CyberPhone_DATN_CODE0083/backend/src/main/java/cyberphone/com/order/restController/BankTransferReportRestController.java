package cyberphone.com.order.restController;

import cyberphone.com.account.service.RequestAccess;
import cyberphone.com.common.dto.Envelope;
import cyberphone.com.order.service.BankTransferReportService;
import cyberphone.com.order.service.PaymentReconciliationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class BankTransferReportRestController {
    public record ConfirmReceivedRequest(String evidenceReference) {}

    private final RequestAccess access;
    private final BankTransferReportService payments;
    private final PaymentReconciliationService reconciliation;
    private final boolean enabled;

    public BankTransferReportRestController(RequestAccess access,
            BankTransferReportService payments,
            PaymentReconciliationService reconciliation,
            @Value("${cyberphone.sprint4.payment-report-enabled:false}") boolean enabled) {
        this.access = access;
        this.payments = payments;
        this.reconciliation = reconciliation;
        this.enabled = enabled;
    }

    @PostMapping("/api/v1/me/orders/{orderId}/report-bank-transfer")
    public Envelope<BankTransferReportService.ReportedOrder> report(
            @RequestHeader(value = "Authorization", required = false) String token,
            @PathVariable long orderId) {
        long actor = access.require(token, "CUSTOMER");
        if (!enabled) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                "Bank transfer reporting is disabled pending contract and integration review");
        return new Envelope<>(payments.report(actor, orderId));
    }

    @GetMapping("/api/v1/payments/reconciliation-queue")
    public Envelope<BankTransferReportService.QueuePage> queue(
            @RequestHeader(value = "Authorization", required = false) String token,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        access.requirePermission(token, "PAYMENT_VIEW");
        return new Envelope<>(payments.reconciliationQueue(page, size));
    }

    /**
     * Staff confirms actual money received for a QR/bank-transfer order. Requires the
     * PAYMENT_MANAGE grant; the service enforces the real gate + idempotent single write.
     */
    @PostMapping("/api/v1/payments/reconciliation/{orderId}/confirm")
    public Envelope<PaymentReconciliationService.ConfirmedOrder> confirmReceived(
            @RequestHeader(value = "Authorization", required = false) String token,
            @PathVariable long orderId,
            @RequestBody(required = false) ConfirmReceivedRequest body) {
        long actor = access.requirePermission(token, "PAYMENT_MANAGE");
        return new Envelope<>(reconciliation.confirmReceived(actor, orderId,
                body == null ? null : body.evidenceReference()));
    }

    @PostMapping("/api/v1/payments/cod/{orderId}/confirm")
    public Envelope<PaymentReconciliationService.ConfirmedOrder> confirmCodReceived(
            @RequestHeader(value = "Authorization", required = false) String token,
            @PathVariable long orderId,
            @RequestBody(required = false) ConfirmReceivedRequest body) {
        long actor = access.requirePermission(token, "PAYMENT_MANAGE");
        return new Envelope<>(reconciliation.confirmCodReceived(actor, orderId,
                body == null ? null : body.evidenceReference()));
    }
}
