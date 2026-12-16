package com.jobpilot.service;

import java.util.List;
import java.util.Map;

/** Generic study guidance per skill. This is static advice, not data about any job or person. */
final class LearningCatalog {
    private LearningCatalog() {}

    private static final Map<String, List<String>> TOPICS = Map.ofEntries(
            Map.entry("Java", List.of("Core syntax, OOP and collections", "Streams and lambdas", "Exceptions and concurrency basics")),
            Map.entry("Spring Boot", List.of("Dependency injection and REST controllers", "Spring Data JPA", "Security and testing basics")),
            Map.entry("Spring", List.of("Inversion of control", "MVC request flow", "Data access with JPA")),
            Map.entry("Python", List.of("Syntax, functions and data structures", "Virtual environments and packages", "File and API handling")),
            Map.entry("JavaScript", List.of("Language fundamentals and the DOM", "Async code (promises, async/await)", "Modules and tooling")),
            Map.entry("TypeScript", List.of("Types and interfaces", "Generics", "Configuring tsconfig")),
            Map.entry("React", List.of("Components, props and state", "Hooks (useState, useEffect)", "Routing and data fetching")),
            Map.entry("Node.js", List.of("Event loop and modules", "Building REST APIs", "Working with databases")),
            Map.entry("SQL", List.of("SELECT, JOIN and GROUP BY", "Indexes and query plans", "Schema design and normalisation")),
            Map.entry("MySQL", List.of("Schema design", "Indexes and EXPLAIN", "Transactions")),
            Map.entry("PostgreSQL", List.of("Schema design", "Indexes and EXPLAIN", "Transactions and JSON types")),
            Map.entry("MongoDB", List.of("Documents and collections", "Aggregation pipeline", "Indexing")),
            Map.entry("Docker", List.of("Images and containers", "Writing a Dockerfile", "docker compose")),
            Map.entry("Kubernetes", List.of("Pods, Deployments and Services", "ConfigMaps and Secrets", "kubectl basics")),
            Map.entry("AWS", List.of("IAM, EC2 and S3", "Networking basics (VPC)", "Deploying a small app")),
            Map.entry("Git", List.of("Branching and merging", "Pull request workflow", "Resolving conflicts")),
            Map.entry("REST APIs", List.of("HTTP methods and status codes", "Resource design and versioning", "Authentication")),
            Map.entry("Data Structures", List.of("Arrays, lists, stacks and queues", "Trees and graphs", "Hash tables")),
            Map.entry("Algorithms", List.of("Sorting and searching", "Recursion and dynamic programming", "Complexity analysis")),
            Map.entry("System Design", List.of("Scalability basics", "Caching and databases", "Designing a small service end to end")),
            Map.entry("CI/CD", List.of("Pipelines and build stages", "Automated testing in CI", "Deployment strategies")));

    static List<String> topicsFor(String skill) {
        List<String> t = TOPICS.get(skill);
        if (t != null) return t;
        return List.of("Fundamentals of " + skill, "Official documentation and tutorials", "A small hands-on project using " + skill);
    }
}
