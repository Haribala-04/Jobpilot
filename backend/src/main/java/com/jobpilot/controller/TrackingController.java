package com.jobpilot.controller;

import com.jobpilot.dto.ApplicationDtos.*;
import com.jobpilot.dto.JobDtos.JobSummaryDto;
import com.jobpilot.enums.ApplicationStatus;
import com.jobpilot.security.AuthUser;
import com.jobpilot.service.ApplicationService;
import com.jobpilot.service.SavedJobService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Saved jobs and the application tracker. */
@RestController
@RequestMapping("/api/v1")
public class TrackingController {
    private final SavedJobService saved;
    private final ApplicationService applications;

    public TrackingController(SavedJobService saved, ApplicationService applications) {
        this.saved = saved;
        this.applications = applications;
    }

    @GetMapping("/saved-jobs")
    public List<JobSummaryDto> savedJobs(@AuthenticationPrincipal AuthUser me) {
        return saved.list(me.id());
    }

    @PostMapping("/saved-jobs/{jobId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void save(@AuthenticationPrincipal AuthUser me, @PathVariable Long jobId) {
        saved.save(me.id(), jobId);
    }

    @DeleteMapping("/saved-jobs/{jobId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unsave(@AuthenticationPrincipal AuthUser me, @PathVariable Long jobId) {
        saved.unsave(me.id(), jobId);
    }

    @GetMapping("/applications")
    public List<ApplicationDto> list(@AuthenticationPrincipal AuthUser me, @RequestParam(required = false) ApplicationStatus status) {
        return applications.list(me.id(), status);
    }

    @PostMapping("/applications")
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationDto create(@AuthenticationPrincipal AuthUser me, @Valid @RequestBody CreateApplicationRequest body) {
        return applications.create(me.id(), body);
    }

    @PutMapping("/applications/{id}")
    public ApplicationDto update(@AuthenticationPrincipal AuthUser me, @PathVariable Long id, @Valid @RequestBody UpdateApplicationRequest body) {
        return applications.update(me.id(), id, body);
    }

    @DeleteMapping("/applications/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal AuthUser me, @PathVariable Long id) {
        applications.delete(me.id(), id);
    }

    @GetMapping("/applications/{id}/history")
    public List<ApplicationHistoryDto> history(@AuthenticationPrincipal AuthUser me, @PathVariable Long id) {
        return applications.history(me.id(), id);
    }
}
