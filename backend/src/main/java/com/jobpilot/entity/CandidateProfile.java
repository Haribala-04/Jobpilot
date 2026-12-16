package com.jobpilot.entity;

import com.jobpilot.enums.ExperienceLevel;
import com.jobpilot.enums.WorkMode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.LinkedHashSet;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "candidate_profiles", uniqueConstraints = @UniqueConstraint(name = "uk_profile_user", columnNames = "user_id"))
public class CandidateProfile extends BaseEntity {
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "full_name", length = 150) private String fullName;
    @Column(length = 30) private String phone;
    @Column(name = "current_location", length = 150) private String currentLocation;
    @Column(length = 150) private String qualification;
    @Column(name = "college_name", length = 200) private String collegeName;
    @Column(name = "graduation_year") private Integer graduationYear;

    @Enumerated(EnumType.STRING)
    @Column(name = "experience_level", length = 20)
    private ExperienceLevel experienceLevel;

    @Enumerated(EnumType.STRING)
    @Column(name = "preferred_work_mode", length = 20)
    private WorkMode preferredWorkMode;

    @Column(name = "expected_salary_min") private Long expectedSalaryMin;
    @Column(name = "expected_salary_max") private Long expectedSalaryMax;
    @Column(name = "salary_currency", length = 8) private String salaryCurrency;
    @Column(name = "github_url") private String githubUrl;
    @Column(name = "linkedin_url") private String linkedinUrl;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "profile_skills", joinColumns = @JoinColumn(name = "profile_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id"))
    private Set<Skill> skills = new LinkedHashSet<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "profile_preferred_roles", joinColumns = @JoinColumn(name = "profile_id"))
    @Column(name = "value", length = 100)
    private Set<String> preferredRoles = new LinkedHashSet<>();

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "profile_preferred_locations", joinColumns = @JoinColumn(name = "profile_id"))
    @Column(name = "value", length = 100)
    private Set<String> preferredLocations = new LinkedHashSet<>();
}
