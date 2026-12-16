package com.jobpilot.parser;

import com.jobpilot.enums.SkillCategory;

import java.util.ArrayList;
import java.util.List;

import static com.jobpilot.enums.SkillCategory.*;
import static com.jobpilot.parser.SkillDef.of;

/**
 * Reference dictionary of well-known technical skills (this is vocabulary, not user or job data).
 * Single-letter / common-word names (C, R, Go) are only recognised through unambiguous aliases.
 */
public final class SkillCatalogData {
    private SkillCatalogData() {}

    public static List<SkillDef> defaults() {
        List<SkillDef> l = new ArrayList<>();
        l.add(of("Java", LANGUAGE));
        l.add(of("Python", LANGUAGE));
        l.add(of("JavaScript", LANGUAGE, "js", "ecmascript", "es6"));
        l.add(of("TypeScript", LANGUAGE, "ts"));
        l.add(of("C++", LANGUAGE, "cpp"));
        l.add(of("C#", LANGUAGE, "csharp", "c sharp"));
        l.add(of("C", LANGUAGE, "c programming", "c language"));
        l.add(of("Go", LANGUAGE, "golang"));
        l.add(of("Rust", LANGUAGE));
        l.add(of("Kotlin", LANGUAGE));
        l.add(of("Swift", LANGUAGE));
        l.add(of("PHP", LANGUAGE));
        l.add(of("Ruby", LANGUAGE));
        l.add(of("Scala", LANGUAGE));
        l.add(of("R", LANGUAGE, "r programming", "r language"));
        l.add(of("SQL", LANGUAGE));
        l.add(of("HTML", LANGUAGE, "html5"));
        l.add(of("CSS", LANGUAGE, "css3"));
        l.add(of("Bash", LANGUAGE, "shell scripting", "shell script"));
        l.add(of("React", FRAMEWORK, "reactjs", "react.js"));
        l.add(of("Angular", FRAMEWORK, "angularjs"));
        l.add(of("Vue", FRAMEWORK, "vuejs", "vue.js"));
        l.add(of("Next.js", FRAMEWORK, "nextjs"));
        l.add(of("Node.js", FRAMEWORK, "nodejs", "node js"));
        l.add(of("Express", FRAMEWORK, "expressjs", "express.js"));
        l.add(of("Spring Boot", FRAMEWORK, "springboot"));
        l.add(of("Spring", FRAMEWORK, "spring framework"));
        l.add(of("Hibernate", FRAMEWORK, "jpa"));
        l.add(of("Django", FRAMEWORK));
        l.add(of("Flask", FRAMEWORK));
        l.add(of("FastAPI", FRAMEWORK));
        l.add(of(".NET", FRAMEWORK, "dotnet", "asp.net"));
        l.add(of("Laravel", FRAMEWORK));
        l.add(of("Ruby on Rails", FRAMEWORK, "rails"));
        l.add(of("Tailwind CSS", FRAMEWORK, "tailwind", "tailwindcss"));
        l.add(of("Bootstrap", FRAMEWORK));
        l.add(of("Redux", FRAMEWORK));
        l.add(of("React Native", FRAMEWORK));
        l.add(of("Flutter", FRAMEWORK));
        l.add(of("TensorFlow", FRAMEWORK));
        l.add(of("PyTorch", FRAMEWORK));
        l.add(of("Pandas", FRAMEWORK));
        l.add(of("NumPy", FRAMEWORK));
        l.add(of("scikit-learn", FRAMEWORK, "sklearn"));
        l.add(of("JUnit", FRAMEWORK));
        l.add(of("MySQL", DATABASE));
        l.add(of("PostgreSQL", DATABASE, "postgres"));
        l.add(of("MongoDB", DATABASE, "mongo"));
        l.add(of("Redis", DATABASE));
        l.add(of("Oracle", DATABASE, "oracle db"));
        l.add(of("SQL Server", DATABASE, "mssql", "ms sql"));
        l.add(of("SQLite", DATABASE));
        l.add(of("Elasticsearch", DATABASE));
        l.add(of("Cassandra", DATABASE));
        l.add(of("DynamoDB", DATABASE));
        l.add(of("Git", TOOL));
        l.add(of("GitHub", TOOL));
        l.add(of("Docker", TOOL));
        l.add(of("Kubernetes", TOOL, "k8s"));
        l.add(of("Jenkins", TOOL));
        l.add(of("Maven", TOOL));
        l.add(of("Gradle", TOOL));
        l.add(of("Linux", TOOL));
        l.add(of("Postman", TOOL));
        l.add(of("Jira", TOOL));
        l.add(of("REST APIs", TOOL, "rest api", "restful", "rest apis", "restful apis"));
        l.add(of("GraphQL", TOOL));
        l.add(of("Kafka", TOOL, "apache kafka"));
        l.add(of("RabbitMQ", TOOL));
        l.add(of("Microservices", TOOL, "microservice"));
        l.add(of("CI/CD", TOOL, "ci cd", "cicd"));
        l.add(of("Terraform", TOOL));
        l.add(of("Selenium", TOOL));
        l.add(of("Figma", TOOL));
        l.add(of("AWS", CLOUD, "amazon web services"));
        l.add(of("Azure", CLOUD, "microsoft azure"));
        l.add(of("GCP", CLOUD, "google cloud", "google cloud platform"));
        l.add(of("Machine Learning", OTHER, "ml"));
        l.add(of("Data Structures", OTHER, "data structures and algorithms", "dsa"));
        l.add(of("Algorithms", OTHER));
        l.add(of("OOP", OTHER, "object oriented programming", "object-oriented programming", "object oriented"));
        l.add(of("Agile", OTHER, "scrum"));
        l.add(of("System Design", OTHER));
        return l;
    }
}
