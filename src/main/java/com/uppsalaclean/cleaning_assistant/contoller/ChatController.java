package com.uppsalaclean.cleaning_assistant.contoller;

import com.uppsalaclean.cleaning_assistant.dto.ChatRequest;
import com.uppsalaclean.cleaning_assistant.dto.ChatResponse;
import com.uppsalaclean.cleaning_assistant.service.ChatService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ChatResponse chat(
            @Valid @RequestBody ChatRequest request) {

        String reply = chatService.chat(request.message());

        return new ChatResponse(reply);
    }
}