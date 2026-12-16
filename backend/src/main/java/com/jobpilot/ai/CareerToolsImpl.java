package com.jobpilot.ai;

import com.jobpilot.dto.ApplicationDtos.ApplicationDto;
import com.jobpilot.dto.CommonDtos.PageDto;
import com.jobpilot.dto.DashboardDtos.SkillGapDto;
import com.jobpilot.dto.JobDtos.JobSummaryDto;
import com.jobpilot.dto.JobDtos.MatchDto;
import com.jobpilot.dto.ResumeDtos.ResumeAnalysisDto;
import com.jobpilot.exception.ApiException;
import com.jobpilot.repository.ResumeRepository;
import com.jobpilot.service.*;
import org.springframework.stereotype.Service;

import java.util.List;

/** Facade over existing services - the single, permission-checked data surface for a future AI assistant. */
@Service
public class CareerToolsImpl implements CareerTools {
    private final JobService jobs;
    private final ResumeService resumes;
    private final ResumeRepository resumeRepository;
    private final SkillGapService skillGap;
    private final SavedJobService saved;
    private final ApplicationService applications;

    public CareerToolsImpl(JobService jobs, ResumeService resumes, ResumeRepository resumeRepository,
                           SkillGapService skillGap, SavedJobService saved, ApplicationService applications) {
        this.jobs = jobs;
        this.resumes = resumes;
        this.resumeRepository = resumeRepository;
        this.skillGap = skillGap;
        this.saved = saved;
        this.applications = applications;
    }

    @Override
    public PageDto<JobSummaryDto> searchMatchingJobs(Long userId, String query, int limit) {
        return jobs.search(userId, new JobSearchParams(query, null, List.of(), null, null, null, null, null, null, null,
                null, null, null, "match", 0, limit));
    }

    @Override
    public ResumeAnalysisDto analyzeResume(Long userId) {
        var active = resumeRepository.findFirstByUserIdAndActiveTrue(userId).orElseThrow(() -> ApiException.notFound("Resume"));
        return resumes.analyze(userId, active.getId());
    }

    @Override
    public MatchDto compareJobWithResume(Long userId, Long jobId) {
        return jobs.match(userId, jobId);
    }

    @Override
    public SkillGapDto getSkillGaps(Long userId, Long jobId) {
        return jobId == null ? skillGap.overall(userId) : skillGap.forJob(userId, jobId);
    }

    @Override
    public List<JobSummaryDto> getSavedJobs(Long userId) {
        return saved.list(userId);
    }

    @Override
    public List<ApplicationDto> getApplicationStatus(Long userId) {
        return applications.list(userId, null);
    }

    @Override
    public PageDto<JobSummaryDto> getCompanyOpenings(Long userId, String companyName, int limit) {
        return jobs.search(userId, new JobSearchParams(null, companyName, List.of(), null, null, null, null, null, null, null,
                null, null, null, "newest", 0, limit));
    }

    @Override
    public List<String> generateInterviewQuestions(Long userId, Long jobId) {
        throw new UnsupportedOperationException("Interview preparation needs an AI provider, which is not part of this release");
    }
}
