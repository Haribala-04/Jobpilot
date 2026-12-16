package com.jobpilot.verification;

import com.jobpilot.enums.JobStatus;
import com.jobpilot.enums.VerificationStatus;

import java.net.URI;
import java.util.List;
import java.util.Locale;

/**
 * Pure decision rules for job verification (no I/O, fully unit-tested).
 * <ul>
 *   <li>The job must still be listed by its official source API - an HTTP 200 on a page is never proof by itself.</li>
 *   <li>The application URL host must be the company's career domain or a supported ATS domain.</li>
 *   <li>Only hosts on that approved list are ever fetched (this also narrows SSRF exposure).</li>
 * </ul>
 */
public class VerificationPolicy {

    public enum HostClass { OFFICIAL, ATS, OTHER }

    public record Decision(VerificationStatus status, JobStatus jobStatus, String detail) {}

    private final List<String> atsDomains;

    public VerificationPolicy(List<String> atsDomains) {
        this.atsDomains = atsDomains.stream().map(VerificationPolicy::normalizeDomain).filter(s -> !s.isEmpty()).toList();
    }

    public static String normalizeDomain(String d) {
        if (d == null) return "";
        String s = d.trim().toLowerCase(Locale.ROOT).replaceFirst("^https?://", "");
        int slash = s.indexOf('/');
        if (slash >= 0) s = s.substring(0, slash);
        if (s.startsWith("www.")) s = s.substring(4);
        return s;
    }

    private static boolean matches(String host, String domain) {
        return !domain.isEmpty() && (host.equals(domain) || host.endsWith("." + domain));
    }

    public HostClass classify(String host, String careersDomain) {
        if (host == null) return HostClass.OTHER;
        String h = host.toLowerCase(Locale.ROOT);
        if (h.startsWith("www.")) h = h.substring(4);
        if (matches(h, normalizeDomain(careersDomain))) return HostClass.OFFICIAL;
        for (String ats : atsDomains) if (matches(h, ats)) return HostClass.ATS;
        return HostClass.OTHER;
    }

    public boolean hostAllowed(String host, String careersDomain) {
        return classify(host, careersDomain) != HostClass.OTHER;
    }

    public static String hostOf(String url) {
        try {
            return URI.create(url.trim()).getHost();
        } catch (RuntimeException e) {
            return null;
        }
    }

    public Decision decide(String applicationUrl, String careersDomain, boolean sourceOfficial, boolean seenInSource,
                           int missedRuns, int staleAfterMisses, SafeHttpFetcher.Result page) {
        if (!seenInSource) {
            if (missedRuns >= staleAfterMisses) {
                return new Decision(VerificationStatus.EXPIRED, JobStatus.EXPIRED,
                        "No longer listed by the source for " + missedRuns + " consecutive checks");
            }
            return new Decision(VerificationStatus.UNAVAILABLE, JobStatus.UNAVAILABLE,
                    "Not listed by the source in the latest check");
        }
        String host = applicationUrl == null ? null : hostOf(applicationUrl);
        if (host == null || applicationUrl == null || !applicationUrl.trim().toLowerCase(Locale.ROOT).startsWith("https://")) {
            return new Decision(VerificationStatus.VERIFICATION_FAILED, null, "Application URL is missing or is not a valid https URL");
        }
        HostClass hc = classify(host, careersDomain);
        VerificationStatus base = switch (hc) {
            case OFFICIAL -> VerificationStatus.VERIFIED_OFFICIAL;
            case ATS -> sourceOfficial ? VerificationStatus.VERIFIED_ATS : VerificationStatus.THIRD_PARTY;
            case OTHER -> sourceOfficial ? VerificationStatus.UNVERIFIED : VerificationStatus.THIRD_PARTY;
        };
        if (hc == HostClass.OTHER) {
            return new Decision(base, JobStatus.ACTIVE,
                    "Application link host (" + host + ") is not an approved career or ATS domain; page was not fetched");
        }
        if (page == null) {
            return new Decision(base, JobStatus.ACTIVE, "Listed by the source; application page not checked yet");
        }
        if (page.error() != null && page.error().startsWith("Blocked")) {
            return new Decision(VerificationStatus.VERIFICATION_FAILED, null, page.error());
        }
        Integer code = page.status();
        if (code != null && (code == 404 || code == 410)) {
            return new Decision(VerificationStatus.UNAVAILABLE, JobStatus.UNAVAILABLE,
                    "Application page returned HTTP " + code);
        }
        if (code == null || code >= 500 || code == 429 || code == 401 || code == 403) {
            return new Decision(base, JobStatus.ACTIVE, "Page check was inconclusive ("
                    + (code == null ? page.error() : "HTTP " + code) + "); the job is still listed by the source");
        }
        return new Decision(base, JobStatus.ACTIVE, "Listed by the source; application page reachable (HTTP " + code + ")");
    }
}
