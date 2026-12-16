package com.jobpilot.service;

import com.jobpilot.dto.ProfileDtos.ProfileDto;
import com.jobpilot.entity.CandidateProfile;
import com.jobpilot.entity.Skill;
import com.jobpilot.entity.User;
import com.jobpilot.exception.ApiException;
import com.jobpilot.repository.CandidateProfileRepository;
import com.jobpilot.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ProfileService {
    private final CandidateProfileRepository profiles;
    private final UserRepository users;
    private final SkillService skillService;

    public ProfileService(CandidateProfileRepository profiles, UserRepository users, SkillService skillService) {
        this.profiles = profiles;
        this.users = users;
        this.skillService = skillService;
    }

    @Transactional(readOnly = true)
    public ProfileDto get(Long userId) {
        CandidateProfile p = profiles.findWithDetailsByUserId(userId).orElseThrow(() -> ApiException.notFound("Profile"));
        return toDto(p, p.getUser().getEmail());
    }

    @Transactional
    public ProfileDto update(Long userId, ProfileDto in) {
        CandidateProfile p = profiles.findWithDetailsByUserId(userId).orElseThrow(() -> ApiException.notFound("Profile"));
        if (in.expectedSalaryMin() != null && in.expectedSalaryMax() != null && in.expectedSalaryMin() > in.expectedSalaryMax()) {
            throw ApiException.badRequest("Minimum expected salary cannot be higher than the maximum");
        }
        p.setFullName(in.fullName().trim());
        p.setPhone(blankToNull(in.phone()));
        p.setCurrentLocation(blankToNull(in.currentLocation()));
        p.setQualification(blankToNull(in.qualification()));
        p.setCollegeName(blankToNull(in.collegeName()));
        p.setGraduationYear(in.graduationYear());
        p.setExperienceLevel(in.experienceLevel());
        p.setPreferredWorkMode(in.preferredWorkMode());
        p.setExpectedSalaryMin(in.expectedSalaryMin());
        p.setExpectedSalaryMax(in.expectedSalaryMax());
        p.setSalaryCurrency(blankToNull(in.salaryCurrency()));
        p.setGithubUrl(checkUrl(in.githubUrl(), "GitHub"));
        p.setLinkedinUrl(checkUrl(in.linkedinUrl(), "LinkedIn"));

        p.getSkills().clear();
        p.getSkills().addAll(skillService.resolveAll(in.skills()));
        replace(p.getPreferredRoles(), in.preferredRoles());
        replace(p.getPreferredLocations(), in.preferredLocations());
        profiles.save(p);

        User u = p.getUser();
        u.setFullName(p.getFullName());
        users.save(u);
        return toDto(p, u.getEmail());
    }

    /** Adds skills to the profile without removing existing ones (used when a resume review is confirmed). */
    @Transactional
    public void mergeSkills(Long userId, Collection<String> names) {
        CandidateProfile p = profiles.findWithDetailsByUserId(userId).orElseThrow(() -> ApiException.notFound("Profile"));
        p.getSkills().addAll(skillService.resolveAll(names));
        profiles.save(p);
    }

    private static void replace(Set<String> target, List<String> source) {
        target.clear();
        if (source == null) return;
        for (String s : source) {
            if (s != null && !s.isBlank() && target.size() < 20) target.add(s.trim());
        }
    }

    private static String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    private static String checkUrl(String url, String label) {
        if (url == null || url.isBlank()) return null;
        String u = url.trim();
        if (!u.matches("(?i)^https?://[^\\s]+$")) {
            throw ApiException.badRequest(label + " URL must start with http:// or https://");
        }
        return u;
    }

    static ProfileDto toDto(CandidateProfile p, String email) {
        List<String> skills = p.getSkills().stream().map(Skill::getName)
                .sorted(String.CASE_INSENSITIVE_ORDER).collect(Collectors.toList());
        return new ProfileDto(p.getFullName(), email, p.getPhone(), p.getCurrentLocation(), p.getQualification(),
                p.getCollegeName(), p.getGraduationYear(), p.getExperienceLevel(), skills,
                new ArrayList<>(p.getPreferredRoles()), new ArrayList<>(p.getPreferredLocations()),
                p.getPreferredWorkMode(), p.getExpectedSalaryMin(), p.getExpectedSalaryMax(), p.getSalaryCurrency(),
                p.getGithubUrl(), p.getLinkedinUrl());
    }
}
