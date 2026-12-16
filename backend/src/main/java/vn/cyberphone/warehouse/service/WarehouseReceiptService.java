/**
 * Task: S4-03 | Sang
 */
package vn.cyberphone.warehouse.service;




import vn.cyberphone.warehouse.dto.WarehouseDtos.ReceiptRequest;
import vn.cyberphone.warehouse.dto.WarehouseDtos;
import java.util.List;
import java.util.Map;
public interface WarehouseReceiptService {
    // [S4-03] Tab Nhập kho: bảng phiếu nhập và lọc trạng thái | Sang
    List<Map<String, Object>> receipts();

    // [S4-03] Nút Xem chi tiết phiếu nhập | Sang
    Map<String, Object> receiptDetail(long id);

    // [S4-03] Nút Tạo phiếu nhập DRAFT | Sang
    long createReceipt(WarehouseDtos.ReceiptRequest req, long actor);

    // [S4-03] Nút Xác nhận nhập kho; tăng tồn SKU nguyên tử | Sang
    void confirmReceipt(long id);

}
