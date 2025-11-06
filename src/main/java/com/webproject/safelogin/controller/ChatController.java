package com.webproject.safelogin.controller;

import com.webproject.safelogin.model.ChatMessage;
import com.webproject.safelogin.model.User;
import com.webproject.safelogin.service.ChatService;
import com.webproject.safelogin.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.security.Principal;
import java.util.List;

@Controller
public class ChatController {

    private final SimpMessagingTemplate messagingTemplate;
    private final ChatService chatService;
    private final UserService userService;

    public ChatController(SimpMessagingTemplate messagingTemplate, ChatService chatService, UserService userService) {
        this.messagingTemplate = messagingTemplate;
        this.chatService = chatService;
        this.userService = userService;
    }

    @MessageMapping("/chat")
    @SendTo("/topic/messages")
    public ChatMessage sendPublicMessage(@Payload ChatMessage message, Principal principal) {
        User sender = userService.findByEmail(principal.getName());
        message.setSender(sender);
        return chatService.save(message);
    }

    @MessageMapping("/private")
    public void sendPrivateMessage(@Payload ChatMessage message, Principal principal) {
        User sender = userService.findByEmail(principal.getName());
        message.setSender(sender);

        User receiver = userService.findByEmail(message.getReceiverEmail());
        message.setReceiver(receiver);

        chatService.save(message);

        messagingTemplate.convertAndSendToUser(
                receiver.getEmail(),
                "/queue/private",
                message
        );
    }

    @GetMapping("/api/chat/private/{email}")
    public ResponseEntity<List<ChatMessage>> getPrivateMessages(@PathVariable String email) {
        return ResponseEntity.ok(chatService.getPrivateMessages(email));
    }
}
