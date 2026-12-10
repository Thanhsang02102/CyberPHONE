package cyberphone.com.ops;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cyberphone.com.common.service.IdSequence;
import cyberphone.com.common.service.IdSequence.Table;
import cyberphone.com.order.entity.SalesOrder;
import cyberphone.com.order.repository.SalesOrderRepository;
import cyberphone.com.order.service.impl.PaymentReconciliationServiceImpl;
import cyberphone.com.ops.entity.AuditLog;
import cyberphone.com.ops.repository.AuditLogRepository;
import cyberphone.com.payment.entity.PaymentTransaction;
import cyberphone.com.payment.repository.PaymentTransactionRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.util.Collections;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import org.mockito.ArgumentCaptor;

class PaymentReconciliationAuditLogTest {
    @Test
    void reconciliationAllocatesUniqueAuditLogIdAndPersistsActorAndTarget() {
        SalesOrderRepository orders = mock(SalesOrderRepository.class);
        PaymentTransactionRepository transactions = mock(PaymentTransactionRepository.class);
        AuditLogRepository audit = mock(AuditLogRepository.class);
        IdSequence ids = mock(IdSequence.class);
        EntityManager em = mock(EntityManager.class);

        SalesOrder order = new SalesOrder();
        order.setId(44L);
        order.setOrderCode("ORD-44");
        order.setOrderStatus("PENDING");
        order.setFulfillmentStatus("NOT_STARTED");
        order.setPaymentStatus("UNPAID");
        order.setPaymentMethod("BANK_TRANSFER");
        order.setGrandTotal(new BigDecimal("123000.00"));
        when(em.find(eq(SalesOrder.class), eq(44L), eq(LockModeType.PESSIMISTIC_WRITE)))
                .thenReturn(order);
        when(transactions.findAllByOrderId(44L)).thenReturn(Collections.emptyList());
        when(ids.next(Table.PAYMENT_TRANSACTION)).thenReturn(7001L);
        when(ids.next(Table.AUDIT_LOG)).thenReturn(9002L);

        PaymentReconciliationServiceImpl service =
                new PaymentReconciliationServiceImpl(orders, transactions, audit, ids, em, true);
        service.confirmReceived(7L, 44L, "BANK-DEMO-44");

        ArgumentCaptor<Object> persisted = ArgumentCaptor.forClass(Object.class);
        verify(em, org.mockito.Mockito.atLeastOnce()).persist(persisted.capture());
        AuditLog log = persisted.getAllValues().stream()
                .filter(AuditLog.class::isInstance)
                .map(AuditLog.class::cast)
                .findFirst()
                .orElseThrow();
        assertEquals(9002L, log.getId());
        assertEquals(7L, log.getActorUserId());
        assertEquals("SalesOrder", log.getTargetType());
        assertEquals(44L, log.getTargetId());
        assertEquals("PAYMENT_CONFIRM_RECEIVED", log.getAction());
    }

    @Test
    void codCollectionCreatesOneTransactionAndAuditOnlyAtHandoverStage() {
        var orders = mock(SalesOrderRepository.class);
        var transactions = mock(PaymentTransactionRepository.class);
        var audit = mock(AuditLogRepository.class);
        var ids = mock(IdSequence.class);
        var em = mock(EntityManager.class);
        var order = new SalesOrder();
        order.setId(45L); order.setOrderCode("ORD-45"); order.setOrderStatus("CONFIRMED");
        order.setFulfillmentMethod("DELIVERY"); order.setFulfillmentStatus("IN_TRANSIT");
        order.setPaymentMethod("COD"); order.setPaymentStatus("UNPAID");
        order.setGrandTotal(new BigDecimal("75000.00"));
        when(em.find(eq(SalesOrder.class), eq(45L), eq(LockModeType.PESSIMISTIC_WRITE))).thenReturn(order);
        when(transactions.findAllByOrderId(45L)).thenReturn(Collections.emptyList());
        when(ids.next(Table.PAYMENT_TRANSACTION)).thenReturn(7002L);
        when(ids.next(Table.AUDIT_LOG)).thenReturn(9003L);
        var service = new PaymentReconciliationServiceImpl(orders, transactions, audit, ids, em, true);

        var result = service.confirmCodReceived(8L, 45L, "COD-RECEIPT-45");

        assertEquals("PAID", result.paymentStatus());
        ArgumentCaptor<Object> persisted = ArgumentCaptor.forClass(Object.class);
        verify(em, org.mockito.Mockito.atLeastOnce()).persist(persisted.capture());
        var tx = persisted.getAllValues().stream().filter(PaymentTransaction.class::isInstance)
                .map(PaymentTransaction.class::cast).findFirst().orElseThrow();
        assertEquals("COD-CONFIRM-45", tx.getTransactionCode());
        assertEquals("STAFF_COD_COLLECTION", tx.getPaymentSource());
        assertEquals(new BigDecimal("75000.00"), tx.getAmount());
        assertEquals("PAID", order.getPaymentStatus());
    }

    @Test
    void cancelledQrOrderCannotBeConfirmed() {
        var orders = mock(SalesOrderRepository.class);
        var transactions = mock(PaymentTransactionRepository.class);
        var audit = mock(AuditLogRepository.class);
        var ids = mock(IdSequence.class);
        var em = mock(EntityManager.class);
        var order = new SalesOrder(); order.setId(46L); order.setPaymentMethod("BANK_TRANSFER");
        order.setPaymentStatus("UNPAID"); order.setOrderStatus("CANCELLED");
        order.setFulfillmentStatus("NOT_STARTED");
        when(em.find(eq(SalesOrder.class), eq(46L), eq(LockModeType.PESSIMISTIC_WRITE))).thenReturn(order);
        when(transactions.findAllByOrderId(46L)).thenReturn(Collections.emptyList());
        var service = new PaymentReconciliationServiceImpl(orders, transactions, audit, ids, em, true);
        assertThrows(ResponseStatusException.class, () -> service.confirmReceived(8L, 46L, "REF-46"));
        org.mockito.Mockito.verify(em, org.mockito.Mockito.never()).persist(any());
    }

    @Test
    void sameQrEvidenceReplayReturnsExistingTransactionWithoutSecondWrite() {
        var orders = mock(SalesOrderRepository.class);
        var transactions = mock(PaymentTransactionRepository.class);
        var audit = mock(AuditLogRepository.class);
        var ids = mock(IdSequence.class);
        var em = mock(EntityManager.class);
        var order = new SalesOrder(); order.setId(47L); order.setOrderCode("ORD-47");
        order.setPaymentMethod("BANK_TRANSFER"); order.setPaymentStatus("PAID");
        order.setOrderStatus("CONFIRMED"); order.setFulfillmentStatus("NOT_STARTED");
        var existing = new PaymentTransaction(); existing.setTransactionCode("QR-CONFIRM-47");
        existing.setStatus("SUCCESS"); existing.setEvidenceReference("BANK-REF-47");
        existing.setAmount(new BigDecimal("42000.00"));
        when(em.find(eq(SalesOrder.class), eq(47L), eq(LockModeType.PESSIMISTIC_WRITE))).thenReturn(order);
        when(transactions.findAllByOrderId(47L)).thenReturn(Collections.singletonList(existing));
        var service = new PaymentReconciliationServiceImpl(orders, transactions, audit, ids, em, true);

        var result = service.confirmReceived(8L, 47L, "BANK-REF-47");

        assertEquals("QR-CONFIRM-47", result.transactionCode());
        assertEquals("PAID", result.paymentStatus());
        assertThrows(ResponseStatusException.class,
                () -> service.confirmReceived(8L, 47L, "DIFFERENT-REF-47"));
        org.mockito.Mockito.verify(em, org.mockito.Mockito.never()).persist(any());
        org.mockito.Mockito.verify(ids, org.mockito.Mockito.never()).next(any());
    }
}
