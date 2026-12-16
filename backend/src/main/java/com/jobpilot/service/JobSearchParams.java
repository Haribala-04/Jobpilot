package com.jobpilot.service;

import com.jobpilot.enums.VerificationStatus;
import com.jobpilot.enums.WorkMode;

import java.util.List;

public record JobSearchParams(String q, String company, List<String> skills, String location, Integer exp,
                              Integer gradYear, String type, WorkMode mode, Long salaryMin, Long salaryMax,
                              Integer minMatch, Integer postedWithin, VerificationStatus verification,
                              String sort, int page, int size) {}
