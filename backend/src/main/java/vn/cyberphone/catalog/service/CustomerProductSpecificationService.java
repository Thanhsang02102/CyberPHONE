/**
 * Task: S2-15 | Gia Anh
 */
package vn.cyberphone.catalog.service;

import java.util.List;
import java.util.Map;

public interface CustomerProductSpecificationService {
    // [S2-15] Tab Thông số kỹ thuật trên trang Chi tiết sản phẩm | Gia Anh
    List<Map<String, Object>> specifications(long productId);

}
