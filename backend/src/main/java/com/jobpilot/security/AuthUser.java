package com.jobpilot.security;

import com.jobpilot.enums.Role;

/** The authenticated principal placed in the SecurityContext by {@link JwtAuthFilter}. */
public record AuthUser(Long id, String email, Role role) {}
