package com.jobpilot.entity;

import com.jobpilot.enums.AtsType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "job_sources", uniqueConstraints = @UniqueConstraint(name = "uk_source_type", columnNames = "type"))
public class JobSource extends BaseEntity {
    @Column(nullable = false, length = 100) private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AtsType type;

    @Column(name = "base_url") private String baseUrl;
    @Column(name = "is_official", nullable = false) private boolean official = true;
    @Column(nullable = false) private boolean enabled = true;
    @Column(name = "last_run_at") private Instant lastRunAt;
}
