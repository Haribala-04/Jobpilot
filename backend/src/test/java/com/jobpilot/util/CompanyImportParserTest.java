package com.jobpilot.util;

import com.jobpilot.enums.AtsType;
import com.jobpilot.util.CompanyImportParser.Row;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CompanyImportParserTest {

    @Test
    void parsesSimpleLinesAndDefaultsTheName() {
        List<Row> rows = CompanyImportParser.parse("greenhouse:stripe\nlever:my-company_name");
        assertEquals(2, rows.size());
        assertTrue(rows.get(0).valid());
        assertEquals(AtsType.GREENHOUSE, rows.get(0).atsType());
        assertEquals("stripe", rows.get(0).token());
        assertEquals("Stripe", rows.get(0).name());
        assertNull(rows.get(0).careersDomain());
        assertEquals("My Company Name", rows.get(1).name());
        assertEquals(AtsType.LEVER, rows.get(1).atsType());
    }

    @Test
    void parsesNameAndCareersDomain() {
        Row r = CompanyImportParser.parse("ashby:ramp, Ramp Inc, https://www.ramp.com/careers").get(0);
        assertTrue(r.valid());
        assertEquals(AtsType.ASHBY, r.atsType());
        assertEquals("Ramp Inc", r.name());
        assertEquals("ramp.com", r.careersDomain());
    }

    @Test
    void acceptsPublicBoardUrls() {
        List<Row> rows = CompanyImportParser.parse("""
                https://boards.greenhouse.io/cloudflare
                https://job-boards.greenhouse.io/airbnb/jobs/123
                https://jobs.lever.co/spotify
                https://jobs.ashbyhq.com/notion, Notion
                """);
        assertEquals(4, rows.size());
        rows.forEach(r -> assertTrue(r.valid(), r.error()));
        assertEquals("cloudflare", rows.get(0).token());
        assertEquals("airbnb", rows.get(1).token());
        assertEquals(AtsType.LEVER, rows.get(2).atsType());
        assertEquals("Notion", rows.get(3).name());
    }

    @Test
    void ignoresBlankLinesAndComments() {
        List<Row> rows = CompanyImportParser.parse("\n# my list\n\n  greenhouse:stripe  \r\n");
        assertEquals(1, rows.size());
        assertEquals(4, rows.get(0).lineNumber());
    }

    @Test
    void reportsClearErrorsPerLine() {
        List<Row> rows = CompanyImportParser.parse("""
                stripe
                workday:acme
                greenhouse:bad token!
                https://example.com/acme
                greenhouse:ok, Name, not a domain
                greenhouse:a, b, c.com, extra
                """);
        assertEquals(6, rows.size());
        rows.forEach(r -> assertFalse(r.valid()));
        assertTrue(rows.get(0).error().contains("greenhouse:"));
        assertTrue(rows.get(1).error().contains("workday"));
        assertTrue(rows.get(2).error().contains("token"));
        assertTrue(rows.get(3).error().contains("board URL"));
        assertTrue(rows.get(4).error().contains("careers domain"));
        assertTrue(rows.get(5).error().contains("Too many"));
    }

    @Test
    void rejectsLookAlikeHostsAndTokensWithPathTricks() {
        assertFalse(CompanyImportParser.parse("https://greenhouse.io.evil.com/stripe").get(0).valid());
        assertFalse(CompanyImportParser.parse("https://evil.com/greenhouse.io/stripe").get(0).valid());
        assertFalse(CompanyImportParser.parse("greenhouse:../etc/passwd").get(0).valid());
    }

    @Test
    void nullAndEmptyInputGiveNoRows() {
        assertTrue(CompanyImportParser.parse(null).isEmpty());
        assertTrue(CompanyImportParser.parse("  \n \n").isEmpty());
    }
}
