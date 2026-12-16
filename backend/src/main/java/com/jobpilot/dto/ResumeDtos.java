package com.jobpilot.dto;

import com.jobpilot.enums.ResumeStatus;
import com.jobpilot.enums.SkillCategory;
import com.jobpilot.enums.SkillSource;

import java.time.Instant;
import java.util.List;

public final class ResumeDtos {
    private ResumeDtos() {}

    /** What was extracted from the resume text. Every value comes from the document; nothing is invented. */
    public record ParsedResume(
            String name, String email, String phone,
            List<String> education, Integer graduationYear,
            List<String> skills, List<String> languages, List<String> frameworks, List<String> databases,
            List<String> projects, List<String> certifications, List<String> internships, List<String> experience) {}

    public record ResumeSkillDto(String name, SkillCategory category, SkillSource source, boolean confirmed) {}

    public record ResumeDto(Long id, int versionNo, String originalFilename, long fileSize, ResumeStatus status,
                            boolean active, Instant uploadedAt, ParsedResume parsed, List<ResumeSkillDto> skills) {}

    /** User-corrected data. confirmedSkills replaces the resume's skill list and is merged into the profile. */
    public record ReviewResumeRequest(ParsedResume parsed, List<String> confirmedSkills) {}

    public record ChecklistItem(String label, boolean present) {}

    public record ResumeAnalysisDto(int completenessPercent, List<ChecklistItem> checklist, List<String> strengths,
                                    List<String> missingKeywords, List<String> suggestions,
                                    List<String> detectedSkills, String note) {}
}
