/**
 * Task: S4-09 | Sang
 */
package vn.cyberphone.warehouse.service;

import java.util.List;
import java.util.Map;

public interface WarehouseReconciliationService {
    // [S4-09] Tab Đối chiếu kho: so sánh số lượng đã giữ với đơn đang hoạt động | Sang
    List<Map<String, Object>> reconcile();

}
