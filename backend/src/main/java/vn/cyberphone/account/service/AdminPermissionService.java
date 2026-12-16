/**
 * Task: S2-12 | Trí
 */
package vn.cyberphone.account.service;

import java.util.List;
import java.util.Map;

/** Public contract for live, role-based permissions. */
public interface AdminPermissionService {

    /** Dữ liệu ma trận quyền gồm vai trò, quyền và các cặp quyền đã cấp. */
    // [S2-12] Trang Ma trận phân quyền: tải checkbox đã cấp | Trí
    Map<String, Object> matrix();

    // [S2-12] Dropdown lọc vai trò trong ma trận | Trí
    List<Map<String, Object>> roles();

    // [S2-12] Ô tìm quyền và lọc nhóm chức năng | Trí
    List<Map<String, Object>> permissions();

    // [S2-12] Tải các quyền của tài khoản đang đăng nhập | Trí
    List<String> mine(long userId);

    // [S2-12] Xem quyền đã cấp cho một vai trò | Trí
    List<Map<String, Object>> grants(long roleId);

    // [S2-12] Tích/Bỏ tích một ô quyền của vai trò | Trí
    void update(long actor, long roleId, long permissionId, boolean granted);

    // [S2-12] Nút Lưu thay đổi: ghi nhiều checkbox trong một giao dịch | Trí
    void updateBatch(long actor, List<GrantChange> changes);

    record GrantChange(Long roleId, Long permissionId, boolean granted) {
    }
}
