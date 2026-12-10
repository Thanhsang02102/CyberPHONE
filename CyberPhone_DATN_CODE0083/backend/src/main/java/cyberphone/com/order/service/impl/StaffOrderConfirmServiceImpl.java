package cyberphone.com.order.service.impl;

import cyberphone.com.order.entity.SalesOrder;
import cyberphone.com.order.repository.SalesOrderRepository;
import cyberphone.com.order.service.StaffOrderConfirmService;
import cyberphone.com.common.service.IdSequence;
import cyberphone.com.common.service.IdSequence.Table;
import cyberphone.com.ops.entity.AuditLog;
import cyberphone.com.ops.repository.AuditLogRepository;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** B07 opt-in staff state transition. Does not decrement stock or fake payment success. */
@Service
public class StaffOrderConfirmServiceImpl implements StaffOrderConfirmService {
    private final SalesOrderRepository orders;
    private final AuditLogRepository audit;
    private final IdSequence ids;
    private final boolean enabled;

    public StaffOrderConfirmServiceImpl(SalesOrderRepository orders, AuditLogRepository audit,
            IdSequence ids,
            @Value("${cyberphone.sprint3.order-confirm-enabled:false}") boolean enabled) {
        this.orders = orders;
        this.audit = audit;
        this.ids = ids;
        this.enabled = enabled;
    }

    @Override
    @Transactional
    public Confirmation confirm(long id, long actorUserId) {
        if (!enabled)
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "staff confirm disabled until SQL tests");
        if (id < 1) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        SalesOrder order = orders.findTopById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!"PENDING".equals(order.getOrderStatus()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "not pending");
        if (!"COD".equals(order.getPaymentMethod()) && !"PAID".equals(order.getPaymentStatus()))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "QR payment not verified");
        order.setOrderStatus("CONFIRMED");
        order.setConfirmedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());
        orders.saveAndFlush(order);

        // Operator trace: TC-ORD-02 requires history of who confirmed, readable from data.
        LocalDateTime now = LocalDateTime.now();
        AuditLog log = AuditLog.create();
        log.setId(ids.next(Table.AUDIT_LOG));
        log.setActorUserId(actorUserId);
        log.setAction("ORDER_CONFIRMED");
        log.setTargetType("SalesOrder");
        log.setTargetId(order.getId());
        log.setOldValue("PENDING");
        log.setNewValue("CONFIRMED");
        log.setReason("Staff confirmed a COD/prepaid order");
        log.setCorrelationId("ORDER_CONFIRM-" + order.getId());
        log.setCreatedAt(now);
        audit.save(log);
        return new Confirmation(order.getId(), order.getOrderCode(), order.getOrderStatus(),
                Long.toString(actorUserId));
    }
}
