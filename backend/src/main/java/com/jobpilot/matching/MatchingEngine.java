package com.jobpilot.matching;

import com.jobpilot.dto.JobDtos.FactorDto;
import com.jobpilot.dto.JobDtos.MatchDto;
import com.jobpilot.enums.Eligibility;
import com.jobpilot.enums.ExperienceLevel;
import com.jobpilot.enums.WorkMode;

import java.util.*;

/**
 * Explainable, rule-based job matching. No ML / LLM is involved in the score.
 * <p>
 * 1. Every factor yields a score in [0,1], or "unknown" when the posting (or profile) does not provide the data.
 *    Unknown factors are left out and the remaining weights are re-normalised, so missing data is neutral, not a penalty.
 * 2. Eligibility gates (graduation batch, experience gap, mandatory qualification) are checked separately.
 *    A failed gate caps the percentage and the job can never be labelled a strong match.
 */
public class MatchingEngine {

    private static final Set<String> STOP = Set.of("a", "an", "the", "and", "or", "of", "for", "in", "at", "to", "with", "ii", "iii", "i");

    private final MatchProperties props;

    public MatchingEngine(MatchProperties props) {
        this.props = props;
    }

    public MatchDto evaluate(CandidateSnapshot c, JobSnapshot j) {
        MatchProperties.Weights w = props.getWeights();
        List<FactorDto> factors = new ArrayList<>();
        List<String> reasons = new ArrayList<>();
        List<String> eligibilityReasons = new ArrayList<>();
        boolean notEligible = false;
        boolean partial = false;

        Set<String> have = lower(c.skills());
        List<String> required = sorted(j.requiredSkills());
        List<String> preferred = sorted(j.preferredSkills());
        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (String s : required) (have.contains(s.toLowerCase(Locale.ROOT)) ? matched : missing).add(s);
        List<String> matchedPreferred = new ArrayList<>();
        for (String s : preferred) if (have.contains(s.toLowerCase(Locale.ROOT))) matchedPreferred.add(s);

        // ---- weighted factors ----
        Double requiredScore = required.isEmpty() ? null : (double) matched.size() / required.size();
        factors.add(factor("Required skills", w.getRequiredSkills(), requiredScore));
        if (!required.isEmpty()) {
            reasons.add("Matches " + matched.size() + " of " + required.size() + " required skills");
        }

        Double preferredScore = preferred.isEmpty() ? null : (double) matchedPreferred.size() / preferred.size();
        factors.add(factor("Preferred skills", w.getPreferredSkills(), preferredScore));
        if (!matchedPreferred.isEmpty()) {
            reasons.add("Also has " + matchedPreferred.size() + " of " + preferred.size() + " preferred skills");
        }

        Double roleScore = roleRelevance(c.preferredRoles(), j.title());
        factors.add(factor("Role relevance", w.getRoleRelevance(), roleScore));
        if (roleScore != null && roleScore >= 0.99) reasons.add("Title matches a role you are looking for");

        Double expScore = experienceScore(c.experienceLevel(), j.experienceMinYears(), j.experienceMaxYears());
        factors.add(factor("Experience", w.getExperience(), expScore));
        if (expScore != null && expScore >= 0.99) reasons.add("Experience requirement fits your level");

        int candRank = degreeRank(c.qualification());
        int jobRank = degreeRank(j.qualificationRequired());
        Double eduScore = jobRank < 0 ? null : (candRank < 0 ? 0.5 : (candRank >= jobRank ? 1.0 : 0.0));
        factors.add(factor("Education", w.getEducation(), eduScore));

        Double locScore = locationScore(c, j);
        factors.add(factor("Location", w.getLocation(), locScore));
        if (locScore != null && locScore >= 0.99) {
            reasons.add(j.workMode() == WorkMode.REMOTE ? "Remote role" : "Location matches your preferences");
        }

        Double modeScore = workModeScore(c.preferredWorkMode(), j.workMode());
        factors.add(factor("Work mode", w.getWorkMode(), modeScore));
        if (modeScore != null && modeScore >= 0.99 && j.workMode() != null && c.preferredWorkMode() != WorkMode.ANY) {
            reasons.add("Work mode (" + j.workMode().name().toLowerCase(Locale.ROOT) + ") matches your preference");
        }

        Double salaryScore = salaryScore(c, j);
        factors.add(factor("Salary", w.getSalary(), salaryScore));
        if (salaryScore != null && salaryScore >= 0.99) reasons.add("Published salary meets your expectation");

        // ---- eligibility gates ----
        if (j.gradYearMin() != null || j.gradYearMax() != null) {
            int lo = j.gradYearMin() != null ? j.gradYearMin() : j.gradYearMax();
            int hi = j.gradYearMax() != null ? j.gradYearMax() : j.gradYearMin();
            String batch = lo == hi ? String.valueOf(lo) : lo + "-" + hi;
            if (c.graduationYear() == null) {
                partial = true;
                eligibilityReasons.add("Posting targets the " + batch + " batch; add your graduation year to your profile to check");
            } else if (c.graduationYear() < lo || c.graduationYear() > hi) {
                notEligible = true;
                eligibilityReasons.add("Posting targets the " + batch + " batch; you graduate in " + c.graduationYear());
            } else {
                reasons.add("Your graduation year (" + c.graduationYear() + ") is within the targeted batch");
            }
        }
        if (j.experienceMinYears() != null && c.experienceLevel() != null) {
            int gap = j.experienceMinYears() - years(c.experienceLevel());
            if (gap >= 2) {
                notEligible = true;
                eligibilityReasons.add("Requires " + j.experienceMinYears() + "+ years of experience; your level is "
                        + c.experienceLevel().name().toLowerCase(Locale.ROOT));
            } else if (gap == 1) {
                partial = true;
                eligibilityReasons.add("Requires " + j.experienceMinYears() + "+ years of experience, slightly above your level");
            }
        }
        if (jobRank >= 0 && candRank >= 0 && candRank < jobRank) {
            notEligible = true;
            eligibilityReasons.add("Requires: " + j.qualificationRequired());
        }
        if (!required.isEmpty() && matched.isEmpty()) {
            partial = true;
            eligibilityReasons.add("None of the required skills were found on your profile");
        }

        // ---- combine ----
        double earned = 0, applicable = 0;
        List<FactorDto> out = new ArrayList<>();
        for (FactorDto f : factors) {
            boolean known = f.score() >= 0;
            if (known && f.weight() > 0) {
                earned += f.points();
                applicable += f.weight();
            }
            out.add(f);
        }
        int percent = applicable == 0 ? 0 : (int) Math.round(earned / applicable * 100.0);
        percent = Math.max(0, Math.min(100, percent));

        Eligibility eligibility = notEligible ? Eligibility.NOT_ELIGIBLE : (partial ? Eligibility.PARTIAL : Eligibility.ELIGIBLE);
        if (notEligible) percent = Math.min(percent, props.getNotEligibleCap());

        String label;
        if (notEligible) label = "NOT_ELIGIBLE";
        else if (percent >= props.getStrongThreshold() && !partial) label = "STRONG";
        else if (percent >= props.getGoodThreshold()) label = "GOOD";
        else if (percent >= 35) label = "FAIR";
        else label = "LOW";
        if (!notEligible && partial && "STRONG".equals(label)) label = "GOOD";

        if (eligibility == Eligibility.ELIGIBLE && eligibilityReasons.isEmpty()) {
            eligibilityReasons.add("No mandatory requirement on this posting conflicts with your profile");
        }
        if (reasons.isEmpty()) reasons.add("Limited data on this posting - score is based on what it states");

        return new MatchDto(percent, label, eligibility, eligibilityReasons, matched, missing, matchedPreferred, reasons, out);
    }

    // ---- factor helpers ----

    /** score < 0 marks "unknown" and is excluded from the weighted total. */
    private static FactorDto factor(String name, int weight, Double score) {
        if (score == null) return new FactorDto(name, weight, -1, 0);
        double s = Math.max(0, Math.min(1, score));
        return new FactorDto(name, weight, round2(s), round2(s * weight));
    }

    private static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    static Double roleRelevance(Set<String> preferredRoles, String title) {
        if (preferredRoles == null || preferredRoles.isEmpty() || title == null || title.isBlank()) return null;
        Set<String> titleTokens = tokens(title);
        String titleNorm = String.join(" ", titleTokens);
        double best = 0;
        for (String role : preferredRoles) {
            Set<String> roleTokens = tokens(role);
            if (roleTokens.isEmpty()) continue;
            if (titleNorm.contains(String.join(" ", roleTokens))) return 1.0;
            int hit = 0;
            for (String t : roleTokens) if (titleTokens.contains(t)) hit++;
            best = Math.max(best, (double) hit / roleTokens.size());
        }
        return best;
    }

    static Double experienceScore(ExperienceLevel level, Integer min, Integer max) {
        if (level == null || min == null) return null;
        int y = years(level);
        if (y >= min) {
            if (max != null && y > max + 3) return 0.7;
            return 1.0;
        }
        double shortfall = (double) (min - y) / Math.max(min, 1);
        return Math.max(0, 1 - shortfall);
    }

    static int years(ExperienceLevel level) {
        return switch (level) {
            case FRESHER -> 0;
            case JUNIOR -> 2;
            case MID -> 5;
            case SENIOR -> 8;
        };
    }

    /** -1 unknown, 0 diploma, 1 bachelor, 2 master, 3 doctorate. */
    static int degreeRank(String text) {
        if (text == null || text.isBlank()) return -1;
        String t = text.toLowerCase(Locale.ROOT);
        if (t.contains("phd") || t.contains("ph.d") || t.contains("doctor")) return 3;
        if (t.contains("master") || t.matches(".*\\b(m\\.?tech|mca|m\\.?sc|mba|m\\.?e)\\b.*")) return 2;
        if (t.contains("bachelor") || t.matches(".*\\b(b\\.?tech|b\\.?e|bca|b\\.?sc|b\\.?com|b\\.?a)\\b.*")) return 1;
        if (t.contains("diploma")) return 0;
        return -1;
    }

    static Double locationScore(CandidateSnapshot c, JobSnapshot j) {
        if (j.workMode() == WorkMode.REMOTE) return 1.0;
        if (j.location() == null || j.location().isBlank()) return null;
        List<String> wanted = new ArrayList<>();
        if (c.preferredLocations() != null) wanted.addAll(c.preferredLocations());
        if (wanted.isEmpty() && c.currentLocation() != null && !c.currentLocation().isBlank()) wanted.add(c.currentLocation());
        if (wanted.isEmpty()) return null;
        String loc = j.location().toLowerCase(Locale.ROOT);
        for (String w : wanted) {
            String x = w.toLowerCase(Locale.ROOT).trim();
            if (x.isEmpty()) continue;
            String first = x.split(",")[0].trim();
            if (loc.contains(x) || x.contains(loc) || (!first.isEmpty() && loc.contains(first))) return 1.0;
        }
        return 0.0;
    }

    static Double workModeScore(WorkMode preferred, WorkMode job) {
        if (preferred == null || job == null) return null;
        if (preferred == WorkMode.ANY || preferred == job) return 1.0;
        if ((preferred == WorkMode.HYBRID && job != WorkMode.HYBRID) || job == WorkMode.HYBRID) return 0.5;
        return 0.0;
    }

    static Double salaryScore(CandidateSnapshot c, JobSnapshot j) {
        Long jobTop = j.salaryMax() != null ? j.salaryMax() : j.salaryMin();
        Long wanted = c.expectedSalaryMin();
        if (jobTop == null || wanted == null || wanted <= 0) return null;
        if (c.salaryCurrency() != null && j.salaryCurrency() != null
                && !c.salaryCurrency().equalsIgnoreCase(j.salaryCurrency())) return null;
        if (jobTop >= wanted) return 1.0;
        return Math.max(0, (double) jobTop / wanted);
    }

    private static Set<String> lower(Set<String> in) {
        Set<String> out = new HashSet<>();
        if (in != null) for (String s : in) out.add(s.toLowerCase(Locale.ROOT));
        return out;
    }

    private static List<String> sorted(Set<String> in) {
        List<String> l = new ArrayList<>(in == null ? Set.of() : in);
        Collections.sort(l, String.CASE_INSENSITIVE_ORDER);
        return l;
    }

    private static Set<String> tokens(String s) {
        Set<String> out = new LinkedHashSet<>();
        for (String t : s.toLowerCase(Locale.ROOT).split("[^a-z0-9+#.]+")) {
            if (t.isBlank() || STOP.contains(t)) continue;
            out.add(t.length() > 3 && t.endsWith("s") ? t.substring(0, t.length() - 1) : t);
        }
        return out;
    }
}
