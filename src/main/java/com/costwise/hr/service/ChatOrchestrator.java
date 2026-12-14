package com.costwise.hr.service;

import com.costwise.hr.dto.ChatRequest;
import com.costwise.hr.dto.ChatResponse;
import com.costwise.hr.entity.ChatMessage;
import com.costwise.hr.entity.QueryMetric;
import com.costwise.hr.llm.LlmClient;
import com.costwise.hr.llm.LlmResult;
import com.costwise.hr.repo.QueryMetricRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * The full pipeline. "optimized": rewrite -> embed -> semantic cache -> retrieve -> rerank ->
 * compress -> route model -> grounded answer. "baseline": plain RAG for cost comparison.
 */
@Service
@RequiredArgsConstructor
public class ChatOrchestrator {

    public static final String FALLBACK =
            "I could not find this information in the available reimbursement policy. Please contact HR for clarification.";

    private final ContextManager contextManager;
    private final QueryOptimizer queryOptimizer;
    private final EmbeddingService embeddingService;
    private final SemanticCacheService cache;
    private final VectorStoreService vectorStore;
    private final Reranker reranker;
    private final ContextOptimizer contextOptimizer;
    private final ModelRouter router;
    private final LlmClient llm;
    private final CostCalculator costs;
    private final QueryMetricRepository metricRepo;

    @Value("${costwise.retrieval.min-score}")
    private double minScore;

    public ChatResponse handle(ChatRequest req) {
        long start = System.nanoTime();
        boolean optimized = !"baseline".equalsIgnoreCase(req.mode());
        String mode = optimized ? "optimized" : "baseline";
        String convId = (req.conversationId() == null || req.conversationId().isBlank())
                ? UUID.randomUUID().toString() : req.conversationId();

        List<ChatMessage> history = contextManager.history(convId);
        String standalone = optimized ? queryOptimizer.rewrite(req.message(), history) : req.message();

        CostBreakdown cost = new CostBreakdown();
        double[] qVec = embeddingService.embed(standalone);
        cost.embedding = costs.embeddingCost(standalone);

        String answer;
        String tier = "NONE";
        boolean cacheHit = false;
        List<String> sources = List.of();
        int inTok = 0, outTok = 0;
        double topScore = 0;

        Optional<String> cached = optimized ? cache.lookup(qVec) : Optional.empty();
        if (cached.isPresent()) {
            answer = cached.get();
            cacheHit = true;
            tier = "CACHE";
        } else {
            List<ScoredChunk> selected = vectorStore.search(qVec, optimized ? 5 : 6);
            cost.vector = costs.vectorCost();
            if (optimized) {
                cost.rerank = costs.rerankCost(selected.size());
                selected = reranker.rerank(standalone, selected, 2, minScore);
            }
            if (selected.isEmpty()) {
                answer = FALLBACK; // out of scope: no LLM call, no LLM cost
            } else {
                topScore = selected.get(0).score();
                String context = optimized ? contextOptimizer.compress(standalone, selected) : contextOptimizer.full(selected);
                String hist = optimized ? contextManager.recent(history, 2) : contextManager.full(history);
                ModelChoice model = optimized ? router.route(standalone, selected.size()) : router.strong();
                LlmResult r = llm.generate(model.model(), standalone, context, hist);
                answer = r.text();
                tier = model.tier();
                inTok = r.inputTokens();
                outTok = r.outputTokens();
                cost.llm = costs.llmCost(tier, inTok, outTok);
                sources = selected.stream().map(sc -> sc.chunk().getTitle()).toList();
                if (optimized && !FALLBACK.equals(answer)) cache.store(standalone, qVec, answer);
            }
        }
        cost.infra = costs.infraCost();
        long latency = (System.nanoTime() - start) / 1_000_000;

        contextManager.save(convId, "USER", req.message(), standalone);
        contextManager.save(convId, "ASSISTANT", answer, null);

        QueryMetric m = new QueryMetric();
        m.setConversationId(convId);
        m.setMode(mode);
        m.setQuestion(req.message());
        m.setCacheHit(cacheHit);
        m.setModelTier(tier);
        m.setInputTokens(inTok);
        m.setOutputTokens(outTok);
        m.setEmbeddingCost(cost.embedding);
        m.setVectorCost(cost.vector);
        m.setRerankCost(cost.rerank);
        m.setLlmCost(cost.llm);
        m.setInfraCost(cost.infra);
        m.setTotalCost(cost.total());
        m.setLatencyMs(latency);
        m.setTopScore(topScore);
        metricRepo.save(m);

        return new ChatResponse(convId, answer, mode, cacheHit, tier, sources, cost.total(), latency);
    }
}
