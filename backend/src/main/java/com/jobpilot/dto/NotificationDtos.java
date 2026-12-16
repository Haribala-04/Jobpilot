package com.jobpilot.dto;

import com.jobpilot.enums.NotificationType;
import com.jobpilot.enums.ThemePreference;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import java.time.Instant;

public final class NotificationDtos {
    private NotificationDtos() {}

    public record NotificationDto(Long id, NotificationType type, String title, String message, String link,
                                  boolean read, Instant createdAt) {}

    public record PreferencesDto(ThemePreference theme, boolean inAppEnabled, boolean emailDailyDigest,
                                 boolean emailHighMatch, boolean emailReminders,
                                 @Min(0) @Max(100) int highMatchThreshold) {}

    public record WatchlistDto(Long companyId, String companyName, long openJobs) {}
}
