package com.jobpilot.controller;

import com.jobpilot.dto.ProfileDtos.ProfileDto;
import com.jobpilot.security.AuthUser;
import com.jobpilot.service.ProfileService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/profile")
public class ProfileController {
    private final ProfileService profiles;

    public ProfileController(ProfileService profiles) {
        this.profiles = profiles;
    }

    @GetMapping
    public ProfileDto get(@AuthenticationPrincipal AuthUser me) {
        return profiles.get(me.id());
    }

    @PutMapping
    public ProfileDto update(@AuthenticationPrincipal AuthUser me, @Valid @RequestBody ProfileDto body) {
        return profiles.update(me.id(), body);
    }
}
