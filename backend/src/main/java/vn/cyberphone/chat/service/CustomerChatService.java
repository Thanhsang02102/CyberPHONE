/**
 * Task: S5-09 | Tuấn
 */
package vn.cyberphone.chat.service;

import java.util.List;
import java.util.Map;

public interface CustomerChatService {
    // [S5-09] Nút Mở chat hỗ trợ | Tuấn
    long startChat(long user);

    // [S5-09] Danh sách hội thoại của khách | Tuấn
    List<Map<String, Object>> myChats(long user);

    // [S5-09] Danh sách chat hỗ trợ nhân viên | Tuấn
    List<Map<String, Object>> allChats();

    // [S5-09] Khung lịch sử tin nhắn hội thoại | Tuấn
    List<Map<String, Object>> messages(long chat, long actor, boolean support);

    // [S5-09] Nút Gửi tin nhắn chat | Tuấn
    void send(long chat, long actor, boolean support, String content);

    // [S5-09] Nút Đóng hội thoại hỗ trợ | Tuấn
    void close(long chat);

}
