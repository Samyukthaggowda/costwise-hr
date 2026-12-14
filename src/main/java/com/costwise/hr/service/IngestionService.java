package com.costwise.hr.service;

import com.costwise.hr.entity.PolicyChunk;
import com.costwise.hr.repo.CacheEntryRepository;
import com.costwise.hr.repo.PolicyChunkRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

/** Offline knowledge-base preparation: clean -> chunk by "## " section -> embed -> store. */
@Service
@RequiredArgsConstructor
public class IngestionService implements ApplicationRunner {

    private final PolicyChunkRepository chunkRepo;
    private final CacheEntryRepository cacheRepo;
    private final EmbeddingService embeddingService;
    private final VectorStoreService vectorStore;

    private volatile String policyVersion = "none";

    public String currentPolicyVersion() { return policyVersion; }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        String text = new String(new ClassPathResource("policy/reimbursement_policy.txt")
                .getInputStream().readAllBytes(), StandardCharsets.UTF_8).replace("\r", "");
        byte[] hash = MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
        policyVersion = HexFormat.of().formatHex(hash).substring(0, 12);

        boolean upToDate = chunkRepo.count() > 0
                && chunkRepo.findAll().stream().allMatch(c -> policyVersion.equals(c.getPolicyVersion()));
        if (!upToDate) {
            chunkRepo.deleteAll();
            cacheRepo.deleteAll(); // policy changed -> old cached answers are no longer valid
            List<PolicyChunk> chunks = new ArrayList<>();
            for (String section : text.split("(?m)^## ")) {
                if (section.isBlank()) continue;
                String[] parts = section.trim().split("\n", 2);
                PolicyChunk c = new PolicyChunk();
                c.setTitle(parts[0].trim());
                c.setContent(parts.length > 1 ? parts[1].trim() : "");
                c.setEmbedding(EmbeddingService.serialise(embeddingService.embed(c.getTitle() + " " + c.getContent())));
                c.setPolicyVersion(policyVersion);
                chunks.add(c);
            }
            chunkRepo.saveAll(chunks);
        }
        vectorStore.reload();
    }
}
