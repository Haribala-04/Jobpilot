package com.jobpilot.config;

import com.jobpilot.entity.JobSource;
import com.jobpilot.entity.Skill;
import com.jobpilot.enums.AtsType;
import com.jobpilot.enums.Role;
import com.jobpilot.parser.SkillCatalogData;
import com.jobpilot.parser.SkillDef;
import com.jobpilot.repository.JobSourceRepository;
import com.jobpilot.repository.SkillRepository;
import com.jobpilot.repository.UserRepository;
import com.jobpilot.service.AuthService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

/**
 * Startup seeding of reference data only: the skill vocabulary and the supported official job sources.
 * It never creates jobs, companies or users, except an optional first admin from environment variables.
 */
@Component
public class DataInitializer implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final SkillRepository skills;
    private final JobSourceRepository sources;
    private final UserRepository users;
    private final AuthService auth;
    private final String adminEmail;
    private final String adminPassword;

    public DataInitializer(SkillRepository skills, JobSourceRepository sources, UserRepository users, AuthService auth,
                           @Value("${app.admin-bootstrap.email:}") String adminEmail,
                           @Value("${app.admin-bootstrap.password:}") String adminPassword) {
        this.skills = skills;
        this.sources = sources;
        this.users = users;
        this.auth = auth;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seedSkills();
        seedSources();
        bootstrapAdmin();
    }

    private void seedSkills() {
        int added = 0;
        for (SkillDef def : SkillCatalogData.defaults()) {
            if (skills.findByNameIgnoreCase(def.name()).isPresent()) continue;
            Skill s = new Skill();
            s.setName(def.name());
            s.setCategory(def.category());
            def.aliases().forEach(a -> s.getAliases().add(a.toLowerCase(Locale.ROOT)));
            skills.save(s);
            added++;
        }
        if (added > 0) log.info("Seeded {} skills", added);
    }

    private void seedSources() {
        seed(AtsType.GREENHOUSE, "Greenhouse Job Board API", "https://boards-api.greenhouse.io");
        seed(AtsType.LEVER, "Lever Postings API", "https://api.lever.co");
        seed(AtsType.ASHBY, "Ashby Job Posting API", "https://api.ashbyhq.com");
    }

    private void seed(AtsType type, String name, String baseUrl) {
        if (sources.findByType(type).isPresent()) return;
        JobSource s = new JobSource();
        s.setType(type);
        s.setName(name);
        s.setBaseUrl(baseUrl);
        s.setOfficial(true);
        s.setEnabled(true);
        sources.save(s);
    }

    private void bootstrapAdmin() {
        if (adminEmail == null || adminEmail.isBlank() || adminPassword == null || adminPassword.isBlank()) return;
        if (adminPassword.length() < 8) {
            log.warn("ADMIN_PASSWORD is shorter than 8 characters; admin account was not created");
            return;
        }
        if (users.existsByEmailIgnoreCase(adminEmail.trim())) return;
        auth.createUser(adminEmail.trim().toLowerCase(Locale.ROOT), adminPassword, "Administrator", Role.ADMIN);
        log.info("Created initial admin account {}", adminEmail.trim());
    }
}
