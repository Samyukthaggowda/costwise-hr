package com.costwise.hr.service;

import com.costwise.hr.util.TextUtil;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

/** Builds the prompt context. compress() keeps only lines relevant to the query. */
@Service
public class ContextOptimizer {

    /** Baseline: every line of every chunk. */
    public String full(List<ScoredChunk> chunks) {
        StringBuilder sb = new StringBuilder();
        for (ScoredChunk sc : chunks)
            for (String line : sc.chunk().getContent().split("\n"))
                sb.append('[').append(sc.chunk().getTitle()).append("] ").append(line).append('\n');
        return sb.toString();
    }

    /** Optimized: drop lines with no query overlap; fall back to full() if nothing survives. */
    public String compress(String query, List<ScoredChunk> chunks) {
        Set<String> q = TextUtil.tokenSet(query);
        StringBuilder sb = new StringBuilder();
        for (ScoredChunk sc : chunks) {
            for (String line : sc.chunk().getContent().split("\n")) {
                Set<String> t = TextUtil.tokenSet(sc.chunk().getTitle() + " " + line);
                t.retainAll(q);
                if (!t.isEmpty())
                    sb.append('[').append(sc.chunk().getTitle()).append("] ").append(line).append('\n');
            }
        }
        return sb.length() == 0 ? full(chunks) : sb.toString();
    }
}
