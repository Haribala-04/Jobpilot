package com.jobpilot.repository;

import com.jobpilot.entity.Job;
import com.jobpilot.enums.JobStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface JobRepository extends JpaRepository<Job, Long>, JpaSpecificationExecutor<Job> {

    @Query("select distinct j from Job j join fetch j.company join fetch j.source " +
            "left join fetch j.skills js left join fetch js.skill where j.id in :ids")
    List<Job> findAllWithDetails(@Param("ids") Collection<Long> ids);

    @Query("select distinct j from Job j join fetch j.company join fetch j.source " +
            "left join fetch j.skills js left join fetch js.skill where j.id = :id")
    Optional<Job> findOneWithDetails(@Param("id") Long id);

    Optional<Job> findBySourceIdAndExternalJobId(Long sourceId, String externalJobId);

    List<Job> findByCompanyIdAndSourceIdAndStatusIn(Long companyId, Long sourceId, Collection<JobStatus> statuses);

    List<Job> findByFingerprintAndStatusAndSourceIdNot(String fingerprint, JobStatus status, Long sourceId);

    long countByStatus(JobStatus status);

    boolean existsByCompanyId(Long companyId);

    long countByStatusAndFirstSeenAtAfter(JobStatus status, Instant after);

    long countByCompanyIdAndStatus(Long companyId, JobStatus status);

    @Query("select j.id from Job j where j.status = :status order by j.firstSeenAt desc")
    List<Long> findIdsByStatusNewestFirst(@Param("status") JobStatus status, Pageable pageable);

    @Query("select j.fingerprint from Job j where j.status = com.jobpilot.enums.JobStatus.ACTIVE " +
            "group by j.fingerprint having count(j) > 1")
    List<String> findDuplicateFingerprints();

    @Query("select j.id from Job j where j.fingerprint in :fps and j.status = com.jobpilot.enums.JobStatus.ACTIVE")
    List<Long> findActiveIdsByFingerprints(@Param("fps") Collection<String> fps);

    @Query("select j.id from Job j where j.status = com.jobpilot.enums.JobStatus.ACTIVE " +
            "and (j.lastVerifiedAt is null or j.lastVerifiedAt < :before) order by j.lastVerifiedAt asc nulls first")
    List<Long> findIdsDueForVerification(@Param("before") Instant before, Pageable pageable);

    Page<Job> findByStatusIn(Collection<JobStatus> statuses, Pageable pageable);

    @Query("select j.location from Job j where j.status = com.jobpilot.enums.JobStatus.ACTIVE and j.location is not null " +
            "group by j.location order by count(j) desc")
    List<String> topLocations(Pageable pageable);

    @Query("select j.employmentType from Job j where j.status = com.jobpilot.enums.JobStatus.ACTIVE and j.employmentType is not null " +
            "group by j.employmentType order by count(j) desc")
    List<String> employmentTypes();

    @Query("select j.source.name, count(j) from Job j where j.status <> com.jobpilot.enums.JobStatus.DUPLICATE group by j.source.name")
    List<Object[]> countBySource();

    @Query("select j.verificationStatus, count(j) from Job j where j.status <> com.jobpilot.enums.JobStatus.DUPLICATE group by j.verificationStatus")
    List<Object[]> countByVerification();
}
