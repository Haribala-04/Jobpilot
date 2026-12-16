package com.jobpilot.entity;

import com.jobpilot.enums.SkillCategory;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "skills", uniqueConstraints = @UniqueConstraint(name = "uk_skills_name", columnNames = "name"))
public class Skill extends BaseEntity {
    @Column(nullable = false, length = 80)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SkillCategory category = SkillCategory.OTHER;

    /** Lower-case alternative spellings, e.g. "reactjs" for React. Stored in skill_aliases. */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "skill_aliases", joinColumns = @JoinColumn(name = "skill_id"),
            uniqueConstraints = @UniqueConstraint(name = "uk_skill_alias", columnNames = "alias"))
    @Column(name = "alias", length = 80)
    private Set<String> aliases = new LinkedHashSet<>();
}
