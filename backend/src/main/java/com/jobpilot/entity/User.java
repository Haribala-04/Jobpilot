package com.jobpilot.entity;

import com.jobpilot.enums.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "users", uniqueConstraints = @UniqueConstraint(name = "uk_users_email", columnNames = "email"))
public class User extends BaseEntity {
    @Column(nullable = false)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role = Role.JOB_SEEKER;

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;
}
