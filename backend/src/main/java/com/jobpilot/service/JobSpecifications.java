package com.jobpilot.service;

import com.jobpilot.entity.Job;
import com.jobpilot.entity.JobSkill;
import com.jobpilot.enums.JobStatus;
import jakarta.persistence.criteria.*;
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Builds the dynamic WHERE clause for job search. All values are bound parameters (no string concatenation). */
final class JobSpecifications {
    private static final char ESC = '!';

    private JobSpecifications() {}

    static Specification<Job> from(JobSearchParams p) {
        return (root, query, cb) -> {
            List<Predicate> ps = new ArrayList<>();

            if (p.verification() == null) {
                ps.add(cb.equal(root.get("status"), JobStatus.ACTIVE));
            } else {
                ps.add(cb.notEqual(root.get("status"), JobStatus.DUPLICATE));
                ps.add(cb.equal(root.get("verificationStatus"), p.verification()));
            }
            if (has(p.q())) ps.add(cb.like(cb.lower(root.get("title")), like(p.q()), ESC));
            if (has(p.company())) {
                Join<Object, Object> company = root.join("company", JoinType.INNER);
                ps.add(cb.like(cb.lower(company.get("name")), like(p.company()), ESC));
            }
            if (p.skills() != null) {
                for (String skill : p.skills()) {
                    if (!has(skill)) continue;
                    Subquery<Long> sq = query.subquery(Long.class);
                    Root<JobSkill> js = sq.from(JobSkill.class);
                    sq.select(js.get("id")).where(
                            cb.equal(js.get("job"), root),
                            cb.equal(cb.lower(js.get("skill").get("name")), skill.trim().toLowerCase(Locale.ROOT)));
                    ps.add(cb.exists(sq));
                }
            }
            if (has(p.location())) ps.add(cb.like(cb.lower(root.get("location")), like(p.location()), ESC));
            if (p.exp() != null) {
                ps.add(cb.or(cb.isNull(root.get("experienceMinYears")), cb.le(root.get("experienceMinYears"), p.exp())));
            }
            if (p.gradYear() != null) {
                ps.add(cb.or(cb.isNull(root.get("gradYearMin")), cb.le(root.get("gradYearMin"), p.gradYear())));
                ps.add(cb.or(cb.isNull(root.get("gradYearMax")), cb.ge(root.get("gradYearMax"), p.gradYear())));
            }
            if (has(p.type())) ps.add(cb.equal(cb.lower(root.get("employmentType")), p.type().trim().toLowerCase(Locale.ROOT)));
            if (p.mode() != null) ps.add(cb.equal(root.get("workMode"), p.mode()));
            if (p.salaryMin() != null) {
                ps.add(cb.isNotNull(root.get("salaryMax")));
                ps.add(cb.ge(root.get("salaryMax"), p.salaryMin()));
            }
            if (p.salaryMax() != null) {
                ps.add(cb.isNotNull(root.get("salaryMin")));
                ps.add(cb.le(root.get("salaryMin"), p.salaryMax()));
            }
            if (p.postedWithin() != null && p.postedWithin() > 0) {
                Instant cutoff = Instant.now().minus(p.postedWithin(), ChronoUnit.DAYS);
                ps.add(cb.or(
                        cb.greaterThanOrEqualTo(root.<Instant>get("postedAt"), cutoff),
                        cb.and(cb.isNull(root.get("postedAt")), cb.greaterThanOrEqualTo(root.<Instant>get("firstSeenAt"), cutoff))));
            }
            return cb.and(ps.toArray(new Predicate[0]));
        };
    }

    private static boolean has(String s) {
        return s != null && !s.isBlank();
    }

    private static String like(String s) {
        String escaped = s.trim().toLowerCase(Locale.ROOT).replace("!", "!!").replace("%", "!%").replace("_", "!_");
        return "%" + escaped + "%";
    }
}
