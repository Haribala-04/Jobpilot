package com.jobpilot.service;

import com.jobpilot.dto.JobDtos.MatchDto;
import com.jobpilot.entity.CandidateProfile;
import com.jobpilot.entity.Job;
import com.jobpilot.entity.JobSkill;
import com.jobpilot.entity.Skill;
import com.jobpilot.enums.JobStatus;
import com.jobpilot.enums.RequirementType;
import com.jobpilot.matching.CandidateSnapshot;
import com.jobpilot.matching.JobSnapshot;
import com.jobpilot.matching.MatchingEngine;
import com.jobpilot.repository.CandidateProfileRepository;
import com.jobpilot.repository.JobRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/** Bridges database entities and the framework-free {@link MatchingEngine}. */
@Service
public class MatchService {
    public static final int SCAN_LIMIT = 1000;

    public record ScoredJob(Job job, MatchDto match) {}

    private final MatchingEngine engine;
    private final CandidateProfileRepository profiles;
    private final JobRepository jobs;

    public MatchService(MatchingEngine engine, CandidateProfileRepository profiles, JobRepository jobs) {
        this.engine = engine;
        this.profiles = profiles;
        this.jobs = jobs;
    }

    @Transactional(readOnly = true)
    public CandidateSnapshot snapshotFor(Long userId) {
        return profiles.findWithDetailsByUserId(userId).map(MatchService::snapshot).orElse(CandidateSnapshot.empty());
    }

    static CandidateSnapshot snapshot(CandidateProfile p) {
        Set<String> skills = p.getSkills().stream().map(Skill::getName).collect(Collectors.toSet());
        return new CandidateSnapshot(skills, p.getGraduationYear(), p.getExperienceLevel(), p.getQualification(),
                new LinkedHashSet<>(p.getPreferredRoles()), new LinkedHashSet<>(p.getPreferredLocations()),
                p.getCurrentLocation(), p.getPreferredWorkMode(), p.getExpectedSalaryMin(), p.getExpectedSalaryMax(),
                p.getSalaryCurrency());
    }

    /** The job must have its skills loaded (use JobRepository.findAllWithDetails). */
    public MatchDto evaluate(CandidateSnapshot c, Job j) {
        Set<String> required = new LinkedHashSet<>(), preferred = new LinkedHashSet<>();
        for (JobSkill js : j.getSkills()) {
            (js.getRequirementType() == RequirementType.REQUIRED ? required : preferred).add(js.getSkill().getName());
        }
        JobSnapshot snap = new JobSnapshot(j.getTitle(), required, preferred, j.getExperienceMinYears(),
                j.getExperienceMaxYears(), j.getQualificationRequired(), j.getGradYearMin(), j.getGradYearMax(),
                j.getLocation(), j.getWorkMode(), j.getSalaryMin(), j.getSalaryMax(), j.getSalaryCurrency());
        return engine.evaluate(c, snap);
    }

    /** Scores the newest active jobs for one user. Capped so dashboards stay fast. */
    @Transactional(readOnly = true)
    public List<ScoredJob> scanActive(Long userId) {
        CandidateSnapshot c = snapshotFor(userId);
        List<Long> ids = jobs.findIdsByStatusNewestFirst(JobStatus.ACTIVE, PageRequest.of(0, SCAN_LIMIT));
        return score(c, ids);
    }

    @Transactional(readOnly = true)
    public List<ScoredJob> score(CandidateSnapshot c, List<Long> orderedIds) {
        List<ScoredJob> out = new ArrayList<>();
        for (int i = 0; i < orderedIds.size(); i += 500) {
            List<Long> chunk = orderedIds.subList(i, Math.min(orderedIds.size(), i + 500));
            Map<Long, Job> byId = jobs.findAllWithDetails(chunk).stream().collect(Collectors.toMap(Job::getId, x -> x));
            for (Long id : chunk) {
                Job j = byId.get(id);
                if (j != null) out.add(new ScoredJob(j, evaluate(c, j)));
            }
        }
        return out;
    }
}
