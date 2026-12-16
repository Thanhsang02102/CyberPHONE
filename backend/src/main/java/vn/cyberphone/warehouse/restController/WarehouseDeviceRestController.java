/**
 * Task: S4-10 | Sang
 */
package vn.cyberphone.warehouse.restController;




import vn.cyberphone.warehouse.service.WarehouseDeviceService;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/warehouse")
public class WarehouseDeviceRestController {
    private final WarehouseDeviceService s;

    // [S4-10] Khởi tạo lớp và các phụ thuộc cần thiết | Sang
    public WarehouseDeviceRestController(WarehouseDeviceService s) {
        this.s = s;
    }

    // [S4-10] Dữ liệu gửi từ giao diện | Sang
    public record DeviceBody(String imei, String serialNumber){
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'DEVICE_MANAGE')")

    // [S4-10] Bảng IMEI/serial toàn kho; GET /warehouse/devices | Sang
    @GetMapping("/devices") public List<Map<String, Object>> allDevices(){
        return s.allDevices();
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'DEVICE_MANAGE')")

    // [S4-10] Danh sách IMEI theo SKU; GET /warehouse/variants/{id}/devices | Sang
    @GetMapping("/variants/{id}/devices") public List<Map<String, Object>> devices(@PathVariable long id){
        return s.devices(id);
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'DEVICE_MANAGE')")

    // [S4-10] Nút Thêm IMEI hoặc serial; POST /warehouse/variants/{id}/devices | Sang
    @PostMapping("/variants/{id}/devices") public Map<String, Long> register(@PathVariable long id, @RequestBody DeviceBody b){
        return Map.of("id", s.registerDevice(id, b.imei(), b.serialNumber()));
    }
}
