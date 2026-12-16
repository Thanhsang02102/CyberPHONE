/**
 * Task: S5-05 | Tuấn
 */
package vn.cyberphone.report.service;

import java.util.Map;

public interface ManagerReportService {
    // [S5-05] Nút Lọc báo cáo theo khoảng ngày; thống kê doanh thu | Tuấn
    Map<String, Object> reports(String from, String to);

    // [S5-05] Nút Xuất Excel (.xlsx) | Tuấn
    byte[] excel(Map<String, Object> report) throws Exception;

    // [S5-05] Nút Xuất PDF (.pdf) | Tuấn
    byte[] pdf(Map<String, Object> report) throws Exception;

}
