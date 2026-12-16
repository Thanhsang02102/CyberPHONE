/**
 * Task: S3-08 | Dũng
 */
package vn.cyberphone.payment.repository;




import vn.cyberphone.payment.entity.PaymentHistory;
import org.springframework.data.jpa.repository.JpaRepository;

/** Truy xuất dữ liệu Entity PaymentHistory thông qua Spring Data JPA. */
/** Đọc lịch sử thanh toán cho bảng và trang chi tiết giao dịch. */
public interface SalePaymentHistoryRepository extends JpaRepository<PaymentHistory, Long> {
}
