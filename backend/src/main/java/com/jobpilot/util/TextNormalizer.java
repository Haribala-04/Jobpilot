package com.jobpilot.util;

import java.text.Normalizer;
import java.util.Locale;

public final class TextNormalizer {
    private TextNormalizer() {}

    /** Lower-case, accent-free, single-spaced text used for fingerprints and comparisons. */
    public static String normalize(String text) {
        if (text == null) return "";
        String s = Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}+", "");
        return s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9+#.\\s]", " ").replaceAll("\\s+", " ").trim();
    }

    public static String slugify(String text) {
        String s = normalize(text).replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
        return s.isEmpty() ? "company" : s;
    }

    public static String fingerprintSource(String company, String title, String location) {
        return normalize(company) + "|" + normalize(title) + "|" + normalize(location);
    }
}
