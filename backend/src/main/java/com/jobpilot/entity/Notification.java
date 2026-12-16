package com.jobpilot.entity;

import com.jobpilot.enums.NotificationType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "notifications", indexes = @Index(name = "idx_notif_user_read", columnList = "user_id, is_read"))
public class Notification extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "user_id") private User user;

    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private NotificationType type;
    @Column(nullable = false, length = 200) private String title;
    @Column(length = 1000) private String message;
    @Column(length = 300) private String link;
    @Column(name = "is_read", nullable = false) private boolean seen;
}
