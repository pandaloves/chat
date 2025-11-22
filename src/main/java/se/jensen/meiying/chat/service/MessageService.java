package se.jensen.meiying.chat.service;

import se.jensen.meiying.chat.model.Message;
import se.jensen.meiying.chat.model.User;
import se.jensen.meiying.chat.repository.MessageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class MessageService {

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private UserService userService;

    public Message savePublicMessage(Long senderId, String content) {
        User sender = userService.findById(senderId)
                .orElseThrow(() -> new RuntimeException("Sender not found"));

        Message message = new Message(sender, content, Message.MessageType.PUBLIC);
        return messageRepository.save(message);
    }

    public Message savePrivateMessage(Long senderId, Long receiverId, String content) {
        User sender = userService.findById(senderId)
                .orElseThrow(() -> new RuntimeException("Sender not found"));
        User receiver = userService.findById(receiverId)
                .orElseThrow(() -> new RuntimeException("Receiver not found"));

        Message message = new Message(sender, receiver, content, Message.MessageType.PRIVATE);
        return messageRepository.save(message);
    }

    public List<Message> getPublicMessages() {
        return messageRepository.findByMessageTypeAndIsDeletedFalseOrderByTimestampDesc(Message.MessageType.PUBLIC);
    }

    public List<Message> getPrivateMessages(Long user1Id, Long user2Id) {
        return messageRepository.findPrivateMessagesBetweenUsers(user1Id, user2Id);
    }

    public List<Message> getRecentMessagesForUser(Long userId) {
        return messageRepository.findRecentMessagesForUser(userId);
    }

    public void markMessagesAsRead(Long userId) {
        messageRepository.markMessagesAsRead(userId);
    }

    public boolean editMessage(Long messageId, Long userId, String newContent) {
        if (newContent == null || newContent.trim().isEmpty()) {
            throw new RuntimeException("Message content cannot be empty");
        }

        Optional<Message> messageOpt = messageRepository.findByIdAndNotDeleted(messageId);
        if (messageOpt.isPresent()) {
            Message message = messageOpt.get();

            if (message.getSender().getId().equals(userId)) {
                message.editMessage(newContent.trim());
                messageRepository.save(message);
                return true;
            } else {
                throw new RuntimeException("You can only edit your own messages");
            }
        }
        return false;
    }

    public boolean deleteMessage(Long messageId, Long userId) {
        Optional<Message> messageOpt = messageRepository.findByIdAndNotDeleted(messageId);
        if (messageOpt.isPresent()) {
            Message message = messageOpt.get();

            if (message.getSender().getId().equals(userId)) {
                message.softDelete();
                messageRepository.save(message);
                return true;
            } else {
                throw new RuntimeException("You can only delete your own messages");
            }
        }
        return false;
    }

    public Optional<Message> getMessageById(Long messageId) {
        return messageRepository.findByIdAndNotDeleted(messageId);
    }

    public void deleteMessagesByUser(Long userId) {
        List<Message> userMessages = messageRepository.findBySenderIdAndIsDeletedFalse(userId);
        for (Message message : userMessages) {
            message.softDelete();
            messageRepository.save(message);
        }
    }
}