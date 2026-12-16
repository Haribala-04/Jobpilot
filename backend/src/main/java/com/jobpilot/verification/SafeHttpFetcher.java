package com.jobpilot.verification;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Fetches a URL without ever auto-following redirects. Every hop (including the first URL) is checked by the
 * {@link UrlSafetyValidator} and must belong to an approved host. At most {@code maxRedirects} hops are followed.
 * Response bodies are discarded - only the status code and final URL are used.
 */
public class SafeHttpFetcher {

    public record Result(Integer status, URI finalUri, int redirects, String error) {}

    private final UrlSafetyValidator validator;
    private final HttpClient client;
    private final Duration timeout;
    private final int maxRedirects;

    public SafeHttpFetcher(UrlSafetyValidator validator, Duration timeout, int maxRedirects) {
        this.validator = validator;
        this.timeout = timeout;
        this.maxRedirects = maxRedirects;
        this.client = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NEVER)
                .connectTimeout(timeout)
                .build();
    }

    public Result fetch(String startUrl, Predicate<String> hostAllowed) {
        URI current;
        try {
            current = validator.validate(startUrl);
        } catch (UnsafeUrlException e) {
            return new Result(null, null, 0, "Blocked: " + e.getMessage());
        }
        int redirects = 0;
        while (true) {
            if (!hostAllowed.test(current.getHost().toLowerCase())) {
                return new Result(null, current, redirects, "Blocked: host is not an approved career/ATS domain");
            }
            try {
                HttpResponse<Void> resp = send(current, "HEAD");
                if (resp.statusCode() == 405 || resp.statusCode() == 403 || resp.statusCode() == 501) {
                    resp = send(current, "GET");
                }
                int code = resp.statusCode();
                if (code >= 300 && code < 400) {
                    Optional<String> location = resp.headers().firstValue("Location");
                    if (location.isEmpty()) return new Result(code, current, redirects, "Redirect without Location header");
                    if (redirects >= maxRedirects) return new Result(code, current, redirects, "Too many redirects");
                    URI next;
                    try {
                        next = validator.validate(current.resolve(location.get()));
                    } catch (UnsafeUrlException | IllegalArgumentException e) {
                        return new Result(code, current, redirects, "Blocked redirect: " + e.getMessage());
                    }
                    current = next;
                    redirects++;
                    continue;
                }
                return new Result(code, current, redirects, null);
            } catch (IOException e) {
                return new Result(null, current, redirects, "Request failed: " + e.getClass().getSimpleName());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return new Result(null, current, redirects, "Interrupted");
            }
        }
    }

    private HttpResponse<Void> send(URI uri, String method) throws IOException, InterruptedException {
        HttpRequest req = HttpRequest.newBuilder(uri)
                .timeout(timeout)
                .header("User-Agent", "JobPilot-Verifier/1.0 (+job link verification)")
                .method(method, HttpRequest.BodyPublishers.noBody())
                .build();
        return client.send(req, HttpResponse.BodyHandlers.discarding());
    }
}
