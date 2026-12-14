package com.costwise.hr.service;

import com.costwise.hr.util.TextUtil;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

/** Hybrid rerank: 50% vector similarity + 50% query-term coverage. Drops weak chunks. */
@Service
public class Reranker {

    public List<ScoredChunk> rerank(String query, List<ScoredChunk> in, int topN, double minScore) {
        Set<String> q = TextUtil.tokenSet(query);
        return in.stream().map(sc -> {
                    Set<String> doc = TextUtil.tokenSet(sc.chunk().getTitle() + " " + sc.chunk().getContent());
                    long overlap = q.stream().filter(doc::contains).count();
                    double coverage = q.isEmpty() ? 0 : (double) overlap / q.size();
                    return new ScoredChunk(sc.chunk(), 0.5 * sc.score() + 0.5 * coverage);
                })
                .filter(sc -> sc.score() >= minScore)
                .sorted(Comparator.comparingDouble(ScoredChunk::score).reversed())
                .limit(topN).toList();
    }
}
