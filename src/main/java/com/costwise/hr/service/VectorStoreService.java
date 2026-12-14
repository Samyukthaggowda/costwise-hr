package com.costwise.hr.service;

import com.costwise.hr.entity.PolicyChunk;
import com.costwise.hr.repo.PolicyChunkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/** Chunks live in MySQL; vectors are cached in memory for cosine top-k search. */
@Service
@RequiredArgsConstructor
public class VectorStoreService {

    private final PolicyChunkRepository repo;
    private volatile List<Indexed> index = List.of();

    private record Indexed(PolicyChunk chunk, double[] vec) { }

    public void reload() {
        index = repo.findAll().stream()
                .map(c -> new Indexed(c, EmbeddingService.parse(c.getEmbedding()))).toList();
    }

    public List<ScoredChunk> search(double[] queryVec, int k) {
        return index.stream()
                .map(i -> new ScoredChunk(i.chunk(), EmbeddingService.cosine(queryVec, i.vec())))
                .sorted(Comparator.comparingDouble(ScoredChunk::score).reversed())
                .limit(k).toList();
    }
}
