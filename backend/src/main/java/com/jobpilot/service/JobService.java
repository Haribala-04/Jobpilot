package com.jobpilot.service;

import com.jobpilot.dto.CommonDtos.PageDto;
import com.jobpilot.dto.JobDtos.*;
import com.jobpilot.entity.Application;
import com.jobpilot.entity.Company;
import com.jobpilot.entity.Job;
import com.jobpilot.enums.Eligibility;
import com.jobpilot.enums.JobStatus;
import com.jobpilot.exception.ApiException;
import com.jobpilot.matching.CandidateSnapshot;
import com.jobpilot.repository.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class JobService {
    private static final int MAX_PAGE_SIZE = 50;

    private final JobRepository jobs;
    private final CompanyRepository companies;
    private final SavedJobRepository saved;
    private final ApplicationRepository applications;
    private final CompanyWatchRepository watches;
    private final MatchService matchService;
    private final JobMapper mapper;

    public JobService(JobRepository jobs, CompanyRepository companies, SavedJobRepository saved,
                      ApplicationRepository applications, CompanyWatchRepository watches, MatchService matchService,
                      JobMapper mapper) {
        this.jobs = jobs;
        this.companies = companies;
        this.saved = saved;
        this.applications = applications;
        this.watches = watches;
        this.matchService = matchService;
        this.mapper = mapper;
    }

    public PageDto<JobSummaryDto> search(Long userId, JobSearchParams p) {
        int size = Math.max(1, Math.min(MAX_PAGE_SIZE, p.size()));
        int page = Math.max(0, p.page());
        String sort = p.sort() == null ? "newest" : p.sort();
        var spec = JobSpecifications.from(p);
        Sort dbSort = switch (sort) {
            case "oldest" -> Sort.by(Sort.Direction.ASC, "postedAt").and(Sort.by(Sort.Direction.ASC, "firstSeenAt"));
            case "title" -> Sort.by(Sort.Direction.ASC, "title");
            default -> Sort.by(Sort.Direction.DESC, "postedAt").and(Sort.by(Sort.Direction.DESC, "firstSeenAt"));
        };
        CandidateSnapshot candidate = matchService.snapshotFor(userId);
        boolean inMemory = "match".equals(sort) || (p.minMatch() != null && p.minMatch() > 0);

        if (!inMemory) {
            var result = jobs.findAll(spec, PageRequest.of(page, size, dbSort));
            List<Long> ids = result.getContent().stream().map(Job::getId).toList();
            List<MatchService.ScoredJob> scored = matchService.score(candidate, ids);
            Set<Long> savedIds = ids.isEmpty() ? Set.of() : saved.findJobIdsByUserIdAndJobIdIn(userId, ids);
            List<JobSummaryDto> content = scored.stream()
                    .map(s -> mapper.toSummary(s.job(), s.match(), savedIds.contains(s.job().getId()))).toList();
            return new PageDto<>(content, page, size, result.getTotalElements(), result.getTotalPages());
        }

        // Match percentage depends on the user, so filtering/sorting by it is done in memory over a capped set.
        List<Long> ids = jobs.findAll(spec, dbSort).stream().limit(MatchService.SCAN_LIMIT * 2L).map(Job::getId).toList();
        List<MatchService.ScoredJob> scored = new ArrayList<>(matchService.score(candidate, ids));
        if (p.minMatch() != null) scored.removeIf(s -> s.match().matchPercent() < p.minMatch());
        if ("match".equals(sort)) scored.sort(Comparator.comparingInt((MatchService.ScoredJob s) -> s.match().matchPercent()).reversed());
        int from = Math.min(scored.size(), page * size);
        int to = Math.min(scored.size(), from + size);
        Set<Long> savedIds = saved.findJobIdsByUserId(userId);
        List<JobSummaryDto> content = scored.subList(from, to).stream()
                .map(s -> mapper.toSummary(s.job(), s.match(), savedIds.contains(s.job().getId()))).toList();
        return new PageDto<>(content, page, size, scored.size(), (int) Math.ceil(scored.size() / (double) size));
    }

    public JobDetailDto detail(Long userId, Long jobId) {
        Job j = jobs.findOneWithDetails(jobId).orElseThrow(() -> ApiException.notFound("Job"));
        MatchDto match = matchService.evaluate(matchService.snapshotFor(userId), j);
        boolean isSaved = saved.existsByUserIdAndJobId(userId, jobId);
        Long appId = applications.findByUserIdAndJobId(userId, jobId).map(Application::getId).orElse(null);
        return new JobDetailDto(mapper.toSummary(j, match, isSaved), j.getDescription(), j.getQualificationRequired(),
                j.getGradYearMin(), j.getGradYearMax(), j.getFirstSeenAt(), match, appId);
    }

    public MatchDto match(Long userId, Long jobId) {
        Job j = jobs.findOneWithDetails(jobId).orElseThrow(() -> ApiException.notFound("Job"));
        return matchService.evaluate(matchService.snapshotFor(userId), j);
    }

    public List<JobSummaryDto> recommended(Long userId, int limit) {
        int n = Math.max(1, Math.min(30, limit));
        Set<Long> savedIds = saved.findJobIdsByUserId(userId);
        return matchService.scanActive(userId).stream()
                .filter(s -> s.match().eligibility() != Eligibility.NOT_ELIGIBLE)
                .filter(s -> s.match().matchPercent() > 0)
                .sorted(Comparator.comparingInt((MatchService.ScoredJob s) -> s.match().matchPercent()).reversed())
                .limit(n)
                .map(s -> mapper.toSummary(s.job(), s.match(), savedIds.contains(s.job().getId()))).toList();
    }

    public List<JobDetailDto> compare(Long userId, List<Long> ids) {
        if (ids == null || ids.size() < 2 || ids.size() > 4) throw ApiException.badRequest("Choose between 2 and 4 jobs to compare");
        List<Long> distinct = ids.stream().distinct().toList();
        Map<Long, Job> byId = jobs.findAllWithDetails(distinct).stream().collect(Collectors.toMap(Job::getId, x -> x));
        CandidateSnapshot c = matchService.snapshotFor(userId);
        Set<Long> savedIds = saved.findJobIdsByUserId(userId);
        List<JobDetailDto> out = new ArrayList<>();
        for (Long id : distinct) {
            Job j = byId.get(id);
            if (j == null) throw ApiException.notFound("Job " + id);
            MatchDto m = matchService.evaluate(c, j);
            out.add(new JobDetailDto(mapper.toSummary(j, m, savedIds.contains(id)), j.getDescription(),
                    j.getQualificationRequired(), j.getGradYearMin(), j.getGradYearMax(), j.getFirstSeenAt(), m, null));
        }
        return out;
    }

    public FilterOptionsDto filterOptions() {
        return new FilterOptionsDto(jobs.topLocations(PageRequest.of(0, 50)), jobs.employmentTypes());
    }

    public List<CompanyDto> companies(Long userId) {
        Set<Long> watched = watches.findCompanyIdsByUserId(userId);
        List<CompanyDto> out = new ArrayList<>();
        for (Company c : companies.findByApprovedTrueOrderByNameAsc()) {
            out.add(new CompanyDto(c.getId(), c.getName(), c.getWebsite(), c.getAtsType().name(),
                    jobs.countByCompanyIdAndStatus(c.getId(), JobStatus.ACTIVE), watched.contains(c.getId())));
        }
        return out;
    }
}
