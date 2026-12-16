package com.jobpilot.repository;

import com.jobpilot.entity.Resume;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ResumeRepository extends JpaRepository<Resume, Long> {
    List<Resume> findByUserIdOrderByVersionNoDesc(Long userId);

    Optional<Resume> findByIdAndUserId(Long id, Long userId);

    Optional<Resume> findFirstByUserIdAndActiveTrue(Long userId);

    boolean existsByUserId(Long userId);

    @Query("select coalesce(max(r.versionNo), 0) from Resume r where r.user.id = :userId")
    int maxVersion(@Param("userId") Long userId);

    @Modifying
    @Query("update Resume r set r.active = false where r.user.id = :userId")
    void deactivateAll(@Param("userId") Long userId);
}
