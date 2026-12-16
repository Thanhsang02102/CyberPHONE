/**
 * Task: S2-12 | Trí
 */
package vn.cyberphone.account.repository;




import vn.cyberphone.account.entity.Permission;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

/** Truy xuất dữ liệu Entity Permission thông qua Spring Data JPA. */
public interface AdminPermissionRepository extends JpaRepository<Permission, Long> {

    // [S2-12] Tra cứu quyền theo mã trong Ma trận phân quyền | Trí
    Optional<Permission> findByCode(String code);

    // [S2-12] Tải các checkbox quyền theo nhóm chức năng | Trí
    List<Permission> findAllByOrderByModuleAscCodeAsc();
}
