package com.costwise.hr.llm;

public interface LlmClient {
    /** Answer the question using ONLY the supplied policy context. */
    LlmResult generate(String model, String question, String context, String history);
}
