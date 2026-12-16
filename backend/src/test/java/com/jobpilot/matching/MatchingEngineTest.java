package com.jobpilot.matching;

import com.jobpilot.dto.JobDtos.MatchDto;
import com.jobpilot.enums.Eligibility;
import com.jobpilot.enums.ExperienceLevel;
import com.jobpilot.enums.WorkMode;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class MatchingEngineTest {

    private final MatchingEngine engine = new MatchingEngine(new MatchProperties());

    private CandidateSnapshot candidate(Set<String> skills, Integer gradYear, ExperienceLevel level) {
        return new CandidateSnapshot(skills, gradYear, level, "B.Tech Computer Science", Set.of("Backend Developer"),
                Set.of("Chennai"), "Chennai", WorkMode.ANY, null, null, null);
    }

    private JobSnapshot job(Set<String> required, Set<String> preferred, Integer minExp, Integer gradMin, Integer gradMax) {
        return new JobSnapshot("Backend Developer", required, preferred, minExp, null, null, gradMin, gradMax,
                "Chennai, India", WorkMode.HYBRID, null, null, null);
    }

    @Test
    void fullSkillOverlapIsStrongMatch() {
        MatchDto m = engine.evaluate(candidate(Set.of("Java", "Spring Boot", "MySQL"), 2025, ExperienceLevel.FRESHER),
                job(Set.of("Java", "Spring Boot"), Set.of("MySQL"), 0, null, null));
        assertEquals("STRONG", m.label());
        assertEquals(Eligibility.ELIGIBLE, m.eligibility());
        assertTrue(m.matchPercent() >= 90, "percent was " + m.matchPercent());
        assertTrue(m.missingSkills().isEmpty());
    }

    @Test
    void missingSkillsAreReported() {
        MatchDto m = engine.evaluate(candidate(Set.of("Java"), 2025, ExperienceLevel.FRESHER),
                job(Set.of("Java", "Kubernetes", "Terraform"), Set.of(), 0, null, null));
        assertEquals(Set.of("Kubernetes", "Terraform"), Set.copyOf(m.missingSkills()));
        assertEquals(Set.of("Java"), Set.copyOf(m.matchedSkills()));
    }

    @Test
    void wrongGraduationBatchIsNotEligibleAndNeverStrong() {
        MatchDto m = engine.evaluate(candidate(Set.of("Java", "Spring Boot"), 2022, ExperienceLevel.FRESHER),
                job(Set.of("Java", "Spring Boot"), Set.of(), 0, 2025, 2026));
        assertEquals(Eligibility.NOT_ELIGIBLE, m.eligibility());
        assertEquals("NOT_ELIGIBLE", m.label());
        assertTrue(m.matchPercent() <= 40);
        assertFalse(m.eligibilityReasons().isEmpty());
    }

    @Test
    void largeExperienceGapIsNotEligible() {
        MatchDto m = engine.evaluate(candidate(Set.of("Java"), 2025, ExperienceLevel.FRESHER),
                job(Set.of("Java"), Set.of(), 5, null, null));
        assertEquals(Eligibility.NOT_ELIGIBLE, m.eligibility());
        assertTrue(m.matchPercent() <= 40);
    }

    @Test
    void missingGraduationYearOnProfileIsPartialNotStrong() {
        MatchDto m = engine.evaluate(candidate(Set.of("Java", "Spring Boot"), null, ExperienceLevel.FRESHER),
                job(Set.of("Java", "Spring Boot"), Set.of(), 0, 2025, 2025));
        assertEquals(Eligibility.PARTIAL, m.eligibility());
        assertNotEquals("STRONG", m.label());
    }

    @Test
    void unknownJobDataDoesNotPenalise() {
        JobSnapshot sparse = new JobSnapshot("Backend Developer", Set.of("Java"), Set.of(), null, null, null, null, null,
                null, null, null, null, null);
        MatchDto m = engine.evaluate(candidate(Set.of("Java"), 2025, ExperienceLevel.FRESHER), sparse);
        assertTrue(m.matchPercent() >= 90, "percent was " + m.matchPercent());
    }

    @Test
    void skillComparisonIsCaseInsensitive() {
        MatchDto m = engine.evaluate(candidate(Set.of("java"), 2025, ExperienceLevel.FRESHER),
                job(Set.of("Java"), Set.of(), 0, null, null));
        assertEquals(1, m.matchedSkills().size());
    }

    @Test
    void degreeRanking() {
        assertEquals(1, MatchingEngine.degreeRank("B.Tech in CSE"));
        assertEquals(2, MatchingEngine.degreeRank("Master's degree in Computer Science"));
        assertEquals(-1, MatchingEngine.degreeRank("something else"));
    }

    @Test
    void mastersRequiredButBachelorsHeldIsNotEligible() {
        JobSnapshot j = new JobSnapshot("Data Scientist", Set.of("Python"), Set.of(), null, null,
                "Master's degree in Statistics", null, null, null, null, null, null, null);
        MatchDto m = engine.evaluate(candidate(Set.of("Python"), 2025, ExperienceLevel.FRESHER), j);
        assertEquals(Eligibility.NOT_ELIGIBLE, m.eligibility());
    }
}
