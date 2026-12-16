package com.jobpilot.entity;

import com.jobpilot.enums.ThemePreference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "user_preferences", uniqueConstraints = @UniqueConstraint(name = "uk_pref_user", columnNames = "user_id"))
public class UserPreference extends BaseEntity {
    @OneToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id") private User user;

    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 10) private ThemePreference theme = ThemePreference.SYSTEM;
    @Column(name = "in_app_enabled", nullable = false) private boolean inAppEnabled = true;
    @Column(name = "email_daily_digest", nullable = false) private boolean emailDailyDigest;
    @Column(name = "email_high_match", nullable = false) private boolean emailHighMatch;
    @Column(name = "email_reminders", nullable = false) private boolean emailReminders;
    @Column(name = "high_match_threshold", nullable = false) private int highMatchThreshold = 75;
}
