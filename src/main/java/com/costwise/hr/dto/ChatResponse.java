package com.costwise.hr.dto;

import java.util.List;

public record ChatResponse(String conversationId, String answer, String mode, boolean cacheHit,
                           String modelTier, List<String> sources, double costUsd, long latencyMs) { }
