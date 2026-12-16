/**
 * Task: S4-03 | Sang
 */
package vn.cyberphone.warehouse.repository;




import vn.cyberphone.warehouse.entity.Supplier;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/** Truy xuất dữ liệu Entity Supplier thông qua Spring Data JPA. */
public interface WarehouseSupplierRepository extends JpaRepository<Supplier, Long> {

    // [S4-03] Dropdown chọn nhà cung cấp sắp xếp theo tên | Sang
    List<Supplier> findAllByOrderByNameAsc();
}
