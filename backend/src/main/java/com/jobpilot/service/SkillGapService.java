package com.jobpilot.service;

import com.jobpilot.dto.DashboardDtos.*;
import com.jobpilot.dto.JobDtos.MatchDto;
import com.jobpilot.entity.Job;
import com.jobpilot.enums.Eligibility;
import com.jobpilot.exception.ApiException;
import com.jobpilot.repository.JobRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional(readOnly = true)
public class SkillGapService {
    private static final int OVERALL_JOBS = 30;

    private final JobRepository jobs;
    private final MatchService matchService;

    public SkillGapService(JobRepository jobs, MatchService matchService) {
        this.jobs = jobs;
        this.matchService = matchService;
    }

    public SkillGapDto forJob(Long userId, Long jobId) {
        Job j = jobs.findOneWithDetails(jobId).orElseThrow(() -> ApiException.notFound("Job"));
        MatchDto m = matchService.evaluate(matchService.snapshotFor(userId), j);
        List<String> have = new ArrayList<>(m.matchedSkills());
        have.addAll(m.matchedPreferredSkills());
        List<String> missingPreferred = j.getSkills().stream()
                .filter(s -> s.getRequirementType() == com.jobpilot.enums.RequirementType.PREFERRED)
                .map(s -> s.getSkill().getName()).filter(n -> !m.matchedPreferredSkills().contains(n)).sorted().toList();
        return build(jobId, j.getTitle(), have, m.missingSkills(), missingPreferred,
                "Based on the required and preferred skills listed in this posting");
    }

    public SkillGapDto overall(Long userId) {
        List<MatchService.ScoredJob> top = matchService.scanActive(userId).stream()
                .filter(s -> s.match().eligibility() != Eligibility.NOT_ELIGIBLE)
                .sorted(Comparator.comparingInt((MatchService.ScoredJob s) -> s.match().matchPercent()).reversed())
                .limit(OVERALL_JOBS).toList();
        Map<String, Integer> missing = new HashMap<>();
        Set<String> have = new TreeSet<>();
        for (var s : top) {
            s.match().missingSkills().forEach(k -> missing.merge(k, 1, Integer::sum));
            have.addAll(s.match().matchedSkills());
        }
        List<String> ranked = missing.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()))
                .limit(8).map(Map.Entry::getKey).toList();
        String basis = top.isEmpty()
                ? "No matching jobs are available yet. Add skills to your profile and ask an admin to collect jobs."
                : "Based on your top " + top.size() + " matching jobs";
        return build(null, null, new ArrayList<>(have), ranked, List.of(), basis);
    }

    private SkillGapDto build(Long jobId, String title, List<String> have, List<String> missing, List<String> improve, String basis) {
        List<LearningTopicDto> topics = new ArrayList<>();
        for (String s : missing) topics.add(new LearningTopicDto(s, LearningCatalog.topicsFor(s)));
        for (String s : improve) topics.add(new LearningTopicDto(s, LearningCatalog.topicsFor(s)));

        List<RoadmapStepDto> roadmap = new ArrayList<>();
        int step = 1;
        for (String s : missing.stream().limit(5).toList()) {
            List<String> t = LearningCatalog.topicsFor(s);
            roadmap.add(new RoadmapStepDto(step++, "Learn " + s, String.join("; ", t.subList(0, Math.min(3, t.size())))));
        }
        if (!missing.isEmpty()) {
            roadmap.add(new RoadmapStepDto(step, "Build and document a project",
                    "Combine the skills above in one small project, publish it on GitHub, and add it to your resume."));
        }
        return new SkillGapDto(jobId, title, have, missing, improve, topics, roadmap, basis);
    }
}
