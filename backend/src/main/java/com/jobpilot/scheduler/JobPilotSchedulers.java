package com.jobpilot.scheduler;

import com.jobpilot.entity.JobSource;
import com.jobpilot.repository.JobRepository;
import com.jobpilot.repository.JobSourceRepository;
import com.jobpilot.service.JobCollectionService;
import com.jobpilot.service.JobVerificationFlow;
import com.jobpilot.service.ReminderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

/** Background jobs. Disable all of them with SCHEDULER_ENABLED=false. */
@Component
@ConditionalOnProperty(name = "app.jobs.scheduler-enabled", havingValue = "true", matchIfMissing = true)
public class JobPilotSchedulers {
    private static final Logger log = LoggerFactory.getLogger(JobPilotSchedulers.class);

    private final JobSourceRepository sources;
    private final JobCollectionService collection;
    private final JobRepository jobs;
    private final JobVerificationFlow verification;
    private final ReminderService reminders;

    public JobPilotSchedulers(JobSourceRepository sources, JobCollectionService collection, JobRepository jobs,
                              JobVerificationFlow verification, ReminderService reminders) {
        this.sources = sources;
        this.collection = collection;
        this.jobs = jobs;
        this.verification = verification;
        this.reminders = reminders;
    }

    @Scheduled(cron = "${app.jobs.collection-cron}")
    public void collectJobs() {
        for (JobSource s : sources.findByEnabledTrue()) {
            try {
                var result = collection.run(s.getId());
                log.info("Collection {}: status={} fetched={} inserted={}", s.getName(), result.status(), result.fetchedCount(), result.insertedCount());
            } catch (RuntimeException e) {
                log.warn("Collection for {} skipped: {}", s.getName(), e.getMessage());
            }
        }
    }

    @Scheduled(cron = "${app.jobs.reverify-cron}")
    public void reverifyJobs() {
        List<Long> due = jobs.findIdsDueForVerification(Instant.now().minus(Duration.ofHours(24)), PageRequest.of(0, 200));
        for (Long id : due) {
            try {
                verification.verify(id);
            } catch (RuntimeException e) {
                log.warn("Re-verification failed for job {}: {}", id, e.toString());
            }
        }
        log.info("Re-verified {} jobs", due.size());
    }

    @Scheduled(fixedDelay = 15 * 60 * 1000L, initialDelay = 60 * 1000L)
    public void sendReminders() {
        try {
            reminders.processDue();
        } catch (RuntimeException e) {
            log.warn("Reminder processing failed: {}", e.toString());
        }
    }
}
