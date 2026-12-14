package com.costwise.hr.service;

import com.costwise.hr.dto.ChatRequest;
import com.costwise.hr.dto.MetricsSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/** Replays the same scripted conversations through both modes and reports the cost reduction. */
@Service
@RequiredArgsConstructor
public class BenchmarkService {

    private final ChatOrchestrator orchestrator;
    private final MetricsService metrics;

    private static final List<List<String>> SCRIPTS = List.of(
            List.of("Am I eligible for travel reimbursement?", "What is the hotel limit?", "What documents should I submit?"),
            List.of("How much can I claim for local transport?", "What is the deadline to submit the claim?", "Who approves the claim?"),
            List.of("What is the hotel limit?", "Is that per night?"),
            List.of("What is the food limit per day?"),
            List.of("What is the leave policy?"));   // out of scope -> HR fallback

    /** rounds > 1 simulates many employees asking the same things, which is where caching pays off. */
    public MetricsSummary run(int rounds) {
        metrics.reset();
        for (String mode : List.of("baseline", "optimized"))
            for (int r = 1; r <= rounds; r++)
                for (int s = 0; s < SCRIPTS.size(); s++) {
                    String conv = "bench-" + mode + "-" + r + "-" + s;
                    for (String q : SCRIPTS.get(s)) orchestrator.handle(new ChatRequest(conv, q, mode));
                }
        return metrics.summary();
    }
}
