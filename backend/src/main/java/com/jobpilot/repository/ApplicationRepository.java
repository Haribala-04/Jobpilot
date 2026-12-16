package com.jobpilot.repository;

import com.jobpilot.entity.Application;
import com.jobpilot.enums.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    @Query("select a from Application a join fetch a.job j join fetch j.company where a.user.id = :userId order by a.updatedAt desc")
    List<Application> findByUser(@Param("userId") Long userId);

    @Query("select a from Application a join fetch a.job j join fetch j.company where a.id = :id and a.user.id = :userId")
    Optional<Application> findByIdAndUser(@Param("id") Long id, @Param("userId") Long userId);

    Optional<Application> findByUserIdAndJobId(Long userId, Long jobId);

    boolean existsByJobId(Long jobId);

    @Query("select a.status, count(a) from Application a where a.user.id = :userId group by a.status")
    List<Object[]> countByStatusForUser(@Param("userId") Long userId);

    @Query("select a.status, count(a) from Application a group by a.status")
    List<Object[]> countByStatus();

    @Query("select a from Application a join fetch a.user join fetch a.job j join fetch j.company " +
            "where a.reminderAt is not null and a.reminderAt <= :now and a.reminderSent = false")
    List<Application> findDueReminders(@Param("now") Instant now);

    @Query("select a from Application a join fetch a.user join fetch a.job j join fetch j.company " +
            "where a.interviewAt is not null and a.interviewAt > :now and a.interviewAt <= :until and a.interviewReminderSent = false")
    List<Application> findUpcomingInterviews(@Param("now") Instant now, @Param("until") Instant until);

    long countByStatusIn(java.util.Collection<ApplicationStatus> statuses);
}
