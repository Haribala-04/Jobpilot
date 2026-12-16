package com.jobpilot.controller;

import com.jobpilot.dto.ResumeDtos.*;
import com.jobpilot.security.AuthUser;
import com.jobpilot.service.ResumeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/v1/resumes")
public class ResumeController {
    private final ResumeService resumes;

    public ResumeController(ResumeService resumes) {
        this.resumes = resumes;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    public ResumeDto upload(@AuthenticationPrincipal AuthUser me, @RequestPart("file") MultipartFile file) {
        return resumes.upload(me.id(), file);
    }

    @GetMapping
    public List<ResumeDto> list(@AuthenticationPrincipal AuthUser me) {
        return resumes.list(me.id());
    }

    @GetMapping("/{id}")
    public ResumeDto get(@AuthenticationPrincipal AuthUser me, @PathVariable Long id) {
        return resumes.get(me.id(), id);
    }

    @PutMapping("/{id}/review")
    public ResumeDto review(@AuthenticationPrincipal AuthUser me, @PathVariable Long id, @RequestBody ReviewResumeRequest body) {
        return resumes.review(me.id(), id, body);
    }

    @PostMapping("/{id}/activate")
    public ResumeDto activate(@AuthenticationPrincipal AuthUser me, @PathVariable Long id) {
        return resumes.activate(me.id(), id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal AuthUser me, @PathVariable Long id) {
        resumes.delete(me.id(), id);
    }

    @GetMapping("/{id}/analysis")
    public ResumeAnalysisDto analysis(@AuthenticationPrincipal AuthUser me, @PathVariable Long id) {
        return resumes.analyze(me.id(), id);
    }
}
