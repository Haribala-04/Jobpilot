package com.jobpilot.service;

import com.jobpilot.entity.Skill;
import com.jobpilot.enums.SkillCategory;
import com.jobpilot.parser.SkillDef;
import com.jobpilot.parser.SkillExtractor;
import com.jobpilot.repository.SkillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;

/** Resolves free-text skill names to rows of the normalised skills table, creating user-entered ones on demand. */
@Service
public class SkillService {
    private final SkillRepository skills;
    private final SkillExtractor extractor;

    public SkillService(SkillRepository skills, SkillExtractor extractor) {
        this.skills = skills;
        this.extractor = extractor;
    }

    @Transactional
    public Skill resolve(String rawName) {
        String cleaned = rawName == null ? "" : rawName.trim().replaceAll("\\s+", " ");
        if (cleaned.isEmpty()) return null;
        if (cleaned.length() > 60) cleaned = cleaned.substring(0, 60);
        Optional<SkillDef> def = extractor.lookup(cleaned);
        String canonical = def.map(SkillDef::name).orElse(cleaned);
        SkillCategory category = def.map(SkillDef::category).orElse(SkillCategory.OTHER);
        final String name = canonical;
        return skills.findByNameIgnoreCase(name).orElseGet(() -> {
            Skill s = new Skill();
            s.setName(name);
            s.setCategory(category);
            return skills.save(s);
        });
    }

    @Transactional
    public Set<Skill> resolveAll(Collection<String> names) {
        Set<Skill> out = new LinkedHashSet<>();
        if (names == null) return out;
        for (String n : names) {
            Skill s = resolve(n);
            if (s != null) out.add(s);
        }
        return out;
    }

    @Transactional(readOnly = true)
    public Optional<Skill> find(String canonicalName) {
        return skills.findByNameIgnoreCase(canonicalName);
    }
}
