package vn.cyberphone.payment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import vn.cyberphone.order.entity.SalesOrder;
import vn.cyberphone.order.repository.SaleOrderRepository;
import vn.cyberphone.payment.dto.SePayWebhookPayload;
import vn.cyberphone.payment.entity.PaymentHistory;
import vn.cyberphone.payment.entity.SePayWebhookTransaction;
import vn.cyberphone.payment.repository.SalePaymentHistoryRepository;
import vn.cyberphone.payment.repository.SePayWebhookTransactionRepository;
import vn.cyberphone.payment.service.SePayWebhookService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SePayWebhookServiceTest {
    private final SaleOrderRepository orders = org.mockito.Mockito.mock(SaleOrderRepository.class);
    private final SalePaymentHistoryRepository payments = org.mockito.Mockito.mock(SalePaymentHistoryRepository.class);
    private final SePayWebhookTransactionRepository transactions = org.mockito.Mockito.mock(SePayWebhookTransactionRepository.class);
    private final SePayWebhookService service = new SePayWebhookService(orders, payments, transactions,
            "1234567890", "CP");
    private SalesOrder order;

    @BeforeEach
    void setUp() {
        order = new SalesOrder();
        order.id = 42L;
        order.paymentMethod = "BANK_TRANSFER";
        order.paymentStatus = "UNPAID";
        order.status = "PENDING";
        order.totalAmount = new BigDecimal("250000");
        when(orders.findLockedById(42L)).thenReturn(Optional.of(order));
        when(transactions.saveAndFlush(any(SePayWebhookTransaction.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void validIncomingTransferMarksMatchingOrderPaidAndWritesHistory() {
        service.process(payload("in", "1234567890", "250000", "CP42", "CP42 thanh toan"), "{}");

        assertEquals("PAID", order.paymentStatus);
        verify(payments).save(any(PaymentHistory.class));
        verify(transactions).saveAndFlush(any(SePayWebhookTransaction.class));
    }

    @Test
    void nullDetectedCodeCanBeMatchedFromTransferContent() {
        service.process(payload("in", "1234567890", "250000", null, "Thanh toan CP42"), "{}");

        assertEquals("PAID", order.paymentStatus);
        verify(payments).save(any(PaymentHistory.class));
    }

    @Test
    void wrongAmountIsRecordedButDoesNotConfirmOrder() {
        service.process(payload("in", "1234567890", "249999", "CP42", "CP42 thanh toan"), "{}");

        assertEquals("UNPAID", order.paymentStatus);
        verify(payments, never()).save(any(PaymentHistory.class));
    }

    @Test
    void outgoingOrWrongAccountTransferIsNotApplied() {
        service.process(payload("out", "1234567890", "250000", "CP42", "CP42"), "{}");
        assertEquals("UNPAID", order.paymentStatus);

        service.process(payload("in", "0000000000", "250000", "CP42", "CP42"), "{}");
        assertEquals("UNPAID", order.paymentStatus);
        verify(payments, never()).save(any(PaymentHistory.class));
    }

    private static SePayWebhookPayload payload(String transferType, String accountNumber, String amount,
            String code, String content) {
        return new SePayWebhookPayload(1001L, "BIDV", "2026-12-16 12:00:00", accountNumber,
                "", code, content, transferType, new BigDecimal(amount), BigDecimal.ZERO, "REF-1001");
    }
}