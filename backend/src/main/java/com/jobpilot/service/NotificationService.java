package com.jobpilot.service;

import com.jobpilot.dto.NotificationDtos.NotificationDto;
import com.jobpilot.dto.NotificationDtos.PreferencesDto;
import com.jobpilot.entity.Notification;
import com.jobpilot.entity.UserPreference;
import com.jobpilot.enums.NotificationType;
import com.jobpilot.exception.ApiException;
import com.jobpilot.repository.NotificationRepository;
import com.jobpilot.repository.UserPreferenceRepository;
import com.jobpilot.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * In-app notifications and notification preferences.
 * Email delivery is not implemented: the email_* preferences are stored for a future mail integration.
 */
@Service
public class NotificationService {
    private final NotificationRepository notifications;
    private final UserPreferenceRepository preferences;
    private final UserRepository users;

    public NotificationService(NotificationRepository notifications, UserPreferenceRepository preferences, UserRepository users) {
        this.notifications = notifications;
        this.preferences = preferences;
        this.users = users;
    }

    @Transactional
    public void notify(Long userId, NotificationType type, String title, String message, String link) {
        UserPreference pref = preferences.findByUserId(userId).orElse(null);
        if (pref != null && !pref.isInAppEnabled()) return;
        Notification n = new Notification();
        n.setUser(users.getReferenceById(userId));
        n.setType(type);
        n.setTitle(truncate(title, 200));
        n.setMessage(truncate(message, 1000));
        n.setLink(link);
        notifications.save(n);
    }

    @Transactional(readOnly = true)
    public List<NotificationDto> list(Long userId, boolean unreadOnly) {
        var list = unreadOnly ? notifications.findTop100ByUserIdAndSeenFalseOrderByCreatedAtDescIdDesc(userId)
                : notifications.findTop100ByUserIdOrderByCreatedAtDescIdDesc(userId);
        return list.stream().map(n -> new NotificationDto(n.getId(), n.getType(), n.getTitle(), n.getMessage(), n.getLink(),
                n.isSeen(), n.getCreatedAt())).toList();
    }

    @Transactional(readOnly = true)
    public long unreadCount(Long userId) {
        return notifications.countByUserIdAndSeenFalse(userId);
    }

    @Transactional
    public void markRead(Long userId, Long id) {
        Notification n = notifications.findByIdAndUserId(id, userId).orElseThrow(() -> ApiException.notFound("Notification"));
        n.setSeen(true);
        notifications.save(n);
    }

    @Transactional
    public void markAllRead(Long userId) {
        notifications.markAllSeen(userId);
    }

    // ---- preferences ----

    @Transactional
    public PreferencesDto preferences(Long userId) {
        return toDto(getOrCreate(userId));
    }

    @Transactional
    public PreferencesDto updatePreferences(Long userId, PreferencesDto in) {
        UserPreference p = getOrCreate(userId);
        if (in.theme() != null) p.setTheme(in.theme());
        p.setInAppEnabled(in.inAppEnabled());
        p.setEmailDailyDigest(in.emailDailyDigest());
        p.setEmailHighMatch(in.emailHighMatch());
        p.setEmailReminders(in.emailReminders());
        p.setHighMatchThreshold(in.highMatchThreshold());
        return toDto(preferences.save(p));
    }

    @Transactional(readOnly = true)
    public int highMatchThreshold(Long userId) {
        return preferences.findByUserId(userId).map(UserPreference::getHighMatchThreshold).orElse(75);
    }

    private UserPreference getOrCreate(Long userId) {
        return preferences.findByUserId(userId).orElseGet(() -> {
            UserPreference p = new UserPreference();
            p.setUser(users.getReferenceById(userId));
            return preferences.save(p);
        });
    }

    private static PreferencesDto toDto(UserPreference p) {
        return new PreferencesDto(p.getTheme(), p.isInAppEnabled(), p.isEmailDailyDigest(), p.isEmailHighMatch(),
                p.isEmailReminders(), p.getHighMatchThreshold());
    }

    private static String truncate(String s, int max) {
        return s == null ? null : (s.length() > max ? s.substring(0, max) : s);
    }
}
