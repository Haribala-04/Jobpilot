package com.jobpilot.matching;

import com.jobpilot.enums.ExperienceLevel;
import com.jobpilot.enums.WorkMode;

import java.util.Set;

/** The candidate facts the matching engine needs. Skills are canonical names (case-insensitive compare). */
public record CandidateSnapshot(
        Set<String> skills, Integer graduationYear, ExperienceLevel experienceLevel, String qualification,
        Set<String> preferredRoles, Set<String> preferredLocations, String currentLocation,
        WorkMode preferredWorkMode, Long expectedSalaryMin, Long expectedSalaryMax, String salaryCurrency) {

    public static CandidateSnapshot empty() {
        return new CandidateSnapshot(Set.of(), null, null, null, Set.of(), Set.of(), null, null, null, null, null);
    }
}
