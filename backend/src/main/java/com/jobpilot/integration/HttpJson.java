package com.jobpilot.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Pattern;

/**
 * Small JSON-over-HTTPS helper for source adapters. Hosts are fixed constants in each adapter and board tokens are
 * validated against a strict pattern, so callers can never point it at an arbitrary URL. Redirects are not followed.
 */
@Component
public class HttpJson {
    private static final Pattern TOKEN = Pattern.compile("[A-Za-z0-9._-]{1,100}");
    private static final int MAX_BYTES = 30 * 1024 * 1024;

    private final ObjectMapper mapper;
    private final HttpClient client;
    private final Duration timeout;

    public HttpJson(ObjectMapper mapper, @Value("${app.jobs.http-timeout-seconds:12}") long timeoutSeconds) {
        this.mapper = mapper;
        this.timeout = Duration.ofSeconds(Math.max(5, timeoutSeconds * 3));
        this.client = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER)
                .connectTimeout(Duration.ofSeconds(timeoutSeconds)).build();
    }

    public static String requireToken(String token) throws SourceFetchException {
        if (token == null || !TOKEN.matcher(token).matches()) throw new SourceFetchException("Invalid board token");
        return token;
    }

    public JsonNode get(String url) throws SourceFetchException {
        URI uri = URI.create(url);
        if (!"https".equals(uri.getScheme())) throw new SourceFetchException("Only https sources are allowed");
        HttpRequest req = HttpRequest.newBuilder(uri).timeout(timeout).header("Accept", "application/json")
                .header("User-Agent", "JobPilot/1.0 (job discovery)").GET().build();
        try {
            HttpResponse<InputStream> resp = client.send(req, HttpResponse.BodyHandlers.ofInputStream());
            try (InputStream in = resp.body()) {
                int code = resp.statusCode();
                if (code == 404) throw new SourceFetchException("Board not found at the source (check the board token)");
                if (code == 429) throw new SourceFetchException("The source is rate limiting requests; try again later");
                if (code < 200 || code >= 300) throw new SourceFetchException("The source returned HTTP " + code);
                byte[] body = in.readNBytes(MAX_BYTES + 1);
                if (body.length > MAX_BYTES) throw new SourceFetchException("The source response was too large");
                return mapper.readTree(body);
            }
        } catch (IOException e) {
            throw new SourceFetchException("Could not read from the source: " + e.getClass().getSimpleName());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SourceFetchException("Interrupted");
        }
    }
}
