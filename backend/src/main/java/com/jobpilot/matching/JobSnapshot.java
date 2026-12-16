package com.jobpilot.matching;

import com.jobpilot.enums.WorkMode;

import java.util.Set;

/** The job facts the matching engine needs. Null means "the posting does not say". */
public record JobSnapshot(
        String title, Set<String> requiredSkills, Set<String> preferredSkills,
        Integer experienceMinYears, Integer experienceMaxYears, String qualificationRequired,
        Integer gradYearMin, Integer gradYearMax, String location, WorkMode workMode,
        Long salaryMin, Long salaryMax, String salaryCurrency) {}
