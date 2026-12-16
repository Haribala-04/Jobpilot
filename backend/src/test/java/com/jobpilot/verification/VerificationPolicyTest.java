package com.jobpilot.verification;

import com.jobpilot.enums.JobStatus;
import com.jobpilot.enums.VerificationStatus;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VerificationPolicyTest {

    private final VerificationPolicy policy = new VerificationPolicy(List.of("greenhouse.io", "lever.co"));
    private static final String URL_ATS = "https://boards.greenhouse.io/acme/jobs/1";
    private static final String URL_OFFICIAL = "https://careers.acme.example/jobs/1";
    private static final SafeHttpFetcher.Result OK = new SafeHttpFetcher.Result(200, URI.create(URL_ATS), 0, null);

    @Test
    void classifiesHosts() {
        assertEquals(VerificationPolicy.HostClass.OFFICIAL, policy.classify("careers.acme.example", "acme.example"));
        assertEquals(VerificationPolicy.HostClass.OFFICIAL, policy.classify("www.acme.example", "https://www.acme.example/careers"));
        assertEquals(VerificationPolicy.HostClass.ATS, policy.classify("boards.greenhouse.io", "acme.example"));
        assertEquals(VerificationPolicy.HostClass.OTHER, policy.classify("evil-greenhouse.io", "acme.example"));
        assertEquals(VerificationPolicy.HostClass.OTHER, policy.classify("acme.example.evil.com", "acme.example"));
    }

    @Test
    void officialDomainIsVerifiedOfficial() {
        var d = policy.decide(URL_OFFICIAL, "acme.example", true, true, 0, 2, OK);
        assertEquals(VerificationStatus.VERIFIED_OFFICIAL, d.status());
        assertEquals(JobStatus.ACTIVE, d.jobStatus());
    }

    @Test
    void atsDomainFromOfficialSourceIsVerifiedAts() {
        assertEquals(VerificationStatus.VERIFIED_ATS, policy.decide(URL_ATS, "acme.example", true, true, 0, 2, OK).status());
    }

    @Test
    void nonOfficialSourceIsThirdPartyAndPageIsNotFetched() {
        var d = policy.decide("https://jobs.example.net/1", "acme.example", false, true, 0, 2, null);
        assertEquals(VerificationStatus.THIRD_PARTY, d.status());
    }

    @Test
    void unknownHostFromOfficialSourceIsUnverified() {
        assertEquals(VerificationStatus.UNVERIFIED,
                policy.decide("https://other.example/1", "acme.example", true, true, 0, 2, null).status());
    }

    @Test
    void jobMissingFromSourceIsUnavailableThenExpired() {
        var first = policy.decide(URL_ATS, "acme.example", true, false, 1, 2, null);
        assertEquals(VerificationStatus.UNAVAILABLE, first.status());
        assertEquals(JobStatus.UNAVAILABLE, first.jobStatus());
        var later = policy.decide(URL_ATS, "acme.example", true, false, 2, 2, null);
        assertEquals(VerificationStatus.EXPIRED, later.status());
        assertEquals(JobStatus.EXPIRED, later.jobStatus());
    }

    @Test
    void http200AloneDoesNotVerifyAnUnapprovedHost() {
        SafeHttpFetcher.Result ok200 = new SafeHttpFetcher.Result(200, URI.create("https://random.example/x"), 0, null);
        var d = policy.decide("https://random.example/x", "acme.example", true, true, 0, 2, ok200);
        assertEquals(VerificationStatus.UNVERIFIED, d.status());
    }

    @Test
    void notFoundPageMarksUnavailable() {
        var r = new SafeHttpFetcher.Result(404, URI.create(URL_ATS), 0, null);
        var d = policy.decide(URL_ATS, "acme.example", true, true, 0, 2, r);
        assertEquals(VerificationStatus.UNAVAILABLE, d.status());
        assertEquals(JobStatus.UNAVAILABLE, d.jobStatus());
    }

    @Test
    void blockedRedirectFailsVerification() {
        var r = new SafeHttpFetcher.Result(302, URI.create(URL_ATS), 1, "Blocked redirect: Host resolves to a non-public address");
        assertEquals(VerificationStatus.VERIFICATION_FAILED, policy.decide(URL_ATS, "acme.example", true, true, 0, 2, r).status());
    }

    @Test
    void temporaryErrorsKeepTheClassificationButAreFlagged() {
        var r = new SafeHttpFetcher.Result(503, URI.create(URL_ATS), 0, null);
        var d = policy.decide(URL_ATS, "acme.example", true, true, 0, 2, r);
        assertEquals(VerificationStatus.VERIFIED_ATS, d.status());
        assertTrue(d.detail().contains("inconclusive"));
    }

    @Test
    void httpUrlsAreRejected() {
        assertEquals(VerificationStatus.VERIFICATION_FAILED,
                policy.decide("http://boards.greenhouse.io/x", "acme.example", true, true, 0, 2, null).status());
        assertEquals(VerificationStatus.VERIFICATION_FAILED,
                policy.decide(null, "acme.example", true, true, 0, 2, null).status());
    }
}
