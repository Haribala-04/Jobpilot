package com.jobpilot.controller;

import com.jobpilot.dto.CommonDtos.CountDto;
import com.jobpilot.dto.DashboardDtos.DashboardSummaryDto;
import com.jobpilot.dto.DashboardDtos.SkillGapDto;
import com.jobpilot.dto.NotificationDtos.*;
import com.jobpilot.security.AuthUser;
import com.jobpilot.service.DashboardService;
import com.jobpilot.service.NotificationService;
import com.jobpilot.service.SkillGapService;
import com.jobpilot.service.WatchlistService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Dashboard, skill gap, notifications, preferences and the company watchlist. */
@RestController
@RequestMapping("/api/v1")
public class InsightsController {
    private final DashboardService dashboard;
    private final SkillGapService skillGap;
    private final NotificationService notifications;
    private final WatchlistService watchlist;

    public InsightsController(DashboardService dashboard, SkillGapService skillGap, NotificationService notifications,
                              WatchlistService watchlist) {
        this.dashboard = dashboard;
        this.skillGap = skillGap;
        this.notifications = notifications;
        this.watchlist = watchlist;
    }

    @GetMapping("/dashboard/summary")
    public DashboardSummaryDto summary(@AuthenticationPrincipal AuthUser me) {
        return dashboard.summary(me.id());
    }

    @GetMapping("/skill-gap")
    public SkillGapDto skillGap(@AuthenticationPrincipal AuthUser me, @RequestParam Long jobId) {
        return skillGap.forJob(me.id(), jobId);
    }

    @GetMapping("/skill-gap/overall")
    public SkillGapDto overall(@AuthenticationPrincipal AuthUser me) {
        return skillGap.overall(me.id());
    }

    @GetMapping("/notifications")
    public List<NotificationDto> notifications(@AuthenticationPrincipal AuthUser me, @RequestParam(defaultValue = "false") boolean unreadOnly) {
        return notifications.list(me.id(), unreadOnly);
    }

    @GetMapping("/notifications/unread-count")
    public CountDto unread(@AuthenticationPrincipal AuthUser me) {
        return new CountDto(notifications.unreadCount(me.id()));
    }

    @PutMapping("/notifications/{id}/read")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void read(@AuthenticationPrincipal AuthUser me, @PathVariable Long id) {
        notifications.markRead(me.id(), id);
    }

    @PutMapping("/notifications/read-all")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void readAll(@AuthenticationPrincipal AuthUser me) {
        notifications.markAllRead(me.id());
    }

    @GetMapping("/preferences")
    public PreferencesDto preferences(@AuthenticationPrincipal AuthUser me) {
        return notifications.preferences(me.id());
    }

    @PutMapping("/preferences")
    public PreferencesDto updatePreferences(@AuthenticationPrincipal AuthUser me, @Valid @RequestBody PreferencesDto body) {
        return notifications.updatePreferences(me.id(), body);
    }

    @GetMapping("/watchlist")
    public List<WatchlistDto> watchlist(@AuthenticationPrincipal AuthUser me) {
        return watchlist.list(me.id());
    }

    @PostMapping("/watchlist/{companyId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void watch(@AuthenticationPrincipal AuthUser me, @PathVariable Long companyId) {
        watchlist.add(me.id(), companyId);
    }

    @DeleteMapping("/watchlist/{companyId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unwatch(@AuthenticationPrincipal AuthUser me, @PathVariable Long companyId) {
        watchlist.remove(me.id(), companyId);
    }
}
