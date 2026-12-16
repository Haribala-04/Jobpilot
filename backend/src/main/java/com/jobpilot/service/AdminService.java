package com.jobpilot.service;

import com.jobpilot.dto.AdminDtos.*;
import com.jobpilot.dto.CommonDtos.PageDto;
import com.jobpilot.dto.JobDtos.JobSummaryDto;
import com.jobpilot.entity.Company;
import com.jobpilot.entity.Job;
import com.jobpilot.entity.JobSource;
import com.jobpilot.entity.User;
import com.jobpilot.enums.ApplicationStatus;
import com.jobpilot.enums.JobStatus;
import com.jobpilot.exception.ApiException;
import com.jobpilot.repository.*;
import com.jobpilot.util.CompanyImportParser;
import com.jobpilot.util.TextNormalizer;
import com.jobpilot.verification.VerificationPolicy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class AdminService {
    private static final Pattern TOKEN = Pattern.compile("[A-Za-z0-9._-]{1,100}");

    private final UserRepository users;
    private final CompanyRepository companies;
    private final JobSourceRepository sources;
    private final JobRepository jobs;
    private final JobCollectionLogRepository collectionLogs;
    private final VerificationLogRepository verificationLogs;
    private final ApplicationRepository applications;
    private final SavedJobRepository saved;
    private final JobCollectionService collection;
    private final JobVerificationFlow verification;
    private final JobMapper mapper;

    public AdminService(UserRepository users, CompanyRepository companies, JobSourceRepository sources, JobRepository jobs,
                        JobCollectionLogRepository collectionLogs, VerificationLogRepository verificationLogs,
                        ApplicationRepository applications, SavedJobRepository saved, JobCollectionService collection,
                        JobVerificationFlow verification, JobMapper mapper) {
        this.users = users;
        this.companies = companies;
        this.sources = sources;
        this.jobs = jobs;
        this.collectionLogs = collectionLogs;
        this.verificationLogs = verificationLogs;
        this.applications = applications;
        this.saved = saved;
        this.collection = collection;
        this.verification = verification;
        this.mapper = mapper;
    }

    // ---- users ----

    @Transactional(readOnly = true)
    public PageDto<AdminUserDto> users(String q, int page, int size) {
        String pattern = "%" + (q == null ? "" : q.trim().toLowerCase(Locale.ROOT).replace("%", "").replace("_", "")) + "%";
        Page<User> result = users.search(pattern, PageRequest.of(Math.max(0, page), clamp(size), org.springframework.data.domain.Sort.by("id").descending()));
        return new PageDto<>(result.map(AdminService::toDto).getContent(), result.getNumber(), result.getSize(),
                result.getTotalElements(), result.getTotalPages());
    }

    @Transactional
    public AdminUserDto updateUser(Long adminId, Long id, UpdateUserRequest req) {
        User u = users.findById(id).orElseThrow(() -> ApiException.notFound("User"));
        if (u.getId().equals(adminId)) {
            if (Boolean.FALSE.equals(req.enabled())) throw ApiException.badRequest("You cannot disable your own account");
            if (req.role() != null && req.role() != u.getRole()) throw ApiException.badRequest("You cannot change your own role");
        }
        if (req.role() != null) u.setRole(req.role());
        if (req.enabled() != null) u.setEnabled(req.enabled());
        return toDto(users.save(u));
    }

    // ---- companies ----

    @Transactional(readOnly = true)
    public List<AdminCompanyDto> companies() {
        return companies.findAll(org.springframework.data.domain.Sort.by("name")).stream().map(AdminService::toDto).toList();
    }

    @Transactional
    public AdminCompanyDto createCompany(SaveCompanyRequest req) {
        Company c = new Company();
        c.setSlug(uniqueSlug(req.name(), null));
        return toDto(companies.save(apply(c, req)));
    }

    /**
     * Adds many companies from pasted text. Nothing is fetched from any website here: it only stores the companies.
     * Jobs arrive at the next collection run. A line that is invalid or already added is reported and skipped.
     */
    @Transactional
    public ImportCompaniesResult importCompanies(ImportCompaniesRequest req) {
        List<CompanyImportParser.Row> rows = CompanyImportParser.parse(req.text());
        if (rows.isEmpty()) throw ApiException.badRequest("Paste at least one company, one per line");
        if (rows.size() > CompanyImportParser.MAX_LINES) {
            throw ApiException.badRequest("Import at most " + CompanyImportParser.MAX_LINES + " companies at a time");
        }
        boolean approved = req.approved() == null || req.approved();
        Set<String> seen = new HashSet<>();
        List<ImportLineResult> results = new ArrayList<>();
        int created = 0, skipped = 0, invalid = 0;
        for (CompanyImportParser.Row row : rows) {
            if (!row.valid()) {
                invalid++;
                results.add(new ImportLineResult(row.lineNumber(), row.input(), "INVALID", row.error()));
                continue;
            }
            String key = row.atsType() + ":" + row.token().toLowerCase(Locale.ROOT);
            if (!seen.add(key) || companies.existsByAtsTypeAndAtsBoardToken(row.atsType(), row.token())) {
                skipped++;
                results.add(new ImportLineResult(row.lineNumber(), row.input(), "SKIPPED", "Already added"));
                continue;
            }
            Company c = new Company();
            c.setName(row.name());
            c.setSlug(uniqueSlug(row.name(), null));
            c.setCareersDomain(row.careersDomain());
            c.setAtsType(row.atsType());
            c.setAtsBoardToken(row.token());
            c.setApproved(approved);
            companies.save(c);
            created++;
            results.add(new ImportLineResult(row.lineNumber(), row.input(), "CREATED", "Added " + row.name()));
        }
        return new ImportCompaniesResult(created, skipped, invalid, results);
    }

    @Transactional
    public AdminCompanyDto updateCompany(Long id, SaveCompanyRequest req) {
        Company c = companies.findById(id).orElseThrow(() -> ApiException.notFound("Company"));
        return toDto(companies.save(apply(c, req)));
    }

    @Transactional
    public void deleteCompany(Long id) {
        if (jobs.existsByCompanyId(id)) {
            throw ApiException.conflict("This company has stored jobs. Unapprove it instead of deleting so its history is kept.");
        }
        companies.deleteById(id);
    }

    private Company apply(Company c, SaveCompanyRequest req) {
        String token = req.atsBoardToken() == null || req.atsBoardToken().isBlank() ? null : req.atsBoardToken().trim();
        if (token != null && !TOKEN.matcher(token).matches()) {
            throw ApiException.badRequest("Board token may only contain letters, digits, dot, dash and underscore");
        }
        c.setName(req.name().trim());
        c.setWebsite(blankToNull(req.website()));
        c.setCareersDomain(blankToNull(VerificationPolicy.normalizeDomain(req.careersDomain())));
        c.setAtsType(req.atsType());
        c.setAtsBoardToken(token);
        if (req.approved() != null) c.setApproved(req.approved());
        return c;
    }

    private String uniqueSlug(String name, Long selfId) {
        String base = TextNormalizer.slugify(name);
        String slug = base;
        int i = 2;
        while (companies.findBySlug(slug).filter(c -> !c.getId().equals(selfId)).isPresent()) slug = base + "-" + i++;
        return slug;
    }

    // ---- sources & logs ----

    @Transactional(readOnly = true)
    public List<SourceDto> sources() {
        return sources.findAll(org.springframework.data.domain.Sort.by("id")).stream().map(AdminService::toDto).toList();
    }

    @Transactional
    public SourceDto updateSource(Long id, UpdateSourceRequest req) {
        JobSource s = sources.findById(id).orElseThrow(() -> ApiException.notFound("Source"));
        if (req.enabled() != null) s.setEnabled(req.enabled());
        return toDto(sources.save(s));
    }

    public CollectionLogDto runSource(Long id) {
        return collection.run(id);
    }

    @Transactional(readOnly = true)
    public PageDto<CollectionLogDto> collectionLogs(int page, int size) {
        var r = collectionLogs.findRecent(PageRequest.of(Math.max(0, page), clamp(size)));
        return new PageDto<>(r.map(l -> new CollectionLogDto(l.getId(), l.getSource().getId(), l.getSource().getName(),
                l.getStartedAt(), l.getFinishedAt(), l.getStatus(), l.getFetchedCount(), l.getInsertedCount(),
                l.getUpdatedCount(), l.getDuplicateCount(), l.getErrorMessage())).getContent(),
                r.getNumber(), r.getSize(), r.getTotalElements(), r.getTotalPages());
    }

    @Transactional(readOnly = true)
    public PageDto<VerificationLogDto> verificationLogs(int page, int size) {
        var r = verificationLogs.findRecent(PageRequest.of(Math.max(0, page), clamp(size)));
        return new PageDto<>(r.map(v -> new VerificationLogDto(v.getId(), v.getJob().getId(), v.getJob().getTitle(),
                v.getCheckedAt(), v.getResultStatus(), v.getHttpStatus(), v.getFinalUrl(), v.getRedirectCount(), v.getDetail())).getContent(),
                r.getNumber(), r.getSize(), r.getTotalElements(), r.getTotalPages());
    }

    // ---- duplicates & expired ----

    @Transactional(readOnly = true)
    public List<DuplicateGroupDto> duplicates() {
        List<String> fps = jobs.findDuplicateFingerprints();
        if (fps.isEmpty()) return List.of();
        List<Long> ids = jobs.findActiveIdsByFingerprints(fps);
        Map<String, List<JobSummaryDto>> grouped = new LinkedHashMap<>();
        for (Job j : jobs.findAllWithDetails(ids)) {
            grouped.computeIfAbsent(j.getFingerprint(), k -> new ArrayList<>()).add(mapper.toSummary(j, null, false));
        }
        return grouped.entrySet().stream().map(e -> new DuplicateGroupDto(e.getKey(), e.getValue())).toList();
    }

    /** Keeps one job active and marks the others as duplicates of it (nothing is deleted, history is preserved). */
    @Transactional
    public void mergeDuplicates(MergeDuplicatesRequest req) {
        Job keep = jobs.findById(req.keepJobId()).orElseThrow(() -> ApiException.notFound("Job"));
        for (Long id : req.duplicateIds()) {
            if (id.equals(keep.getId())) continue;
            Job d = jobs.findById(id).orElseThrow(() -> ApiException.notFound("Job " + id));
            d.setStatus(JobStatus.DUPLICATE);
            d.setDuplicateOf(keep.getId());
            jobs.save(d);
        }
    }

    @Transactional(readOnly = true)
    public PageDto<JobSummaryDto> expired(int page, int size) {
        var r = jobs.findByStatusIn(List.of(JobStatus.EXPIRED, JobStatus.UNAVAILABLE),
                PageRequest.of(Math.max(0, page), clamp(size), org.springframework.data.domain.Sort.by("updatedAt").descending()));
        List<Long> ids = r.getContent().stream().map(Job::getId).toList();
        Map<Long, Job> byId = ids.isEmpty() ? Map.of() : jobs.findAllWithDetails(ids).stream().collect(Collectors.toMap(Job::getId, j -> j));
        List<JobSummaryDto> content = ids.stream().map(byId::get).filter(Objects::nonNull).map(j -> mapper.toSummary(j, null, false)).toList();
        return new PageDto<>(content, r.getNumber(), r.getSize(), r.getTotalElements(), r.getTotalPages());
    }

    public JobSummaryDto reverify(Long jobId) {
        verification.verify(jobId);
        return summary(jobId);
    }

    @Transactional(readOnly = true)
    public JobSummaryDto summary(Long jobId) {
        Job j = jobs.findOneWithDetails(jobId).orElseThrow(() -> ApiException.notFound("Job"));
        return mapper.toSummary(j, null, false);
    }

    @Transactional
    public void deleteJob(Long jobId) {
        if (!jobs.existsById(jobId)) throw ApiException.notFound("Job");
        if (saved.existsByJobId(jobId) || applications.existsByJobId(jobId)) {
            throw ApiException.conflict("Users have saved or tracked this job, so it cannot be deleted. It stays as expired/unavailable.");
        }
        verificationLogs.deleteByJobId(jobId);
        jobs.deleteById(jobId);
    }

    // ---- stats ----

    @Transactional(readOnly = true)
    public AdminStatsDto stats() {
        Map<String, Long> byStatus = new LinkedHashMap<>();
        for (ApplicationStatus s : ApplicationStatus.values()) byStatus.put(s.name(), 0L);
        long totalApps = 0;
        for (Object[] row : applications.countByStatus()) {
            byStatus.put(((ApplicationStatus) row[0]).name(), (Long) row[1]);
            totalApps += (Long) row[1];
        }
        Map<String, Long> bySource = new LinkedHashMap<>();
        for (Object[] row : jobs.countBySource()) bySource.put((String) row[0], (Long) row[1]);
        Map<String, Long> byVerification = new LinkedHashMap<>();
        for (Object[] row : jobs.countByVerification()) byVerification.put(String.valueOf(row[0]), (Long) row[1]);
        long expired = jobs.countByStatus(JobStatus.EXPIRED) + jobs.countByStatus(JobStatus.UNAVAILABLE);
        long active = jobs.countByStatus(JobStatus.ACTIVE);
        return new AdminStatsDto(users.count(), companies.count(), active + expired + jobs.countByStatus(JobStatus.DUPLICATE),
                active, expired, totalApps, byStatus, bySource, byVerification,
                collectionLogs.findFirstByOrderByStartedAtDesc().map(l -> l.getStartedAt()).orElse(null));
    }

    // ---- mapping ----

    private static int clamp(int size) {
        return Math.max(1, Math.min(100, size));
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    private static AdminUserDto toDto(User u) {
        return new AdminUserDto(u.getId(), u.getEmail(), u.getFullName(), u.getRole(), u.isEnabled(), u.getCreatedAt());
    }

    private static AdminCompanyDto toDto(Company c) {
        return new AdminCompanyDto(c.getId(), c.getName(), c.getSlug(), c.getWebsite(), c.getCareersDomain(), c.getAtsType(),
                c.getAtsBoardToken(), c.isApproved());
    }

    private static SourceDto toDto(JobSource s) {
        return new SourceDto(s.getId(), s.getName(), s.getType(), s.getBaseUrl(), s.isOfficial(), s.isEnabled(), s.getLastRunAt());
    }
}
