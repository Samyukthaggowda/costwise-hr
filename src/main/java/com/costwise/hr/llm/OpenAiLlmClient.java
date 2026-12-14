package com.costwise.hr.llm;

import com.costwise.hr.service.ChatOrchestrator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/** Any OpenAI-compatible /chat/completions endpoint. Enable with costwise.llm.provider=openai. */
@Service
@ConditionalOnProperty(name = "costwise.llm.provider", havingValue = "openai")
public class OpenAiLlmClient implements LlmClient {

    private final RestClient client;

    public OpenAiLlmClient(@Value("${costwise.llm.base-url}") String baseUrl,
                           @Value("${costwise.llm.api-key}") String apiKey) {
        this.client = RestClient.builder().baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey).build();
    }

    @Override
    @SuppressWarnings("unchecked")
    public LlmResult generate(String model, String question, String context, String history) {
        String system = "You are an HR reimbursement assistant. Answer ONLY from the policy context. "
                + "Never invent rules. If the answer is not in the context, reply exactly: " + ChatOrchestrator.FALLBACK;
        String user = "Conversation so far:\n" + history + "\n\nPolicy context:\n" + context + "\n\nQuestion: " + question;
        Map<String, Object> body = Map.of("model", model, "temperature", 0,
                "messages", List.of(Map.of("role", "system", "content", system),
                                    Map.of("role", "user", "content", user)));
        Map<String, Object> res = client.post().uri("/chat/completions")
                .contentType(MediaType.APPLICATION_JSON).body(body).retrieve().body(Map.class);

        Map<String, Object> msg = (Map<String, Object>) ((Map<String, Object>) ((List<?>) res.get("choices")).get(0)).get("message");
        Map<String, Object> usage = (Map<String, Object>) res.get("usage");
        return new LlmResult(((String) msg.get("content")).trim(),
                ((Number) usage.get("prompt_tokens")).intValue(),
                ((Number) usage.get("completion_tokens")).intValue());
    }
}
