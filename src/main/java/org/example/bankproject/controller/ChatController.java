package org.example.bankproject.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.bankproject.dto.ChatRequest;
import org.example.bankproject.dto.ChatResponse;


import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/chat")
public class ChatController {

    private final org.example.bankproject.servicesImpl.ChatService chatService;

    @PostMapping
    public ResponseEntity<ChatResponse> chat(
            Authentication authentication,
            @Valid @RequestBody ChatRequest request
    ) {
        String reply = chatService.askAssistant(authentication.getName(), request.message());
        return ResponseEntity.ok(new ChatResponse(reply));
    }
}
