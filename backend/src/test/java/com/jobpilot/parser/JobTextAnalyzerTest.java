package com.jobpilot.parser;

import com.jobpilot.enums.RequirementType;
import com.jobpilot.enums.WorkMode;
import com.jobpilot.util.HtmlText;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class JobTextAnalyzerTest {

    private final JobTextAnalyzer a = new JobTextAnalyzer();
    private final SkillExtractor extractor = new SkillExtractor(SkillCatalogData.defaults());

    @Test
    void splitsRequiredAndPreferredSkills() {
        String text = "Requirements\nStrong Java and Spring Boot.\n\nNice to have\nKubernetes and AWS.";
        Map<String, RequirementType> m = a.classifySkills(text, extractor);
        assertEquals(RequirementType.REQUIRED, m.get("Java"));
        assertEquals(RequirementType.PREFERRED, m.get("Kubernetes"));
        assertEquals(RequirementType.PREFERRED, m.get("AWS"));
    }

    @Test
    void parsesExperienceRanges() {
        assertEquals(3, a.experienceYears("We need 3-5 years of experience with Java").min());
        assertEquals(5, a.experienceYears("We need 3-5 years of experience with Java").max());
        assertEquals(5, a.experienceYears("5+ years of professional experience").min());
        assertEquals(0, a.experienceYears("Freshers welcome").min());
        assertNull(a.experienceYears("Great culture").min());
    }

    @Test
    void parsesGraduationBatch() {
        assertEquals(2025, a.graduationYears("Open to 2025 and 2026 graduates").min());
        assertEquals(2026, a.graduationYears("Open to 2025 and 2026 graduates").max());
        assertEquals(2024, a.graduationYears("2024 batch only").min());
        assertNull(a.graduationYears("any graduate").min());
    }

    @Test
    void detectsWorkMode() {
        assertEquals(WorkMode.REMOTE, a.workMode("Remote - India", ""));
        assertEquals(WorkMode.HYBRID, a.workMode("Bengaluru", "This is a hybrid role"));
        assertNull(a.workMode("Bengaluru", "Nothing stated"));
    }

    @Test
    void salaryOnlyWhenPublished() {
        assertEquals(120000L, a.salary("Pay range $120,000 - $150,000 per year").min());
        assertEquals("USD", a.salary("Pay range $120,000 - $150,000 per year").currency());
        assertNull(a.salary("Competitive salary").min());
    }

    @Test
    void htmlIsConvertedToText() {
        String text = HtmlText.strip("&lt;p&gt;Hello &amp;amp; welcome&lt;/p&gt;&lt;ul&gt;&lt;li&gt;Java&lt;/li&gt;&lt;/ul&gt;");
        assertTrue(text.contains("Hello & welcome"));
        assertTrue(text.contains("Java"));
        assertFalse(text.contains("<"));
    }
}
