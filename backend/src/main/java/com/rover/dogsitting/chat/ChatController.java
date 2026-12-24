package com.rover.dogsitting.chat;

import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class ChatController {
    private final SimpMessagingTemplate template;
    private final ChatMessageRepository repo;

    public record IncomingMessage(Long senderId, Long receiverId, String content) {
    }

    @MessageMapping("/chat.send")
    public void send(IncomingMessage m) {
        ChatMessage saved = new ChatMessage();
        saved.setSenderId(m.senderId());
        saved.setReceiverId(m.receiverId());
        saved.setContent(m.content());
        repo.save(saved);
        template.convertAndSend("/queue/messages." + m.receiverId(), saved);
    }
}

