package com.jobpilot.controller;

import com.jobpilot.dto.CommonDtos.PageDto;
import com.jobpilot.dto.JobDtos.*;
import com.jobpilot.enums.VerificationStatus;
import com.jobpilot.enums.WorkMode;
import com.jobpilot.security.AuthUser;
import com.jobpilot.service.JobSearchParams;
import com.jobpilot.service.JobService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class JobController {
    private final JobService jobs;

    public JobController(JobService jobs) {
        this.jobs = jobs;
    }

    @GetMapping("/jobs")
    public PageDto<JobSummaryDto> search(@AuthenticationPrincipal AuthUser me,
                                         @RequestParam(required = false) String q,
                                         @RequestParam(required = false) String company,
                                         @RequestParam(required = false) String skills,
                                         @RequestParam(required = false) String location,
                                         @RequestParam(required = false) Integer exp,
                                         @RequestParam(required = false) Integer gradYear,
                                         @RequestParam(required = false) String type,
                                         @RequestParam(required = false) WorkMode mode,
                                         @RequestParam(required = false) Long salaryMin,
                                         @RequestParam(required = false) Long salaryMax,
                                         @RequestParam(required = false) Integer minMatch,
                                         @RequestParam(required = false) Integer postedWithin,
                                         @RequestParam(required = false) VerificationStatus verification,
                                         @RequestParam(defaultValue = "newest") String sort,
                                         @RequestParam(defaultValue = "0") int page,
                                         @RequestParam(defaultValue = "12") int size) {
        List<String> skillList = skills == null || skills.isBlank() ? List.of()
                : Arrays.stream(skills.split(",")).map(String::trim).filter(s -> !s.isEmpty()).limit(10).toList();
        return jobs.search(me.id(), new JobSearchParams(q, company, skillList, location, exp, gradYear, type, mode,
                salaryMin, salaryMax, minMatch, postedWithin, verification, sort, page, size));
    }

    @GetMapping("/jobs/filters")
    public FilterOptionsDto filters() {
        return jobs.filterOptions();
    }

    @GetMapping("/jobs/recommended")
    public List<JobSummaryDto> recommended(@AuthenticationPrincipal AuthUser me, @RequestParam(defaultValue = "10") int limit) {
        return jobs.recommended(me.id(), limit);
    }

    @GetMapping("/jobs/compare")
    public List<JobDetailDto> compare(@AuthenticationPrincipal AuthUser me, @RequestParam List<Long> ids) {
        return jobs.compare(me.id(), ids);
    }

    @GetMapping("/jobs/{id}")
    public JobDetailDto detail(@AuthenticationPrincipal AuthUser me, @PathVariable Long id) {
        return jobs.detail(me.id(), id);
    }

    @GetMapping("/jobs/{id}/match")
    public MatchDto match(@AuthenticationPrincipal AuthUser me, @PathVariable Long id) {
        return jobs.match(me.id(), id);
    }

    @GetMapping("/companies")
    public List<CompanyDto> companies(@AuthenticationPrincipal AuthUser me) {
        return jobs.companies(me.id());
    }
}
