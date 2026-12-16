/**
 * Task: S5-09 | Tuấn
 */
package vn.cyberphone.chat.restController;




import vn.cyberphone.chat.service.CustomerChatService;
import java.util.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/api/chat/conversations")
public class CustomerChatRestController {
    private final CustomerChatService s;

    // [S5-09] Khởi tạo lớp và các phụ thuộc cần thiết | Tuấn
    public CustomerChatRestController(CustomerChatService s) {
        this.s = s;
    }

    // [S5-09] Dữ liệu gửi từ biểu mẫu | Tuấn
    public record MessageBody(String content){
    }

    // [S5-09] Chat hỗ trợ khách | Tuấn
    private static long uid(Authentication a){
        return Long.parseLong(a.getName());
    }

    // [S5-09] Nút Bắt đầu trò chuyện; POST /chat/conversations | Tuấn
    @PostMapping("") public Map<String, Long> start(Authentication a){
        return Map.of("id", s.startChat(uid(a)));
    }

    // [S5-09] Danh sách hội thoại của tôi; GET /chat/conversations | Tuấn
    @GetMapping("") public List<Map<String, Object>> mine(Authentication a){
        return s.myChats(uid(a));
    }

    // [S5-09] Khung lịch sử tin nhắn; GET /chat/conversations/{id}/messages | Tuấn
    @GetMapping("/{id}/messages") public List<Map<String, Object>> messages(@PathVariable long id, Authentication a){
        return s.messages(id, uid(a), false);
    }

    // [S5-09] Nút Gửi tin nhắn; POST /chat/conversations/{id}/messages | Tuấn
    @PostMapping("/{id}/messages") public Map<String, Object> send(@PathVariable long id, @RequestBody MessageBody b, Authentication a){
        s.send(id, uid(a), false, b.content());
        return Map.of("sent", true);
    }
}
