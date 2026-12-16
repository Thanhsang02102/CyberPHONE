/**
 * Task: S5-09 | Tuấn
 */
package vn.cyberphone.chat.repository;




import vn.cyberphone.chat.entity.ChatMessage;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

/** Truy xuất dữ liệu Entity ChatMessage thông qua Spring Data JPA. */
public interface CustomerChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    // [S5-09] Tải tin nhắn theo thứ tự gửi trong cuộc chat | Tuấn
    List<ChatMessage> findByConversationIdOrderByIdAsc(Long chatId);
}
