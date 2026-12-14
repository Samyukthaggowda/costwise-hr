package com.costwise.hr.dto;

import jakarta.validation.constraints.NotBlank;

/** mode: "optimized" (default) or "baseline" (no cache, fixed strong model, full context). */
public record ChatRequest(String conversationId, @NotBlank String message, String mode) { }
