package com.jobpilot.service;

import com.jobpilot.verification.SafeHttpFetcher;
import com.jobpilot.verification.VerificationPolicy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** Orchestrates one verification: load -> (network) page check -> decide -> record. Not transactional on purpose. */
@Service
public class JobVerificationFlow {
    private final VerificationRecorder recorder;
    private final VerificationPolicy policy;
    private final SafeHttpFetcher fetcher;
    private final int staleAfterMisses;

    public JobVerificationFlow(VerificationRecorder recorder, VerificationPolicy policy, SafeHttpFetcher fetcher,
                               @Value("${app.jobs.stale-after-misses:2}") int staleAfterMisses) {
        this.recorder = recorder;
        this.policy = policy;
        this.fetcher = fetcher;
        this.staleAfterMisses = staleAfterMisses;
    }

    public VerificationPolicy.Decision verify(Long jobId) {
        VerificationRecorder.Target t = recorder.load(jobId);
        SafeHttpFetcher.Result page = null;
        String host = t.applicationUrl() == null ? null : VerificationPolicy.hostOf(t.applicationUrl());
        if (t.seenInSource() && host != null && policy.hostAllowed(host, t.careersDomain())) {
            page = fetcher.fetch(t.applicationUrl(), h -> policy.hostAllowed(h, t.careersDomain()));
        }
        var decision = policy.decide(t.applicationUrl(), t.careersDomain(), t.sourceOfficial(), t.seenInSource(),
                t.missedRuns(), staleAfterMisses, page);
        recorder.apply(jobId, decision, page);
        return decision;
    }
}
