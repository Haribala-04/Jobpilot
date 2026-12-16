package com.jobpilot.ai;

import com.jobpilot.dto.ApplicationDtos.ApplicationDto;
import com.jobpilot.dto.CommonDtos.PageDto;
import com.jobpilot.dto.DashboardDtos.SkillGapDto;
import com.jobpilot.dto.JobDtos.JobSummaryDto;
import com.jobpilot.dto.JobDtos.MatchDto;
import com.jobpilot.dto.ResumeDtos.ResumeAnalysisDto;

import java.util.List;

/**
 * The only data an AI assistant may use. Every method reads real application data for ONE user, so the assistant
 * can never invent jobs, companies or application links.
 */
public interface CareerTools {
    PageDto<JobSummaryDto> searchMatchingJobs(Long userId, String query, int limit);

    ResumeAnalysisDto analyzeResume(Long userId);

    MatchDto compareJobWithResume(Long userId, Long jobId);

    SkillGapDto getSkillGaps(Long userId, Long jobId);

    List<JobSummaryDto> getSavedJobs(Long userId);

    List<ApplicationDto> getApplicationStatus(Long userId);

    PageDto<JobSummaryDto> getCompanyOpenings(Long userId, String companyName, int limit);

    /** Needs a configured AiProvider; intentionally unsupported until that integration exists. */
    List<String> generateInterviewQuestions(Long userId, Long jobId);
}
