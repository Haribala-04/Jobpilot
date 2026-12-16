package com.jobpilot.repository;

import com.jobpilot.entity.JobSource;
import com.jobpilot.enums.AtsType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JobSourceRepository extends JpaRepository<JobSource, Long> {
    Optional<JobSource> findByType(AtsType type);

    List<JobSource> findByEnabledTrue();
}
