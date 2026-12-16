/**
 * Task: S5-05 | Tuấn
 */
package vn.cyberphone.report.restController;




import vn.cyberphone.exception.SharedApiException;
import vn.cyberphone.report.service.ManagerReportService;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/management/reports")
public class ManagerReportRestController {
    private final ManagerReportService s;

    // [S5-05] Khởi tạo lớp và các phụ thuộc cần thiết | Tuấn
    public ManagerReportRestController(ManagerReportService s) {
        this.s = s;
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'REPORT_VIEW')")
    @GetMapping("")

    // [S5-05] Bộ lọc Từ ngày/Đến ngày; nút Lọc báo cáo; GET /reports | Tuấn
    public Map<String, Object> reports(@RequestParam(required = false) String from,
    @RequestParam(required = false) String to) {
        return s.reports(from, to);
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'REPORT_VIEW') and @permissionGuard.has(authentication, 'REPORT_EXPORT')")
    @GetMapping("/export.{format:xlsx|pdf}")

    // [S5-05] Nút Xuất Excel hoặc Xuất PDF; GET /reports/export.{format:xlsx|pdf} | Tuấn
    public ResponseEntity<byte[]> export(@PathVariable String format,
    @RequestParam(required = false) String from, @RequestParam(required = false) String to) {
        Map<String, Object> data = s.reports(from, to);
        byte[] bytes;
        try {
            bytes = "xlsx".equals(format)?s.excel(data):s.pdf(data);
        }
        catch (Exception ex) {
            throw new SharedApiException(HttpStatus.INTERNAL_SERVER_ERROR,"Không thể xuất báo cáo: "+ex.getMessage());
        }
        String name = "CyberPhone_Report_"+data.get("from")+"_"+data.get("to")+"."+format;
        MediaType type = MediaType.parseMediaType("xlsx".equals(format)
        ? "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        : "application/pdf");
        return ResponseEntity.ok().contentType(type)
        .header(HttpHeaders.CONTENT_DISPOSITION,"attachment; filename=\""+name+"\"").body(bytes);
    }
}
