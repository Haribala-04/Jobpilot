package com.jobpilot.parser;

import com.jobpilot.dto.ResumeDtos.ParsedResume;
import com.jobpilot.enums.SkillCategory;

import java.time.Year;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Turns resume plain text into a {@link ParsedResume}. It only copies what the document says:
 * contact details by pattern, sections by heading, skills by dictionary match. Missing data stays empty.
 */
public class ResumeTextParser {

    private enum Section { EDUCATION, SKILLS, PROJECTS, EXPERIENCE, INTERNSHIPS, CERTIFICATIONS, OTHER }

    private static final Pattern EMAIL = Pattern.compile("[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}");
    private static final Pattern PHONE = Pattern.compile("\\+?\\d[\\d\\s\\-().]{8,18}\\d");
    private static final Pattern YEAR = Pattern.compile("\\b(19[9]\\d|20\\d{2})\\b");
    private static final Pattern DEGREE_WORD = Pattern.compile(
            "(?i)\\b(b\\.?tech|m\\.?tech|b\\.?e\\b|m\\.?e\\b|bca|mca|b\\.?sc|m\\.?sc|bachelor|master|mba|ph\\.?d|diploma|degree|university|college|institute|school)\\b");
    private static final int MAX_ITEMS = 15;
    private static final int MAX_LEN = 300;

    private final SkillExtractor extractor;

    public ResumeTextParser(SkillExtractor extractor) {
        this.extractor = extractor;
    }

    public ParsedResume parse(String rawText) {
        String text = rawText == null ? "" : rawText.replace("\r", "");
        List<String> lines = new ArrayList<>();
        for (String l : text.split("\n")) lines.add(l.strip());

        String email = firstMatch(EMAIL, text);
        String phone = findPhone(text);
        String name = guessName(lines);

        Map<Section, List<String>> sections = splitSections(lines);

        List<String> education = clean(sections.get(Section.EDUCATION));
        Integer gradYear = graduationYear(education);

        List<String> detected = extractor.extract(text);
        List<String> languages = new ArrayList<>(), frameworks = new ArrayList<>(), databases = new ArrayList<>();
        for (String skill : detected) {
            SkillCategory cat = extractor.lookup(skill).map(SkillDef::category).orElse(SkillCategory.OTHER);
            switch (cat) {
                case LANGUAGE -> languages.add(skill);
                case FRAMEWORK -> frameworks.add(skill);
                case DATABASE -> databases.add(skill);
                default -> { }
            }
        }

        List<String> internships = clean(sections.get(Section.INTERNSHIPS));
        List<String> experience = clean(sections.get(Section.EXPERIENCE));

        return new ParsedResume(name, email, phone, education, gradYear, detected, languages, frameworks, databases,
                clean(sections.get(Section.PROJECTS)), clean(sections.get(Section.CERTIFICATIONS)), internships, experience);
    }

    // ---- sections ----

    private Map<Section, List<String>> splitSections(List<String> lines) {
        Map<Section, List<String>> map = new LinkedHashMap<>();
        for (Section s : Section.values()) map.put(s, new ArrayList<>());
        Section current = Section.OTHER;
        for (String line : lines) {
            Section heading = headingOf(line);
            if (heading != null) {
                current = heading;
                continue;
            }
            if (!line.isBlank()) map.get(current).add(line);
        }
        return map;
    }

    private static Section headingOf(String line) {
        String t = line.toLowerCase(Locale.ROOT).replaceAll("[^a-z &/]", "").trim();
        if (t.isEmpty() || t.length() > 40 || line.length() > 45) return null;
        return switch (t) {
            case "education", "academic background", "educational qualification", "educational qualifications",
                 "academics", "academic qualifications" -> Section.EDUCATION;
            case "skills", "technical skills", "key skills", "core skills", "skills & tools", "skills and tools",
                 "technologies", "tech stack", "technical proficiency" -> Section.SKILLS;
            case "projects", "academic projects", "personal projects", "key projects", "project work" -> Section.PROJECTS;
            case "experience", "work experience", "professional experience", "employment", "employment history",
                 "work history" -> Section.EXPERIENCE;
            case "internships", "internship", "internship experience" -> Section.INTERNSHIPS;
            case "certifications", "certificates", "certification", "courses", "licenses & certifications",
                 "licenses and certifications", "achievements & certifications" -> Section.CERTIFICATIONS;
            default -> null;
        };
    }

    private static List<String> clean(List<String> lines) {
        List<String> out = new ArrayList<>();
        if (lines == null) return out;
        for (String l : lines) {
            String s = l.replaceAll("^[•*\\-–·▪●○◦\\s]+", "").replaceAll("\\s+", " ").trim();
            if (s.length() < 3) continue;
            if (s.length() > MAX_LEN) s = s.substring(0, MAX_LEN);
            out.add(s);
            if (out.size() >= MAX_ITEMS) break;
        }
        return out;
    }

    // ---- fields ----

    private static String firstMatch(Pattern p, String text) {
        Matcher m = p.matcher(text);
        return m.find() ? m.group() : null;
    }

    private static String findPhone(String text) {
        Matcher m = PHONE.matcher(text);
        while (m.find()) {
            String digits = m.group().replaceAll("\\D", "");
            // Skip things that look like years / ranges; accept 10-13 digit numbers.
            if (digits.length() >= 10 && digits.length() <= 13) return m.group().trim();
        }
        return null;
    }

    private static String guessName(List<String> lines) {
        int checked = 0;
        for (String l : lines) {
            if (l.isBlank()) continue;
            if (++checked > 6) break;
            if (l.contains("@") || l.matches(".*\\d.*") || l.length() > 50) continue;
            if (headingOf(l) != null) continue;
            String[] words = l.split("\\s+");
            if (words.length < 2 || words.length > 4) continue;
            boolean letters = true;
            for (String w : words) if (!w.matches("[\\p{L}.'\\-]+")) letters = false;
            if (letters) return l;
        }
        return null;
    }

    private static Integer graduationYear(List<String> education) {
        int ceiling = Year.now().getValue() + 6;
        Integer best = null;
        for (String line : education) {
            if (!DEGREE_WORD.matcher(line).find() && !YEAR.matcher(line).find()) continue;
            Matcher m = YEAR.matcher(line);
            while (m.find()) {
                int y = Integer.parseInt(m.group(1));
                if (y <= ceiling && (best == null || y > best)) best = y;
            }
        }
        return best;
    }
}
