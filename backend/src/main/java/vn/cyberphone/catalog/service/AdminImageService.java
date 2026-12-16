/**
 * Task: S2-15 | Gia Anh
 */
package vn.cyberphone.catalog.service;

import java.util.List;
import java.util.Map;

public interface AdminImageService {
    // [S2-15] Danh sách và ô tìm kiếm ảnh trong Quản lý ảnh | Gia Anh
    List<Map<String, Object>> allImages();

    // [S2-15] Xem thư viện ảnh khi mở chi tiết sản phẩm | Gia Anh
    List<Map<String, Object>> imagesByProduct(long product);

    // [S2-15] Danh sách ảnh của biến thể SKU | Gia Anh
    List<Map<String, Object>> images(long variant);

    // [S2-15] Nút Thêm ảnh và chọn ảnh đại diện của SKU | Gia Anh
    long image(long variant, String url, boolean primary, int order);

    // [S2-15] Nút Xóa ảnh SKU; cập nhật ảnh đại diện nếu cần | Gia Anh
    void deleteImage(long id);

}
