/**
 * Task: S2-12 | Trí
 */
package vn.cyberphone.account.repository;




import vn.cyberphone.account.entity.RolePermission;
import vn.cyberphone.account.entity.RolePermissionId;
import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

/** Lưu quyền theo vai trò; sử dụng Derived Query trên khóa ghép và quan hệ Entity. */
public interface AdminRolePermissionRepository extends JpaRepository<RolePermission, RolePermissionId> {

    // [S2-12] Đọc các quyền đã cấp cho vai trò được chọn | Trí
    List<RolePermission> findById_RoleId(Long roleId);

    /** Nạp quyền liên quan trong cùng truy vấn để tránh tải lặp từng quyền. */
    // [S2-12] Đọc quyền của nhiều vai trò gán cho tài khoản | Trí
    @EntityGraph(attributePaths = "permission")

    List<RolePermission> findById_RoleIdIn(Collection<Long> roleIds);

    /** Kiểm tra quyền trực tiếp trong database, không tải toàn bộ cấp quyền lên Java. */

    // [S2-12] Kiểm tra vai trò có quyền được yêu cầu hay không | Trí
    boolean existsById_RoleIdInAndPermission_Code(Collection<Long> roleIds, String code);
}
