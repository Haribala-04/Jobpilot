package com.jobpilot.service;

import com.jobpilot.entity.Application;
import com.jobpilot.enums.NotificationType;
import com.jobpilot.repository.ApplicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;

/** Turns reminders and upcoming interviews that the user entered into in-app notifications. */
@Service
public class ReminderService {
    private final ApplicationRepository applications;
    private final NotificationService notifications;

    public ReminderService(ApplicationRepository applications, NotificationService notifications) {
        this.applications = applications;
        this.notifications = notifications;
    }

    @Transactional
    public int processDue() {
        Instant now = Instant.now();
        int count = 0;
        for (Application a : applications.findDueReminders(now)) {
            notifications.notify(a.getUser().getId(), NotificationType.REMINDER,
                    "Reminder: " + a.getJob().getTitle(), "You set a reminder for your application to "
                            + a.getJob().getCompany().getName() + ".", "/app/applications");
            a.setReminderSent(true);
            applications.save(a);
            count++;
        }
        for (Application a : applications.findUpcomingInterviews(now, now.plus(Duration.ofHours(24)))) {
            notifications.notify(a.getUser().getId(), NotificationType.INTERVIEW,
                    "Interview within 24 hours", a.getJob().getTitle() + " at " + a.getJob().getCompany().getName()
                            + " (scheduled " + a.getInterviewAt() + ")", "/app/applications");
            a.setInterviewReminderSent(true);
            applications.save(a);
            count++;
        }
        return count;
    }
}
