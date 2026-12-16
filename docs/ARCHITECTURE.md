# JobPilot – Architecture & Development Plan

*Your Skills. Your Opportunities. One Destination.*

This document covers the ten items required before coding starts. Put it in your repo as `docs/ARCHITECTURE.md` and update it as phases are completed.

---

## 1. System Architecture

```
┌──────────────────────┐        HTTPS / JSON (REST)        ┌─────────────────────────────────────┐
│  React + Vite SPA    │ ────────────────────────────────▶ │  Spring Boot API (Java 21)          │
│  Tailwind + shadcn   │  Authorization: Bearer <JWT>      │                                     │
│  Axios, Router       │ ◀──────────────────────────────── │  controller → service → repository  │
└──────────────────────┘                                   │                                     │
                                                           │  Modules:                           │
                                                           │  • security (JWT, RBAC)             │
                                                           │  • parser (PDFBox, POI)             │
                                                           │  • integration (job source adapters)│
                                                           │  • verification (URL/SSRF/liveness) │
                                                           │  • matching (explainable scoring)   │
                                                           │  • scheduler (collect, re-verify)   │
                                                           │  • notification                     │
                                                           │  • ai (future, provider-independent)│
                                                           └───────┬───────────────┬─────────────┘
                                                                   │               │
                                                          ┌────────▼───────┐  ┌────▼───────────────┐
                                                          │ MySQL          │  │ Official job APIs   │
                                                          │ (JPA/Hibernate)│  │ Greenhouse, Lever,  │
                                                          └────────────────┘  │ Ashby (public)      │
                                                          ┌────────────────┐  └─────────────────────┘
                                                          │ File storage   │
                                                          │ (resumes, disk)│
                                                          └────────────────┘
```

**Key design decisions (and why)**

| Decision | Reason |
|---|---|
| Separate frontend/backend | Independent deploys, clear API contract, matches your brief |
| Layered backend (controller/service/repository) | Easy to learn, test, and maintain |
| DTOs everywhere at the API boundary | Never leak entities, stable API contract |
| Job sources as **adapters** behind one interface | Add Lever/Ashby later without touching core logic |
| Rule-based, configurable matching | Explainable; an LLM is never the sole scorer |
| Verification as its own module | Core differentiator; isolated and testable |
| AI layer deferred but interface reserved | Future assistant plugs in without redesign |
| Resume files on disk (path in DB), not in DB blobs | Simpler, cheaper; swap to S3 later via a storage interface |

---

## 2. Database Schema (MySQL)

Conventions: `BIGINT` auto-increment PKs, `created_at`/`updated_at` on all tables, `utf8mb4`.

### users
| column | type | notes |
|---|---|---|
| id | BIGINT PK | |
| email | VARCHAR(255) | UNIQUE, NOT NULL |
| password_hash | VARCHAR(255) | BCrypt |
| role | ENUM('JOB_SEEKER','ADMIN') | |
| enabled | BOOLEAN | |
| created_at, updated_at | DATETIME | |

### password_reset_tokens
id, user_id FK, token_hash, expires_at, used_at

### candidate_profiles (1:1 with users)
id, user_id FK UNIQUE, full_name, phone, current_location, qualification, college_name, graduation_year, experience_level (FRESHER/JUNIOR/MID/SENIOR), preferred_work_mode (REMOTE/HYBRID/ONSITE/ANY), expected_salary_min, expected_salary_max, salary_currency, github_url, linkedin_url

### profile_skills
id, profile_id FK, skill_id FK, proficiency (nullable)  — UNIQUE(profile_id, skill_id)

### profile_preferred_roles / profile_preferred_locations
id, profile_id FK, value VARCHAR

### skills (master list, normalized)
id, name (UNIQUE, canonical e.g. "Java"), category (LANGUAGE/FRAMEWORK/DATABASE/TOOL/OTHER)
### skill_aliases
id, skill_id FK, alias (UNIQUE, lowercase e.g. "reactjs" → React)

### resumes
id, user_id FK, version_no, original_filename, stored_path, content_type, file_size, sha256, status (UPLOADED/PARSED/REVIEWED), is_active, parsed_json (JSON), uploaded_at
UNIQUE(user_id, version_no)

### resume_skills
id, resume_id FK, skill_id FK, source (DETECTED/USER_ADDED), confirmed BOOLEAN

### companies
id, name, slug UNIQUE, website, careers_domain, ats_type (GREENHOUSE/LEVER/ASHBY/OTHER), ats_board_token, logo_url, is_approved BOOLEAN

### job_sources
id, name, type (GREENHOUSE/LEVER/ASHBY/…), base_url, is_official BOOLEAN, enabled BOOLEAN, last_run_at, config_json

### jobs
id, company_id FK, source_id FK, external_job_id, title, description (LONGTEXT), location, work_mode, employment_type, experience_min_years, experience_max_years, qualification_required, grad_year_min, grad_year_max, salary_min, salary_max, salary_currency, application_url, posted_at, fingerprint (SHA-256 of normalized company+title+location), status (ACTIVE/EXPIRED/UNAVAILABLE), verification_status, last_verified_at, first_seen_at, last_seen_at
UNIQUE(source_id, external_job_id); INDEX(fingerprint), INDEX(status, posted_at), INDEX(title), FULLTEXT(title, description)

### job_skills
id, job_id FK, skill_id FK, requirement_type (REQUIRED/PREFERRED) — UNIQUE(job_id, skill_id)

### saved_jobs
id, user_id FK, job_id FK, saved_at — UNIQUE(user_id, job_id)

### applications
id, user_id FK, job_id FK, status (SAVED/APPLIED/ASSESSMENT/INTERVIEW/SELECTED/REJECTED/WITHDRAWN), applied_on, notes, interview_at, reminder_at — UNIQUE(user_id, job_id)

### application_history
id, application_id FK, from_status, to_status, note, changed_at

### notifications
id, user_id FK, type, title, message, link, is_read, created_at

### user_preferences
id, user_id FK UNIQUE, theme (LIGHT/DARK/SYSTEM), in_app_enabled, email_daily_digest, email_high_match, email_reminders, high_match_threshold

### company_watchlist
id, user_id FK, company_id FK — UNIQUE(user_id, company_id)

### verification_logs
id, job_id FK, checked_at, result_status, http_status, final_url, redirect_count, detail

### job_collection_logs
id, source_id FK, started_at, finished_at, status, fetched_count, inserted_count, updated_count, duplicate_count, error_message

### ai_conversations / ai_messages (future, create in Phase 7+ only)

---

## 3. ER Diagram

Paste into any Mermaid renderer (GitHub renders it automatically).

```mermaid
erDiagram
    USERS ||--o| CANDIDATE_PROFILES : has
    USERS ||--o{ RESUMES : uploads
    USERS ||--|| USER_PREFERENCES : has
    USERS ||--o{ SAVED_JOBS : saves
    USERS ||--o{ APPLICATIONS : tracks
    USERS ||--o{ NOTIFICATIONS : receives
    USERS ||--o{ COMPANY_WATCHLIST : watches
    USERS ||--o{ PASSWORD_RESET_TOKENS : requests
    CANDIDATE_PROFILES ||--o{ PROFILE_SKILLS : lists
    RESUMES ||--o{ RESUME_SKILLS : contains
    SKILLS ||--o{ SKILL_ALIASES : has
    SKILLS ||--o{ PROFILE_SKILLS : used_in
    SKILLS ||--o{ RESUME_SKILLS : used_in
    SKILLS ||--o{ JOB_SKILLS : used_in
    COMPANIES ||--o{ JOBS : posts
    COMPANIES ||--o{ COMPANY_WATCHLIST : watched_by
    JOB_SOURCES ||--o{ JOBS : provides
    JOB_SOURCES ||--o{ JOB_COLLECTION_LOGS : logs
    JOBS ||--o{ JOB_SKILLS : requires
    JOBS ||--o{ SAVED_JOBS : saved_as
    JOBS ||--o{ APPLICATIONS : applied_as
    JOBS ||--o{ VERIFICATION_LOGS : verified_by
    APPLICATIONS ||--o{ APPLICATION_HISTORY : records
```

---

## 4. Frontend Page Structure

```
Public            /                      Landing
                  /login   /register
                  /forgot-password   /reset-password/:token

Job seeker        /app/dashboard
(protected)       /app/jobs              search + filters + pagination
                  /app/jobs/:id          detail, match breakdown, verification info
                  /app/jobs/compare      (Phase 7)
                  /app/saved
                  /app/applications      tracker (board/list)
                  /app/resume            upload, review extracted data, versions
                  /app/profile
                  /app/skill-gap
                  /app/watchlist         (Phase 7)
                  /app/notifications
                  /app/settings          theme, notification preferences

Admin             /admin/dashboard
(ADMIN only)      /admin/users   /admin/companies   /admin/sources
                  /admin/collection-logs   /admin/verification-logs
                  /admin/duplicates   /admin/expired
```

**Frontend folders** (as in your brief): `assets, components/{common,dashboard,jobs,resume,applications,layout,theme}, pages, layouts, services, hooks, context, utils, routes, styles`.

Key pieces: `ThemeContext` (Light/Dark/System + inline script in `index.html` to avoid theme flash), `AuthContext` (token + user), `ProtectedRoute` / `RoleRoute`, `services/api.js` (one Axios instance with JWT interceptor), `components/common/BrandLogo.jsx` (single place for the compass icon so it can become a custom SVG later).

---

## 5. Backend Package Structure

```
com.jobpilot
├── JobPilotApplication.java
├── config          CORS, OpenAPI, scheduling, storage properties
├── security        JwtService, JwtAuthFilter, SecurityConfig, UserDetailsServiceImpl
├── controller      Auth, Profile, Resume, Job, Match, Dashboard, SavedJob, Application,
│                   Notification, Preference, SkillGap, Admin*
├── dto             request/ and response/ sub-packages
├── entity          JPA entities
├── enums           Role, ApplicationStatus, VerificationStatus, WorkMode, ...
├── exception       GlobalExceptionHandler, ResourceNotFound, BadRequest, ...
├── repository      Spring Data interfaces
├── service         interfaces
├── service.impl    implementations
├── integration     JobSourceAdapter (interface), GreenhouseAdapter, LeverAdapter, AshbyAdapter
├── verification    UrlSafetyValidator (SSRF), VerificationService, LivenessChecker
├── matching        MatchingEngine, MatchWeights (configurable), MatchResult
├── parser          PdfTextExtractor, DocxTextExtractor, ResumeParser, SkillExtractor
├── scheduler       JobCollectionScheduler, JobReverificationScheduler, DigestScheduler
├── ai              (future) AiProvider interface, tool-function facades
└── util            HashUtil, TextNormalizer, PageMapper
```

---

## 6. API Endpoint Design

Base path `/api/v1`. All except `/auth/**` require a JWT; `/admin/**` requires `ADMIN`.

**Auth** — `POST /auth/register`, `/auth/login`, `/auth/forgot-password`, `/auth/reset-password`; `GET /auth/me`

**Profile** — `GET/PUT /profile`

**Resume** — `POST /resumes` (multipart), `GET /resumes`, `GET /resumes/{id}`, `PUT /resumes/{id}/review` (user-corrected data), `POST /resumes/{id}/activate`, `DELETE /resumes/{id}`, `GET /resumes/{id}/analysis`

**Jobs** — `GET /jobs?q=&company=&skills=&location=&exp=&gradYear=&type=&mode=&salaryMin=&salaryMax=&minMatch=&postedWithin=&verification=&sort=&page=&size=`, `GET /jobs/{id}`, `GET /jobs/{id}/match`, `GET /jobs/recommended`

**Saved / Applications** — `POST/DELETE /saved-jobs/{jobId}`, `GET /saved-jobs`; `GET/POST /applications`, `PUT /applications/{id}` (status, notes, dates, reminder), `GET /applications/{id}/history`

**Dashboard / Skill gap** — `GET /dashboard/summary`, `GET /skill-gap?jobId=` , `GET /skill-gap/overall`

**Notifications / Settings** — `GET /notifications`, `PUT /notifications/{id}/read`, `PUT /notifications/read-all`; `GET/PUT /preferences`

**Watchlist** — `GET/POST/DELETE /watchlist/{companyId}`

**Admin** — `GET/PUT /admin/users`, `CRUD /admin/companies`, `CRUD /admin/sources`, `POST /admin/sources/{id}/run`, `GET /admin/collection-logs`, `GET /admin/verification-logs`, `GET /admin/duplicates`, `POST /admin/duplicates/{id}/merge`, `GET /admin/expired`, `GET /admin/stats`

Standard error shape: `{ timestamp, status, error, message, path, fieldErrors? }`.

---

## 7. Job Discovery Workflow

```
Scheduler (or admin "Run now")
  └─ for each enabled JobSource:
       1. Adapter.fetch(company board token)        ← official API only, timeouts, rate limit
       2. Map to normalized JobCandidate DTO
       3. Extract skills from description (SkillExtractor + skills/aliases tables)
       4. Parse experience / grad-year hints from text (best effort; null if unknown)
       5. Compute fingerprint; skip/merge if exists (UNIQUE source+external id, then fingerprint)
       6. Upsert job; update last_seen_at
       7. Verification (see below)
       8. Jobs not seen for N runs → mark UNAVAILABLE/EXPIRED
       9. Write job_collection_logs row; create notifications for matching users
```

**Verification rules** (never "HTTP 200 = real"):
1. Host of application URL must be on approved company domain or known ATS domain → `VERIFIED_OFFICIAL` / `VERIFIED_ATS`; otherwise `THIRD_PARTY` or `UNVERIFIED`.
2. `UrlSafetyValidator`: https only, resolve DNS, block private/loopback/link-local ranges (10/8, 172.16/12, 192.168/16, 127/8, 169.254/16, ::1, fc00::/7), re-validate **every redirect hop** (max 3), no auto-follow to different hosts.
3. Liveness: confirm the job still appears in the source API response (job ID match) rather than trusting page status alone; page check is secondary.
4. Result + timestamp stored on the job, details in `verification_logs`. Periodic re-check marks `EXPIRED`/`UNAVAILABLE`/`VERIFICATION_FAILED`.

---

## 8. Resume Processing Workflow

```
Upload (PDF/DOCX, ≤ 5 MB)
 → validate extension + MIME + magic bytes; reject others
 → store under random UUID filename outside web root; save sha256
 → extract text (PDFBox / POI)
 → section detection (Education, Skills, Projects, Experience, Certifications)
 → skill extraction: match text tokens against skills + aliases (dictionary-based; nothing invented)
 → email/phone via regex; education/grad year via patterns
 → save parsed_json + resume_skills (source=DETECTED)
 → UI shows extracted data for REVIEW; user edits/confirms → status REVIEWED
 → confirmed skills are merged into profile skills
 → analysis: completeness checklist, strengths, missing keywords for target role,
   suggestions (no fake "selection probability")
```
Each upload creates a new `version_no`; one version is `is_active`.

---

## 9. Job Matching Workflow

Configurable weights in `application.yml`:

| Factor | Default weight |
|---|---|
| Required skills overlap | 40 |
| Preferred skills overlap | 10 |
| Role/title relevance | 15 |
| Experience fit | 10 |
| Education / qualification | 5 |
| Location | 10 |
| Work mode | 5 |
| Salary | 5 |

```
score = Σ(weight × factorScore[0..1])
Eligibility gates (checked first, not weighted):
   • graduation year outside job's allowed batch
   • required experience far above candidate's level
   • mandatory qualification not met
 → if any gate fails: eligibility = NOT_ELIGIBLE, score capped (e.g., ≤ 40%),
   never labelled "strong match"
Output: matchPercent, matchedSkills[], missingSkills[], eligibility{status, reasons[]},
        reasons[] ("Matches 7 of 9 required skills", "Location matches Chennai")
```
Unknown job data (e.g. no salary) is treated as *neutral*, not as a mismatch. Scores are computed in a `MatchingEngine` class with unit tests; an LLM may later *explain* a score but never produce it.

---

## 10. Development Roadmap

| Phase | Scope | Done when |
|---|---|---|
| **0** | This document approved; GitHub repo created | You understand the architecture |
| **1** | Project setup: Vite+React+Tailwind+shadcn, Spring Boot, MySQL, CORS/Axios link, `BrandLogo` compass, theme context (Light/Dark/System, no flash) | Health endpoint shown in UI; theme toggle works |
| **2** | Auth + profile: register/login, BCrypt, JWT filter, RBAC, forgot/reset password, profile CRUD, protected routes | Can register, log in, edit profile; 401/403 behave |
| **3** | Resume upload, PDFBox/POI extraction, skill extraction, review screen, versions | Upload → review → confirm skills |
| **4** | Greenhouse adapter first, store jobs, dedupe, verification + SSRF guard, collection logs | Real jobs in DB with status + last-verified |
| **5** | Matching engine + unit tests, match breakdown API/UI | Match %, matched/missing skills shown |
| **6** | Dashboard, search/filters/sort/pagination, job cards, saved jobs, application tracker | Full seeker workflow works |
| **7** | Skill gap, notifications, comparison, watchlist, admin dashboard, Lever/Ashby adapters | Admin and extras functional |
| **8** | Tests (JUnit, Vitest, Postman collection), security review, bug fixes, deploy, README | Deployed and documented |

**Working rules for every phase:** one phase at a time; I explain each file and its exact location; you run it; we verify earlier phases still work before moving on; no fake production data (any demo data is clearly labelled).

---

## Prerequisites to install before Phase 1

- JDK 21, Maven (or use the bundled wrapper), IntelliJ IDEA
- Node.js 20+ and npm, VS Code
- MySQL 8 (and MySQL Workbench)
- Git + GitHub account, Postman

## Questions for you before Phase 1

1. Maven or Gradle for the backend? (Recommended: **Maven** — most tutorials and examples use it.)
2. Which OS are you on? (affects setup commands)
3. Which companies would you like to target first for Greenhouse? (I will only use real, public board tokens that we test.)

---

## As-built notes (differences from the plan above)

- Services are concrete `@Service` classes in `com.jobpilot.service` (no `service.impl` package); interfaces are used only where there are several implementations (`JobSourceAdapter`, `CareerTools`).
- Pure, framework-free classes: `matching.*`, `verification.{UrlSafetyValidator,VerificationPolicy,SafeHttpFetcher}`, `parser.{SkillExtractor,ResumeTextParser,JobTextAnalyzer}`. They are wired in `config/AppBeansConfig` and unit-tested without Spring.
- Verification only fetches pages whose host is the company's careers domain or a supported ATS domain; liveness comes from the job still being listed by the source API. A failed board fetch never marks jobs as missing.
- Duplicates: a job whose company+title+location fingerprint already exists from a *different* source is stored as `DUPLICATE`. Same-source collisions stay active (they can be real separate openings) and appear in the admin Duplicates page for review.
- Jobs missing from a source become `UNAVAILABLE`, then `EXPIRED` after `app.jobs.stale-after-misses` consecutive complete runs.
- Extra columns: `jobs.missed_runs`, `jobs.duplicate_of`, `applications.reminder_sent`, `applications.interview_reminder_sent`.
- Email: preferences are stored; sending is not implemented.
