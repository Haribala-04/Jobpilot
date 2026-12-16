package com.jobpilot.parser;

import com.jobpilot.enums.SkillCategory;

import java.util.List;

/** A canonical skill with the alternative spellings that should be recognised as the same skill. */
public record SkillDef(String name, SkillCategory category, List<String> aliases) {
    public static SkillDef of(String name, SkillCategory category, String... aliases) {
        return new SkillDef(name, category, List.of(aliases));
    }
}
