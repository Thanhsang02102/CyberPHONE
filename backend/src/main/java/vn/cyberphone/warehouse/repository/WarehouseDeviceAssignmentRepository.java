/**
 * Task: S4-10 | Sang
 */
package vn.cyberphone.warehouse.repository;




import vn.cyberphone.warehouse.entity.DeviceAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

/** Truy xuất dữ liệu Entity DeviceAssignment thông qua Spring Data JPA. */
/** Truy xuất liên kết thiết bị IMEI với đơn xuất kho. */
public interface WarehouseDeviceAssignmentRepository extends JpaRepository<DeviceAssignment, Long> {
}
