/**
 * Task: S4-03 | Sang
 */
package vn.cyberphone.warehouse.service.impl;




import vn.cyberphone.exception.SharedApiException;
import vn.cyberphone.warehouse.dto.WarehouseDtos.SupplierRequest;
import vn.cyberphone.warehouse.dto.WarehouseDtos;
import vn.cyberphone.warehouse.entity.Supplier;
import vn.cyberphone.warehouse.repository.WarehouseSupplierRepository;
import vn.cyberphone.warehouse.service.WarehouseSupplierService;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class WarehouseSupplierServiceImpl implements WarehouseSupplierService {
    private final WarehouseSupplierRepository suppliers;

    // [S4-03] Khởi tạo và liên kết Repository/Service cho nghiệp vụ | Sang
    public WarehouseSupplierServiceImpl(WarehouseSupplierRepository suppliers) {
        this.suppliers = suppliers;
    }

    // [S4-03] Nhà cung cấp | Sang
    private static SharedApiException invalid(String detail) {
        return new SharedApiException(HttpStatus.BAD_REQUEST, detail);
    }

    @Override
    @Transactional(readOnly = true)

    // [S4-03] Tab Nhà cung cấp: danh sách và ô tìm kiếm NCC | Sang
    public List<Map<String, Object>> suppliers() {
        return suppliers.findAllByOrderByNameAsc().stream().map(s -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", s.id); row.put("name", s.name);
            row.put("phone", s.phone); row.put("address", s.address); row.put("email", s.email);
            return row;
        }
        ).toList();
    }

    @Override
    @Transactional

    // [S4-03] Nút Thêm nhà cung cấp | Sang
    public long addSupplier(WarehouseDtos.SupplierRequest req) {
        if (req.name() == null || req.name().isBlank()) throw invalid("Tên nhà cung cấp bắt buộc");
        Supplier supplier = new Supplier();
        supplier.name = req.name().trim();
        supplier.phone = req.phone();
        supplier.address = req.address();
        supplier.email = req.email();
        return suppliers.saveAndFlush(supplier).id;
    }
}
