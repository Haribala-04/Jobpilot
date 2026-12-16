package com.jobpilot.service;

import com.jobpilot.entity.*;
import com.jobpilot.enums.*;
import com.jobpilot.integration.JobCandidate;
import com.jobpilot.parser.JobTextAnalyzer;
import com.jobpilot.parser.SkillExtractor;
import com.jobpilot.repository.*;
import com.jobpilot.util.HashUtil;
import com.jobpilot.util.HtmlText;
import com.jobpilot.util.TextNormalizer;
import com.jobpilot.verification.VerificationPolicy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

/** Normalises one candidate job from an official source and stores it, without creating duplicates. */
@Service
public class JobIngestionService {

    public enum Kind { CREATED, UPDATED, DUPLICATE_CREATED, SKIPPED }

    public record UpsertResult(Kind kind, Long jobId, boolean needsVerification) {}

    private final JobRepository jobs;
    private final JobSourceRepository sources;
    private final CompanyRepository companies;
    private final VerificationLogRepository verificationLogs;
    private final SkillExtractor extractor;
    private final JobTextAnalyzer analyzer;
    private final SkillService skillService;
    private final VerificationPolicy policy;
    private final VerificationRecorder recorder;
    private final int staleAfterMisses;

    public JobIngestionService(JobRepository jobs, JobSourceRepository sources, CompanyRepository companies,
                               VerificationLogRepository verificationLogs, SkillExtractor extractor,
                               JobTextAnalyzer analyzer, SkillService skillService, VerificationPolicy policy,
                               VerificationRecorder recorder, @Value("${app.jobs.stale-after-misses:2}") int staleAfterMisses) {
        this.jobs = jobs;
        this.sources = sources;
        this.companies = companies;
        this.verificationLogs = verificationLogs;
        this.extractor = extractor;
        this.analyzer = analyzer;
        this.skillService = skillService;
        this.policy = policy;
        this.recorder = recorder;
        this.staleAfterMisses = staleAfterMisses;
    }

    @Transactional
    public UpsertResult upsert(Long sourceId, Long companyId, JobCandidate c) {
        String url = c.applicationUrl() == null ? "" : c.applicationUrl().trim();
        if (!url.toLowerCase(Locale.ROOT).startsWith("https://") || url.length() > 1000
                || c.title() == null || c.title().isBlank() || c.externalId() == null || c.externalId().isBlank()) {
            return new UpsertResult(Kind.SKIPPED, null, false);   // never store a job without a real https apply link
        }
        JobSource source = sources.findById(sourceId).orElseThrow();
        Company company = companies.findById(companyId).orElseThrow();

        String text = c.descriptionText() != null && !c.descriptionText().isBlank() ? c.descriptionText()
                : HtmlText.strip(c.descriptionHtml());
        String title = cut(c.title().trim(), 300);
        String location = cut(blankToNull(c.location()), 300);

        Optional<Job> existing = jobs.findBySourceIdAndExternalJobId(sourceId, c.externalId());
        boolean created = existing.isEmpty();
        Job job = existing.orElseGet(Job::new);
        boolean reactivated = !created && (job.getStatus() == JobStatus.UNAVAILABLE || job.getStatus() == JobStatus.EXPIRED);

        job.setCompany(company);
        job.setSource(source);
        job.setExternalJobId(cut(c.externalId(), 120));
        job.setTitle(title);
        job.setDescription(text);
        job.setLocation(location);
        job.setEmploymentType(cut(normalizeEmployment(c.employmentType()), 60));
        job.setApplicationUrl(url);
        if (c.postedAt() != null) job.setPostedAt(c.postedAt());
        job.setWorkMode(workMode(c.workplaceHint(), location, text));

        JobTextAnalyzer.Range exp = analyzer.experienceYears(text);
        job.setExperienceMinYears(exp.min());
        job.setExperienceMaxYears(exp.max());
        JobTextAnalyzer.Range grad = analyzer.graduationYears(text);
        job.setGradYearMin(grad.min());
        job.setGradYearMax(grad.max());
        job.setQualificationRequired(analyzer.qualification(text));
        if (c.salaryMin() != null && c.salaryMax() != null) {
            job.setSalaryMin(c.salaryMin());
            job.setSalaryMax(c.salaryMax());
            job.setSalaryCurrency(c.salaryCurrency());
        } else {
            JobTextAnalyzer.Salary s = analyzer.salary(text);
            job.setSalaryMin(s.min());
            job.setSalaryMax(s.max());
            job.setSalaryCurrency(s.currency());
        }
        job.setFingerprint(HashUtil.sha256(TextNormalizer.fingerprintSource(company.getName(), title, location)));
        job.setLastSeenAt(Instant.now());
        job.setMissedRuns(0);

        Kind kind = created ? Kind.CREATED : Kind.UPDATED;
        if (created) {
            job.setFirstSeenAt(Instant.now());
            // Same company+title+location already stored from a DIFFERENT source => this copy is a duplicate.
            // (Same-source collisions can be genuine separate openings, so they are left for admin review.)
            Long dupOf = jobs.findByFingerprintAndStatusAndSourceIdNot(job.getFingerprint(), JobStatus.ACTIVE, sourceId)
                    .stream().map(Job::getId).findFirst().orElse(null);
            if (dupOf != null) {
                job.setStatus(JobStatus.DUPLICATE);
                job.setDuplicateOf(dupOf);
                kind = Kind.DUPLICATE_CREATED;
            } else {
                job.setStatus(JobStatus.ACTIVE);
            }
            job.setVerificationStatus(VerificationStatus.UNVERIFIED);
        } else if (reactivated) {
            job.setStatus(JobStatus.ACTIVE);
            job.setVerificationStatus(VerificationStatus.UNVERIFIED);
            job.setLastVerifiedAt(null);
        }

        // Skills: required before a "preferred / nice to have" heading, preferred after it.
        Map<String, RequirementType> found = analyzer.classifySkills(title + "\n" + text, extractor);
        job.getSkills().clear();
        if (job.getId() != null) jobs.flush();   // remove old rows before inserting replacements (unique key)
        for (var e : found.entrySet()) {
            Skill skill = skillService.resolve(e.getKey());
            if (skill == null) continue;
            JobSkill js = new JobSkill();
            js.setJob(job);
            js.setSkill(skill);
            js.setRequirementType(e.getValue());
            job.getSkills().add(js);
        }
        job = jobs.save(job);
        boolean needsVerification = job.getStatus() == JobStatus.ACTIVE && job.getLastVerifiedAt() == null;
        return new UpsertResult(kind, job.getId(), needsVerification);
    }

    /**
     * Called after a successful, complete fetch of one company's board. Jobs that were not in the response are
     * marked UNAVAILABLE, then EXPIRED after repeated misses. Never called when the fetch failed.
     */
    @Transactional
    public int markMissing(Long companyId, Long sourceId, Set<String> seenExternalIds) {
        int changed = 0;
        List<Job> candidates = jobs.findByCompanyIdAndSourceIdAndStatusIn(companyId, sourceId,
                List.of(JobStatus.ACTIVE, JobStatus.UNAVAILABLE));
        for (Job j : candidates) {
            if (seenExternalIds.contains(j.getExternalJobId())) continue;
            j.setMissedRuns(j.getMissedRuns() + 1);
            var decision = policy.decide(j.getApplicationUrl(), j.getCompany().getCareersDomain(), j.getSource().isOfficial(),
                    false, j.getMissedRuns(), staleAfterMisses, null);
            recorder.applyTo(j, decision, null);
            changed++;
        }
        return changed;
    }

    private WorkMode workMode(String hint, String location, String text) {
        if (hint != null) {
            String h = hint.toLowerCase(Locale.ROOT);
            if (h.contains("hybrid")) return WorkMode.HYBRID;
            if (h.contains("remote")) return WorkMode.REMOTE;
            if (h.contains("on-site") || h.contains("onsite") || h.contains("on site")) return WorkMode.ONSITE;
        }
        return analyzer.workMode(location, text);
    }

    private static String normalizeEmployment(String s) {
        if (s == null || s.isBlank()) return null;
        String t = s.trim().replaceAll("(?<=[a-z])(?=[A-Z])", " ");   // FullTime -> Full Time
        return t.length() > 60 ? t.substring(0, 60) : t;
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    private static String cut(String s, int max) {
        return s == null ? null : (s.length() > max ? s.substring(0, max) : s);
    }
}
