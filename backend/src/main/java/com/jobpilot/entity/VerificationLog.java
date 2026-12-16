package com.jobpilot.entity;

import com.jobpilot.enums.VerificationStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "verification_logs", indexes = @Index(name = "idx_vlog_job", columnList = "job_id"))
public class VerificationLog extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "job_id") private Job job;

    @Column(name = "checked_at", nullable = false) private Instant checkedAt = Instant.now();
    @Enumerated(EnumType.STRING) @Column(name = "result_status", nullable = false, length = 30) private VerificationStatus resultStatus;
    @Column(name = "http_status") private Integer httpStatus;
    @Column(name = "final_url", length = 1000) private String finalUrl;
    @Column(name = "redirect_count", nullable = false) private int redirectCount;
    @Column(length = 1000) private String detail;
}
