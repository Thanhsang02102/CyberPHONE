package cyberphone.com.order.service.impl;

import cyberphone.com.catalog.entity.Product;
import cyberphone.com.catalog.entity.ProductVariant;
import cyberphone.com.catalog.repository.ProductRepository;
import cyberphone.com.catalog.repository.ProductVariantRepository;
import cyberphone.com.order.entity.OrderItem;
import cyberphone.com.order.entity.SalesOrder;
import cyberphone.com.order.repository.OrderItemRepository;
import cyberphone.com.order.repository.SalesOrderRepository;
import cyberphone.com.order.service.StaffOrderReadService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** CODE0086 staff READ adapter. No JPA entities are serialized to HTTP. */
@Service
public class StaffOrderReadServiceImpl implements StaffOrderReadService {
    private final SalesOrderRepository orders;
    private final OrderItemRepository items;
    private final ProductVariantRepository variants;
    private final ProductRepository products;

    public StaffOrderReadServiceImpl(SalesOrderRepository orders, OrderItemRepository items,
            ProductVariantRepository variants, ProductRepository products) {
        this.orders = orders;
        this.items = items;
        this.variants = variants;
        this.products = products;
    }

    private Map<Long, String> productTypes(List<OrderItem> lines) {
        Set<Long> variantIds = lines.stream().map(OrderItem::getVariantId).filter(java.util.Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, Long> productByVariant = variants.findAllById(variantIds).stream()
                .filter(variant -> variant.getId() != null && variant.getProductId() != null)
                .collect(Collectors.toMap(ProductVariant::getId, ProductVariant::getProductId));
        Map<Long, String> typeByProduct = products.findAllById(productByVariant.values()).stream()
                .filter(product -> product.getId() != null && product.getProductType() != null)
                .collect(Collectors.toMap(Product::getId, Product::getProductType));
        Map<Long, String> typeByVariant = new HashMap<>();
        productByVariant.forEach((variantId, productId) -> {
            String type = typeByProduct.get(productId);
            if (type != null && !type.isBlank()) typeByVariant.put(variantId, type);
        });
        for (OrderItem line : lines) {
            if (line.getVariantId() == null || !typeByVariant.containsKey(line.getVariantId()))
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                        "Order product type metadata is unavailable");
        }
        return typeByVariant;
    }

    private static OrderLine line(OrderItem item, Map<Long, String> productTypes) {
        return new OrderLine(item.getId(), item.getVariantId(), productTypes.get(item.getVariantId()),
                item.getProductNameSnapshot(),
                item.getSkuCodeSnapshot(), item.getVariantSnapshot(),
                item.getQuantity() == null ? 0 : item.getQuantity(),
                item.getUnitSellingPrice(), item.getLineTotal(),
                item.getAllocationStatus(), item.getDeviceUnitId());
    }

    private OrderData view(SalesOrder order, List<OrderItem> lines, Map<Long, String> productTypes) {
        return new OrderData(order.getId(), order.getOrderCode(), order.getChannel(),
                order.getOrderStatus(), order.getPaymentStatus(), order.getFulfillmentStatus(),
                order.getFulfillmentMethod(), order.getPaymentMethod(), order.getRecipientName(), order.getRecipientPhone(),
                order.getDeliveryAddress(), order.getGrandTotal(), order.getCreatedAt(),
                lines.stream().map(item -> line(item, productTypes)).toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<OrderData> list(int page, int size) {
        if (page < 0 || page > 100000 || size < 1 || size > 50)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        Page<SalesOrder> pageOrders = orders.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id")));
        if (pageOrders.isEmpty()) return pageOrders.map(order -> view(order, List.of(), Map.of()));
        Map<Long, List<OrderItem>> linesByOrder = new HashMap<>();
        for (OrderItem item : items.findAllByOrderIdInOrderByIdAsc(
                pageOrders.getContent().stream().map(SalesOrder::getId).toList())) {
            linesByOrder.computeIfAbsent(item.getOrderId(), key -> new ArrayList<>()).add(item);
        }
        List<OrderItem> allLines = linesByOrder.values().stream().flatMap(List::stream).toList();
        Map<Long, String> typesByVariant = productTypes(allLines);
        return pageOrders.map(order -> view(order, linesByOrder.getOrDefault(order.getId(), List.of()), typesByVariant));
    }

    @Override
    @Transactional(readOnly = true)
    public OrderData one(long id) {
        if (id < 1) throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        SalesOrder order = orders.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        List<OrderItem> lines = items.findAllByOrderIdOrderByVariantIdAscIdAsc(id);
        return view(order, lines, productTypes(lines));
    }
}
