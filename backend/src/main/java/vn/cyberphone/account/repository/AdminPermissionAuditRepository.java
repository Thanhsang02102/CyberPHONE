/**
 * Task: S2-12 | Trí
 */
package vn.cyberphone.account.repository;




import vn.cyberphone.account.entity.PermissionAudit;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/** Truy xuất dữ liệu Entity PermissionAudit thông qua Spring Data JPA. */
public interface AdminPermissionAuditRepository extends JpaRepository<PermissionAudit, Long> {

    // [S2-12] Tải tối đa 100 dòng lịch sử hoặc chứng từ mới nhất | Trí
    List<PermissionAudit> findTop100ByOrderByIdDesc();
}
