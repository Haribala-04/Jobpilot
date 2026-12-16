package com.jobpilot.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.jobpilot.enums.AtsType;
import com.jobpilot.util.HtmlText;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

/** Ashby public job board API: https://api.ashbyhq.com/posting-api/job-board/{name} */
@Component
public class AshbyAdapter implements JobSourceAdapter {
    private final HttpJson http;

    public AshbyAdapter(HttpJson http) {
        this.http = http;
    }

    @Override
    public AtsType type() {
        return AtsType.ASHBY;
    }

    @Override
    public List<JobCandidate> fetchJobs(String boardToken) throws SourceFetchException {
        String token = HttpJson.requireToken(boardToken);
        JsonNode root = http.get("https://api.ashbyhq.com/posting-api/job-board/" + token);
        List<JobCandidate> out = new ArrayList<>();
        for (JsonNode j : root.path("jobs")) {
            if (j.has("isListed") && !j.path("isListed").asBoolean(true)) continue;
            String id = j.path("id").asText("");
            String title = j.path("title").asText("");
            String url = j.path("jobUrl").asText(j.path("applyUrl").asText(""));
            if (id.isEmpty() || title.isEmpty() || url.isEmpty()) continue;
            String html = j.path("descriptionHtml").asText("");
            String text = j.hasNonNull("descriptionPlain") ? j.get("descriptionPlain").asText() : HtmlText.strip(html);
            Instant posted = null;
            try {
                if (j.hasNonNull("publishedAt")) posted = OffsetDateTime.parse(j.get("publishedAt").asText()).toInstant();
            } catch (RuntimeException ignored) {
                // leave posting date unknown
            }
            String hint = j.path("workplaceType").asText(null);
            if (hint == null && j.path("isRemote").asBoolean(false)) hint = "Remote";
            out.add(new JobCandidate(id, title, j.path("location").asText(null), html, text, url, posted,
                    j.path("employmentType").asText(null), hint, null, null, null));
        }
        return out;
    }
}
