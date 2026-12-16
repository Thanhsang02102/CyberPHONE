/**
 * Task: S2-14 | Trí
 */
package vn.cyberphone.account.service;

import java.util.List;
import java.util.Map;

public interface AdminAccountService {
    // [S2-14] Danh sách lựa chọn vai trò trên trang Quản trị tài khoản | Trí
    List<Map<String, Object>> roles();

    // [S2-14] Ô tìm kiếm tài khoản theo tên hoặc email và bảng tài khoản | Trí
    List<Map<String, Object>> users(String q);

    // [S2-14] Nút Khóa/Mở khóa tài khoản | Trí
    void active(long actor, long id, boolean enabled);

    // [S2-14] Nút Gán/Thu hồi vai trò của tài khoản | Trí
    void role(long actor, long user, long roleId, boolean grant);

}
