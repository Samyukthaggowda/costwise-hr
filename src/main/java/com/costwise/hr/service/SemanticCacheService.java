package com.costwise.hr.service;

import com.costwise.hr.entity.CacheEntry;
import com.costwise.hr.repo.CacheEntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Reuses a verified answer when a new query is semantically close to a cached one AND the
 * entry was created under the current policy version (changed policy => cache miss).
 */
@Service
@RequiredArgsConstructor
public class SemanticCacheService {

    private final CacheEntryRepository repo;
    private final IngestionService ingestion;

    @Value("${costwise.cache.threshold}")
    private double threshold;

    public Optional<String> lookup(double[] queryVec) {
        CacheEntry best = null;
        double bestSim = 0;
        for (CacheEntry e : repo.findByPolicyVersion(ingestion.currentPolicyVersion())) {
            double sim = EmbeddingService.cosine(queryVec, EmbeddingService.parse(e.getEmbedding()));
            if (sim > bestSim) { bestSim = sim; best = e; }
        }
        if (best == null || bestSim < threshold) return Optional.empty();
        best.setHits(best.getHits() + 1);
        repo.save(best);
        return Optional.of(best.getAnswer());
    }

    public void store(String query, double[] vec, String answer) {
        CacheEntry e = new CacheEntry();
        e.setQuery(query);
        e.setEmbedding(EmbeddingService.serialise(vec));
        e.setAnswer(answer);
        e.setPolicyVersion(ingestion.currentPolicyVersion());
        repo.save(e);
    }
}
