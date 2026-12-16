package com.jobpilot.service;

import com.jobpilot.dto.JobDtos.JobSummaryDto;
import com.jobpilot.dto.JobDtos.MatchDto;
import com.jobpilot.entity.Job;
import com.jobpilot.entity.JobSkill;
import com.jobpilot.enums.RequirementType;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class JobMapper {

    /** The job must have company, source and skills loaded. match may be null. */
    public JobSummaryDto toSummary(Job j, MatchDto match, boolean saved) {
        List<String> required = names(j, RequirementType.REQUIRED);
        List<String> preferred = names(j, RequirementType.PREFERRED);
        return new JobSummaryDto(j.getId(), j.getTitle(), j.getCompany().getId(), j.getCompany().getName(),
                j.getLocation(), j.getWorkMode(), j.getEmploymentType(), j.getExperienceMinYears(),
                j.getExperienceMaxYears(), required, preferred, j.getPostedAt() != null ? j.getPostedAt() : j.getFirstSeenAt(),
                j.getSource().getName(), j.getSource().isOfficial(), j.getVerificationStatus(), j.getLastVerifiedAt(),
                j.getApplicationUrl(), j.getStatus(), j.getSalaryMin(), j.getSalaryMax(), j.getSalaryCurrency(),
                match == null ? null : match.matchPercent(), match == null ? null : match.eligibility(), saved);
    }

    private static List<String> names(Job j, RequirementType type) {
        return j.getSkills().stream().filter(s -> s.getRequirementType() == type)
                .map(s -> s.getSkill().getName()).sorted(Comparator.comparing(String::toLowerCase)).toList();
    }
}
