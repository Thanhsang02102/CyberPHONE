package cyberphone.com.order.service.impl;

import cyberphone.com.order.entity.OrderItem;
import cyberphone.com.order.entity.SalesOrder;
import cyberphone.com.order.repository.OrderItemRepository;
import cyberphone.com.order.repository.SalesOrderRepository;
import cyberphone.com.order.service.StaffOrderReadService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** B07 staff READ only. No JPA entities serialized to HTTP. */
@Service
public class StaffOrderReadServiceImpl implements StaffOrderReadService {
    private final SalesOrderRepository orders;
    private final OrderItemRepository items;

    public StaffOrderReadServiceImpl(SalesOrderRepository orders, OrderItemRepository items) {
        this.orders = orders;
        this.items = items;
    }

    private static OrderLine line(OrderItem item) {
        return new OrderLine(item.getId(), item.getVariantId(), item.getProductNameSnapshot(),
                item.getSkuCodeSnapshot(), item.getVariantSnapshot(),
                item.getQuantity() == null ? 0 : item.getQuantity(),
                item.getUnitSellingPrice(), item.getLineTotal(),
                item.getAllocationStatus(), item.getDeviceUnitId());
    }

    private OrderData view(SalesOrder order, List<OrderItem> lines) {
        return new OrderData(order.getId(), order.getOrderCode(), order.getChannel(),
                order.getOrderStatus(), order.getPaymentStatus(), order.getFulfillmentStatus(),
                order.getPaymentMethod(), order.getRecipientName(), order.getRecipientPhone(),
                order.getDeliveryAddress(), order.getGrandTotal(), order.getCreatedAt(),
                lines.stream().map(StaffOrderReadServiceImpl::line).toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderData> list(int page, int size) {
        if (page < 0 || page > 100000 || size < 1 || size > 50)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        Page<SalesOrder> pageOrders = orders.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id")));
        if (pageOrders.isEmpty()) return pageOrders.map(order -> view(order, List.of()));
        Map<Long, List<OrderItem>> linesByOrder = new HashMap<>();
        for (OrderItem item : items.findAllByOrderIdInOrderByIdAsc(
                pageOrders.getContent().stream().map(SalesOrder::getId).toList())) {
            linesByOrder.computeIfAbsent(item.getOrderId(), key -> new ArrayList<>()).add(item);
        }
        return pageOrders.map(order -> view(order, linesByOrder.getOrDefault(order.getId(), List.of())));
    }

    @Override
    @Transactional(readOnly = true)
    public OrderData one(long id) {
        if (id < 1) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        SalesOrder order = orders.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        return view(order, items.findAllByOrderIdOrderByVariantIdAscIdAsc(id));
    }
}
