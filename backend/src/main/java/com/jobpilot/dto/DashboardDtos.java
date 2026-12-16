package com.jobpilot.dto;

import java.util.List;
import java.util.Map;

public final class DashboardDtos {
    private DashboardDtos() {}

    public record SkillCountDto(String skill, long count) {}

    public record DashboardSummaryDto(
            long totalJobs, long matchingJobs, long newToday, long savedJobs, long appliedJobs,
            List<JobDtos.JobSummaryDto> recommended, List<JobDtos.JobSummaryDto> recent,
            List<JobDtos.JobSummaryDto> highMatch, Map<String, Long> applicationProgress,
            List<SkillCountDto> topMissingSkills, boolean profileComplete, boolean hasResume) {}

    public record LearningTopicDto(String skill, List<String> topics) {}

    public record RoadmapStepDto(int step, String title, String description) {}

    /** jobId/jobTitle are null for the overall analysis across top matching jobs. */
    public record SkillGapDto(Long jobId, String jobTitle, List<String> haveSkills, List<String> missingSkills,
                              List<String> skillsToImprove, List<LearningTopicDto> learningTopics,
                              List<RoadmapStepDto> roadmap, String basis) {}
}
