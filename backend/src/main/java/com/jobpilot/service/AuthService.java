package com.jobpilot.service;

import com.jobpilot.dto.AuthDtos.*;
import com.jobpilot.dto.CommonDtos.MessageDto;
import com.jobpilot.entity.CandidateProfile;
import com.jobpilot.entity.PasswordResetToken;
import com.jobpilot.entity.User;
import com.jobpilot.entity.UserPreference;
import com.jobpilot.enums.Role;
import com.jobpilot.exception.ApiException;
import com.jobpilot.repository.CandidateProfileRepository;
import com.jobpilot.repository.PasswordResetTokenRepository;
import com.jobpilot.repository.UserPreferenceRepository;
import com.jobpilot.repository.UserRepository;
import com.jobpilot.security.JwtService;
import com.jobpilot.util.HashUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

@Service
public class AuthService {
    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final String GENERIC_RESET_MESSAGE =
            "If an account exists for that email, a password reset has been initiated.";

    private final UserRepository users;
    private final CandidateProfileRepository profiles;
    private final UserPreferenceRepository preferences;
    private final PasswordResetTokenRepository resetTokens;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final boolean devMode;
    private final SecureRandom random = new SecureRandom();
    private final String dummyHash;

    public AuthService(UserRepository users, CandidateProfileRepository profiles, UserPreferenceRepository preferences,
                       PasswordResetTokenRepository resetTokens, PasswordEncoder encoder, JwtService jwt,
                       @Value("${app.dev-mode:false}") boolean devMode) {
        this.users = users;
        this.profiles = profiles;
        this.preferences = preferences;
        this.resetTokens = resetTokens;
        this.encoder = encoder;
        this.jwt = jwt;
        this.devMode = devMode;
        this.dummyHash = encoder.encode("dummy-password-for-timing");
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("An account with this email already exists");
        }
        User user = createUser(email, req.password(), req.fullName().trim(), Role.JOB_SEEKER);
        return new AuthResponse(jwt.issue(user), toDto(user));
    }

    @Transactional
    public User createUser(String email, String rawPassword, String fullName, Role role) {
        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(encoder.encode(rawPassword));
        user.setFullName(fullName);
        user.setRole(role);
        user = users.save(user);

        CandidateProfile profile = new CandidateProfile();
        profile.setUser(user);
        profile.setFullName(fullName);
        profiles.save(profile);

        UserPreference pref = new UserPreference();
        pref.setUser(user);
        preferences.save(pref);
        return user;
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        User user = users.findByEmailIgnoreCase(req.email().trim()).orElse(null);
        // Always run a BCrypt comparison so response time does not reveal whether the email exists.
        boolean ok = encoder.matches(req.password(), user != null ? user.getPasswordHash() : dummyHash);
        if (user == null || !ok || !user.isEnabled()) throw new BadCredentialsException("Invalid credentials");
        return new AuthResponse(jwt.issue(user), toDto(user));
    }

    @Transactional(readOnly = true)
    public UserDto me(Long userId) {
        return toDto(users.findById(userId).orElseThrow(() -> ApiException.notFound("User")));
    }

    @Transactional
    public MessageDto forgotPassword(ForgotPasswordRequest req) {
        String devToken = null;
        User user = users.findByEmailIgnoreCase(req.email().trim()).orElse(null);
        if (user != null && user.isEnabled()) {
            byte[] bytes = new byte[32];
            random.nextBytes(bytes);
            String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
            PasswordResetToken t = new PasswordResetToken();
            t.setUser(user);
            t.setTokenHash(HashUtil.sha256(token));
            t.setExpiresAt(Instant.now().plus(Duration.ofMinutes(30)));
            resetTokens.save(t);
            if (devMode) devToken = token;
            log.info("Password reset requested for user id {} (email delivery is not configured in this build)", user.getId());
        }
        return new MessageDto(GENERIC_RESET_MESSAGE, devToken);
    }

    @Transactional
    public MessageDto resetPassword(ResetPasswordRequest req) {
        PasswordResetToken t = resetTokens.findByTokenHash(HashUtil.sha256(req.token().trim()))
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "This reset link is invalid or has expired"));
        if (t.getUsedAt() != null || t.getExpiresAt().isBefore(Instant.now())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "This reset link is invalid or has expired");
        }
        User user = t.getUser();
        user.setPasswordHash(encoder.encode(req.newPassword()));
        users.save(user);
        t.setUsedAt(Instant.now());
        resetTokens.save(t);
        return MessageDto.of("Password updated. You can now sign in.");
    }

    private static UserDto toDto(User u) {
        return new UserDto(u.getId(), u.getEmail(), u.getRole(), u.getFullName());
    }
}
