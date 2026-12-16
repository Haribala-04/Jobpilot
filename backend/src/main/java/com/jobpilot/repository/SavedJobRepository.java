package com.jobpilot.repository;

import com.jobpilot.entity.SavedJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public interface SavedJobRepository extends JpaRepository<SavedJob, Long> {
    List<SavedJob> findByUserIdOrderByCreatedAtDesc(Long userId);

    boolean existsByUserIdAndJobId(Long userId, Long jobId);

    long countByUserId(Long userId);

    boolean existsByJobId(Long jobId);

    @Query("select s.job.id from SavedJob s where s.user.id = :userId")
    Set<Long> findJobIdsByUserId(@Param("userId") Long userId);

    @Query("select s.job.id from SavedJob s where s.user.id = :userId and s.job.id in :ids")
    Set<Long> findJobIdsByUserIdAndJobIdIn(@Param("userId") Long userId, @Param("ids") Collection<Long> ids);

    @Modifying
    @Query("delete from SavedJob s where s.user.id = :userId and s.job.id = :jobId")
    void deleteByUserIdAndJobId(@Param("userId") Long userId, @Param("jobId") Long jobId);
}
