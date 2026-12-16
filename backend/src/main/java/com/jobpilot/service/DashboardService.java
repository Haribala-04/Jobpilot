package com.jobpilot.service;

import com.jobpilot.dto.DashboardDtos.DashboardSummaryDto;
import com.jobpilot.dto.DashboardDtos.SkillCountDto;
import com.jobpilot.dto.JobDtos.JobSummaryDto;
import com.jobpilot.entity.CandidateProfile;
import com.jobpilot.enums.ApplicationStatus;
import com.jobpilot.enums.Eligibility;
import com.jobpilot.enums.JobStatus;
import com.jobpilot.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class DashboardService {
    private final JobRepository jobs;
    private final SavedJobRepository saved;
    private final ApplicationRepository applications;
    private final ResumeRepository resumes;
    private final CandidateProfileRepository profiles;
    private final MatchService matchService;
    private final JobMapper mapper;
    private final NotificationService notificationService;

    public DashboardService(JobRepository jobs, SavedJobRepository saved, ApplicationRepository applications,
                            ResumeRepository resumes, CandidateProfileRepository profiles, MatchService matchService,
                            JobMapper mapper, NotificationService notificationService) {
        this.jobs = jobs;
        this.saved = saved;
        this.applications = applications;
        this.resumes = resumes;
        this.profiles = profiles;
        this.matchService = matchService;
        this.mapper = mapper;
        this.notificationService = notificationService;
    }

    public DashboardSummaryDto summary(Long userId) {
        long total = jobs.countByStatus(JobStatus.ACTIVE);
        long newToday = jobs.countByStatusAndFirstSeenAtAfter(JobStatus.ACTIVE,
                LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant());

        List<MatchService.ScoredJob> scored = matchService.scanActive(userId); // newest first
        Set<Long> savedIds = saved.findJobIdsByUserId(userId);
        int threshold = notificationService.highMatchThreshold(userId);

        List<MatchService.ScoredJob> eligible = scored.stream()
                .filter(s -> s.match().eligibility() != Eligibility.NOT_ELIGIBLE).toList();
        long matching = eligible.stream().filter(s -> s.match().matchPercent() >= 55).count();

        Comparator<MatchService.ScoredJob> byMatch = Comparator.comparingInt((MatchService.ScoredJob s) -> s.match().matchPercent()).reversed();
        List<JobSummaryDto> recommended = eligible.stream().filter(s -> s.match().matchPercent() > 0).sorted(byMatch).limit(6)
                .map(s -> map(s, savedIds)).toList();
        List<JobSummaryDto> recent = scored.stream().limit(6).map(s -> map(s, savedIds)).toList();
        List<JobSummaryDto> high = eligible.stream().filter(s -> s.match().matchPercent() >= threshold).sorted(byMatch).limit(6)
                .map(s -> map(s, savedIds)).toList();

        Map<String, Long> progress = new LinkedHashMap<>();
        for (ApplicationStatus st : ApplicationStatus.values()) progress.put(st.name(), 0L);
        for (Object[] row : applications.countByStatusForUser(userId)) progress.put(((ApplicationStatus) row[0]).name(), (Long) row[1]);
        long applied = progress.get("APPLIED") + progress.get("ASSESSMENT") + progress.get("INTERVIEW")
                + progress.get("SELECTED") + progress.get("REJECTED");

        Map<String, Long> missing = new HashMap<>();
        eligible.stream().sorted(byMatch).limit(30).forEach(s -> s.match().missingSkills().forEach(k -> missing.merge(k, 1L, Long::sum)));
        List<SkillCountDto> topMissing = missing.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()))
                .limit(8).map(e -> new SkillCountDto(e.getKey(), e.getValue())).toList();

        CandidateProfile p = profiles.findWithDetailsByUserId(userId).orElse(null);
        boolean complete = p != null && p.getFullName() != null && !p.getSkills().isEmpty() && p.getGraduationYear() != null
                && p.getExperienceLevel() != null && !p.getPreferredRoles().isEmpty();

        return new DashboardSummaryDto(total, matching, newToday, saved.countByUserId(userId), applied, recommended, recent,
                high, progress, topMissing, complete, resumes.existsByUserId(userId));
    }

    private JobSummaryDto map(MatchService.ScoredJob s, Set<Long> savedIds) {
        return mapper.toSummary(s.job(), s.match(), savedIds.contains(s.job().getId()));
    }
}
