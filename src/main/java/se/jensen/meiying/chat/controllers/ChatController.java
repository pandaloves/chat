package se.jensen.meiying.chat.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import se.jensen.meiying.chat.dto.ChatMessageDTO;
import se.jensen.meiying.chat.service.MessageService;
import se.jensen.meiying.chat.model.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/messages")
@CrossOrigin(origins = "http://localhost:3000")
public class ChatController {

    @Autowired
    private MessageService messageService;

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @GetMapping("/public")
    public ResponseEntity<List<Message>> getPublicMessages() {
        List<Message> messages = messageService.getPublicMessages();
        return ResponseEntity.ok(messages);
    }

    @GetMapping("/private/{user1Id}/{user2Id}")
    public ResponseEntity<List<Message>> getPrivateMessages(
            @PathVariable Long user1Id,
            @PathVariable Long user2Id) {
        List<Message> messages = messageService.getPrivateMessages(user1Id, user2Id);
        return ResponseEntity.ok(messages);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Message>> getRecentMessagesForUser(@PathVariable Long userId) {
        List<Message> messages = messageService.getRecentMessagesForUser(userId);
        return ResponseEntity.ok(messages);
    }

    @GetMapping("/{messageId}")
    public ResponseEntity<?> getMessage(@PathVariable Long messageId) {
        try {
            Message message = messageService.getMessageById(messageId)
                    .orElseThrow(() -> new RuntimeException("Message not found"));
            return ResponseEntity.ok(message);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{messageId}")
    public ResponseEntity<?> editMessage(
            @PathVariable Long messageId,
            @RequestBody Map<String, String> request,
            @RequestHeader("X-User-Id") Long userId) {
        try {
            String newContent = request.get("content");
            if (newContent == null || newContent.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Message content cannot be empty");
            }

            boolean updated = messageService.editMessage(messageId, userId, newContent);
            if (updated) {
                Message updatedMessage = messageService.getMessageById(messageId)
                        .orElseThrow(() -> new RuntimeException("Message not found"));
                return ResponseEntity.ok(updatedMessage);
            } else {
                return ResponseEntity.badRequest().body("Failed to update message");
            }
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{messageId}")
    public ResponseEntity<?> deleteMessage(
            @PathVariable Long messageId,
            @RequestHeader("X-User-Id") Long userId) {
        try {
            boolean deleted = messageService.deleteMessage(messageId, userId);
            if (deleted) {
                return ResponseEntity.ok().body("Message deleted successfully");
            } else {
                return ResponseEntity.badRequest().body("Failed to delete message");
            }
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/read/{userId}")
    public ResponseEntity<Void> markMessagesAsRead(@PathVariable Long userId) {
        messageService.markMessagesAsRead(userId);
        return ResponseEntity.ok().build();
    }


    @MessageMapping("/chat.public")
    @SendTo("/topic/public")
    public ChatMessageDTO sendPublicMessage(ChatMessageDTO chatMessage) {
        Message savedMessage = messageService.savePublicMessage(
                Long.parseLong(chatMessage.getSender()),
                chatMessage.getContent()
        );

        ChatMessageDTO response = convertToDTO(savedMessage);
        response.setType("PUBLIC");
        return response;
    }

    @MessageMapping("/chat.private")
    public void sendPrivateMessage(ChatMessageDTO chatMessage) {
        System.out.println(" WS: Private message");
        System.out.println("   From: " + chatMessage.getSender());
        System.out.println("   To: " + chatMessage.getReceiver());

        Message savedMessage = messageService.savePrivateMessage(
                Long.parseLong(chatMessage.getSender()),
                Long.parseLong(chatMessage.getReceiver()),
                chatMessage.getContent()
        );

        ChatMessageDTO response = convertToDTO(savedMessage);
        response.setType("PRIVATE");

        String receiverId = savedMessage.getReceiver().getId().toString();
        String senderId = savedMessage.getSender().getId().toString();

        System.out.println(" WS: Sending private message to both users");

        messagingTemplate.convertAndSendToUser(
                senderId,
                "/queue/messages",
                response
        );

        messagingTemplate.convertAndSendToUser(
                receiverId,
                "/queue/messages",
                response
        );

        System.out.println(" WS: Private message saved with ID " + savedMessage.getId());
    }


    @MessageMapping("/chat.edit")
    public void editMessageWebSocket(Map<String, Object> payload) {
        try {
            Long messageId = Long.valueOf(payload.get("messageId").toString());
            Long userId = Long.valueOf(payload.get("userId").toString());
            String newContent = payload.get("content").toString();

            boolean updated = messageService.editMessage(messageId, userId, newContent);
            if (updated) {
                Message updatedMessage = messageService.getMessageById(messageId)
                        .orElseThrow(() -> new RuntimeException("Message not found"));

                ChatMessageDTO response = convertToDTO(updatedMessage);
                response.setType("MESSAGE_EDIT");

                messagingTemplate.convertAndSend("/topic/public", response);
            }
        } catch (Exception e) {
            Map<String, String> error = Map.of(
                    "type", "ERROR",
                    "message", e.getMessage()
            );
            messagingTemplate.convertAndSendToUser(
                    payload.get("userId").toString(),
                    "/queue/errors",
                    error
            );
        }
    }

    @MessageMapping("/chat.delete")
    public void deleteMessageWebSocket(Map<String, Object> payload) {
        try {
            Long messageId = Long.valueOf(payload.get("messageId").toString());
            Long userId = Long.valueOf(payload.get("userId").toString());

            System.out.println("WS: Processing message deletion");
            System.out.println("   Message ID: " + messageId);
            System.out.println("   User ID: " + userId);

            Message messageToDelete = messageService.getMessageById(messageId)
                    .orElseThrow(() -> new RuntimeException("Message not found"));

            // Check authorization
            if (!messageToDelete.getSender().getId().equals(userId)) {
                throw new RuntimeException("Unauthorized to delete this message");
            }

            boolean deleted = messageService.deleteMessage(messageId, userId);

            if (deleted) {
                ChatMessageDTO response = convertToDTO(messageToDelete);
                response.setType("MESSAGE_DELETE");
                response.setContent("[This message was deleted]");

                System.out.println("WS: Message deleted successfully. Type: " + messageToDelete.getMessageType());

                if (messageToDelete.getMessageType() == Message.MessageType.PUBLIC) {
                    messagingTemplate.convertAndSend("/topic/public", response);
                    System.out.println("WS: Public deletion broadcast to /topic/public");
                } else {
                    // Private message - send to both participants
                    String senderId = messageToDelete.getSender().getId().toString();
                    String receiverId = messageToDelete.getReceiver().getId().toString();

                    messagingTemplate.convertAndSendToUser(senderId, "/queue/private", response);
                    messagingTemplate.convertAndSendToUser(receiverId, "/queue/private", response);

                    System.out.println("WS: Private deletion sent to sender: " + senderId + " and receiver: " + receiverId);
                }
            }
        } catch (Exception e) {
            System.err.println("WS: Error deleting message: " + e.getMessage());
            e.printStackTrace();

            Map<String, String> error = Map.of(
                    "type", "ERROR",
                    "message", e.getMessage()
            );

            messagingTemplate.convertAndSendToUser(
                    payload.get("userId").toString(),
                    "/queue/errors",
                    error
            );
        }
    }

    private ChatMessageDTO convertToDTO(Message message) {
        ChatMessageDTO dto = new ChatMessageDTO();
        dto.setId(message.getId());
        dto.setContent(message.getContent());
        dto.setSender(message.getSender().getId().toString());
        dto.setSenderUsername(message.getSender().getUsername());
        dto.setType(message.getMessageType().toString());
        dto.setTimestamp(message.getTimestamp());
        dto.setIsRead(message.getIsRead());

        if (message.getReceiver() != null) {
            dto.setReceiver(message.getReceiver().getId().toString());
            dto.setReceiverUsername(message.getReceiver().getUsername());
        }

        return dto;
    }
}