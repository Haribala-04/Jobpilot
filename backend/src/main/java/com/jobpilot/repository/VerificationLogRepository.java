package com.jobpilot.repository;

import com.jobpilot.entity.VerificationLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface VerificationLogRepository extends JpaRepository<VerificationLog, Long> {
    @org.springframework.data.jpa.repository.Modifying
    @Query("delete from VerificationLog v where v.job.id = :jobId")
    void deleteByJobId(@org.springframework.data.repository.query.Param("jobId") Long jobId);

    @Query(value = "select v from VerificationLog v join fetch v.job order by v.checkedAt desc",
            countQuery = "select count(v) from VerificationLog v")
    Page<VerificationLog> findRecent(Pageable pageable);
}
