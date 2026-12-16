/**
 * Task: S5-07 | Tuấn
 */
package vn.cyberphone.favorite.service;

import java.util.List;
import java.util.Map;

public interface CustomerReviewService {
    // [S5-07] Khung đánh giá tại chi tiết sản phẩm | Tuấn
    List<Map<String, Object>> publicReviews(long product);

    // [S5-07] Nút Gửi/Cập nhật đánh giá sao và bình luận | Tuấn
    void upsertReview(long user, long product, int stars, String comment);

    // [S5-07] Nút Xóa đánh giá của tôi | Tuấn
    void deleteOwnReview(long user, long product);

    // [S5-07] Bảng đánh giá chờ duyệt trong Quản lý đánh giá | Tuấn
    List<Map<String, Object>> adminReviews();

    // [S5-07] Nút Duyệt/Ẩn đánh giá | Tuấn
    void moderateReview(long id, String status);

}
