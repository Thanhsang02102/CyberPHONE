/**
 * Task: S4-01 | Dũng
 */
package vn.cyberphone.order.service;

import java.util.List;
import java.util.Map;


public interface SaleOrderService {

    // [S4-07] Dữ liệu chi tiết đơn dùng chung cho trang xác nhận đặt hàng | Dũng
    Map<String, Object> snapshot(long id);

    Map<String, Object> detail(long id, Long userId, boolean staff, String guestToken);

    // [S4-01] Trang Lịch sử đơn hàng của tôi | Dũng
    List<Map<String, Object>> mine(long userId);

    // [S4-01] Bảng đơn hàng nhân viên; lọc trạng thái | Dũng
    List<Map<String, Object>> staffOrders(String status);

    // [S4-01] Nút Xác nhận/Chuyển trạng thái đơn | Dũng
    Map<String, Object> transition(long orderId, String action, String note, long actorId);

    // [S4-01] Nút Hủy đơn và nhập lý do | Dũng
    Map<String, Object> cancelMine(long orderId, long userId, String reason);
}
