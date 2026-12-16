package com.jobpilot.service;

import com.jobpilot.dto.ApplicationDtos.*;
import com.jobpilot.entity.Application;
import com.jobpilot.entity.ApplicationHistory;
import com.jobpilot.enums.ApplicationStatus;
import com.jobpilot.exception.ApiException;
import com.jobpilot.repository.ApplicationHistoryRepository;
import com.jobpilot.repository.ApplicationRepository;
import com.jobpilot.repository.JobRepository;
import com.jobpilot.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Application tracking is entirely user-driven: JobPilot does not know whether you applied or what the employer
 * decided unless you record it here.
 */
@Service
public class ApplicationService {
    private final ApplicationRepository applications;
    private final ApplicationHistoryRepository history;
    private final JobRepository jobs;
    private final UserRepository users;

    public ApplicationService(ApplicationRepository applications, ApplicationHistoryRepository history,
                              JobRepository jobs, UserRepository users) {
        this.applications = applications;
        this.history = history;
        this.jobs = jobs;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<ApplicationDto> list(Long userId, ApplicationStatus status) {
        return applications.findByUser(userId).stream()
                .filter(a -> status == null || a.getStatus() == status).map(ApplicationService::toDto).toList();
    }

    @Transactional
    public ApplicationDto create(Long userId, CreateApplicationRequest req) {
        if (!jobs.existsById(req.jobId())) throw ApiException.notFound("Job");
        var existing = applications.findByUserIdAndJobId(userId, req.jobId());
        if (existing.isPresent()) return get(userId, existing.get().getId());

        ApplicationStatus status = req.status() != null ? req.status() : ApplicationStatus.SAVED;
        Application a = new Application();
        a.setUser(users.getReferenceById(userId));
        a.setJob(jobs.getReferenceById(req.jobId()));
        a.setStatus(status);
        a.setNotes(req.notes());
        a.setInterviewAt(req.interviewAt());
        a.setReminderAt(req.reminderAt());
        a.setAppliedOn(req.appliedOn() != null ? req.appliedOn()
                : (status != ApplicationStatus.SAVED ? LocalDate.now() : null));
        a = applications.save(a);
        record(a, null, status, "Added to tracker");
        return get(userId, a.getId());
    }

    @Transactional
    public ApplicationDto update(Long userId, Long id, UpdateApplicationRequest req) {
        Application a = applications.findByIdAndUser(id, userId).orElseThrow(() -> ApiException.notFound("Application"));
        ApplicationStatus old = a.getStatus();
        if (req.status() != null && req.status() != old) {
            a.setStatus(req.status());
            if (a.getAppliedOn() == null && req.status() != ApplicationStatus.SAVED && req.status() != ApplicationStatus.WITHDRAWN) {
                a.setAppliedOn(LocalDate.now());
            }
        }
        if (req.appliedOn() != null) a.setAppliedOn(req.appliedOn());
        a.setNotes(req.notes());
        if (!java.util.Objects.equals(a.getInterviewAt(), req.interviewAt())) a.setInterviewReminderSent(false);
        a.setInterviewAt(req.interviewAt());
        if (!java.util.Objects.equals(a.getReminderAt(), req.reminderAt())) a.setReminderSent(false);
        a.setReminderAt(req.reminderAt());
        applications.save(a);
        if (a.getStatus() != old) record(a, old, a.getStatus(), "Status changed by you");
        return toDto(a);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        Application a = applications.findByIdAndUser(id, userId).orElseThrow(() -> ApiException.notFound("Application"));
        history.deleteAll(history.findByApplicationIdOrderByChangedAtDescIdDesc(a.getId()));
        applications.delete(a);
    }

    @Transactional(readOnly = true)
    public ApplicationDto get(Long userId, Long id) {
        return toDto(applications.findByIdAndUser(id, userId).orElseThrow(() -> ApiException.notFound("Application")));
    }

    @Transactional(readOnly = true)
    public List<ApplicationHistoryDto> history(Long userId, Long id) {
        Application a = applications.findByIdAndUser(id, userId).orElseThrow(() -> ApiException.notFound("Application"));
        return history.findByApplicationIdOrderByChangedAtDescIdDesc(a.getId()).stream()
                .map(h -> new ApplicationHistoryDto(h.getId(), h.getFromStatus(), h.getToStatus(), h.getNote(), h.getChangedAt())).toList();
    }

    private void record(Application a, ApplicationStatus from, ApplicationStatus to, String note) {
        ApplicationHistory h = new ApplicationHistory();
        h.setApplication(a);
        h.setFromStatus(from);
        h.setToStatus(to);
        h.setNote(note);
        history.save(h);
    }

    static ApplicationDto toDto(Application a) {
        return new ApplicationDto(a.getId(), a.getJob().getId(), a.getJob().getTitle(), a.getJob().getCompany().getName(),
                a.getJob().getApplicationUrl(), a.getStatus(), a.getAppliedOn(), a.getNotes(), a.getInterviewAt(),
                a.getReminderAt(), a.getUpdatedAt());
    }
}
