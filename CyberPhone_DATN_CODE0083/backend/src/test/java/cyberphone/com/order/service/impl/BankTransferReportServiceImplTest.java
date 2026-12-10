package cyberphone.com.order.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cyberphone.com.order.entity.SalesOrder;
import cyberphone.com.order.repository.SalesOrderRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class BankTransferReportServiceImplTest {
    @Test
    void reportReplayReturnsOriginalReportAndDoesNotExtendDeadlineAgain() {
        var orders = mock(SalesOrderRepository.class);
        var service = new BankTransferReportServiceImpl(orders, true);
        var reportedAt = LocalDateTime.of(2026, 12, 10, 9, 0);
        var dueAt = reportedAt.plusMinutes(45);
        var order = new SalesOrder();
        order.setId(301L); order.setOrderCode("ORD-301"); order.setCreatedByUserId(41L);
        order.setChannel("ONLINE"); order.setPaymentMethod("BANK_TRANSFER");
        order.setPaymentStatus("UNPAID"); order.setOrderStatus("PENDING");
        order.setPaymentReviewStatus("CUSTOMER_REPORTED"); order.setPaymentReportedAt(reportedAt);
        order.setVerificationExtensionUsed(true); order.setVerificationDueAt(dueAt);
        when(orders.findTopById(301L)).thenReturn(Optional.of(order));

        var result = service.report(41L, 301L);

        assertEquals("CUSTOMER_REPORTED", result.paymentReviewStatus());
        assertEquals(reportedAt, result.paymentReportedAt());
        assertEquals(dueAt, result.verificationDueAt());
        verify(orders, org.mockito.Mockito.never()).saveAndFlush(order);
        assertNotNull(result.orderCode());
    }
}
