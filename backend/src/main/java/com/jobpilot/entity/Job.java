package com.jobpilot.entity;

import com.jobpilot.enums.JobStatus;
import com.jobpilot.enums.VerificationStatus;
import com.jobpilot.enums.WorkMode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "jobs",
        uniqueConstraints = @UniqueConstraint(name = "uk_job_source_ext", columnNames = {"source_id", "external_job_id"}),
        indexes = {
                @Index(name = "idx_job_fingerprint", columnList = "fingerprint"),
                @Index(name = "idx_job_status_posted", columnList = "status, posted_at"),
                @Index(name = "idx_job_title", columnList = "title")})
public class Job extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "company_id")
    private Company company;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "source_id")
    private JobSource source;

    @Column(name = "external_job_id", nullable = false, length = 120) private String externalJobId;
    @Column(nullable = false, length = 300) private String title;

    @Column(columnDefinition = "LONGTEXT")
    private String description;

    @Column(length = 300) private String location;

    @Enumerated(EnumType.STRING)
    @Column(name = "work_mode", length = 20)
    private WorkMode workMode;

    @Column(name = "employment_type", length = 60) private String employmentType;
    @Column(name = "experience_min_years") private Integer experienceMinYears;
    @Column(name = "experience_max_years") private Integer experienceMaxYears;
    @Column(name = "qualification_required", length = 200) private String qualificationRequired;
    @Column(name = "grad_year_min") private Integer gradYearMin;
    @Column(name = "grad_year_max") private Integer gradYearMax;
    @Column(name = "salary_min") private Long salaryMin;
    @Column(name = "salary_max") private Long salaryMax;
    @Column(name = "salary_currency", length = 8) private String salaryCurrency;
    @Column(name = "application_url", length = 1000) private String applicationUrl;
    @Column(name = "posted_at") private Instant postedAt;
    @Column(nullable = false, length = 64) private String fingerprint;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private JobStatus status = JobStatus.ACTIVE;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false, length = 30)
    private VerificationStatus verificationStatus = VerificationStatus.UNVERIFIED;

    @Column(name = "last_verified_at") private Instant lastVerifiedAt;
    @Column(name = "first_seen_at", nullable = false) private Instant firstSeenAt = Instant.now();
    @Column(name = "last_seen_at", nullable = false) private Instant lastSeenAt = Instant.now();
    /** Consecutive collection runs in which this job was absent from its official source. */
    @Column(name = "missed_runs", nullable = false) private int missedRuns;
    @Column(name = "duplicate_of") private Long duplicateOf;

    @OneToMany(mappedBy = "job", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<JobSkill> skills = new ArrayList<>();
}
