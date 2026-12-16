/**
 * Task: S2-12 | Trí
 */
package vn.cyberphone.account.repository;




import vn.cyberphone.account.entity.Role;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface AdminRoleRepository extends JpaRepository<Role, Long> {

    // [S2-12] Tìm vai trò theo tên khi xác thực hoặc cập nhật quyền | Trí
    Optional<Role> findByRoleName(String roleName);

    // [S2-12] Khóa bản ghi trong giao dịch để chống cập nhật đồng thời | Trí
    @Lock(LockModeType.PESSIMISTIC_WRITE)

    Optional<Role> findLockedById(Long id);
}
