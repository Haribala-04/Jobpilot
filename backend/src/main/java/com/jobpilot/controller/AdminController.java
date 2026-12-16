package com.jobpilot.controller;

import com.jobpilot.dto.AdminDtos.*;
import com.jobpilot.dto.CommonDtos.PageDto;
import com.jobpilot.dto.JobDtos.JobSummaryDto;
import com.jobpilot.security.AuthUser;
import com.jobpilot.service.AdminService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Every endpoint here requires the ADMIN role (enforced twice: URL rule in SecurityConfig and @PreAuthorize). */
@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final AdminService admin;

    public AdminController(AdminService admin) {
        this.admin = admin;
    }

    @GetMapping("/users")
    public PageDto<AdminUserDto> users(@RequestParam(required = false) String q, @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "20") int size) {
        return admin.users(q, page, size);
    }

    @PutMapping("/users/{id}")
    public AdminUserDto updateUser(@AuthenticationPrincipal AuthUser me, @PathVariable Long id, @RequestBody UpdateUserRequest body) {
        return admin.updateUser(me.id(), id, body);
    }

    @GetMapping("/companies")
    public List<AdminCompanyDto> companies() {
        return admin.companies();
    }

    @PostMapping("/companies")
    @ResponseStatus(HttpStatus.CREATED)
    public AdminCompanyDto createCompany(@Valid @RequestBody SaveCompanyRequest body) {
        return admin.createCompany(body);
    }

    @PostMapping("/companies/import")
    public ImportCompaniesResult importCompanies(@Valid @RequestBody ImportCompaniesRequest body) {
        return admin.importCompanies(body);
    }

    @PutMapping("/companies/{id}")
    public AdminCompanyDto updateCompany(@PathVariable Long id, @Valid @RequestBody SaveCompanyRequest body) {
        return admin.updateCompany(id, body);
    }

    @DeleteMapping("/companies/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCompany(@PathVariable Long id) {
        admin.deleteCompany(id);
    }

    @GetMapping("/sources")
    public List<SourceDto> sources() {
        return admin.sources();
    }

    @PutMapping("/sources/{id}")
    public SourceDto updateSource(@PathVariable Long id, @RequestBody UpdateSourceRequest body) {
        return admin.updateSource(id, body);
    }

    @PostMapping("/sources/{id}/run")
    public CollectionLogDto run(@PathVariable Long id) {
        return admin.runSource(id);
    }

    @GetMapping("/collection-logs")
    public PageDto<CollectionLogDto> collectionLogs(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return admin.collectionLogs(page, size);
    }

    @GetMapping("/verification-logs")
    public PageDto<VerificationLogDto> verificationLogs(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return admin.verificationLogs(page, size);
    }

    @GetMapping("/duplicates")
    public List<DuplicateGroupDto> duplicates() {
        return admin.duplicates();
    }

    @PostMapping("/duplicates/merge")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void merge(@Valid @RequestBody MergeDuplicatesRequest body) {
        admin.mergeDuplicates(body);
    }

    @GetMapping("/expired")
    public PageDto<JobSummaryDto> expired(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return admin.expired(page, size);
    }

    @PostMapping("/jobs/{id}/reverify")
    public JobSummaryDto reverify(@PathVariable Long id) {
        return admin.reverify(id);
    }

    @DeleteMapping("/jobs/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteJob(@PathVariable Long id) {
        admin.deleteJob(id);
    }

    @GetMapping("/stats")
    public AdminStatsDto stats() {
        return admin.stats();
    }
}
