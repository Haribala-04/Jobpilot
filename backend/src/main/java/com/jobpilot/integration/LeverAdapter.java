package com.jobpilot.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.jobpilot.enums.AtsType;
import com.jobpilot.util.HtmlText;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** Lever Postings API (public): https://api.lever.co/v0/postings/{company}?mode=json */
@Component
public class LeverAdapter implements JobSourceAdapter {
    private final HttpJson http;

    public LeverAdapter(HttpJson http) {
        this.http = http;
    }

    @Override
    public AtsType type() {
        return AtsType.LEVER;
    }

    @Override
    public List<JobCandidate> fetchJobs(String boardToken) throws SourceFetchException {
        String token = HttpJson.requireToken(boardToken);
        JsonNode root = http.get("https://api.lever.co/v0/postings/" + token + "?mode=json");
        List<JobCandidate> out = new ArrayList<>();
        if (!root.isArray()) throw new SourceFetchException("Unexpected response format from Lever");
        for (JsonNode j : root) {
            String id = j.path("id").asText("");
            String title = j.path("text").asText("");
            String url = j.path("hostedUrl").asText(j.path("applyUrl").asText(""));
            if (id.isEmpty() || title.isEmpty() || url.isEmpty()) continue;

            StringBuilder text = new StringBuilder(j.path("descriptionPlain").asText(HtmlText.strip(j.path("description").asText(""))));
            for (JsonNode list : j.path("lists")) {
                text.append("\n\n").append(list.path("text").asText("")).append('\n').append(HtmlText.strip(list.path("content").asText("")));
            }
            String additional = j.path("additionalPlain").asText("");
            if (!additional.isBlank()) text.append("\n\n").append(additional);

            JsonNode cat = j.path("categories");
            Instant posted = j.hasNonNull("createdAt") ? Instant.ofEpochMilli(j.get("createdAt").asLong()) : null;
            Long min = null, max = null;
            String currency = null;
            JsonNode sal = j.path("salaryRange");
            if (sal.hasNonNull("min") && sal.hasNonNull("max") && "per-year-salary".equals(sal.path("interval").asText(""))) {
                min = sal.get("min").asLong();
                max = sal.get("max").asLong();
                currency = sal.path("currency").asText(null);
            }
            out.add(new JobCandidate(id, title, cat.path("location").asText(null), null, text.toString().trim(), url, posted,
                    cat.path("commitment").asText(null), j.path("workplaceType").asText(null), min, max, currency));
        }
        return out;
    }
}
