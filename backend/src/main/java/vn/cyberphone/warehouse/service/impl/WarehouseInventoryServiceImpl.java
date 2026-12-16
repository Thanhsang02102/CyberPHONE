/**
 * Task: S4-06 | Sang
 */
package vn.cyberphone.warehouse.service.impl;




import vn.cyberphone.catalog.entity.ProductVariant;
import vn.cyberphone.catalog.repository.AdminProductVariantRepository;
import vn.cyberphone.warehouse.service.WarehouseInventoryService;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class WarehouseInventoryServiceImpl implements WarehouseInventoryService {
    private final AdminProductVariantRepository variants;

    // [S4-06] Khởi tạo và liên kết Repository/Service cho nghiệp vụ | Sang
    public WarehouseInventoryServiceImpl(AdminProductVariantRepository variants) {
        this.variants = variants;
    }

    @Override
    @Transactional(readOnly = true)

    // [S4-06] Bảng tồn kho SKU, ô tìm kiếm và bộ lọc tồn hàng | Sang
    public List<Map<String, Object>> inventory() {
        List<ProductVariant> data = variants.findAll();
        data.sort(Comparator.comparing((ProductVariant v) -> v.getProduct().getName(), Comparator.nullsLast(String::compareToIgnoreCase)).thenComparing(v -> v.sku));
        List<Map<String, Object>> output = new ArrayList<>();
        for (ProductVariant v : data) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", v.id);
            item.put("sku", v.sku);
            item.put("productName", v.getProduct().getName());
            item.put("price", v.price);
            item.put("status", v.status);
            item.put("stockQuantity", v.stockQuantity);
            item.put("reservedQuantity", v.reservedQuantity);
            item.put("availableQuantity", v.stockQuantity - v.reservedQuantity);
            output.add(item);
        }
        return output;
    }
}
