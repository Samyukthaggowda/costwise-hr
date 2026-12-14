package com.costwise.hr.util;

import java.util.*;

public final class TextUtil {
    private TextUtil() { }

    private static final Set<String> STOP = Set.of("a", "an", "the", "is", "are", "am", "i", "me", "my",
            "what", "which", "who", "how", "do", "does", "can", "to", "of", "for", "in", "on", "and", "or",
            "it", "that", "this", "be", "should", "will", "there", "at", "by", "with", "per", "as", "if",
            "about", "much", "many", "get", "up", "we", "you", "our", "your");

    /** Lowercase, split on non-alphanumerics, drop stop words, light stemming (s / ed / e). */
    public static List<String> tokenize(String text) {
        List<String> out = new ArrayList<>();
        if (text == null) return out;
        for (String t : text.toLowerCase().split("[^a-z0-9]+")) {
            if (t.isBlank() || STOP.contains(t)) continue;
            if (t.length() > 3 && t.endsWith("s")) t = t.substring(0, t.length() - 1);
            if (t.length() > 5 && t.endsWith("ed")) t = t.substring(0, t.length() - 2);
            if (t.length() > 4 && t.endsWith("e")) t = t.substring(0, t.length() - 1);
            out.add(t);
        }
        return out;
    }

    public static Set<String> tokenSet(String text) {
        return new HashSet<>(tokenize(text));
    }

    /** Rough token estimate: ~4 characters per token. */
    public static int estimateTokens(String text) {
        return text == null || text.isEmpty() ? 0 : (int) Math.ceil(text.length() / 4.0);
    }
}
