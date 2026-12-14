package com.costwise.hr.service;

import com.costwise.hr.entity.PolicyChunk;

public record ScoredChunk(PolicyChunk chunk, double score) { }
