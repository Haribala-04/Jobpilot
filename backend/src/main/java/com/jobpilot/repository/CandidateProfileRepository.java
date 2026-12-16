package com.jobpilot.repository;

import com.jobpilot.entity.CandidateProfile;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CandidateProfileRepository extends JpaRepository<CandidateProfile, Long> {
    @EntityGraph(attributePaths = {"skills", "preferredRoles", "preferredLocations"})
    Optional<CandidateProfile> findWithDetailsByUserId(Long userId);

    Optional<CandidateProfile> findByUserId(Long userId);

    @EntityGraph(attributePaths = {"skills", "preferredRoles", "preferredLocations", "user"})
    List<CandidateProfile> findAllWithDetailsBy();
}
