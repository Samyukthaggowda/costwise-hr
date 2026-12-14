package com.costwise.hr.dto;

public record MetricsSummary(ModeStats baseline, ModeStats optimized, Double costReductionPercent) {
    public record ModeStats(String mode, long queries, long conversations, double avgCostPerQuery,
                            double avgCostPerConversation, double cacheHitRate, double avgLatencyMs,
                            double avgInputTokens) { }
}
