package com.jobpilot.entity;

import com.jobpilot.enums.ApplicationStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "application_history")
public class ApplicationHistory extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "application_id") private Application application;

    @Enumerated(EnumType.STRING) @Column(name = "from_status", length = 20) private ApplicationStatus fromStatus;
    @Enumerated(EnumType.STRING) @Column(name = "to_status", nullable = false, length = 20) private ApplicationStatus toStatus;
    @Column(length = 500) private String note;
    @Column(name = "changed_at", nullable = false) private Instant changedAt = Instant.now();
}
