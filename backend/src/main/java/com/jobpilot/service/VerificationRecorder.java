package com.jobpilot.service;

import com.jobpilot.entity.Job;
import com.jobpilot.entity.VerificationLog;
import com.jobpilot.enums.JobStatus;
import com.jobpilot.exception.ApiException;
import com.jobpilot.repository.JobRepository;
import com.jobpilot.repository.VerificationLogRepository;
import com.jobpilot.verification.SafeHttpFetcher;
import com.jobpilot.verification.VerificationPolicy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

/** Short database transactions around verification, so no transaction is held open during network calls. */
@Service
public class VerificationRecorder {

    public record Target(Long jobId, String applicationUrl, String careersDomain, boolean sourceOfficial,
                         int missedRuns, boolean seenInSource) {}

    private final JobRepository jobs;
    private final VerificationLogRepository logs;

    public VerificationRecorder(JobRepository jobs, VerificationLogRepository logs) {
        this.jobs = jobs;
        this.logs = logs;
    }

    @Transactional(readOnly = true)
    public Target load(Long jobId) {
        Job j = jobs.findOneWithDetails(jobId).orElseThrow(() -> ApiException.notFound("Job"));
        boolean seen = j.getMissedRuns() == 0 && (j.getStatus() == JobStatus.ACTIVE);
        return new Target(j.getId(), j.getApplicationUrl(), j.getCompany().getCareersDomain(), j.getSource().isOfficial(),
                j.getMissedRuns(), seen);
    }

    @Transactional
    public void apply(Long jobId, VerificationPolicy.Decision d, SafeHttpFetcher.Result page) {
        Job j = jobs.findById(jobId).orElseThrow(() -> ApiException.notFound("Job"));
        applyTo(j, d, page);
    }

    /** Applies a decision to an already-loaded job inside the caller's transaction. */
    @Transactional
    public void applyTo(Job j, VerificationPolicy.Decision d, SafeHttpFetcher.Result page) {
        j.setVerificationStatus(d.status());
        j.setLastVerifiedAt(Instant.now());
        if (d.jobStatus() != null && j.getStatus() != JobStatus.DUPLICATE) j.setStatus(d.jobStatus());
        jobs.save(j);

        VerificationLog log = new VerificationLog();
        log.setJob(j);
        log.setResultStatus(d.status());
        log.setDetail(truncate(d.detail(), 1000));
        if (page != null) {
            log.setHttpStatus(page.status());
            log.setFinalUrl(page.finalUri() == null ? null : truncate(page.finalUri().toString(), 1000));
            log.setRedirectCount(page.redirects());
        }
        logs.save(log);
    }

    private static String truncate(String s, int max) {
        return s == null ? null : (s.length() > max ? s.substring(0, max) : s);
    }
}
