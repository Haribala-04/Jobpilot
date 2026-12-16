package com.jobpilot.entity;

import com.jobpilot.enums.ResumeStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "resumes", uniqueConstraints = @UniqueConstraint(name = "uk_resume_user_version", columnNames = {"user_id", "version_no"}))
public class Resume extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "version_no", nullable = false) private int versionNo;
    @Column(name = "original_filename", nullable = false) private String originalFilename;
    @Column(name = "stored_path", nullable = false, length = 500) private String storedPath;
    @Column(name = "content_type", length = 120) private String contentType;
    @Column(name = "file_size") private long fileSize;
    @Column(length = 64) private String sha256;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ResumeStatus status = ResumeStatus.UPLOADED;

    @Column(name = "is_active", nullable = false) private boolean active;

    @Column(name = "parsed_json", columnDefinition = "LONGTEXT")
    private String parsedJson;

    @Column(name = "uploaded_at", nullable = false) private Instant uploadedAt = Instant.now();
}
