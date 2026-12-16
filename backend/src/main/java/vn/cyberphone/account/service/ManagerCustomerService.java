/**
 * Task: S5-04 | Tuấn
 */
package vn.cyberphone.account.service;

import java.util.List;
import java.util.Map;

/** Read-only customer CRM, separate from credentials and role management. */
public interface ManagerCustomerService {

    // [S5-04] Bảng khách hàng: tải hồ sơ và số đơn | Tuấn
    List<Map<String, Object>> customers();

    // [S5-04] Nút Xem đơn/Xem hồ sơ khách hàng | Tuấn
    Map<String, Object> customer(long id);
}
