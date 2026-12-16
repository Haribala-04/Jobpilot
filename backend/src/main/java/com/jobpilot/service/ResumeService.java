package com.jobpilot.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jobpilot.dto.ResumeDtos.*;
import com.jobpilot.entity.CandidateProfile;
import com.jobpilot.entity.Resume;
import com.jobpilot.entity.ResumeSkill;
import com.jobpilot.entity.Skill;
import com.jobpilot.enums.JobStatus;
import com.jobpilot.enums.RequirementType;
import com.jobpilot.enums.ResumeStatus;
import com.jobpilot.enums.SkillSource;
import com.jobpilot.exception.ApiException;
import com.jobpilot.parser.ResumeFileReader;
import com.jobpilot.parser.ResumeTextParser;
import com.jobpilot.parser.SkillExtractor;
import com.jobpilot.repository.*;
import com.jobpilot.util.HashUtil;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ResumeService {
    private static final long MAX_BYTES = 5L * 1024 * 1024;

    private final ResumeRepository resumes;
    private final ResumeSkillRepository resumeSkills;
    private final UserRepository users;
    private final CandidateProfileRepository profiles;
    private final JobRepository jobs;
    private final StorageService storage;
    private final ResumeFileReader reader;
    private final ResumeTextParser parser;
    private final SkillExtractor extractor;
    private final SkillService skillService;
    private final ProfileService profileService;
    private final ObjectMapper mapper;
    private final MatchService matchService;

    public ResumeService(ResumeRepository resumes, ResumeSkillRepository resumeSkills, UserRepository users,
                         CandidateProfileRepository profiles, JobRepository jobs, StorageService storage,
                         ResumeFileReader reader, ResumeTextParser parser, SkillExtractor extractor,
                         SkillService skillService, ProfileService profileService, ObjectMapper mapper,
                         MatchService matchService) {
        this.resumes = resumes;
        this.resumeSkills = resumeSkills;
        this.users = users;
        this.profiles = profiles;
        this.jobs = jobs;
        this.storage = storage;
        this.reader = reader;
        this.parser = parser;
        this.extractor = extractor;
        this.skillService = skillService;
        this.profileService = profileService;
        this.mapper = mapper;
        this.matchService = matchService;
    }

    // ---------- upload ----------

    @Transactional
    public ResumeDto upload(Long userId, MultipartFile file) {
        if (file == null || file.isEmpty()) throw ApiException.badRequest("Please choose a file to upload");
        if (file.getSize() > MAX_BYTES) throw new ApiException(org.springframework.http.HttpStatus.PAYLOAD_TOO_LARGE, "File is too large (maximum 5 MB)");

        String original = sanitizeFilename(file.getOriginalFilename());
        String ext = original.contains(".") ? original.substring(original.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT) : "";
        if (!ext.equals("pdf") && !ext.equals("docx")) throw ApiException.badRequest("Only PDF and DOCX resumes are supported");

        byte[] data;
        try {
            data = file.getBytes();
        } catch (IOException e) {
            throw ApiException.badRequest("The file could not be read");
        }
        // Do not trust the extension or Content-Type alone: check the file signature ("magic bytes").
        boolean isPdf = data.length > 5 && data[0] == '%' && data[1] == 'P' && data[2] == 'D' && data[3] == 'F' && data[4] == '-';
        boolean isZip = data.length > 4 && data[0] == 'P' && data[1] == 'K' && data[2] == 3 && data[3] == 4;
        if (ext.equals("pdf") && !isPdf) throw ApiException.badRequest("This file is not a valid PDF");
        if (ext.equals("docx") && !isZip) throw ApiException.badRequest("This file is not a valid DOCX document");

        String text = ext.equals("pdf") ? reader.readPdf(data) : reader.readDocx(data);
        if (text == null || text.isBlank()) {
            throw ApiException.badRequest("No text could be extracted. Scanned or image-only resumes are not supported; please upload a text-based PDF or DOCX.");
        }
        ParsedResume parsed = parser.parse(text);

        Resume r = new Resume();
        r.setUser(users.getReferenceById(userId));
        r.setVersionNo(resumes.maxVersion(userId) + 1);
        r.setOriginalFilename(original);
        r.setStoredPath(storage.store(userId, ext, data));
        r.setContentType(ext.equals("pdf") ? "application/pdf" : "application/vnd.openxmlformats-officedocument.wordprocessingml.document");
        r.setFileSize(data.length);
        r.setSha256(HashUtil.sha256(data));
        r.setStatus(ResumeStatus.PARSED);
        r.setParsedJson(toJson(parsed));
        r.setUploadedAt(Instant.now());
        resumes.deactivateAll(userId);
        r.setActive(true);
        r = resumes.save(r);

        for (String name : parsed.skills()) {
            Skill skill = skillService.resolve(name);
            if (skill == null) continue;
            ResumeSkill rs = new ResumeSkill();
            rs.setResume(r);
            rs.setSkill(skill);
            rs.setSource(SkillSource.DETECTED);
            rs.setConfirmed(false);
            resumeSkills.save(rs);
        }
        return toDto(r);
    }

    // ---------- read ----------

    @Transactional(readOnly = true)
    public List<ResumeDto> list(Long userId) {
        return resumes.findByUserIdOrderByVersionNoDesc(userId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ResumeDto get(Long userId, Long id) {
        return toDto(owned(userId, id));
    }

    // ---------- review ----------

    @Transactional
    public ResumeDto review(Long userId, Long id, ReviewResumeRequest req) {
        Resume r = owned(userId, id);
        if (req.parsed() != null) r.setParsedJson(toJson(sanitize(req.parsed())));

        List<String> confirmed = req.confirmedSkills() == null ? List.of() : req.confirmedSkills();
        Set<String> detectedNames = resumeSkills.findByResumeId(r.getId()).stream()
                .filter(rs -> rs.getSource() == SkillSource.DETECTED)
                .map(rs -> rs.getSkill().getName().toLowerCase(Locale.ROOT)).collect(Collectors.toSet());
        resumeSkills.deleteByResumeId(r.getId());
        resumeSkills.flush();
        Set<Long> seen = new HashSet<>();
        List<String> finalNames = new ArrayList<>();
        for (String name : confirmed) {
            Skill skill = skillService.resolve(name);
            if (skill == null || !seen.add(skill.getId())) continue;
            ResumeSkill rs = new ResumeSkill();
            rs.setResume(r);
            rs.setSkill(skill);
            rs.setSource(detectedNames.contains(skill.getName().toLowerCase(Locale.ROOT)) ? SkillSource.DETECTED : SkillSource.USER_ADDED);
            rs.setConfirmed(true);
            resumeSkills.save(rs);
            finalNames.add(skill.getName());
        }
        r.setStatus(ResumeStatus.REVIEWED);
        resumes.save(r);

        // Confirmed skills become part of the profile; fill blank profile fields only.
        profileService.mergeSkills(userId, finalNames);
        if (req.parsed() != null) {
            CandidateProfile p = profiles.findByUserId(userId).orElse(null);
            if (p != null) {
                if (p.getPhone() == null && req.parsed().phone() != null) p.setPhone(req.parsed().phone());
                if (p.getGraduationYear() == null && req.parsed().graduationYear() != null) p.setGraduationYear(req.parsed().graduationYear());
                profiles.save(p);
            }
        }
        return toDto(r);
    }

    @Transactional
    public ResumeDto activate(Long userId, Long id) {
        Resume r = owned(userId, id);
        resumes.deactivateAll(userId);
        r.setActive(true);
        return toDto(resumes.save(r));
    }

    @Transactional
    public void delete(Long userId, Long id) {
        Resume r = owned(userId, id);
        boolean wasActive = r.isActive();
        resumeSkills.deleteByResumeId(r.getId());
        resumes.delete(r);
        resumes.flush();
        storage.delete(r.getStoredPath());
        if (wasActive) {
            resumes.findByUserIdOrderByVersionNoDesc(userId).stream().findFirst().ifPresent(latest -> {
                latest.setActive(true);
                resumes.save(latest);
            });
        }
    }

    // ---------- analysis ----------

    @Transactional(readOnly = true)
    public ResumeAnalysisDto analyze(Long userId, Long id) {
        Resume r = owned(userId, id);
        ParsedResume p = fromJson(r.getParsedJson());
        CandidateProfile profile = profiles.findWithDetailsByUserId(userId).orElse(null);

        Set<String> resumeSkillNames = resumeSkills.findByResumeId(r.getId()).stream()
                .map(rs -> rs.getSkill().getName()).collect(Collectors.toCollection(TreeSet::new));
        List<String> skillList = new ArrayList<>(resumeSkillNames);

        boolean hasLinks = profile != null && (notBlank(profile.getGithubUrl()) || notBlank(profile.getLinkedinUrl()));
        List<ChecklistItem> checklist = List.of(
                new ChecklistItem("Email address", notBlank(p.email())),
                new ChecklistItem("Phone number", notBlank(p.phone())),
                new ChecklistItem("Education section", !p.education().isEmpty()),
                new ChecklistItem("Graduation year", p.graduationYear() != null),
                new ChecklistItem("Skills section (5 or more skills detected)", skillList.size() >= 5),
                new ChecklistItem("Projects", !p.projects().isEmpty()),
                new ChecklistItem("Experience or internships", !p.experience().isEmpty() || !p.internships().isEmpty()),
                new ChecklistItem("Certifications or courses", !p.certifications().isEmpty()),
                new ChecklistItem("GitHub or LinkedIn link (on your profile)", hasLinks));
        long present = checklist.stream().filter(ChecklistItem::present).count();
        int completeness = (int) Math.round(present * 100.0 / checklist.size());

        List<String> strengths = new ArrayList<>();
        if (skillList.size() >= 8) strengths.add("Lists " + skillList.size() + " recognisable technical skills");
        if (p.projects().size() >= 2) strengths.add("Includes " + p.projects().size() + " projects that show applied work");
        if (!p.internships().isEmpty()) strengths.add("Includes internship experience");
        if (!p.experience().isEmpty()) strengths.add("Includes work experience");
        if (!p.certifications().isEmpty()) strengths.add("Lists certifications or courses");
        if (!p.databases().isEmpty() && !p.languages().isEmpty()) strengths.add("Covers both programming languages and databases");

        List<String> missingKeywords = missingKeywords(resumeSkillNames, profile);

        List<String> suggestions = new ArrayList<>();
        checklist.stream().filter(c -> !c.present()).forEach(c -> suggestions.add("Add or clarify: " + c.label().toLowerCase(Locale.ROOT)));
        if (p.projects().size() == 1) suggestions.add("Add one or two more projects and describe the technologies and your role in each");
        if (!missingKeywords.isEmpty()) {
            suggestions.add("If you genuinely have experience with them, mention skills that current openings ask for, such as "
                    + String.join(", ", missingKeywords.subList(0, Math.min(4, missingKeywords.size()))));
        }
        if (!p.projects().isEmpty() || !p.experience().isEmpty()) {
            suggestions.add("Describe results with numbers where you can (for example, users, response time, or data volume)");
        }

        return new ResumeAnalysisDto(completeness, checklist, strengths, missingKeywords, suggestions, skillList,
                "This is a checklist-based review of your resume content. It is not a prediction of hiring or selection outcomes.");
    }

    /** Skills that appear most often as REQUIRED in currently active jobs, which the resume does not mention. */
    private List<String> missingKeywords(Set<String> have, CandidateProfile profile) {
        Set<String> haveLower = have.stream().map(s -> s.toLowerCase(Locale.ROOT)).collect(Collectors.toSet());
        if (profile != null) profile.getSkills().forEach(s -> haveLower.add(s.getName().toLowerCase(Locale.ROOT)));
        Map<String, Integer> counts = new HashMap<>();
        List<Long> ids = jobs.findIdsByStatusNewestFirst(JobStatus.ACTIVE, PageRequest.of(0, 500));
        if (ids.isEmpty()) return List.of();
        for (int i = 0; i < ids.size(); i += 250) {
            for (var job : jobs.findAllWithDetails(ids.subList(i, Math.min(ids.size(), i + 250)))) {
                job.getSkills().stream().filter(s -> s.getRequirementType() == RequirementType.REQUIRED)
                        .map(s -> s.getSkill().getName())
                        .forEach(n -> counts.merge(n, 1, Integer::sum));
            }
        }
        return counts.entrySet().stream()
                .filter(e -> !haveLower.contains(e.getKey().toLowerCase(Locale.ROOT)))
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()))
                .limit(10).map(Map.Entry::getKey).toList();
    }

    // ---------- helpers ----------

    private Resume owned(Long userId, Long id) {
        return resumes.findByIdAndUserId(id, userId).orElseThrow(() -> ApiException.notFound("Resume"));
    }

    private ResumeDto toDto(Resume r) {
        List<ResumeSkillDto> skills = resumeSkills.findByResumeId(r.getId()).stream()
                .map(rs -> new ResumeSkillDto(rs.getSkill().getName(), rs.getSkill().getCategory(), rs.getSource(), rs.isConfirmed()))
                .sorted(Comparator.comparing(s -> s.name().toLowerCase(Locale.ROOT))).toList();
        return new ResumeDto(r.getId(), r.getVersionNo(), r.getOriginalFilename(), r.getFileSize(), r.getStatus(),
                r.isActive(), r.getUploadedAt(), fromJson(r.getParsedJson()), skills);
    }

    private String toJson(ParsedResume p) {
        try {
            return mapper.writeValueAsString(p);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException(e);
        }
    }

    private ParsedResume fromJson(String json) {
        if (json == null || json.isBlank()) return emptyParsed();
        try {
            ParsedResume p = mapper.readValue(json, ParsedResume.class);
            return sanitize(p);
        } catch (JsonProcessingException e) {
            return emptyParsed();
        }
    }

    private static ParsedResume emptyParsed() {
        return new ParsedResume(null, null, null, List.of(), null, List.of(), List.of(), List.of(), List.of(),
                List.of(), List.of(), List.of(), List.of());
    }

    /** Null lists become empty lists and every list is size/length limited (user-edited data is untrusted). */
    private static ParsedResume sanitize(ParsedResume p) {
        return new ParsedResume(trim(p.name(), 150), trim(p.email(), 255), trim(p.phone(), 40), lim(p.education()),
                p.graduationYear() != null && p.graduationYear() >= 1950 && p.graduationYear() <= 2100 ? p.graduationYear() : null,
                lim(p.skills()), lim(p.languages()), lim(p.frameworks()), lim(p.databases()), lim(p.projects()),
                lim(p.certifications()), lim(p.internships()), lim(p.experience()));
    }

    private static List<String> lim(List<String> in) {
        if (in == null) return List.of();
        return in.stream().filter(s -> s != null && !s.isBlank()).map(s -> trim(s, 300)).limit(30).toList();
    }

    private static String trim(String s, int max) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : (t.length() > max ? t.substring(0, max) : t);
    }

    private static boolean notBlank(String s) {
        return s != null && !s.isBlank();
    }

    private static String sanitizeFilename(String name) {
        if (name == null || name.isBlank()) return "resume";
        String base = name.replace('\\', '/');
        base = base.substring(base.lastIndexOf('/') + 1);
        base = base.replaceAll("[^\\p{L}\\p{N} ._()-]", "_");
        return base.length() > 150 ? base.substring(base.length() - 150) : base;
    }
}
