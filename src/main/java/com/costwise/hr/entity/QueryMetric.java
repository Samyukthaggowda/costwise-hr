package com.costwise.hr.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;

/** One row per question: the end-to-end cost and quality record. */
@Entity
@Table(name = "query_metrics")
@Getter @Setter @NoArgsConstructor
public class QueryMetric {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String conversationId;
    private String mode;             // baseline | optimized
    @Column(columnDefinition = "TEXT")
    private String question;
    private boolean cacheHit;
    private String modelTier;        // CACHE, NONE, CHEAP, STRONG
    private int inputTokens;
    private int outputTokens;
    private double embeddingCost;
    private double vectorCost;
    private double rerankCost;
    private double llmCost;
    private double infraCost;
    private double totalCost;
    private long latencyMs;
    private double topScore;
    private Instant createdAt = Instant.now();
}
