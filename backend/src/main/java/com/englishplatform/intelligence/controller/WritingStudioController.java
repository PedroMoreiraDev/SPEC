package com.englishplatform.intelligence.controller;

import com.englishplatform.auth.domain.User;
import com.englishplatform.auth.repository.UserRepository;
import com.englishplatform.intelligence.dto.writing.WritingAnalysisDto;
import com.englishplatform.intelligence.dto.writing.WritingPromptDto;
import com.englishplatform.intelligence.dto.writing.WritingSubmissionDto;
import com.englishplatform.intelligence.service.WritingStudioService;
import com.englishplatform.student.domain.CefrLevel;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.repository.StudentProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/writing")
@RequiredArgsConstructor
public class WritingStudioController {

    private final WritingStudioService writingStudioService;
    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;

    @GetMapping("/prompts")
    public ResponseEntity<List<WritingPromptDto>> listPrompts(@RequestParam(required = false) CefrLevel level) {
        return ResponseEntity.ok(writingStudioService.listPrompts(level));
    }

    @GetMapping("/prompts/{promptId}")
    public ResponseEntity<WritingPromptDto> getPrompt(@PathVariable String promptId) {
        return ResponseEntity.ok(writingStudioService.getPrompt(promptId));
    }

    @PostMapping("/analyze")
    public ResponseEntity<WritingAnalysisDto> analyzeWriting(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody WritingSubmissionDto submission) {

        UUID profileId = null;
        if (userDetails != null) {
            User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
            if (user != null) {
                StudentProfile profile = studentProfileRepository.findByUserId(user.getId()).orElse(null);
                if (profile != null) {
                    profileId = profile.getId();
                }
            }
        }

        WritingAnalysisDto result = writingStudioService.analyzeWriting(profileId, submission);
        return ResponseEntity.ok(result);
    }
}
