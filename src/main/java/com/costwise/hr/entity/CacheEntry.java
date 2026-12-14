package com.costwise.hr.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;

@Entity
@Table(name = "semantic_cache")
@Getter @Setter @NoArgsConstructor
public class CacheEntry {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(columnDefinition = "TEXT")
    private String query;
    @Column(columnDefinition = "MEDIUMTEXT")
    private String embedding;
    @Column(columnDefinition = "TEXT")
    private String answer;
    private String policyVersion;    // entry is valid only for this policy version
    private int hits;
    private Instant createdAt = Instant.now();
}
