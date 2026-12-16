package com.jobpilot.parser;

import com.jobpilot.enums.RequirementType;
import com.jobpilot.enums.WorkMode;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Best-effort extraction of structured hints from a plain-text job description.
 * Every method returns null / empty when the text does not clearly state the value - nothing is guessed.
 */
public class JobTextAnalyzer {

    public record Range(Integer min, Integer max) {}
    public record Salary(Long min, Long max, String currency) {}

    private static final Pattern PREFERRED_HEADING = Pattern.compile(
            "(?im)^\\s*[•*\\-]?\\s*(preferred|nice to have|nice-to-have|bonus|good to have|desirable|a plus|pluses)[^\\n]{0,60}$");
    private static final Pattern EXPERIENCE = Pattern.compile(
            "(?i)(\\d{1,2})\\s*(?:\\+|(?:-|–|to)\\s*(\\d{1,2}))?\\s*(?:years|yrs|year)\\b[^\\n.]{0,40}?experience|experience[^\\n.]{0,40}?(\\d{1,2})\\s*(?:\\+|(?:-|–|to)\\s*(\\d{1,2}))?\\s*(?:years|yrs|year)\\b");
    private static final Pattern FRESHER = Pattern.compile("(?i)\\b(freshers?|entry[- ]level|new grad(uate)?s?|campus hire|no experience required)\\b");
    private static final Pattern GRAD_RANGE = Pattern.compile(
            "(?i)\\b(20\\d{2})\\s*(?:and|,|&|/|-|–|to)\\s*(20\\d{2})\\s*(?:batch|graduates?|passouts?|pass[- ]?outs?|grads?)");
    private static final Pattern GRAD_SINGLE = Pattern.compile(
            "(?i)\\b(20\\d{2})\\s*(?:batch|graduates?|passouts?|pass[- ]?outs?|grads?)\\b");
    private static final Pattern QUALIFICATION = Pattern.compile(
            "(?i)\\b((?:bachelor|master)(?:'?s)?\\s+(?:degree|of|in)[^\\n.;]{0,60}|ph\\.?d[^\\n.;]{0,40}|b\\.?tech[^\\n.;]{0,40}|m\\.?tech[^\\n.;]{0,40}|b\\.?e\\b[^\\n.;]{0,30}|bca\\b[^\\n.;]{0,30}|mca\\b[^\\n.;]{0,30}|b\\.?sc\\b[^\\n.;]{0,30}|m\\.?sc\\b[^\\n.;]{0,30})");
    private static final Pattern SALARY = Pattern.compile(
            "([$₹€£])\\s?(\\d{1,3}(?:,\\d{3})+|\\d{4,7})\\s*(?:-|–|to)\\s*(?:[$₹€£])?\\s?(\\d{1,3}(?:,\\d{3})+|\\d{4,7})");

    /** Splits skills into REQUIRED (text before a "preferred / nice to have" heading) and PREFERRED (after it). */
    public Map<String, RequirementType> classifySkills(String text, SkillExtractor extractor) {
        Map<String, RequirementType> result = new LinkedHashMap<>();
        if (text == null || text.isBlank()) return result;
        Matcher m = PREFERRED_HEADING.matcher(text);
        int split = m.find() ? m.start() : -1;
        String requiredPart = split >= 0 ? text.substring(0, split) : text;
        String preferredPart = split >= 0 ? text.substring(split) : "";
        for (String s : extractor.extract(requiredPart)) result.put(s, RequirementType.REQUIRED);
        for (String s : extractor.extract(preferredPart)) result.putIfAbsent(s, RequirementType.PREFERRED);
        return result;
    }

    public List<String> skillsOfType(Map<String, RequirementType> map, RequirementType type) {
        List<String> out = new ArrayList<>();
        map.forEach((k, v) -> { if (v == type) out.add(k); });
        return out;
    }

    public Range experienceYears(String text) {
        if (text == null) return new Range(null, null);
        Matcher m = EXPERIENCE.matcher(text);
        if (m.find()) {
            String min = m.group(1) != null ? m.group(1) : m.group(3);
            String max = m.group(1) != null ? m.group(2) : m.group(4);
            Integer mn = Integer.valueOf(min);
            Integer mx = max != null ? Integer.valueOf(max) : null;
            if (mn <= 30 && (mx == null || mx >= mn)) return new Range(mn, mx);
        }
        if (FRESHER.matcher(text).find()) return new Range(0, 1);
        return new Range(null, null);
    }

    public Range graduationYears(String text) {
        if (text == null) return new Range(null, null);
        Matcher r = GRAD_RANGE.matcher(text);
        if (r.find()) {
            int a = Integer.parseInt(r.group(1)), b = Integer.parseInt(r.group(2));
            return new Range(Math.min(a, b), Math.max(a, b));
        }
        Matcher single = GRAD_SINGLE.matcher(text);
        if (single.find()) {
            int y = Integer.parseInt(single.group(1));
            return new Range(y, y);
        }
        return new Range(null, null);
    }

    public WorkMode workMode(String location, String description) {
        String loc = location == null ? "" : location.toLowerCase(Locale.ROOT);
        if (loc.contains("hybrid")) return WorkMode.HYBRID;
        if (loc.contains("remote")) return WorkMode.REMOTE;
        if (loc.contains("on-site") || loc.contains("onsite")) return WorkMode.ONSITE;
        String d = description == null ? "" : description.toLowerCase(Locale.ROOT);
        if (d.contains("hybrid")) return WorkMode.HYBRID;
        if (d.contains("fully remote") || d.contains("remote-first") || d.contains("remote first")
                || d.contains("work from home") || d.contains("this is a remote")) return WorkMode.REMOTE;
        if (d.contains("on-site") || d.contains("onsite") || d.contains("in-office") || d.contains("in office")) return WorkMode.ONSITE;
        return null;
    }

    public String qualification(String text) {
        if (text == null) return null;
        Matcher m = QUALIFICATION.matcher(text);
        if (!m.find()) return null;
        String s = m.group(1).trim().replaceAll("\\s+", " ");
        return s.length() > 120 ? s.substring(0, 120) : s;
    }

    public Salary salary(String text) {
        if (text == null) return new Salary(null, null, null);
        Matcher m = SALARY.matcher(text);
        if (!m.find()) return new Salary(null, null, null);
        long a = Long.parseLong(m.group(2).replace(",", ""));
        long b = Long.parseLong(m.group(3).replace(",", ""));
        String currency = switch (m.group(1)) {
            case "$" -> "USD";
            case "₹" -> "INR";
            case "€" -> "EUR";
            default -> "GBP";
        };
        return new Salary(Math.min(a, b), Math.max(a, b), currency);
    }
}
