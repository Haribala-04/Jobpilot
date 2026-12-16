package com.jobpilot.service;

import com.jobpilot.dto.JobDtos.MatchDto;
import com.jobpilot.entity.CandidateProfile;
import com.jobpilot.entity.Job;
import com.jobpilot.entity.UserPreference;
import com.jobpilot.enums.Eligibility;
import com.jobpilot.enums.NotificationType;
import com.jobpilot.enums.Role;
import com.jobpilot.matching.CandidateSnapshot;
import com.jobpilot.repository.CandidateProfileRepository;
import com.jobpilot.repository.CompanyWatchRepository;
import com.jobpilot.repository.JobRepository;
import com.jobpilot.repository.UserPreferenceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/** Creates in-app notifications after new jobs are collected (watched companies and high matches). */
@Service
public class JobAlertService {
    private final JobRepository jobs;
    private final CompanyWatchRepository watches;
    private final CandidateProfileRepository profiles;
    private final UserPreferenceRepository preferences;
    private final MatchService matchService;
    private final NotificationService notifications;

    public JobAlertService(JobRepository jobs, CompanyWatchRepository watches, CandidateProfileRepository profiles,
                           UserPreferenceRepository preferences, MatchService matchService, NotificationService notifications) {
        this.jobs = jobs;
        this.watches = watches;
        this.profiles = profiles;
        this.preferences = preferences;
        this.matchService = matchService;
        this.notifications = notifications;
    }

    @Transactional
    public void onNewJobs(List<Long> newJobIds) {
        if (newJobIds.isEmpty()) return;
        List<Job> newJobs = jobs.findAllWithDetails(newJobIds);

        // 1. Company watchlist
        Map<Long, List<Job>> byCompany = newJobs.stream().collect(Collectors.groupingBy(j -> j.getCompany().getId()));
        byCompany.forEach((companyId, list) -> {
            String company = list.get(0).getCompany().getName();
            for (var w : watches.findByCompany(companyId)) {
                String msg = list.size() == 1 ? list.get(0).getTitle() : list.size() + " new openings, including " + list.get(0).getTitle();
                notifications.notify(w.getUser().getId(), NotificationType.WATCHLIST, "New at " + company, msg,
                        list.size() == 1 ? "/app/jobs/" + list.get(0).getId() : "/app/jobs?company=" + company);
            }
        });

        // 2. High-match alerts (only users who have filled in some skills; never for NOT_ELIGIBLE jobs)
        for (CandidateProfile p : profiles.findAllWithDetailsBy()) {
            if (p.getUser().getRole() != Role.JOB_SEEKER || !p.getUser().isEnabled() || p.getSkills().isEmpty()) continue;
            int threshold = preferences.findByUserId(p.getUser().getId()).map(UserPreference::getHighMatchThreshold).orElse(75);
            CandidateSnapshot snap = MatchService.snapshot(p);
            List<Map.Entry<Job, MatchDto>> hits = new ArrayList<>();
            for (Job j : newJobs) {
                MatchDto m = matchService.evaluate(snap, j);
                if (m.eligibility() != Eligibility.NOT_ELIGIBLE && m.matchPercent() >= threshold) hits.add(Map.entry(j, m));
            }
            if (hits.isEmpty()) continue;
            hits.sort((a, b) -> Integer.compare(b.getValue().matchPercent(), a.getValue().matchPercent()));
            Job top = hits.get(0).getKey();
            String title = hits.size() == 1 ? "New high-match job" : hits.size() + " new high-match jobs";
            String msg = top.getTitle() + " at " + top.getCompany().getName() + " (" + hits.get(0).getValue().matchPercent() + "% match)";
            notifications.notify(p.getUser().getId(), NotificationType.HIGH_MATCH, title, msg,
                    hits.size() == 1 ? "/app/jobs/" + top.getId() : "/app/jobs?sort=match&minMatch=" + threshold);
        }
    }
}
