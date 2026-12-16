/**
 * Task: S2-04 | Trí
 */
package vn.cyberphone.account.restController;




import vn.cyberphone.account.service.CustomerPasswordResetService;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

@RestController @RequestMapping("/api/auth")
public class CustomerPasswordResetRestController {
    private final CustomerPasswordResetService svc;
    private final boolean demo;
    private final String profile;
    // [S2-04] Khởi tạo lớp và các phụ thuộc cần thiết | Trí
    public CustomerPasswordResetRestController(CustomerPasswordResetService svc,
    @Value("${cyberphone.reset-demo-enabled:false}") boolean demo,
    @Value("${spring.profiles.active:}") String profile){
        this.svc = svc;
        this.demo = demo;
        this.profile = profile;
    }

    // [S2-04] Dữ liệu gửi từ giao diện | Trí
    public record RequestReset(String email){
    }

    // [S2-04] Dữ liệu gửi từ giao diện | Trí
    public record CompleteReset(String token, String newPassword){
    }

    // [S2-04] REST API phục vụ thao tác tương ứng trên giao diện | Trí
    @PostMapping("/forgot-password") public Map<String, Object> request(@RequestBody RequestReset body, HttpServletRequest req){
        String token = svc.issue(body.email());
        // Chỉ hiển thị đường dẫn demo trong môi trường DEV và khi gọi từ máy cục bộ.
        String remote = req.getRemoteAddr();
        boolean loopback = "127.0.0.1".equals(remote)||"0:0:0:0:0:0:0:1".equals(remote)||"::1".equals(remote);
        if (demo && profile.contains("dev") && loopback && token!=null)
        return Map.of("message","Chế độ DEMO LOCAL: không gửi email thật.","demoToken", token);
        return Map.of("message","Nếu email hợp lệ, hướng dẫn đặt lại mật khẩu sẽ được gửi khi cấu hình dịch vụ email.");
    }

    // [S2-04] REST API phục vụ thao tác tương ứng trên giao diện | Trí
    @PostMapping("/reset-password") public Map<String, Object> complete(@RequestBody CompleteReset body){
        svc.reset(body.token(), body.newPassword());
        return Map.of("message","Đã đổi mật khẩu");
    }
}
