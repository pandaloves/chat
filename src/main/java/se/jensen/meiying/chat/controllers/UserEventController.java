package se.jensen.meiying.chat.controllers;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import se.jensen.meiying.chat.dto.UserEventDTO;
import se.jensen.meiying.chat.model.User;

@Controller
public class UserEventController {

    private final SimpMessagingTemplate messagingTemplate;

    public UserEventController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void broadcastUserUpdate(User user) {
        messagingTemplate.convertAndSend("/topic/users", UserEventDTO.of("USER_UPDATE", user));
    }

    public void broadcastUserDelete(Long userId) {
        messagingTemplate.convertAndSend("/topic/users", UserEventDTO.of("USER_DELETE", userId));
    }

    public void broadcastUserOnline(User user) {
        messagingTemplate.convertAndSend("/topic/users", UserEventDTO.of("USER_ONLINE", user));
    }

    public void broadcastUserOffline(User user) {
        messagingTemplate.convertAndSend("/topic/users", UserEventDTO.of("USER_OFFLINE", user));
    }
}