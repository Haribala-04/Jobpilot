package com.jobpilot.parser;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SkillExtractorTest {

    private final SkillExtractor extractor = new SkillExtractor(SkillCatalogData.defaults());

    @Test
    void javaIsNotDetectedInsideJavaScript() {
        List<String> found = extractor.extract("Experienced with JavaScript and React.");
        assertTrue(found.contains("JavaScript"));
        assertTrue(found.contains("React"));
        assertFalse(found.contains("Java"));
    }

    @Test
    void aliasesMapToCanonicalNames() {
        List<String> found = extractor.extract("Built apps with reactjs, nodejs and Postgres on k8s using golang");
        assertTrue(found.contains("React"));
        assertTrue(found.contains("Node.js"));
        assertTrue(found.contains("PostgreSQL"));
        assertTrue(found.contains("Kubernetes"));
        assertTrue(found.contains("Go"));
    }

    @Test
    void specialCharacterSkills() {
        List<String> found = extractor.extract("Languages: C++, C#, .NET and CI/CD pipelines");
        assertTrue(found.contains("C++"));
        assertTrue(found.contains("C#"));
        assertTrue(found.contains(".NET"));
        assertTrue(found.contains("CI/CD"));
    }

    @Test
    void ambiguousWordsAreNotInvented() {
        List<String> found = extractor.extract("Let's go to Option C and read about R&D. We go far.");
        assertFalse(found.contains("Go"));
        assertFalse(found.contains("C"));
        assertFalse(found.contains("R"));
    }

    @Test
    void emptyTextGivesNothing() {
        assertTrue(extractor.extract("").isEmpty());
        assertTrue(extractor.extract(null).isEmpty());
    }

    @Test
    void doesNotInventSkillsThatAreNotInTheText() {
        List<String> found = extractor.extract("I like gardening and cooking.");
        assertTrue(found.isEmpty());
    }
}
