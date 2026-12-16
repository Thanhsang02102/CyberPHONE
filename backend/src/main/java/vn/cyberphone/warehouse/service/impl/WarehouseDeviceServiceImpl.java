/**
 * Task: S4-10 | Sang
 */
package vn.cyberphone.warehouse.service.impl;




import static vn.cyberphone.common.util.SharedUtcTime.nowUtc;
import vn.cyberphone.catalog.entity.ProductVariant;
import vn.cyberphone.catalog.repository.AdminProductVariantRepository;
import vn.cyberphone.exception.SharedApiException;
import vn.cyberphone.warehouse.entity.DeviceUnit;
import vn.cyberphone.warehouse.repository.WarehouseDeviceUnitRepository;
import vn.cyberphone.warehouse.service.WarehouseDeviceService;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class WarehouseDeviceServiceImpl implements WarehouseDeviceService {
    private final AdminProductVariantRepository variants;
    private final WarehouseDeviceUnitRepository devices;

    // [S4-10] Khởi tạo và liên kết Repository/Service cho nghiệp vụ | Sang
    public WarehouseDeviceServiceImpl(AdminProductVariantRepository variants, WarehouseDeviceUnitRepository devices) {
        this.variants = variants;
        this.devices = devices;
    }

    // [S4-10] Quản lý IMEI và serial | Sang
    private static SharedApiException invalid(String text) {
        return new SharedApiException(HttpStatus.BAD_REQUEST, text);
    }

    // [S4-10] Quản lý IMEI và serial | Sang
    private static SharedApiException missing(String text) {
        return new SharedApiException(HttpStatus.NOT_FOUND, text);
    }

    @Override
    @Transactional(readOnly = true)

    // [S4-10] Bảng danh sách và tìm kiếm thiết bị IMEI | Sang
    public List<Map<String, Object>> allDevices() {
        List<Map<String, Object>> out = new ArrayList<>();
        for (DeviceUnit d:devices.findAll(org.springframework.data.domain.PageRequest.of(0, 500,
        org.springframework.data.domain.Sort.by(org.springframework.data.domain.Sort.Direction.DESC,"id"))).getContent()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", d.id);
            row.put("variantId", d.productVariantId);
            row.put("imei", d.imei);
            row.put("serialNumber", d.serialNumber);
            row.put("status", d.status);
            row.put("createdAt", d.createdAt);
            out.add(row);
        }
        return out;
    }

    @Override
    @Transactional(readOnly = true)

    // [S4-10] Danh sách IMEI theo SKU được chọn | Sang
    public List<Map<String, Object>> devices(long variant) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (DeviceUnit d:devices.findByProductVariantIdOrderByIdAsc(variant)) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", d.id);
            row.put("imei", d.imei);
            row.put("serialNumber", d.serialNumber);
            row.put("status", d.status);
            row.put("createdAt", d.createdAt);
            out.add(row);
        }
        return out;
    }

    @Override
    @Transactional

    // [S4-10] Nút Thêm IMEI/serial vào SKU kho | Sang
    public long registerDevice(long variant, String imei, String serial) {
        if ((imei==null || imei.isBlank()) && (serial==null || serial.isBlank()))
        throw invalid("Cần IMEI hoặc số serial");
        if (imei!=null && !imei.isBlank() && !imei.matches("[0-9]{14,16}"))
        throw invalid("IMEI phải gồm 14–16 chữ số");
        ProductVariant sku = variants.findLockedById(variant).orElseThrow(() -> missing("Không tìm thấy SKU"));
        if (devices.countByProductVariantIdAndStatus(variant,"IN_STOCK") >= sku.stockQuantity)
        throw new SharedApiException(HttpStatus.CONFLICT,"Số thiết bị theo dõi không được vượt tồn kho");
        DeviceUnit device = new DeviceUnit();
        device.productVariantId = variant;
        device.imei = imei==null || imei.isBlank()?null:imei.trim();
        device.serialNumber = serial==null || serial.isBlank()?null:serial.trim();
        device.status = "IN_STOCK";
        device.createdAt = nowUtc();
        return devices.saveAndFlush(device).id;
    }
}
