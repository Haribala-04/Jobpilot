package com.jobpilot.entity;

import com.jobpilot.enums.CollectionStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "job_collection_logs")
public class JobCollectionLog extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "source_id") private JobSource source;

    @Column(name = "started_at", nullable = false) private Instant startedAt = Instant.now();
    @Column(name = "finished_at") private Instant finishedAt;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20) private CollectionStatus status = CollectionStatus.RUNNING;
    @Column(name = "fetched_count") private int fetchedCount;
    @Column(name = "inserted_count") private int insertedCount;
    @Column(name = "updated_count") private int updatedCount;
    @Column(name = "duplicate_count") private int duplicateCount;
    @Column(name = "error_message", length = 2000) private String errorMessage;
}
