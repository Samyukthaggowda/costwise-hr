package com.costwise.hr.service;

import com.costwise.hr.entity.ChatMessage;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.Pattern;

/**
 * Turns follow-ups into standalone queries. Rule-based here (free); a cheap LLM rewrite
 * can replace it. Short topical queries such as "food?" already stand alone.
 */
@Service
public class QueryOptimizer {

    private static final Pattern PRONOUN = Pattern.compile("\\b(it|that|this|they|those|them|there)\\b",
            Pattern.CASE_INSENSITIVE);

    public String rewrite(String message, List<ChatMessage> history) {
        if (!PRONOUN.matcher(message).find()) return message;
        for (int i = history.size() - 1; i >= 0; i--) {
            if ("USER".equals(history.get(i).getRole()))
                return message + " (context: " + history.get(i).getContent() + ")";
        }
        return message;
    }
}
