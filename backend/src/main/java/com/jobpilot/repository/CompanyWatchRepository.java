package com.jobpilot.repository;

import com.jobpilot.entity.CompanyWatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Set;

public interface CompanyWatchRepository extends JpaRepository<CompanyWatch, Long> {
    @Query("select w from CompanyWatch w join fetch w.company where w.user.id = :userId order by w.company.name")
    List<CompanyWatch> findByUser(@Param("userId") Long userId);

    @Query("select w.company.id from CompanyWatch w where w.user.id = :userId")
    Set<Long> findCompanyIdsByUserId(@Param("userId") Long userId);

    @Query("select w from CompanyWatch w join fetch w.user where w.company.id = :companyId")
    List<CompanyWatch> findByCompany(@Param("companyId") Long companyId);

    boolean existsByUserIdAndCompanyId(Long userId, Long companyId);

    @Modifying
    @Query("delete from CompanyWatch w where w.user.id = :userId and w.company.id = :companyId")
    void deleteByUserIdAndCompanyId(@Param("userId") Long userId, @Param("companyId") Long companyId);
}
