package cyberphone.com.ops;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cyberphone.com.common.service.IdSequence;
import cyberphone.com.common.service.IdSequence.Table;
import cyberphone.com.order.entity.SalesOrder;
import cyberphone.com.order.repository.SalesOrderRepository;
import cyberphone.com.order.service.impl.StaffOrderConfirmServiceImpl;
import cyberphone.com.ops.entity.AuditLog;
import cyberphone.com.ops.repository.AuditLogRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class AuditLogIdAssignmentTest {
    @Test
    void staffConfirmAllocatesAuditLogIdAndWritesExpectedActorAndTarget() {
        SalesOrderRepository orders = mock(SalesOrderRepository.class);
        AuditLogRepository audit = mock(AuditLogRepository.class);
        IdSequence ids = mock(IdSequence.class);
        SalesOrder order = new SalesOrder();
        order.setId(12L);
        order.setOrderCode("ORD-12");
        order.setOrderStatus("PENDING");
        order.setPaymentMethod("COD");
        when(orders.findTopById(12L)).thenReturn(Optional.of(order));
        when(ids.next(Table.AUDIT_LOG)).thenReturn(9001L);

        StaffOrderConfirmServiceImpl service =
                new StaffOrderConfirmServiceImpl(orders, audit, ids, true);
        service.confirm(12L, 7L);

        org.mockito.ArgumentCaptor<AuditLog> captor =
                org.mockito.ArgumentCaptor.forClass(AuditLog.class);
        verify(audit).save(captor.capture());
        AuditLog log = captor.getValue();
        assertEquals(9001L, log.getId());
        assertEquals(7L, log.getActorUserId());
        assertEquals("SalesOrder", log.getTargetType());
        assertEquals(12L, log.getTargetId());
        assertEquals("ORDER_CONFIRMED", log.getAction());
    }

    @Test
    void disabledStaffConfirmDoesNotAllocateOrSaveAuditLog() {
        SalesOrderRepository orders = mock(SalesOrderRepository.class);
        AuditLogRepository audit = mock(AuditLogRepository.class);
        IdSequence ids = mock(IdSequence.class);
        StaffOrderConfirmServiceImpl service =
                new StaffOrderConfirmServiceImpl(orders, audit, ids, false);

        ResponseStatusException ex =
                assertThrows(ResponseStatusException.class, () -> service.confirm(12L, 7L));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, ex.getStatusCode());
        verify(ids, never()).next(Table.AUDIT_LOG);
        verify(audit, never()).save(any());
    }
}
