package com.jobpilot.dto;

import com.jobpilot.enums.AtsType;
import com.jobpilot.enums.CollectionStatus;
import com.jobpilot.enums.Role;
import com.jobpilot.enums.VerificationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public final class AdminDtos {
    private AdminDtos() {}

    public record AdminUserDto(Long id, String email, String fullName, Role role, boolean enabled, Instant createdAt) {}

    public record UpdateUserRequest(Role role, Boolean enabled) {}

    public record AdminCompanyDto(Long id, String name, String slug, String website, String careersDomain,
                                  AtsType atsType, String atsBoardToken, boolean approved) {}

    public record SaveCompanyRequest(@NotBlank @Size(max = 200) String name, @Size(max = 255) String website,
                                     @Size(max = 255) String careersDomain, @NotNull AtsType atsType,
                                     @Size(max = 150) String atsBoardToken, Boolean approved) {}

    public record ImportCompaniesRequest(@NotBlank @Size(max = 30000) String text, Boolean approved) {}

    /** status is CREATED, SKIPPED (already added) or INVALID. */
    public record ImportLineResult(int line, String input, String status, String message) {}

    public record ImportCompaniesResult(int created, int skipped, int invalid, List<ImportLineResult> lines) {}

    public record SourceDto(Long id, String name, AtsType type, String baseUrl, boolean official, boolean enabled,
                            Instant lastRunAt) {}

    public record UpdateSourceRequest(Boolean enabled) {}

    public record CollectionLogDto(Long id, Long sourceId, String sourceName, Instant startedAt, Instant finishedAt,
                                   CollectionStatus status, int fetchedCount, int insertedCount, int updatedCount,
                                   int duplicateCount, String errorMessage) {}

    public record VerificationLogDto(Long id, Long jobId, String jobTitle, Instant checkedAt,
                                     VerificationStatus resultStatus, Integer httpStatus, String finalUrl,
                                     int redirectCount, String detail) {}

    public record DuplicateGroupDto(String fingerprint, List<JobDtos.JobSummaryDto> jobs) {}

    public record MergeDuplicatesRequest(@NotNull Long keepJobId, @NotNull List<Long> duplicateIds) {}

    public record AdminStatsDto(long totalUsers, long totalCompanies, long totalJobs, long activeJobs, long expiredJobs,
                                long totalApplications, Map<String, Long> applicationsByStatus,
                                Map<String, Long> jobsBySource, Map<String, Long> jobsByVerification,
                                Instant lastCollectionAt) {}
}
