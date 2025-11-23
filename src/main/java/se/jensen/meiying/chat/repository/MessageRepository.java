package se.jensen.meiying.chat.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import se.jensen.meiying.chat.model.Message;

import java.util.List;
import java.util.Optional;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByMessageTypeAndIsDeletedFalseOrderByTimestampDesc(Message.MessageType messageType);

    @Query("SELECT m FROM Message m WHERE m.sender.id = :senderId AND m.isDeleted = false")
    List<Message> findBySenderIdAndIsDeletedFalse(@Param("senderId") Long senderId);

    @Query("SELECT m FROM Message m WHERE m.id = :messageId AND m.isDeleted = false")
    Optional<Message> findByIdAndNotDeleted(@Param("messageId") Long messageId);

    @Query("SELECT m FROM Message m WHERE " +
            "m.messageType = 'PRIVATE' AND " +
            "((m.sender.id = :user1Id AND m.receiver.id = :user2Id) OR " +
            " (m.sender.id = :user2Id AND m.receiver.id = :user1Id)) AND " +
            "m.isDeleted = false " +
            "ORDER BY m.timestamp ASC")
    List<Message> findPrivateMessagesBetweenUsers(
            @Param("user1Id") Long user1Id,
            @Param("user2Id") Long user2Id
    );

    @Query("SELECT m FROM Message m WHERE " +
            "(m.sender.id = :userId OR m.receiver.id = :userId) AND " +
            "m.isDeleted = false " +
            "ORDER BY m.timestamp DESC")
    List<Message> findRecentMessagesForUser(@Param("userId") Long userId);

    @Modifying
    @Query("UPDATE Message m SET m.isRead = true WHERE m.receiver.id = :userId AND m.isRead = false")
    void markMessagesAsRead(@Param("userId") Long userId);
}