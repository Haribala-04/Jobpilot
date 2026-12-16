package com.jobpilot.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/health")
public class HealthController {
    private final JdbcTemplate jdbc;
    private final String appName;

    public HealthController(JdbcTemplate jdbc, @Value("${spring.application.name}") String appName) {
        this.jdbc = jdbc;
        this.appName = appName;
    }

    @GetMapping
    public Map<String, Object> health() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("application", appName);
        result.put("status", "UP");
        result.put("timestamp", Instant.now().toString());
        try {
            jdbc.queryForObject("SELECT 1", Integer.class);
            result.put("database", "UP");
        } catch (Exception e) {
            result.put("database", "DOWN");
        }
        return result;
    }
}
