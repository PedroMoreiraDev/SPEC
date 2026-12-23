package com.englishplatform.intelligence.controller;

import com.englishplatform.auth.domain.User;
import com.englishplatform.auth.repository.UserRepository;
import com.englishplatform.intelligence.dto.SpeakingAnalysisDto;
import com.englishplatform.intelligence.dto.SpeakingPromptDto;
import com.englishplatform.intelligence.dto.SpeakingSubmissionDto;
import com.englishplatform.intelligence.service.SpeakingStudioService;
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
@RequestMapping("/api/v1/speaking")
@RequiredArgsConstructor
public class SpeakingStudioController {

    private final SpeakingStudioService speakingStudioService;
    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;

    @GetMapping("/prompts")
    public ResponseEntity<List<SpeakingPromptDto>> listPrompts(@RequestParam(required = false) CefrLevel level) {
        return ResponseEntity.ok(speakingStudioService.listPrompts(level));
    }

    @GetMapping("/prompts/{id}")
    public ResponseEntity<SpeakingPromptDto> getPrompt(@PathVariable UUID id) {
        return ResponseEntity.ok(speakingStudioService.getPrompt(id));
    }

    @PostMapping("/analyze")
    public ResponseEntity<SpeakingAnalysisDto> analyzeSpeaking(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody SpeakingSubmissionDto submission) {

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

        SpeakingAnalysisDto analysis = speakingStudioService.analyzeSpeech(profileId, submission);
        return ResponseEntity.ok(analysis);
    }
}
