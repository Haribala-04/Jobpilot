package com.jobpilot.repository;

import com.jobpilot.entity.ResumeSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ResumeSkillRepository extends JpaRepository<ResumeSkill, Long> {
    List<ResumeSkill> findByResumeId(Long resumeId);

    @Modifying
    @Query("delete from ResumeSkill rs where rs.resume.id = :resumeId")
    void deleteByResumeId(@Param("resumeId") Long resumeId);
}
