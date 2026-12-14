package com.costwise.hr.llm;

import com.costwise.hr.service.ChatOrchestrator;
import com.costwise.hr.util.TextUtil;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * Offline "LLM": extracts the best-matching policy lines from the context.
 * Grounded by construction (can only repeat retrieved text), so the whole pipeline
 * and cost accounting can be demoed with no API key.
 */
@Service
@ConditionalOnProperty(name = "costwise.llm.provider", havingValue = "mock", matchIfMissing = true)
public class MockLlmClient implements LlmClient {

    @Override
    public LlmResult generate(String model, String question, String context, String history) {
        Set<String> q = TextUtil.tokenSet(question);
        record Line(String text, int score) { }
        List<Line> lines = new ArrayList<>();
        for (String raw : context.split("\n")) {
            if (raw.isBlank()) continue;
            Set<String> t = TextUtil.tokenSet(raw);
            t.retainAll(q);
            String clean = raw.replaceFirst("^\\[[^]]*]\\s*", "");
            lines.add(new Line(clean, t.size()));
        }
        lines.sort(Comparator.comparingInt(Line::score).reversed());

        String answer;
        if (lines.isEmpty() || lines.get(0).score() == 0) {
            answer = ChatOrchestrator.FALLBACK;
        } else {
            int max = lines.get(0).score();
            StringBuilder sb = new StringBuilder("Per the policy: ");
            int used = 0;
            for (Line l : lines) {
                if (used == 2 || l.score() < max * 0.6) break;
                sb.append(l.text()).append(' ');
                used++;
            }
            answer = sb.toString().trim();
        }
        int in = TextUtil.estimateTokens(question + context + history) + 60; // +60 = system prompt
        return new LlmResult(answer, in, TextUtil.estimateTokens(answer));
    }
}
