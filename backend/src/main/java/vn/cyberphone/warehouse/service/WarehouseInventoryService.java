/**
 * Task: S4-06 | Sang
 */
package vn.cyberphone.warehouse.service;

import java.util.List;
import java.util.Map;

public interface WarehouseInventoryService {
    // [S4-06] Bảng tồn kho SKU, ô tìm kiếm và bộ lọc tồn hàng | Sang
    List<Map<String, Object>> inventory();

}
