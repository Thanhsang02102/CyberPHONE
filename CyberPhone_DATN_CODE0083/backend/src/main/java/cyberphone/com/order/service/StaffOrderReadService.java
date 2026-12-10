package cyberphone.com.order.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;

public interface StaffOrderReadService {
    /** One order line as needed by staff prep (device assignment) and detail views. */
    record OrderLine(Long id, Long variantId, String productType, String productName, String sku, String variant,
            int quantity, BigDecimal unitSellingPrice, BigDecimal lineTotal,
            String allocationStatus, Long deviceUnitId) {}

    record OrderData(Long id, String code, String channel, String status,
            String paymentStatus, String fulfillmentStatus, String fulfillmentMethod, String paymentMethod,
            String recipientName, String recipientPhone, String deliveryAddress,
            BigDecimal grandTotal, LocalDateTime createdAt, List<OrderLine> lines) {}

    Page<OrderData> list(int page, int size);

    OrderData one(long id);
}
