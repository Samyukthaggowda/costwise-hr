package com.costwise.hr.service;

public class CostBreakdown {
    public double embedding, vector, rerank, llm, infra;
    public double total() { return embedding + vector + rerank + llm + infra; }
}
