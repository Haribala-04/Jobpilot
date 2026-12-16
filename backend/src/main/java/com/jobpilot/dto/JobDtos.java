package com.jobpilot.dto;

import com.jobpilot.enums.Eligibility;
import com.jobpilot.enums.JobStatus;
import com.jobpilot.enums.VerificationStatus;
import com.jobpilot.enums.WorkMode;

import java.time.Instant;
import java.util.List;

public final class JobDtos {
    private JobDtos() {}

    public record JobSummaryDto(
            Long id, String title, Long companyId, String companyName, String location, WorkMode workMode,
            String employmentType, Integer experienceMinYears, Integer experienceMaxYears,
            List<String> requiredSkills, List<String> preferredSkills, Instant postedAt,
            String sourceName, boolean sourceOfficial, VerificationStatus verificationStatus,
            Instant lastVerifiedAt, String applicationUrl, JobStatus status,
            Long salaryMin, Long salaryMax, String salaryCurrency,
            Integer matchPercent, Eligibility eligibility, boolean saved) {}

    public record FactorDto(String name, int weight, double score, double points) {}

    /** label is one of STRONG, GOOD, FAIR, LOW, NOT_ELIGIBLE. */
    public record MatchDto(int matchPercent, String label, Eligibility eligibility, List<String> eligibilityReasons,
                           List<String> matchedSkills, List<String> missingSkills,
                           List<String> matchedPreferredSkills, List<String> reasons, List<FactorDto> breakdown) {}

    public record JobDetailDto(JobSummaryDto summary, String description, String qualificationRequired,
                               Integer gradYearMin, Integer gradYearMax, Instant firstSeenAt,
                               MatchDto match, Long applicationId) {}

    public record FilterOptionsDto(List<String> locations, List<String> employmentTypes) {}

    public record CompanyDto(Long id, String name, String website, String atsType, long openJobs, boolean watched) {}
}
