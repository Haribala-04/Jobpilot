package com.jobpilot.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.jobpilot.enums.AtsType;
import com.jobpilot.util.HtmlText;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/** Greenhouse Job Board API (public): https://boards-api.greenhouse.io/v1/boards/{token}/jobs?content=true */
@Component
public class GreenhouseAdapter implements JobSourceAdapter {
    private final HttpJson http;

    public GreenhouseAdapter(HttpJson http) {
        this.http = http;
    }

    @Override
    public AtsType type() {
        return AtsType.GREENHOUSE;
    }

    @Override
    public List<JobCandidate> fetchJobs(String boardToken) throws SourceFetchException {
        String token = HttpJson.requireToken(boardToken);
        JsonNode root = http.get("https://boards-api.greenhouse.io/v1/boards/" + token + "/jobs?content=true");
        List<JobCandidate> out = new ArrayList<>();
        for (JsonNode j : root.path("jobs")) {
            String id = j.path("id").asText("");
            String title = j.path("title").asText("");
            String url = j.path("absolute_url").asText("");
            if (id.isEmpty() || title.isEmpty() || url.isEmpty()) continue;   // never fabricate missing fields
            String html = j.path("content").asText("");
            Long min = null, max = null;
            String currency = null;
            JsonNode pay = j.path("pay_input_ranges");
            if (pay.isArray() && pay.size() > 0) {
                JsonNode r = pay.get(0);
                if (r.hasNonNull("min_cents") && r.hasNonNull("max_cents")) {
                    min = r.get("min_cents").asLong() / 100;
                    max = r.get("max_cents").asLong() / 100;
                    currency = r.path("currency_type").asText(null);
                }
            }
            out.add(new JobCandidate(id, title, j.path("location").path("name").asText(null), html,
                    HtmlText.strip(html), url, parse(j.path("first_published").asText(null), j.path("updated_at").asText(null)),
                    null, null, min, max, currency));
        }
        return out;
    }

    private static Instant parse(String... candidates) {
        for (String c : candidates) {
            if (c == null || c.isBlank()) continue;
            try {
                return OffsetDateTime.parse(c).toInstant();
            } catch (RuntimeException ignored) {
                // try next candidate
            }
        }
        return null;
    }
}
