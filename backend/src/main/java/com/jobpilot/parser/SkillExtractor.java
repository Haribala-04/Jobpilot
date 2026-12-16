package com.jobpilot.parser;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Dictionary-based skill detection. It only ever reports skills that literally appear in the text
 * (by canonical name or a known alias) - it never infers or invents skills.
 */
public class SkillExtractor {

    private record Term(String canonical, Pattern pattern) {}

    private final List<Term> terms = new ArrayList<>();
    private final Map<String, SkillDef> byLowerName = new LinkedHashMap<>();

    public SkillExtractor(Collection<SkillDef> catalog) {
        for (SkillDef def : catalog) {
            byLowerName.put(def.name().toLowerCase(Locale.ROOT), def);
            // Names that are plain English words / single letters are only matched through their aliases.
            if (!isAmbiguousName(def.name())) {
                terms.add(new Term(def.name(), compile(def.name())));
            }
            for (String alias : def.aliases()) {
                terms.add(new Term(def.name(), compile(alias)));
            }
        }
    }

    private static boolean isAmbiguousName(String name) {
        return name.length() <= 2 && !name.equals("C#") && !name.equals("JS");
    }

    private static Pattern compile(String term) {
        // Not preceded/followed by a letter, digit, '+' or '#', so "Java" never matches inside "JavaScript".
        String body = Pattern.quote(term.trim()).replace(" ", "\\E[\\s\\-]+\\Q");
        return Pattern.compile("(?<![A-Za-z0-9+#])" + body + "(?![A-Za-z0-9+#])", Pattern.CASE_INSENSITIVE);
    }

    /** Canonical skill names found in the text, in catalog order, without duplicates. */
    public List<String> extract(String text) {
        if (text == null || text.isBlank()) return List.of();
        Set<String> found = new LinkedHashSet<>();
        for (Term t : terms) {
            if (found.contains(t.canonical())) continue;
            Matcher m = t.pattern().matcher(text);
            if (m.find()) found.add(t.canonical());
        }
        List<String> ordered = new ArrayList<>();
        for (SkillDef def : byLowerName.values()) {
            if (found.contains(def.name())) ordered.add(def.name());
        }
        return ordered;
    }

    public Optional<SkillDef> lookup(String nameOrAlias) {
        if (nameOrAlias == null) return Optional.empty();
        String key = nameOrAlias.trim().toLowerCase(Locale.ROOT);
        SkillDef direct = byLowerName.get(key);
        if (direct != null) return Optional.of(direct);
        for (SkillDef def : byLowerName.values()) {
            for (String a : def.aliases()) {
                if (a.equalsIgnoreCase(key)) return Optional.of(def);
            }
        }
        return Optional.empty();
    }
}
