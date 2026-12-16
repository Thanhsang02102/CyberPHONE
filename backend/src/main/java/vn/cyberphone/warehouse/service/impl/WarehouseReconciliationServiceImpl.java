/**
 * Task: S4-09 | Sang
 */
package vn.cyberphone.warehouse.service.impl;




import vn.cyberphone.catalog.entity.ProductVariant;
import vn.cyberphone.catalog.repository.AdminProductVariantRepository;
import vn.cyberphone.order.repository.SaleOrderDetailRepository.ActiveReservationTotal;
import vn.cyberphone.order.repository.SaleOrderDetailRepository;
import vn.cyberphone.warehouse.service.WarehouseReconciliationService;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class WarehouseReconciliationServiceImpl implements WarehouseReconciliationService {
    private final AdminProductVariantRepository variants;
    private final SaleOrderDetailRepository orderLines;

    // [S4-09] Khởi tạo và liên kết Repository/Service cho nghiệp vụ | Sang
    public WarehouseReconciliationServiceImpl(AdminProductVariantRepository variants, SaleOrderDetailRepository orderLines) {
        this.variants = variants;
        this.orderLines = orderLines;
    }

    @Override
    @Transactional(readOnly = true)

    // [S4-09] Tab Đối chiếu kho: so sánh số lượng đã giữ với đơn đang hoạt động | Sang
    public List<Map<String, Object>> reconcile() {
        Map<Long, Long> expected = new HashMap<>();
        for (SaleOrderDetailRepository.ActiveReservationTotal reservation : orderLines.activeReservations()) {
            expected.put(reservation.getProductVariantId(), reservation.getReservedQuantity());
        }
        List<Map<String, Object>> output = new ArrayList<>();
        for (ProductVariant v : variants.findAll(org.springframework.data.domain.Sort.by("id"))) {
            long actual = v.reservedQuantity;
            long estimated = expected.getOrDefault(v.id, 0L);
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", v.id);
            row.put("sku", v.sku);
            row.put("stockQuantity", v.stockQuantity);
            row.put("reservedQuantity", v.reservedQuantity);
            row.put("expectedReserved", estimated);
            row.put("reservationDelta", actual - estimated);
            output.add(row);
        }
        return output;
    }
}
