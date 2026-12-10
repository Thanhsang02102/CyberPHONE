package cyberphone.com.order.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import cyberphone.com.order.entity.OrderItem;
import cyberphone.com.order.entity.SalesOrder;
import cyberphone.com.order.repository.OrderItemRepository;
import cyberphone.com.order.repository.SalesOrderRepository;
import cyberphone.com.order.service.BankTransferReportService;
import cyberphone.com.order.service.CancelOrderService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class SelfOrderReadServiceImplTest {
    @Test
    void detailPreservesShippingCapabilitiesPaymentEvidenceAndOrderItemIdentity() {
        SalesOrderRepository orders = mock(SalesOrderRepository.class);
        OrderItemRepository items = mock(OrderItemRepository.class);
        CancelOrderService cancellations = mock(CancelOrderService.class);
        BankTransferReportService bankTransfers = mock(BankTransferReportService.class);
        SalesOrder order = new SalesOrder();
        order.setId(81L);
        order.setOrderCode("ORD-81");
        order.setChannel("ONLINE");
        order.setCreatedByUserId(8L);
        order.setOrderStatus("CONFIRMED");
        order.setPaymentStatus("UNPAID");
        order.setFulfillmentStatus("NOT_STARTED");
        order.setFulfillmentMethod("DELIVERY");
        order.setPaymentMethod("QR");
        order.setSubtotal(new BigDecimal("153000"));
        order.setSkuDiscountTotal(BigDecimal.ZERO);
        order.setOrderDiscountTotal(BigDecimal.ZERO);
        order.setShippingFee(new BigDecimal("30000"));
        order.setGrandTotal(new BigDecimal("183000"));
        order.setPaymentReviewStatus("REPORTED");
        LocalDateTime reportedAt = LocalDateTime.parse("2026-12-10T10:00:00");
        order.setPaymentReportedAt(reportedAt);
        order.setCustomerReceivedAt(null);

        OrderItem line = new OrderItem();
        line.setId(120L);
        line.setVariantId(7L);
        line.setProductNameSnapshot("Synthetic phone");
        line.setSkuCodeSnapshot("SKU-7");
        line.setVariantSnapshot("128 GB");
        line.setQuantity(1);
        line.setUnitSellingPrice(new BigDecimal("153000"));
        line.setLineTotal(new BigDecimal("153000"));

        when(orders.findByIdAndCreatedByUserIdAndChannel(81L, 8L, "ONLINE")).thenReturn(Optional.of(order));
        when(items.findAllByOrderIdOrderByVariantIdAscIdAsc(81L)).thenReturn(List.of(line));
        when(cancellations.canRequestCancellation(order)).thenReturn(true);
        when(bankTransfers.canReport(order)).thenReturn(false);

        var result = new SelfOrderReadServiceImpl(orders, items, cancellations, bankTransfers).detail(8L, 81L);

        assertEquals(new BigDecimal("30000"), result.shippingFee());
        assertEquals(new BigDecimal("183000"), result.order().grandTotal());
        assertEquals("DELIVERY", result.fulfillmentMethod());
        assertTrue(result.canRequestCancellation());
        assertEquals("REPORTED", result.paymentReviewStatus());
        assertEquals(reportedAt, result.paymentReportedAt());
        assertFalse(result.canReportBankTransfer());
        assertFalse(result.canReview());
        assertEquals("120", result.items().get(0).id());
        assertEquals(7L, result.items().get(0).variantId());
    }
}
