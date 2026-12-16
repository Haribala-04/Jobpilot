package com.jobpilot.integration;

import java.time.Instant;

/** A job as returned by an official source, before it is normalised and stored. Nothing here is invented. */
public record JobCandidate(
        String externalId, String title, String location, String descriptionHtml, String descriptionText,
        String applicationUrl, Instant postedAt, String employmentType, String workplaceHint,
        Long salaryMin, Long salaryMax, String salaryCurrency) {}
