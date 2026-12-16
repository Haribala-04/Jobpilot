package com.jobpilot.entity;

import com.jobpilot.enums.AtsType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "companies", uniqueConstraints = @UniqueConstraint(name = "uk_company_slug", columnNames = "slug"))
public class Company extends BaseEntity {
    @Column(nullable = false, length = 200) private String name;
    @Column(nullable = false, length = 220) private String slug;
    private String website;
    @Column(name = "careers_domain") private String careersDomain;

    @Enumerated(EnumType.STRING)
    @Column(name = "ats_type", nullable = false, length = 20)
    private AtsType atsType = AtsType.OTHER;

    @Column(name = "ats_board_token", length = 150) private String atsBoardToken;
    @Column(name = "logo_url") private String logoUrl;
    @Column(name = "is_approved", nullable = false) private boolean approved = true;
}
