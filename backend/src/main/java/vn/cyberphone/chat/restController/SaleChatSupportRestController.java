/**
 * Task: S5-09 | Tuấn
 */
package vn.cyberphone.chat.restController;




import vn.cyberphone.chat.service.CustomerChatService;
import java.util.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/admin/chats")
public class SaleChatSupportRestController {
    private final CustomerChatService s;

    // [S5-09] Khởi tạo lớp và các phụ thuộc cần thiết | Tuấn
    public SaleChatSupportRestController(CustomerChatService s) {
        this.s = s;
    }

    // [S5-09] Dữ liệu gửi từ biểu mẫu | Tuấn
    public record MessageBody(String content){
    }

    // [S5-09] Nhân viên hỗ trợ chat | Tuấn
    private static long uid(Authentication a){
        return Long.parseLong(a.getName());
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'CHAT_SUPPORT')")

    // [S5-09] Danh sách chat của khách; GET /admin/chats | Tuấn
    @GetMapping("") public List<Map<String, Object>> chats(){
        return s.allChats();
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'CHAT_SUPPORT')")

    // [S5-09] Xem tin nhắn chat khách; GET /admin/chats/{id}/messages | Tuấn
    @GetMapping("/{id}/messages") public List<Map<String, Object>> staffMessages(@PathVariable long id, Authentication a){
        return s.messages(id, uid(a), true);
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'CHAT_SUPPORT')")

    // [S5-09] Nút Gửi phản hồi chat; POST /admin/chats/{id}/messages | Tuấn
    @PostMapping("/{id}/messages") public Map<String, Object> reply(@PathVariable long id, @RequestBody MessageBody b, Authentication a){
        s.send(id, uid(a), true, b.content());
        return Map.of("sent", true);
    }

    @PreAuthorize("@permissionGuard.has(authentication, 'CHAT_SUPPORT')")

    // [S5-09] Nút Đóng hội thoại; POST /admin/chats/{id}/close | Tuấn
    @PostMapping("/{id}/close") public Map<String, Object> close(@PathVariable long id){
        s.close(id);
        return Map.of("status","CLOSED");
    }
}
