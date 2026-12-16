package com.jobpilot.repository;

import com.jobpilot.entity.Company;
import com.jobpilot.enums.AtsType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CompanyRepository extends JpaRepository<Company, Long> {
    Optional<Company> findBySlug(String slug);

    boolean existsByAtsTypeAndAtsBoardToken(AtsType atsType, String atsBoardToken);

    List<Company> findByApprovedTrueOrderByNameAsc();

    List<Company> findByAtsTypeAndApprovedTrueAndAtsBoardTokenIsNotNull(AtsType atsType);
}
