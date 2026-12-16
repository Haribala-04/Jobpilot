# JobPilot

**Your Skills. Your Opportunities. One Destination.**

JobPilot is a full-stack job discovery and career-management app for job seekers. It collects openings **only from official sources** (Greenhouse, Lever and Ashby public job-board APIs), verifies where each job came from, scores how well it fits your profile with an **explainable, rule-based** algorithm, and lets you track your applications.

| Part | Stack |
|---|---|
| `frontend/` | React 19, Vite, Tailwind CSS 4, shadcn-style components, React Router, Axios, Recharts, Lucide |
| `backend/` | Java 21, Spring Boot 3.4, Spring Security (JWT + BCrypt), Spring Data JPA / Hibernate, PDFBox, Apache POI |
| Database | MySQL 8 |

## What is implemented

- Registration, login, JWT, BCrypt, forgot/reset password, role-based access (`JOB_SEEKER`, `ADMIN`)
- Candidate profile (all brief fields), skills normalised in a `skills` table
- Resume upload (PDF/DOCX, 5 MB, magic-byte check, random file names), text extraction, review/correct screen, versions, checklist-based analysis
- Job discovery adapters for Greenhouse, Lever and Ashby, duplicate handling, collection logs, scheduled runs
- Verification: approved-domain check, SSRF-safe link check (https only, public IPs only, every redirect re-validated), "still listed by the source" check, periodic re-verification
- Explainable matching with eligibility gates (graduation batch, experience gap, mandatory qualification)
- Dashboard, search + 12 filters, sorting, pagination, job cards, job detail, compare, saved jobs
- Application tracker with status history, notes, dates, interview time, reminders (all user-entered)
- Skill-gap analysis, in-app notifications, notification preferences, company watchlist
- Admin area: users, companies, sources (run now), collection logs, verification logs, duplicates, expired jobs, statistics
- Light / Dark / System theme with no flash on load, applied across every page
- Provider-independent AI seam (`com.jobpilot.ai`) for a future assistant; no AI features are active

## What is deliberately NOT included

- **No job data ships with the app.** The database starts empty. An admin adds companies (with their real public board token) and runs collection. Nothing is invented.
- **Email delivery** is not implemented. The email preferences are stored for a future mail integration; notifications are in-app only. Password-reset links are therefore not emailed: set `APP_DEV_MODE=true` locally and the reset token is returned by the API (never enable that in production).
- "Job closing" reminders are not implemented (only your own reminders and interview-in-24h alerts).
- The AI career assistant is architecture only (see `backend/.../ai`).

## Run it locally (Windows 11, PowerShell)

Prerequisites: JDK 21, Node.js 20+, MySQL 8, Maven (or use IntelliJ's bundled Maven).

### 1. Database
```sql
CREATE DATABASE jobpilot CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'jobpilot_user'@'localhost' IDENTIFIED BY 'ChooseAStrongPassword';
GRANT ALL PRIVILEGES ON jobpilot.* TO 'jobpilot_user'@'localhost';
FLUSH PRIVILEGES;
```

### 2. Backend
```powershell
cd backend
$env:DB_PASSWORD  = "ChooseAStrongPassword"
$env:JWT_SECRET   = "paste-48-random-characters-here-at-least-32-long"
$env:ADMIN_EMAIL    = "admin@yourdomain.com"      # optional: creates the first admin
$env:ADMIN_PASSWORD = "a-strong-password"
$env:APP_DEV_MODE = "true"                         # local only
mvn spring-boot:run
```
Check: http://localhost:8080/api/v1/health should show `"status":"UP","database":"UP"`.
Tables are created automatically (`ddl-auto: update`). For production, switch to Flyway/Liquibase migrations and set `DDL_AUTO=validate`.

### 3. Frontend
```powershell
cd frontend
copy .env.example .env
npm install
npm run dev
```
Open http://localhost:5173.

### Quick start on Windows (after the first-time setup)
1. Make sure MySQL is running and the `jobpilot` database exists.
2. Put your own values in `local-settings.bat` (database password, admin login). This file is git-ignored.
3. Double-click `start-jobpilot.bat`. It opens the backend and frontend windows and then the app at http://localhost:5173. Close both windows to stop.

### 4. Get real jobs
1. Sign in as the admin → **Admin → Companies → Add company**. Choose the ATS type and enter the company's **real public board token** (the part of its careers URL, e.g. `boards.greenhouse.io/<token>`, `jobs.lever.co/<token>`, `jobs.ashbyhq.com/<token>`). Optionally enter its careers domain so links on that domain are marked *Verified official*.
   To add many at once use **Bulk import** (one per line: `greenhouse:stripe`, `lever:spotify, Spotify`, `ashby:ramp, Ramp, ramp.com`, or a public board URL).
2. **Admin → Sources → Run now** for the matching source.
3. Check **Collection logs**. A wrong token shows a clear "board not found" error and changes nothing.

## Tests

```powershell
cd backend;  mvn test        # JUnit: matching, SSRF validator, parsers, verification policy, API security
cd frontend; npm test        # Vitest
cd frontend; npm run lint; npm run build
```
API testing: import `docs/JobPilot.postman_collection.json` into Postman (set `baseUrl`; the Login request stores the token).

## Verification status of this build

| Area | Status |
|---|---|
| Matching engine, URL/SSRF validator, skill extractor, resume text parser, job-text analyzer, verification policy | Compiled and **all 43 unit tests run and passed** in the build environment |
| Frontend | `npm run build`, `npm run lint`, `npm test` (30 tests) pass; pages checked visually in light, dark and mobile against a throwaway mock API |
| Spring Boot backend (controllers, services, JPA, security, adapters, PDF/DOCX reading) | **Written but not compiled or run** in the build environment (Maven Central was unreachable). Expect to fix small compile errors on the first `mvn test`. |
| Real Greenhouse/Lever/Ashby calls, MySQL, end-to-end flows | **Not tested yet.** Do this on your machine following "Get real jobs" |

## Layout and docs

- `docs/ARCHITECTURE.md` – architecture, schema, ER diagram, workflows, roadmap (plus as-built notes)
- `docs/API.md` – endpoint table
- `docs/JobPilot.postman_collection.json`
- `backend/` – Spring Boot app, `frontend/` – React app
