/**
 * Task: S5-09 | Tuấn
 */
package vn.cyberphone.chat.service.impl;




import static vn.cyberphone.common.util.SharedUtcTime.nowUtc;
import vn.cyberphone.account.repository.AdminUserRepository;
import vn.cyberphone.chat.entity.ChatConversation;
import vn.cyberphone.chat.entity.ChatMessage;
import vn.cyberphone.chat.repository.CustomerChatConversationRepository;
import vn.cyberphone.chat.repository.CustomerChatMessageRepository;
import vn.cyberphone.chat.service.CustomerChatService;
import vn.cyberphone.exception.SharedApiException;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class CustomerChatServiceImpl implements CustomerChatService {
    private final AdminUserRepository users;
    private final CustomerChatConversationRepository chats;
    private final CustomerChatMessageRepository messages;

    // [S5-09] Khởi tạo và liên kết Repository/Service cho nghiệp vụ | Tuấn
    public CustomerChatServiceImpl(AdminUserRepository users, CustomerChatConversationRepository chats, CustomerChatMessageRepository messages) {
        this.users = users;
        this.chats = chats;
        this.messages = messages;
    }

    // [S5-09] Hỗ trợ chat | Tuấn
    private static SharedApiException notFound(String text){
        return new SharedApiException(HttpStatus.NOT_FOUND, text);
    }

    // [S5-09] Hỗ trợ chat | Tuấn
    private static SharedApiException bad(String text){
        return new SharedApiException(HttpStatus.BAD_REQUEST, text);
    }

    @Override
    @Transactional

    // [S5-09] Nút Mở chat hỗ trợ | Tuấn
    public long startChat(long user) {
        users.findLockedById(user).orElseThrow(() -> notFound("Tài khoản không tồn tại"));
        var found = chats.findFirstByUserIdAndStatusOrderByIdDesc(user,"OPEN");
        if (found.isPresent())return found.get().id;
        ChatConversation c = new ChatConversation();
        c.userId = user;
        c.status = "OPEN";
        c.createdAt = nowUtc();
        return chats.saveAndFlush(c).id;
    }

    @Override
    @Transactional(readOnly = true)

    // [S5-09] Danh sách hội thoại của khách | Tuấn
    public List<Map<String, Object>> myChats(long user) {
        List<Map<String, Object>> out = new ArrayList<>();
        for (ChatConversation c:chats.findByUserIdOrderByIdDesc(user)) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", c.id);
            row.put("status", c.status);
            row.put("createdAt", c.createdAt);
            out.add(row);
        }
        return out;
    }

    @Override
    @Transactional(readOnly = true)

    // [S5-09] Danh sách chat hỗ trợ nhân viên | Tuấn
    public List<Map<String, Object>> allChats() {
        List<Map<String, Object>> out = new ArrayList<>();
        for (ChatConversation c:chats.findAllByOrderByIdDesc()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", c.id);
            row.put("status", c.status);
            row.put("createdAt", c.createdAt);
            row.put("customer", users.findById(c.userId).map(u -> u.fullName).orElse("?"));
            out.add(row);
        }
        return out;
    }

    // [S5-09] Hỗ trợ chat | Tuấn
    private ChatConversation ownedChat(long chat, long user, boolean support) {
        ChatConversation c = chats.findById(chat).orElseThrow(() -> notFound("Không tìm thấy cuộc trò chuyện"));
        if (!support && c.userId!=user)throw notFound("Không tìm thấy cuộc trò chuyện");
        return c;
    }

    @Override
    @Transactional(readOnly = true)

    // [S5-09] Khung lịch sử tin nhắn hội thoại | Tuấn
    public List<Map<String, Object>> messages(long chat, long actor, boolean support) {
        ownedChat(chat, actor, support);
        List<Map<String, Object>> out = new ArrayList<>();
        for (ChatMessage m:messages.findByConversationIdOrderByIdAsc(chat)) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", m.id);
            row.put("senderId", m.senderUserId);
            row.put("sender", users.findById(m.senderUserId).map(u -> u.fullName).orElse("?"));
            row.put("content", m.content);
            row.put("createdAt", m.createdAt);
            row.put("readAt", m.readAt);
            out.add(row);
        }
        return out;
    }

    @Override
    @Transactional

    // [S5-09] Nút Gửi tin nhắn chat | Tuấn
    public void send(long chat, long actor, boolean support, String content) {
        if (content==null || content.isBlank() || content.length()>2000)
        throw bad("Tin nhắn cần 1–2000 ký tự");
        ChatConversation c = chats.findLockedById(chat).orElseThrow(() -> notFound("Không tìm thấy cuộc trò chuyện"));
        if (!support && c.userId!=actor)throw notFound("Không tìm thấy cuộc trò chuyện");
        if (!"OPEN".equals(c.status))throw new SharedApiException(HttpStatus.CONFLICT,"Hội thoại đã đóng");
        ChatMessage m = new ChatMessage();
        m.conversationId = chat;
        m.senderUserId = actor;
        m.content = content.trim();
        m.createdAt = nowUtc();
        messages.saveAndFlush(m);
    }

    @Override
    @Transactional

    // [S5-09] Nút Đóng hội thoại hỗ trợ | Tuấn
    public void close(long chat) {
        ChatConversation c = chats.findLockedById(chat).orElseThrow(() -> notFound("Không tìm thấy cuộc trò chuyện"));
        c.status = "CLOSED";
        chats.saveAndFlush(c);
    }
}
