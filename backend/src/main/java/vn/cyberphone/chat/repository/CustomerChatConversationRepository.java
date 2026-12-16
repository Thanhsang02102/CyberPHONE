/**
 * Task: S5-09 | Tuấn
 */
package vn.cyberphone.chat.repository;




import vn.cyberphone.chat.entity.ChatConversation;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

/** Truy xuất dữ liệu Entity ChatConversation thông qua Spring Data JPA. */
public interface CustomerChatConversationRepository extends JpaRepository<ChatConversation, Long> {

    // [S5-09] Tìm cuộc chat còn mở mới nhất của khách | Tuấn
    Optional<ChatConversation> findFirstByUserIdAndStatusOrderByIdDesc(Long userId, String status);

    // [S5-09] Tải hội thoại của khách theo thứ tự mới nhất | Tuấn
    List<ChatConversation> findByUserIdOrderByIdDesc(Long userId);

    // [S5-09] Tải bảng quản trị theo thứ tự mới nhất | Tuấn
    List<ChatConversation> findAllByOrderByIdDesc();

    // [S5-09] Đếm dữ liệu theo trạng thái phục vụ bảng thống kê | Tuấn
    long countByStatus(String status);
    // [S5-09] Khóa bản ghi trong giao dịch để chống cập nhật đồng thời | Tuấn
    @Lock(LockModeType.PESSIMISTIC_WRITE)

    Optional<ChatConversation> findLockedById(Long id);
}
