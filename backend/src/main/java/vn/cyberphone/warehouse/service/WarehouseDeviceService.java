/**
 * Task: S4-10 | Sang
 */
package vn.cyberphone.warehouse.service;

import java.util.List;
import java.util.Map;

public interface WarehouseDeviceService {
    // [S4-10] Bảng danh sách và tìm kiếm thiết bị IMEI | Sang
    List<Map<String, Object>> allDevices();

    // [S4-10] Danh sách IMEI theo SKU được chọn | Sang
    List<Map<String, Object>> devices(long variant);

    // [S4-10] Nút Thêm IMEI/serial vào SKU kho | Sang
    long registerDevice(long variant, String imei, String serial);

}
