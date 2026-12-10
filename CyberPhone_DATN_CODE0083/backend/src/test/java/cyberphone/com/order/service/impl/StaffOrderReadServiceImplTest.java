package cyberphone.com.order.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cyberphone.com.catalog.entity.Product;
import cyberphone.com.catalog.entity.ProductVariant;
import cyberphone.com.catalog.repository.ProductRepository;
import cyberphone.com.catalog.repository.ProductVariantRepository;
import cyberphone.com.order.entity.OrderItem;
import cyberphone.com.order.entity.SalesOrder;
import cyberphone.com.order.repository.OrderItemRepository;
import cyberphone.com.order.repository.SalesOrderRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class StaffOrderReadServiceImplTest {
    @Test
    void returnsOrderItemIdFulfillmentMethodAndProductTypeForTheStaffContract() {
        SalesOrderRepository orders = mock(SalesOrderRepository.class);
        OrderItemRepository items = mock(OrderItemRepository.class);
        ProductVariantRepository variants = mock(ProductVariantRepository.class);
        ProductRepository products = mock(ProductRepository.class);
        SalesOrder order = order();
        OrderItem line = line(12L, 7L);
        ProductVariant variant = new ProductVariant();
        variant.setId(7L);
        variant.setProductId(70L);
        Product product = new Product();
        product.setId(70L);
        product.setProductType("ACCESSORY");

        when(orders.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(order)));
        when(items.findAllByOrderIdInOrderByIdAsc(anyCollection())).thenReturn(List.of(line));
        when(variants.findAllById(anyCollection())).thenReturn(List.of(variant));
        when(products.findAllById(anyCollection())).thenReturn(List.of(product));

        var result = new StaffOrderReadServiceImpl(orders, items, variants, products).list(0, 20).getContent().get(0);

        assertEquals("PICKUP", result.fulfillmentMethod());
        assertEquals(new BigDecimal("123000"), result.grandTotal());
        assertEquals(12L, result.lines().get(0).id());
        assertEquals(7L, result.lines().get(0).variantId());
        assertEquals("ACCESSORY", result.lines().get(0).productType());
    }

    @Test
    void failsClosedWhenCatalogCannotProveTheOrderLineProductType() {
        SalesOrderRepository orders = mock(SalesOrderRepository.class);
        OrderItemRepository items = mock(OrderItemRepository.class);
        ProductVariantRepository variants = mock(ProductVariantRepository.class);
        ProductRepository products = mock(ProductRepository.class);
        when(orders.findById(5L)).thenReturn(Optional.of(order()));
        when(items.findAllByOrderIdOrderByVariantIdAscIdAsc(5L)).thenReturn(List.of(line(12L, 7L)));
        when(variants.findAllById(anyCollection())).thenReturn(List.of());
        when(products.findAllById(anyCollection())).thenReturn(List.of());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> new StaffOrderReadServiceImpl(orders, items, variants, products).one(5L));
        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, error.getStatusCode());
    }

    private static SalesOrder order() {
        SalesOrder order = new SalesOrder();
        order.setId(5L);
        order.setOrderCode("ORD-5");
        order.setChannel("ONLINE");
        order.setOrderStatus("CONFIRMED");
        order.setPaymentStatus("PAID");
        order.setFulfillmentStatus("PREPARING");
        order.setFulfillmentMethod("PICKUP");
        order.setPaymentMethod("QR");
        order.setGrandTotal(new BigDecimal("123000"));
        return order;
    }

    private static OrderItem line(long id, long variantId) {
        OrderItem line = new OrderItem();
        line.setId(id);
        line.setOrderId(5L);
        line.setVariantId(variantId);
        line.setProductNameSnapshot("Synthetic product");
        line.setSkuCodeSnapshot("SKU-5");
        line.setVariantSnapshot("Default");
        line.setQuantity(1);
        line.setUnitSellingPrice(new BigDecimal("123000"));
        line.setLineTotal(new BigDecimal("123000"));
        line.setAllocationStatus("NOT_ASSIGNED");
        return line;
    }
}
