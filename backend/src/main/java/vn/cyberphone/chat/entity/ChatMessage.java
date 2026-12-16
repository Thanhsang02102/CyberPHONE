/**
 * Task: S5-09 | Tuấn
 */
package vn.cyberphone.chat.entity;

import java.time.LocalDateTime;

import jakarta.persistence.*;

import org.hibernate.annotations.Nationalized;

/** JPA mapping for the existing SQL Server table. No schema creation by Hibernate. */
@Entity
@Table(name = "ChatMessage", schema = "dbo")
public class ChatMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    public Long id;

    @Column(name = "conversation_id", nullable = false)
    public Long conversationId;

    @Column(name = "sender_user_id", nullable = false)
    public Long senderUserId;

    @Nationalized
    @Column(name = "content", nullable = false, length = 2000)
    public String content;

    @Column(name = "created_at", nullable = false)
    public LocalDateTime createdAt;

    @Column(name = "read_at")
    public LocalDateTime readAt;

}
