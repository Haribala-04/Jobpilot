package com.jobpilot.integration;

import com.jobpilot.enums.AtsType;

import java.util.List;

/**
 * One adapter per official job source. Adapters only call the source's public, documented job-board API.
 * To add a source: implement this interface, annotate with @Component, and add a JobSource row for its type.
 */
public interface JobSourceAdapter {
    AtsType type();

    /** Fetches every currently listed job for one company board. Throws if the board cannot be read. */
    List<JobCandidate> fetchJobs(String boardToken) throws SourceFetchException;
}
