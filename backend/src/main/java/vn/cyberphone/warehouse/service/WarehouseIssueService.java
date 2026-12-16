/**
 * Task: S4-03 | Sang
 */
package vn.cyberphone.warehouse.service;




import vn.cyberphone.warehouse.dto.WarehouseDtos.ManualIssueRequest;
import vn.cyberphone.warehouse.dto.WarehouseDtos;
import java.util.List;
import java.util.Map;
public interface WarehouseIssueService {
    // [S4-03] Tab Xuất kho: bảng phiếu xuất và lọc trạng thái | Sang
    List<Map<String, Object>> issues();

    // [S4-03] Nút Xem chi tiết phiếu xuất | Sang
    Map<String, Object> issueDetail(long id);

    // [S4-03] Nút Tạo phiếu xuất DRAFT | Sang
    long createIssue(WarehouseDtos.ManualIssueRequest req, long actor);

    // [S4-03] Nút Xác nhận xuất kho | Sang
    void confirmIssue(long id);

    // [S4-03] Xác nhận xuất kho từ nút chuyển trạng thái đơn hàng | Sang
    void confirmOrderIssue(long id);

}
