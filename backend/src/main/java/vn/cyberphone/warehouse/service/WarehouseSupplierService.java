/**
 * Task: S4-03 | Sang
 */
package vn.cyberphone.warehouse.service;




import vn.cyberphone.warehouse.dto.WarehouseDtos.SupplierRequest;
import vn.cyberphone.warehouse.dto.WarehouseDtos;
import java.util.List;
import java.util.Map;
public interface WarehouseSupplierService {
    // [S4-03] Tab Nhà cung cấp: danh sách và ô tìm kiếm NCC | Sang
    List<Map<String, Object>> suppliers();

    // [S4-03] Nút Thêm nhà cung cấp | Sang
    long addSupplier(WarehouseDtos.SupplierRequest req);

}
