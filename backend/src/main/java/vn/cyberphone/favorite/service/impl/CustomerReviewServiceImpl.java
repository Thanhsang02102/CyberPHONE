/**
 * Task: S5-07 | Tuấn
 */
package vn.cyberphone.favorite.service.impl;




import static vn.cyberphone.common.util.SharedUtcTime.nowUtc;
import vn.cyberphone.account.repository.AdminUserRepository;
import vn.cyberphone.catalog.repository.AdminProductRepository;
import vn.cyberphone.exception.SharedApiException;
import vn.cyberphone.favorite.entity.ProductReview;
import vn.cyberphone.favorite.repository.CustomerProductReviewRepository;
import vn.cyberphone.favorite.service.CustomerReviewService;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class CustomerReviewServiceImpl implements CustomerReviewService {
    private final AdminProductRepository products;
    private final CustomerProductReviewRepository reviews;
    private final AdminUserRepository users;

    // [S5-07] Khởi tạo và liên kết Repository/Service cho nghiệp vụ | Tuấn
    public CustomerReviewServiceImpl(AdminProductRepository products, CustomerProductReviewRepository reviews, AdminUserRepository users) {
        this.products = products;
        this.reviews = reviews;
        this.users = users;
    }

    // [S5-07] Đánh giá sản phẩm | Tuấn
    private static SharedApiException notFound(String text){
        return new SharedApiException(HttpStatus.NOT_FOUND, text);
    }

    // [S5-07] Đánh giá sản phẩm | Tuấn
    private static SharedApiException bad(String text){
        return new SharedApiException(HttpStatus.BAD_REQUEST, text);
    }

    // [S5-07] Đánh giá sản phẩm | Tuấn
    private void requireProduct(long id){
        if (products.findById(id).filter(p -> p.active).isEmpty())throw notFound("Sản phẩm không tồn tại");
    }

    @Override
    @Transactional(readOnly = true)

    // [S5-07] Khung đánh giá tại chi tiết sản phẩm | Tuấn
    public List<Map<String, Object>> publicReviews(long product) {
        requireProduct(product);
        List<Map<String, Object>> out = new ArrayList<>();
        for (ProductReview r:reviews.findByProductIdAndStatusOrderByCreatedAtDesc(product,"APPROVED")) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", r.id);
            row.put("rating", r.rating);
            row.put("comment", r.comment);
            row.put("createdAt", r.createdAt);
            row.put("author", users.findById(r.userId).map(u -> u.fullName).orElse("?"));
            out.add(row);
        }
        return out;
    }

    @Override
    @Transactional

    // [S5-07] Nút Gửi/Cập nhật đánh giá sao và bình luận | Tuấn
    public void upsertReview(long user, long product, int stars, String comment) {
        requireProduct(product);
        if (stars<1 || stars>5 || comment==null || comment.isBlank() || comment.length()>2000)
        throw bad("Đánh giá phải từ 1–5 sao và có nội dung");
        ProductReview review = reviews.findByUserIdAndProductId(user, product).orElse(null);
        if (review==null) {
            review = new ProductReview();
            review.userId = user;
            review.productId = product;
            review.createdAt = nowUtc();
        }
        review.rating = stars;
        review.comment = comment.trim();
        review.status = "PENDING";
        review.updatedAt = nowUtc();
        reviews.saveAndFlush(review);
    }

    @Override
    @Transactional

    // [S5-07] Nút Xóa đánh giá của tôi | Tuấn
    public void deleteOwnReview(long user, long product) {
        reviews.findByUserIdAndProductId(user, product).ifPresent(reviews::delete);
    }

    @Override
    @Transactional(readOnly = true)

    // [S5-07] Bảng đánh giá chờ duyệt trong Quản lý đánh giá | Tuấn
    public List<Map<String, Object>> adminReviews() {
        List<Map<String, Object>> out = new ArrayList<>();
        for (ProductReview r:reviews.findAllByOrderByCreatedAtDesc()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", r.id);
            row.put("productId", r.productId);
            row.put("productName", products.findById(r.productId).map(p -> p.name).orElse("?"));
            row.put("rating", r.rating);
            row.put("comment", r.comment);
            row.put("status", r.status);
            row.put("author", users.findById(r.userId).map(u -> u.fullName).orElse("?"));
            row.put("createdAt", r.createdAt);
            out.add(row);
        }
        return out;
    }

    @Override
    @Transactional

    // [S5-07] Nút Duyệt/Ẩn đánh giá | Tuấn
    public void moderateReview(long id, String status) {
        if (status==null || !Set.of("APPROVED","HIDDEN","PENDING").contains(status))throw bad("Trạng thái không hợp lệ");
        ProductReview review = reviews.findById(id).orElseThrow(() -> notFound("Không tìm thấy đánh giá"));
        review.status = status;
        review.updatedAt = nowUtc();
        reviews.saveAndFlush(review);
    }
}
