package se.jensen.meiying.chat.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Entity
@Table(name = "messages")
public class Message {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "sender_id")
    @JsonBackReference("user-sent")
    private User sender;

    @ManyToOne
    @JoinColumn(name = "receiver_id")
    @JsonBackReference("user-received")
    private User receiver;

    @Column(nullable = false, columnDefinition = "TEXT")
    @NotBlank(message = "Message content is required")
    private String content;

    @Column(name = "original_content", columnDefinition = "TEXT")
    private String originalContent;

    @Enumerated(EnumType.STRING)
    @Column(name = "message_type", nullable = false)
    private MessageType messageType = MessageType.PUBLIC;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "last_edited")
    private LocalDateTime lastEdited;

    @Column(name = "is_read")
    private Boolean isRead = false;

    @Column(name = "is_deleted")
    private Boolean isDeleted = false;

    public enum MessageType {
        PUBLIC, PRIVATE
    }

    @Column(name = "sender_username")
    private String senderUsername;


    public Message() {
        this.timestamp = LocalDateTime.now();
        this.isDeleted = false;
    }

    public Message(User sender, String content, MessageType messageType) {
        this();
        this.sender = sender;
        this.senderUsername = sender.getUsername();
        this.content = content;
        this.originalContent = content;
        this.messageType = messageType;
    }

    public Message(User sender, User receiver, String content, MessageType messageType) {
        this(sender, content, messageType);
        this.receiver = receiver;
    }

    public void editMessage(String newContent) {
        this.originalContent = this.content;
        this.content = newContent;
        this.lastEdited = LocalDateTime.now();
    }

    public void softDelete() {
        this.isDeleted = true;
        this.content = "[This message was deleted]";
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public User getSender() { return sender; }
    public void setSender(User sender) { this.sender = sender; }

    public User getReceiver() { return receiver; }
    public void setReceiver(User receiver) { this.receiver = receiver; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getOriginalContent() { return originalContent; }
    public void setOriginalContent(String originalContent) { this.originalContent = originalContent; }

    public MessageType getMessageType() { return messageType; }
    public void setMessageType(MessageType messageType) { this.messageType = messageType; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }

    public LocalDateTime getLastEdited() { return lastEdited; }
    public void setLastEdited(LocalDateTime lastEdited) { this.lastEdited = lastEdited; }

    public Boolean getIsRead() { return isRead; }
    public void setIsRead(Boolean isRead) { this.isRead = isRead; }

    public Boolean getIsDeleted() { return isDeleted; }
    public void setIsDeleted(Boolean isDeleted) { this.isDeleted = isDeleted; }

    @Transient
    @JsonProperty("senderId")
    private Long senderId;

    @Transient
    @JsonProperty("receiverId")
    private Long receiverId;

    @Transient
    @JsonProperty("receiverUsername")
    private String receiverUsername;

    public Long getSenderId() {
        return senderId != null ? senderId : (sender != null ? sender.getId() : null);
    }

    public String getSenderUsername() {
        return senderUsername != null ? senderUsername : (sender != null ? sender.getUsername() : null);
    }

    public void setSenderUsername(String senderUsername) {
        this.senderUsername = senderUsername;
    }

    public Long getReceiverId() {
        return receiverId != null ? receiverId : (receiver != null ? receiver.getId() : null);
    }

    public String getReceiverUsername() {
        return receiverUsername != null ? receiverUsername : (receiver != null ? receiver.getUsername() : null);
    }
}