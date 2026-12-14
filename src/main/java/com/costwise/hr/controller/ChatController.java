package com.costwise.hr.controller;

import com.costwise.hr.dto.ChatRequest;
import com.costwise.hr.dto.ChatResponse;
import com.costwise.hr.entity.ChatMessage;
import com.costwise.hr.service.ChatOrchestrator;
import com.costwise.hr.service.ContextManager;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatOrchestrator orchestrator;
    private final ContextManager contextManager;

    @PostMapping
    public ChatResponse chat(@Valid @RequestBody ChatRequest request) {
        return orchestrator.handle(request);
    }

    @GetMapping("/{conversationId}/history")
    public List<ChatMessage> history(@PathVariable String conversationId) {
        return contextManager.history(conversationId);
    }
}
