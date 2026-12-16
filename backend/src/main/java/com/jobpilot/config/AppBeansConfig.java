package com.jobpilot.config;

import com.jobpilot.matching.MatchProperties;
import com.jobpilot.matching.MatchingEngine;
import com.jobpilot.parser.JobTextAnalyzer;
import com.jobpilot.parser.ResumeTextParser;
import com.jobpilot.parser.SkillCatalogData;
import com.jobpilot.parser.SkillExtractor;
import com.jobpilot.verification.SafeHttpFetcher;
import com.jobpilot.verification.VerificationPolicy;
import com.jobpilot.verification.UrlSafetyValidator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Arrays;

/** Wires the framework-free core classes (matching, parsing, URL safety) into Spring. */
@Configuration
public class AppBeansConfig {

    @Bean
    @ConfigurationProperties(prefix = "app.matching")
    MatchProperties matchProperties() {
        return new MatchProperties();
    }

    @Bean
    MatchingEngine matchingEngine(MatchProperties props) {
        return new MatchingEngine(props);
    }

    @Bean
    SkillExtractor skillExtractor() {
        return new SkillExtractor(SkillCatalogData.defaults());
    }

    @Bean
    ResumeTextParser resumeTextParser(SkillExtractor extractor) {
        return new ResumeTextParser(extractor);
    }

    @Bean
    JobTextAnalyzer jobTextAnalyzer() {
        return new JobTextAnalyzer();
    }

    @Bean
    UrlSafetyValidator urlSafetyValidator() {
        return new UrlSafetyValidator();
    }

    @Bean
    SafeHttpFetcher safeHttpFetcher(UrlSafetyValidator validator,
                                    @Value("${app.jobs.http-timeout-seconds:12}") long timeoutSeconds) {
        return new SafeHttpFetcher(validator, Duration.ofSeconds(timeoutSeconds), 3);
    }

    @Bean
    VerificationPolicy verificationPolicy(@Value("${app.verification.approved-ats-domains}") String domains) {
        return new VerificationPolicy(Arrays.asList(domains.split(",")));
    }
}
