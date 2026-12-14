package com.costwise.hr.service;

import com.costwise.hr.util.TextUtil;
import org.springframework.stereotype.Service;

import java.util.Arrays;

/**
 * Local hashed bag-of-words embedding (512-d, L2-normalised): zero cost, no network.
 * Swap this class for a real embedding model (e.g. text-embedding-3-small) in production;
 * the rest of the pipeline only depends on embed/cosine/serialise.
 */
@Service
public class EmbeddingService {
    public static final int DIM = 512;

    public double[] embed(String text) {
        double[] v = new double[DIM];
        for (String t : TextUtil.tokenize(text)) v[Math.floorMod(t.hashCode(), DIM)] += 1.0;
        double norm = 0;
        for (double d : v) norm += d * d;
        norm = Math.sqrt(norm);
        if (norm > 0) for (int i = 0; i < DIM; i++) v[i] /= norm;
        return v;
    }

    public static double cosine(double[] a, double[] b) {
        double s = 0;
        for (int i = 0; i < a.length; i++) s += a[i] * b[i];
        return s; // vectors are already normalised
    }

    public static String serialise(double[] v) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < v.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(v[i] == 0 ? "0" : String.format("%.5f", v[i]));
        }
        return sb.toString();
    }

    public static double[] parse(String s) {
        return Arrays.stream(s.split(",")).mapToDouble(Double::parseDouble).toArray();
    }
}
