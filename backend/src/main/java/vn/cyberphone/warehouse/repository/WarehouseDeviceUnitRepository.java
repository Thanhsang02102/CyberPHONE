/**
 * Task: S4-10 | Sang
 */
package vn.cyberphone.warehouse.repository;




import vn.cyberphone.warehouse.entity.DeviceUnit;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

/** Truy xuất dữ liệu Entity DeviceUnit thông qua Spring Data JPA. */
public interface WarehouseDeviceUnitRepository extends JpaRepository<DeviceUnit, Long> {

    // [S4-10] Tab IMEI: tải thiết bị của SKU | Sang
    List<DeviceUnit> findByProductVariantIdOrderByIdAsc(Long id);

    // [S4-10] Lọc IMEI theo SKU và trạng thái | Sang
    List<DeviceUnit> findByProductVariantIdAndStatusOrderByIdAsc(Long id, String status);

    // [S4-10] Đếm tổng số IMEI của SKU | Sang
    long countByProductVariantId(Long id);

    // [S4-10] Đếm IMEI theo trạng thái trong một SKU | Sang
    long countByProductVariantIdAndStatus(Long id, String status);
    // [S4-10] Khóa bản ghi trong giao dịch để chống cập nhật đồng thời | Sang
    @Lock(LockModeType.PESSIMISTIC_WRITE)

    Optional<DeviceUnit> findLockedById(Long id);
}
