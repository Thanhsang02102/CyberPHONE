/**
 * Task: S3-06 | Gia Anh
 */
package vn.cyberphone.discount.service;

import java.util.List;
import java.util.Map;

public interface CustomerProductDiscountService {
    // [S3-06] Khối ưu đãi áp dụng cho sản phẩm trên trang Chi tiết sản phẩm | Gia Anh
    List<Map<String, Object>> discounts(long productId);

}
