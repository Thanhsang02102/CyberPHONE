/**
 * Task: S4-01 | Dũng
 */
package vn.cyberphone.order.repository;




import vn.cyberphone.order.entity.SalesOrder;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

/** Truy xuất dữ liệu Entity SalesOrder thông qua Spring Data JPA. */
public interface SaleOrderRepository extends JpaRepository<SalesOrder, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)

    // [S4-01] Nút Xác nhận/Hủy đơn: khóa bản ghi để đổi trạng thái | Dũng
    Optional<SalesOrder> findLockedById(Long id);

    List<SalesOrder> findTop200ByOrderByCreatedAtDescIdDesc();

    // [S4-01] Trang Tổng quan: tám đơn mới nhất | Dũng
    List<SalesOrder> findTop8ByOrderByCreatedAtDescIdDesc();

    // [S4-01] Tab Thanh toán: lọc trạng thái thanh toán | Dũng
    List<SalesOrder> findTop200ByPaymentStatusOrderByCreatedAtDescIdDesc(String status);

    // [S4-01] Báo cáo: lọc đơn theo khoảng ngày tạo | Dũng
    List<SalesOrder> findByCreatedAtGreaterThanEqualAndCreatedAtLessThan(
            LocalDateTime start, LocalDateTime end);

    // [S4-01] Báo cáo: lọc thanh toán theo khoảng ngày thu tiền | Dũng
    List<SalesOrder> findByPaidAtGreaterThanEqualAndPaidAtLessThan(
            LocalDateTime start, LocalDateTime end);

    // [S4-01] Đếm dữ liệu theo trạng thái phục vụ bảng thống kê | Dũng
    long countByStatus(String status);

    // [S4-01] Bảng đơn hàng: lọc trạng thái đang chọn | Dũng
    List<SalesOrder> findTop200ByStatusOrderByCreatedAtDescIdDesc(String status);

    // [S4-01] Trang CRM: tải lịch sử đơn của nhóm khách | Dũng
    List<SalesOrder> findTop100ByCustomerIdInOrderByCreatedAtDescIdDesc(Collection<Long> ids);
}
