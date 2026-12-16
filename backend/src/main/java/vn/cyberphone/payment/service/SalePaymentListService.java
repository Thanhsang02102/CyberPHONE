/**
 * Task: S4-05 | Dũng
 */
package vn.cyberphone.payment.service;

import java.util.List;
import java.util.Map;

public interface SalePaymentListService {
    // [S4-05] Bảng thanh toán và bộ lọc Đã thanh toán/Chưa thanh toán | Dũng
    List<Map<String, Object>> payments(String status);

}
