package com.jobpilot.service;

import com.jobpilot.dto.JobDtos.JobSummaryDto;
import com.jobpilot.entity.Job;
import com.jobpilot.entity.SavedJob;
import com.jobpilot.exception.ApiException;
import com.jobpilot.repository.JobRepository;
import com.jobpilot.repository.SavedJobRepository;
import com.jobpilot.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SavedJobService {
    private final SavedJobRepository saved;
    private final JobRepository jobs;
    private final UserRepository users;
    private final MatchService matchService;
    private final JobMapper mapper;

    public SavedJobService(SavedJobRepository saved, JobRepository jobs, UserRepository users, MatchService matchService,
                           JobMapper mapper) {
        this.saved = saved;
        this.jobs = jobs;
        this.users = users;
        this.matchService = matchService;
        this.mapper = mapper;
    }

    @Transactional
    public void save(Long userId, Long jobId) {
        if (!jobs.existsById(jobId)) throw ApiException.notFound("Job");
        if (saved.existsByUserIdAndJobId(userId, jobId)) return;
        SavedJob s = new SavedJob();
        s.setUser(users.getReferenceById(userId));
        s.setJob(jobs.getReferenceById(jobId));
        saved.save(s);
    }

    @Transactional
    public void unsave(Long userId, Long jobId) {
        saved.deleteByUserIdAndJobId(userId, jobId);
    }

    @Transactional(readOnly = true)
    public List<JobSummaryDto> list(Long userId) {
        List<Long> ids = saved.findByUserIdOrderByCreatedAtDesc(userId).stream().map(s -> s.getJob().getId()).toList();
        if (ids.isEmpty()) return List.of();
        var candidate = matchService.snapshotFor(userId);
        Map<Long, Job> byId = jobs.findAllWithDetails(ids).stream().collect(Collectors.toMap(Job::getId, j -> j));
        return ids.stream().map(byId::get).filter(j -> j != null)
                .map(j -> mapper.toSummary(j, matchService.evaluate(candidate, j), true)).toList();
    }
}
