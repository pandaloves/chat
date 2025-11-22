package se.jensen.meiying.chat.repository;

import se.jensen.meiying.chat.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByMessageTypeAndIsDeletedFalseOrderByTimestampDesc(Message.MessageType messageType);

    @Query("SELECT m FROM Message m WHERE m.messageType = 'PRIVATE' AND m.isDeleted = false AND " +
            "((m.sender.id = :user1Id AND m.receiver.id = :user2Id) OR " +
            "(m.sender.id = :user2Id AND m.receiver.id = :user1Id)) " +
            "ORDER BY m.timestamp DESC")
    List<Message> findPrivateMessagesBetweenUsers(@Param("user1Id") Long user1Id,
                                                  @Param("user2Id") Long user2Id);

    @Query("SELECT m FROM Message m WHERE m.isDeleted = false AND " +
            "(m.messageType = 'PUBLIC' OR m.sender.id = :userId OR m.receiver.id = :userId) " +
            "ORDER BY m.timestamp DESC")
    List<Message> findRecentMessagesForUser(@Param("userId") Long userId);

    @Modifying
    @Query("UPDATE Message m SET m.isRead = true WHERE m.receiver.id = :userId AND m.isRead = false")
    void markMessagesAsRead(@Param("userId") Long userId);

    @Query("SELECT m FROM Message m WHERE m.id = :messageId AND m.isDeleted = false")
    Optional<Message> findByIdAndNotDeleted(@Param("messageId") Long messageId);

    @Modifying
    @Query("UPDATE Message m SET m.isDeleted = true, m.content = '[This message was deleted]' WHERE m.id = :messageId")
    void softDeleteMessage(@Param("messageId") Long messageId);

    @Modifying
    @Query("UPDATE Message m SET m.content = :content, m.lastEdited = CURRENT_TIMESTAMP WHERE m.id = :messageId AND m.sender.id = :userId")
    int updateMessageContent(@Param("messageId") Long messageId, @Param("userId") Long userId, @Param("content") String content);

    List<Message> findBySenderIdAndIsDeletedFalse(Long senderId);
}