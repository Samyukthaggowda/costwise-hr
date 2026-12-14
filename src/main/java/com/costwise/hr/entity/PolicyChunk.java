package com.costwise.hr.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** One policy section stored with its embedding (our "vector DB" table). */
@Entity
@Table(name = "policy_chunks")
@Getter @Setter @NoArgsConstructor
public class PolicyChunk {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String title;
    @Column(columnDefinition = "TEXT")
    private String content;          // lines separated by \n
    @Column(columnDefinition = "MEDIUMTEXT")
    private String embedding;        // comma-separated doubles
    private String policyVersion;
}
