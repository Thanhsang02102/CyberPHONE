package vn.cyberphone.payment.service;

import static vn.cyberphone.common.util.SharedUtcTime.nowUtc;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import vn.cyberphone.order.entity.SalesOrder;
import vn.cyberphone.order.repository.SaleOrderRepository;
import vn.cyberphone.payment.dto.SePayWebhookPayload;
import vn.cyberphone.payment.entity.PaymentHistory;
import vn.cyberphone.payment.entity.SePayWebhookTransaction;
import vn.cyberphone.payment.repository.SalePaymentHistoryRepository;
import vn.cyberphone.payment.repository.SePayWebhookTransactionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SePayWebhookService {
    private final SaleOrderRepository orders;
    private final SalePaymentHistoryRepository payments;
    private final SePayWebhookTransactionRepository transactions;
    private final String expectedAccount;
    private final String codePrefix;

    public SePayWebhookService(SaleOrderRepository orders,
            SalePaymentHistoryRepository payments,
            SePayWebhookTransactionRepository transactions,
            @Value("${cyberphone.bank-account:}") String expectedAccount,
            @Value("${cyberphone.sepay-payment-code-prefix:CP}") String codePrefix) {
        this.orders = orders;
        this.payments = payments;
        this.transactions = transactions;
        this.expectedAccount = expectedAccount == null ? "" : expectedAccount.trim();
        String normalizedPrefix = codePrefix == null ? "" : codePrefix.trim().toUpperCase(Locale.ROOT);
        this.codePrefix = normalizedPrefix.matches("[A-Z0-9]{2,20}") ? normalizedPrefix : "CP";
    }

    @Transactional
    public void process(SePayWebhookPayload payload, String rawPayload) {
        SePayWebhookTransaction transaction = new SePayWebhookTransaction();
        transaction.sepayTransactionId = payload.id();
        transaction.gateway = limit(payload.gateway(), 80);
        transaction.accountNumber = limit(payload.accountNumber(), 80);
        transaction.transferType = payload.transferType().trim().toLowerCase(Locale.ROOT);
        transaction.transferAmount = payload.transferAmount();
        transaction.paymentCode = limit(payload.code(), 100);
        transaction.content = limit(payload.content(), 500);
        transaction.referenceCode = limit(payload.referenceCode(), 120);
        transaction.rawPayload = rawPayload;
        transaction.createdAt = nowUtc();
        transaction.processingStatus = "IGNORED";
        transaction.processingNote = "Giao dịch chưa được ghép với đơn hợp lệ";
        transactions.saveAndFlush(transaction);

        Long orderId = findOrderId(payload);
        if (orderId == null) {
            transaction.processingNote = "Không tìm thấy mã đơn trong nội dung chuyển khoản";
            return;
        }

        SalesOrder order = orders.findLockedById(orderId).orElse(null);
        if (order == null) {
            transaction.processingNote = "Không tìm thấy đơn hàng";
            return;
        }
        transaction.orderId = order.id;

        if (!"in".equalsIgnoreCase(payload.transferType())) {
            transaction.processingNote = "Giao dịch không phải tiền vào";
            return;
        }
        if (expectedAccount.isBlank() || !expectedAccount.equalsIgnoreCase(payload.accountNumber().trim())) {
            transaction.processingNote = "Tài khoản nhận không khớp cấu hình cửa hàng";
            return;
        }
        if (!"BANK_TRANSFER".equals(order.paymentMethod) || !"UNPAID".equals(order.paymentStatus)
                || "CANCELLED".equals(order.status)) {
            transaction.processingNote = "Đơn không còn đủ điều kiện nhận thanh toán";
            return;
        }
        if (order.totalAmount == null || payload.transferAmount().compareTo(order.totalAmount) != 0) {
            transaction.processingNote = "Số tiền chuyển không khớp tổng tiền đơn hàng";
            return;
        }

        String note = "SePay transaction #" + payload.id();
        if (payload.referenceCode() != null && !payload.referenceCode().isBlank()) {
            note += " · reference " + payload.referenceCode().trim();
        }
        note = limit(note, 300);
        order.paymentStatus = "PAID";
        order.paidAt = nowUtc();
        order.paymentNote = note;

        PaymentHistory event = new PaymentHistory();
        event.orderId = order.id;
        event.actorUserId = null;
        event.event = "PAID";
        event.note = note;
        event.createdAt = nowUtc();
        payments.save(event);

        transaction.processingStatus = "APPLIED";
        transaction.processingNote = "Đã tự động xác nhận thanh toán cho đơn #" + order.id;
    }

    public boolean alreadyReceived(Long transactionId) {
        return transactionId != null && transactions.existsBySePayTransactionId(transactionId);
    }

    private Long findOrderId(SePayWebhookPayload payload) {
        Long codeId = parseCode(payload.code());
        if (codeId != null) return codeId;
        return parseContent(payload.content());
    }

    private Long parseCode(String value) {
        if (value == null || value.isBlank()) return null;
        String code = value.trim().toUpperCase(Locale.ROOT);
        Matcher matcher = Pattern.compile("^" + Pattern.quote(codePrefix) + "([0-9]+)$").matcher(code);
        if (!matcher.matches()) {
            matcher = Pattern.compile("^CYBERPHONE\\s+([0-9]+)$").matcher(code);
        }
        return matcher.matches() ? parseId(matcher.group(1)) : null;
    }

    private Long parseContent(String value) {
        if (value == null || value.isBlank()) return null;
        String content = value.toUpperCase(Locale.ROOT);
        Pattern current = Pattern.compile("(?:^|[^A-Z0-9])" + Pattern.quote(codePrefix)
                + "([0-9]+)(?:$|[^A-Z0-9])");
        Matcher matcher = current.matcher(content);
        if (matcher.find()) return parseId(matcher.group(1));
        matcher = Pattern.compile("(?:^|[^A-Z0-9])CYBERPHONE\\s+([0-9]+)(?:$|[^0-9])").matcher(content);
        return matcher.find() ? parseId(matcher.group(1)) : null;
    }

    private static Long parseId(String value) {
        try {
            long id = Long.parseLong(value);
            return id > 0 ? id : null;
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private static String limit(String value, int maxLength) {
        if (value == null) return null;
        String trimmed = value.trim();
        return trimmed.length() <= maxLength ? trimmed : trimmed.substring(0, maxLength);
    }
}