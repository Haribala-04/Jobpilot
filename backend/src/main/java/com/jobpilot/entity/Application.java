package com.jobpilot.entity;

import com.jobpilot.enums.ApplicationStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "applications", uniqueConstraints = @UniqueConstraint(name = "uk_app_user_job", columnNames = {"user_id", "job_id"}))
public class Application extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id") private User user;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "job_id") private Job job;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApplicationStatus status = ApplicationStatus.SAVED;

    @Column(name = "applied_on") private LocalDate appliedOn;
    @Column(length = 4000) private String notes;
    @Column(name = "interview_at") private Instant interviewAt;
    @Column(name = "reminder_at") private Instant reminderAt;
    @Column(name = "reminder_sent", nullable = false) private boolean reminderSent;
    @Column(name = "interview_reminder_sent", nullable = false) private boolean interviewReminderSent;
}
