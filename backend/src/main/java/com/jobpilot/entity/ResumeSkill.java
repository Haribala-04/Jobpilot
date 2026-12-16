package com.jobpilot.entity;

import com.jobpilot.enums.SkillSource;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "resume_skills", uniqueConstraints = @UniqueConstraint(name = "uk_resume_skill", columnNames = {"resume_id", "skill_id"}))
public class ResumeSkill extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "resume_id")
    private Resume resume;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "skill_id")
    private Skill skill;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SkillSource source = SkillSource.DETECTED;

    @Column(nullable = false)
    private boolean confirmed;
}
