# JobPilot REST API (v1)

Base URL: `/api/v1`. JSON everywhere. Auth: `Authorization: Bearer <jwt>` (all routes except `/health` and `/auth/*` except `/auth/me`). `/admin/**` needs role ADMIN.
Response/request shapes are the Java records in `backend/src/main/java/com/jobpilot/dto/*Dtos.java` (field names are the JSON keys; enums are strings; `Instant` = ISO-8601 string; `LocalDate` = `YYYY-MM-DD`).
Errors: `ErrorResponse {timestamp,status,error,message,path,fieldErrors{field:msg}}`; 401 = missing/invalid token, 403 = wrong role.
Pages are `PageDto<T>`; `page` is 0-based.

| Method & path | Body / params | Returns |
|---|---|---|
| GET /health | – | `{application,status,timestamp,database}` (public) |
| POST /auth/register | RegisterRequest | AuthResponse |
| POST /auth/login | LoginRequest | AuthResponse |
| POST /auth/forgot-password | ForgotPasswordRequest | MessageDto (`resetToken` only populated in dev mode) |
| POST /auth/reset-password | ResetPasswordRequest | MessageDto |
| GET /auth/me | – | UserDto |
| GET, PUT /profile | ProfileDto | ProfileDto |
| POST /resumes | multipart field `file` (PDF/DOCX ≤5MB) | ResumeDto |
| GET /resumes | – | ResumeDto[] (newest version first) |
| GET /resumes/{id} | – | ResumeDto |
| PUT /resumes/{id}/review | ReviewResumeRequest | ResumeDto |
| POST /resumes/{id}/activate | – | ResumeDto |
| DELETE /resumes/{id} | – | 204 |
| GET /resumes/{id}/analysis | – | ResumeAnalysisDto |
| GET /jobs | q, company, skills (comma list), location, exp (candidate years; keeps jobs with minExp ≤ exp), gradYear, type, mode, salaryMin, salaryMax, minMatch, postedWithin (days), verification, sort (`newest`\|`oldest`\|`match`\|`title`), page, size | PageDto<JobSummaryDto> |
| GET /jobs/filters | – | FilterOptionsDto |
| GET /jobs/recommended | limit (default 10) | JobSummaryDto[] |
| GET /jobs/compare | ids=1,2,3 (2–4) | JobDetailDto[] |
| GET /jobs/{id} | – | JobDetailDto |
| GET /jobs/{id}/match | – | MatchDto |
| GET /companies | – | CompanyDto[] (approved companies with open job counts) |
| GET /saved-jobs | – | JobSummaryDto[] |
| POST, DELETE /saved-jobs/{jobId} | – | 204 |
| GET /applications | status (optional) | ApplicationDto[] |
| POST /applications | CreateApplicationRequest | ApplicationDto |
| PUT /applications/{id} | UpdateApplicationRequest | ApplicationDto |
| DELETE /applications/{id} | – | 204 |
| GET /applications/{id}/history | – | ApplicationHistoryDto[] |
| GET /dashboard/summary | – | DashboardSummaryDto |
| GET /skill-gap | jobId | SkillGapDto |
| GET /skill-gap/overall | – | SkillGapDto |
| GET /notifications | unreadOnly (bool) | NotificationDto[] |
| GET /notifications/unread-count | – | CountDto |
| PUT /notifications/{id}/read, PUT /notifications/read-all | – | 204 |
| GET, PUT /preferences | PreferencesDto | PreferencesDto |
| GET /watchlist | – | WatchlistDto[] |
| POST, DELETE /watchlist/{companyId} | – | 204 |
| GET /admin/users | q, page, size | PageDto<AdminUserDto> |
| PUT /admin/users/{id} | UpdateUserRequest | AdminUserDto |
| GET /admin/companies | – | AdminCompanyDto[] |
| POST /admin/companies, PUT /admin/companies/{id} | SaveCompanyRequest | AdminCompanyDto |
| POST /admin/companies/import | ImportCompaniesRequest `{text, approved}` (one `system:token, name, domain` per line, max 200) | ImportCompaniesResult `{created, skipped, invalid, lines[]}` |
| DELETE /admin/companies/{id} | – | 204 |
| GET /admin/sources | – | SourceDto[] |
| PUT /admin/sources/{id} | UpdateSourceRequest | SourceDto |
| POST /admin/sources/{id}/run | – | CollectionLogDto |
| GET /admin/collection-logs | page, size | PageDto<CollectionLogDto> |
| GET /admin/verification-logs | page, size | PageDto<VerificationLogDto> |
| GET /admin/duplicates | – | DuplicateGroupDto[] |
| POST /admin/duplicates/merge | MergeDuplicatesRequest | 204 |
| GET /admin/expired | page, size | PageDto<JobSummaryDto> (EXPIRED/UNAVAILABLE jobs) |
| POST /admin/jobs/{id}/reverify | – | JobSummaryDto |
| DELETE /admin/jobs/{id} | – | 204 |
| GET /admin/stats | – | AdminStatsDto |
