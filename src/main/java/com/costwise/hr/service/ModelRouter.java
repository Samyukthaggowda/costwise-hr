package com.costwise.hr.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

/** Cheap model for simple lookups; strong model only for complex queries. */
@Service
public class ModelRouter {

    private static final Pattern COMPLEX = Pattern.compile(
            "\\b(compare|calculate|exception|why|difference|multiple|both|total|exceed)\\b", Pattern.CASE_INSENSITIVE);

    @Value("${costwise.llm.cheap-model}") private String cheap;
    @Value("${costwise.llm.strong-model}") private String strong;

    public ModelChoice route(String query, int chunkCount) {
        boolean complex = query.split("\\s+").length > 25 || COMPLEX.matcher(query).find() || chunkCount > 3;
        return complex ? strong() : new ModelChoice(cheap, "CHEAP");
    }

    public ModelChoice strong() { return new ModelChoice(strong, "STRONG"); }
}
