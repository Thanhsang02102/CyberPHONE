/**
 * Task: S5-03 | Tuấn
 */
package vn.cyberphone.report.service;

import java.util.Map;
import org.springframework.security.core.Authentication;

public interface ManagerDashboardService {
    // [S5-03] Màn hình Tổng quan: thẻ KPI, đơn gần đây, tồn thấp theo quyền | Tuấn
    Map<String, Object> overview(Authentication auth);

}
