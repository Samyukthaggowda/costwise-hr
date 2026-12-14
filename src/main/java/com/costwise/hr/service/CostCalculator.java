package com.costwise.hr.service;

import com.costwise.hr.util.TextUtil;
import org.springframework.stereotype.Service;

/** Illustrative USD unit prices. Replace with your vendor's real rates. */
@Service
public class CostCalculator {
    private static final double CHEAP_IN = 0.00015, CHEAP_OUT = 0.0006;     // per 1K tokens
    private static final double STRONG_IN = 0.0025, STRONG_OUT = 0.010;     // per 1K tokens
    private static final double EMBED_PER_1K = 0.00002;
    private static final double VECTOR_PER_QUERY = 0.00002;
    private static final double RERANK_PER_CHUNK = 0.00001;
    private static final double INFRA_PER_QUERY = 0.00005;                  // hosting + KB ingestion allocation

    public double llmCost(String tier, int in, int out) {
        boolean cheap = "CHEAP".equals(tier);
        return in / 1000.0 * (cheap ? CHEAP_IN : STRONG_IN) + out / 1000.0 * (cheap ? CHEAP_OUT : STRONG_OUT);
    }
    public double embeddingCost(String text) { return TextUtil.estimateTokens(text) / 1000.0 * EMBED_PER_1K; }
    public double vectorCost() { return VECTOR_PER_QUERY; }
    public double rerankCost(int chunks) { return chunks * RERANK_PER_CHUNK; }
    public double infraCost() { return INFRA_PER_QUERY; }
}
