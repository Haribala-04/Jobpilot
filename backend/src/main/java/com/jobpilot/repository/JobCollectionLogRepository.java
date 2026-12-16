package com.jobpilot.repository;

import com.jobpilot.entity.JobCollectionLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface JobCollectionLogRepository extends JpaRepository<JobCollectionLog, Long> {
    @Query(value = "select l from JobCollectionLog l join fetch l.source order by l.startedAt desc",
            countQuery = "select count(l) from JobCollectionLog l")
    Page<JobCollectionLog> findRecent(Pageable pageable);

    Optional<JobCollectionLog> findFirstByOrderByStartedAtDesc();
}
