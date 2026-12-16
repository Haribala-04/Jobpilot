package com.jobpilot.parser;

import com.jobpilot.dto.ResumeDtos.ParsedResume;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ResumeTextParserTest {

    private final ResumeTextParser parser = new ResumeTextParser(new SkillExtractor(SkillCatalogData.defaults()));

    private static final String SAMPLE = """
            Test Candidate
            test.candidate@example.com | +91 98765 43210

            EDUCATION
            B.Tech in Computer Science, Example Institute of Technology, 2021 - 2025

            SKILLS
            Java, Spring Boot, MySQL, React, Git

            PROJECTS
            - Task Manager: REST API using Spring Boot and MySQL
            - Portfolio site with React and Tailwind CSS

            INTERNSHIPS
            Backend Intern, Example Labs (Jun 2024 - Aug 2024)

            CERTIFICATIONS
            Introduction to Databases (course)
            """;

    @Test
    void extractsContactDetails() {
        ParsedResume r = parser.parse(SAMPLE);
        assertEquals("Test Candidate", r.name());
        assertEquals("test.candidate@example.com", r.email());
        assertNotNull(r.phone());
    }

    @Test
    void extractsGraduationYearAndSections() {
        ParsedResume r = parser.parse(SAMPLE);
        assertEquals(2025, r.graduationYear());
        assertEquals(1, r.education().size());
        assertEquals(2, r.projects().size());
        assertEquals(1, r.internships().size());
        assertEquals(1, r.certifications().size());
    }

    @Test
    void classifiesSkillsByCategory() {
        ParsedResume r = parser.parse(SAMPLE);
        assertTrue(r.skills().contains("Java"));
        assertTrue(r.languages().contains("Java"));
        assertTrue(r.frameworks().contains("Spring Boot"));
        assertTrue(r.frameworks().contains("React"));
        assertTrue(r.databases().contains("MySQL"));
    }

    @Test
    void emptyResumeYieldsEmptyFieldsNotInventedOnes() {
        ParsedResume r = parser.parse("");
        assertNull(r.name());
        assertNull(r.email());
        assertNull(r.graduationYear());
        assertTrue(r.skills().isEmpty());
        assertTrue(r.experience().isEmpty());
    }
}
