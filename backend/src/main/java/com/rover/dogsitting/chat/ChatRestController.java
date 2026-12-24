package com.rover.dogsitting.chat;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatRestController {

    private final ChatMessageRepository repo;

    @GetMapping("/{otherId}")
    public List<ChatMessage> history(@PathVariable Long otherId, Authentication auth) {
        return repo.conversation((Long) auth.getPrincipal(), otherId);
    }
}
