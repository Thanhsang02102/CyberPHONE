/**
 * Task: S5-08 | Tuấn
 */
package vn.cyberphone.favorite.service;

import java.util.List;
import java.util.Map;

public interface CustomerFavoriteService {
    // [S5-08] Trang Yêu thích: danh sách sản phẩm đã lưu | Tuấn
    List<Map<String, Object>> favorites(long user);

    // [S5-08] Nút trái tim Thêm/Bỏ yêu thích sản phẩm | Tuấn
    void favorite(long user, long product, boolean add);

    // [S5-08] Bảng thống kê sản phẩm được yêu thích | Tuấn
    List<Map<String, Object>> favoriteStats();

}
