/**
 * Task: S3-06 | Gia Anh
 */
package vn.cyberphone.discount.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface AdminDiscountService {
    // [S3-06] Danh sách SKU trong ô chọn sản phẩm áp dụng giảm giá | Gia Anh
    List<Map<String, Object>> discountVariantOptions();

    // [S3-06] Bảng danh sách và bộ lọc mã giảm giá | Gia Anh
    List<Map<String, Object>> discounts();

    // [S3-06] Nút Thêm mã giảm giá | Gia Anh
    long discount(String code, String name, String scope, String type, BigDecimal value, BigDecimal max, String start, String end, List<Long> variantIds);

    // [S3-06] Nút Lưu chỉnh sửa mã giảm giá | Gia Anh
    void updateDiscount(long id, String name, String scope, String type, BigDecimal value, BigDecimal max, String start, String end, List<Long> variantIds);

    // [S3-06] Nút Ngừng mã giảm giá | Gia Anh
    void stopDiscount(long id);

}
