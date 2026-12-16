package com.jobpilot.service;

import com.jobpilot.dto.AdminDtos.CollectionLogDto;
import com.jobpilot.entity.Company;
import com.jobpilot.entity.JobCollectionLog;
import com.jobpilot.entity.JobSource;
import com.jobpilot.enums.AtsType;
import com.jobpilot.enums.CollectionStatus;
import com.jobpilot.exception.ApiException;
import com.jobpilot.integration.JobCandidate;
import com.jobpilot.integration.JobSourceAdapter;
import com.jobpilot.integration.SourceFetchException;
import com.jobpilot.repository.CompanyRepository;
import com.jobpilot.repository.JobCollectionLogRepository;
import com.jobpilot.repository.JobSourceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Runs one collection pass for one official source: fetch each approved company's board, store new/updated jobs,
 * verify new ones, and mark jobs that disappeared. A failed fetch for a company never marks its jobs as missing.
 */
@Service
public class JobCollectionService {
    private static final Logger log = LoggerFactory.getLogger(JobCollectionService.class);
    private static final int MAX_INLINE_VERIFICATIONS = 100;

    private final JobSourceRepository sources;
    private final CompanyRepository companies;
    private final JobCollectionLogRepository logs;
    private final JobIngestionService ingestion;
    private final JobVerificationFlow verification;
    private final JobAlertService alerts;
    private final Map<AtsType, JobSourceAdapter> adapters = new EnumMap<>(AtsType.class);
    private final Set<Long> running = ConcurrentHashMap.newKeySet();

    public JobCollectionService(JobSourceRepository sources, CompanyRepository companies, JobCollectionLogRepository logs,
                                JobIngestionService ingestion, JobVerificationFlow verification, JobAlertService alerts,
                                List<JobSourceAdapter> adapterList) {
        this.sources = sources;
        this.companies = companies;
        this.logs = logs;
        this.ingestion = ingestion;
        this.verification = verification;
        this.alerts = alerts;
        adapterList.forEach(a -> adapters.put(a.type(), a));
    }

    public CollectionLogDto run(Long sourceId) {
        JobSource source = sources.findById(sourceId).orElseThrow(() -> ApiException.notFound("Source"));
        if (!source.isEnabled()) throw ApiException.badRequest("This source is disabled");
        JobSourceAdapter adapter = adapters.get(source.getType());
        if (adapter == null) throw ApiException.badRequest("No adapter is implemented for source type " + source.getType());
        if (!running.add(sourceId)) throw ApiException.conflict("A collection run for this source is already in progress");

        JobCollectionLog entry = new JobCollectionLog();
        entry.setSource(source);
        entry = logs.save(entry);
        List<String> errors = new ArrayList<>();
        int fetched = 0, inserted = 0, updated = 0, duplicates = 0, boards = 0, boardsOk = 0, verifications = 0;
        List<Long> newJobIds = new ArrayList<>();

        try {
            List<Company> targets = companies.findByAtsTypeAndApprovedTrueAndAtsBoardTokenIsNotNull(source.getType());
            for (Company company : targets) {
                boards++;
                List<JobCandidate> candidates;
                try {
                    candidates = adapter.fetchJobs(company.getAtsBoardToken());
                } catch (SourceFetchException e) {
                    errors.add(company.getName() + ": " + e.getMessage());
                    continue;   // do NOT mark this company's existing jobs as missing
                }
                boardsOk++;
                fetched += candidates.size();
                Set<String> seen = new HashSet<>();
                List<Long> toVerify = new ArrayList<>();
                for (JobCandidate c : candidates) {
                    try {
                        var r = ingestion.upsert(source.getId(), company.getId(), c);
                        seen.add(c.externalId());
                        switch (r.kind()) {
                            case CREATED -> { inserted++; newJobIds.add(r.jobId()); }
                            case DUPLICATE_CREATED -> duplicates++;
                            case UPDATED -> updated++;
                            case SKIPPED -> { }
                        }
                        if (r.needsVerification()) toVerify.add(r.jobId());
                    } catch (RuntimeException e) {
                        log.warn("Could not store job {} from {}: {}", c.externalId(), company.getName(), e.toString());
                        errors.add(company.getName() + " job " + c.externalId() + ": could not be stored");
                    }
                }
                ingestion.markMissing(company.getId(), source.getId(), seen);
                for (Long id : toVerify) {
                    if (verifications++ >= MAX_INLINE_VERIFICATIONS) break;   // the daily re-verification picks up the rest
                    try {
                        verification.verify(id);
                    } catch (RuntimeException e) {
                        log.warn("Verification failed for job {}: {}", id, e.toString());
                    }
                }
            }
            if (!newJobIds.isEmpty()) {
                try {
                    alerts.onNewJobs(newJobIds);
                } catch (RuntimeException e) {
                    log.warn("Could not create job alerts: {}", e.toString());
                }
            }
            entry.setStatus(boards == 0 ? CollectionStatus.SUCCESS
                    : boardsOk == 0 ? CollectionStatus.FAILED
                    : errors.isEmpty() ? CollectionStatus.SUCCESS : CollectionStatus.PARTIAL);
            if (boards == 0) errors.add("No approved companies with a board token are configured for this source yet.");
        } catch (RuntimeException e) {
            log.error("Collection run failed for source {}", source.getName(), e);
            entry.setStatus(CollectionStatus.FAILED);
            errors.add("Unexpected error: " + e.getClass().getSimpleName());
        } finally {
            running.remove(sourceId);
        }

        entry.setFinishedAt(Instant.now());
        entry.setFetchedCount(fetched);
        entry.setInsertedCount(inserted);
        entry.setUpdatedCount(updated);
        entry.setDuplicateCount(duplicates);
        entry.setErrorMessage(errors.isEmpty() ? null : truncate(String.join("\n", errors), 2000));
        entry = logs.save(entry);
        source.setLastRunAt(Instant.now());
        sources.save(source);
        return new CollectionLogDto(entry.getId(), source.getId(), source.getName(), entry.getStartedAt(), entry.getFinishedAt(),
                entry.getStatus(), fetched, inserted, updated, duplicates, entry.getErrorMessage());
    }

    private static String truncate(String s, int max) {
        return s.length() > max ? s.substring(0, max) : s;
    }
}
