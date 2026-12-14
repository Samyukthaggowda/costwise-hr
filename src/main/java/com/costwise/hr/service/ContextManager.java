package com.costwise.hr.service;

import com.costwise.hr.entity.ChatMessage;
import com.costwise.hr.repo.ChatMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/** Stores multi-turn history in MySQL and decides how much of it goes into a prompt. */
@Service
@RequiredArgsConstructor
public class ContextManager {

    private final ChatMessageRepository repo;

    public List<ChatMessage> history(String conversationId) {
        return repo.findByConversationIdOrderByIdAsc(conversationId);
    }

    public void save(String conversationId, String role, String content, String standalone) {
        ChatMessage m = new ChatMessage();
        m.setConversationId(conversationId);
        m.setRole(role);
        m.setContent(content);
        m.setStandaloneQuery(standalone);
        repo.save(m);
    }

    /** Baseline: whole transcript. */
    public String full(List<ChatMessage> history) {
        StringBuilder sb = new StringBuilder();
        for (ChatMessage m : history) sb.append(m.getRole()).append(": ").append(m.getContent()).append('\n');
        return sb.toString();
    }

    /** Optimized: only the last n messages, each trimmed to 200 chars. */
    public String recent(List<ChatMessage> history, int n) {
        StringBuilder sb = new StringBuilder();
        for (ChatMessage m : history.subList(Math.max(0, history.size() - n), history.size())) {
            String c = m.getContent().length() > 200 ? m.getContent().substring(0, 200) + "..." : m.getContent();
            sb.append(m.getRole()).append(": ").append(c).append('\n');
        }
        return sb.toString();
    }
}
