package com.jobpilot.dto;

import com.jobpilot.enums.ExperienceLevel;
import com.jobpilot.enums.WorkMode;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.List;

public final class ProfileDtos {
    private ProfileDtos() {}

    /** Used for both GET (response) and PUT (request). The email is read-only and ignored on update. */
    public record ProfileDto(
            @NotBlank @Size(max = 150) String fullName,
            String email,
            @Size(max = 30) String phone,
            @Size(max = 150) String currentLocation,
            @Size(max = 150) String qualification,
            @Size(max = 200) String collegeName,
            @Min(1990) @Max(2100) Integer graduationYear,
            ExperienceLevel experienceLevel,
            List<@Size(max = 60) String> skills,
            List<@Size(max = 100) String> preferredRoles,
            List<@Size(max = 100) String> preferredLocations,
            WorkMode preferredWorkMode,
            @Min(0) Long expectedSalaryMin,
            @Min(0) Long expectedSalaryMax,
            @Size(max = 8) String salaryCurrency,
            @Size(max = 255) String githubUrl,
            @Size(max = 255) String linkedinUrl) {}
}
