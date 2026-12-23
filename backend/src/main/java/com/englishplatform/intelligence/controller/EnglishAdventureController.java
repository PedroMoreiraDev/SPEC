package com.englishplatform.intelligence.controller;

import com.englishplatform.auth.domain.User;
import com.englishplatform.auth.repository.UserRepository;
import com.englishplatform.intelligence.adventure.AdventureNarrativeEngine;
import com.englishplatform.intelligence.domain.StudentAdventureSession;
import com.englishplatform.intelligence.dto.adventure.*;
import com.englishplatform.intelligence.service.EnglishAdventureService;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.repository.StudentProfileRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/adventures")
@RequiredArgsConstructor
public class EnglishAdventureController {

    private final EnglishAdventureService adventureService;
    private final AdventureNarrativeEngine narrativeEngine;
    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;

    @GetMapping
    public ResponseEntity<List<AdventureStoryDto>> listStories() {
        return ResponseEntity.ok(adventureService.listStories());
    }

    @GetMapping("/progress")
    public ResponseEntity<AdventureProgressDto> getStudentProgress(
            @AuthenticationPrincipal UserDetails userDetails) {
        UUID profileId = resolveProfileId(userDetails);
        return ResponseEntity.ok(adventureService.getStudentProgress(profileId));
    }

    @PostMapping("/{storyId}/reset")
    public ResponseEntity<Void> resetStorySession(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String storyId) {
        UUID profileId = resolveProfileId(userDetails);
        if (profileId != null) {
            adventureService.resetActiveSession(profileId, storyId);
        }
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{storyId}")
    public ResponseEntity<AdventureStoryDto> getStory(@PathVariable String storyId) {
        return ResponseEntity.ok(adventureService.getStory(storyId));
    }

    @GetMapping("/{storyId}/nodes/{nodeId}")
    public ResponseEntity<AdventureNodeDto> getNode(
            @PathVariable String storyId,
            @PathVariable String nodeId) {
        return ResponseEntity.ok(adventureService.getNode(storyId, nodeId));
    }

    @PostMapping("/{storyId}/sessions/start")
    public ResponseEntity<StudentAdventureSession> startOrResumeSession(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String storyId) {
        UUID profileId = resolveProfileId(userDetails);
        if (profileId == null) {
            return ResponseEntity.badRequest().build();
        }
        StudentAdventureSession session = narrativeEngine.getOrCreateActiveSession(profileId, storyId);
        return ResponseEntity.ok(session);
    }

    @PostMapping("/{storyId}/interact")
    public ResponseEntity<AdventureDialogueTurnResult> processFreeInput(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String storyId,
            @Valid @RequestBody FreeInputInteractionRequest request) {
        UUID profileId = resolveProfileId(userDetails);
        if (profileId == null) {
            return ResponseEntity.badRequest().build();
        }
        AdventureDialogueTurnResult result = narrativeEngine.processFreeInput(profileId, storyId, request);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/{storyId}/nodes/{nodeId}/decide")
    public ResponseEntity<AdventureDecisionResultDto> processDecision(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String storyId,
            @PathVariable String nodeId,
            @RequestBody AdventureDecisionRequest request) {

        UUID profileId = resolveProfileId(userDetails);
        AdventureDecisionResultDto result = adventureService.processDecision(profileId, storyId, nodeId, request);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/vocabulary/send-to-srs")
    public ResponseEntity<Void> sendVocabularyToSrs(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, String> payload) {
        UUID profileId = resolveProfileId(userDetails);
        if (profileId == null) {
            return ResponseEntity.badRequest().build();
        }
        String word = payload != null ? payload.get("word") : null;
        if (word == null || word.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        narrativeEngine.sendVocabularyToSrs(profileId, word);
        return ResponseEntity.ok().build();
    }

    private UUID resolveProfileId(UserDetails userDetails) {
        if (userDetails == null) return null;
        User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        if (user == null) return null;
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId()).orElse(null);
        return profile != null ? profile.getId() : null;
    }
}
