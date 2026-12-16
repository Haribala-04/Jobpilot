package com.jobpilot.dto;

import com.jobpilot.enums.ApplicationStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.time.LocalDate;

public final class ApplicationDtos {
    private ApplicationDtos() {}

    public record ApplicationDto(Long id, Long jobId, String jobTitle, String companyName, String applicationUrl,
                                 ApplicationStatus status, LocalDate appliedOn, String notes,
                                 Instant interviewAt, Instant reminderAt, Instant updatedAt) {}

    public record CreateApplicationRequest(@NotNull Long jobId, ApplicationStatus status, LocalDate appliedOn,
                                           @Size(max = 4000) String notes, Instant interviewAt, Instant reminderAt) {}

    public record UpdateApplicationRequest(ApplicationStatus status, LocalDate appliedOn,
                                           @Size(max = 4000) String notes, Instant interviewAt, Instant reminderAt) {}

    public record ApplicationHistoryDto(Long id, ApplicationStatus fromStatus, ApplicationStatus toStatus,
                                        String note, Instant changedAt) {}
}
