package com.englishplatform.curriculum.controller;

import com.englishplatform.auth.domain.User;
import com.englishplatform.auth.repository.UserRepository;
import com.englishplatform.curriculum.dto.ListeningExerciseDto;
import com.englishplatform.curriculum.dto.ListeningSubmissionDto;
import com.englishplatform.curriculum.service.ListeningLabService;
import com.englishplatform.student.domain.CefrLevel;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.repository.StudentProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/listening")
@RequiredArgsConstructor
public class ListeningLabController {

    private final ListeningLabService listeningLabService;
    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;

    @GetMapping("/exercises")
    public ResponseEntity<List<ListeningExerciseDto>> listExercises(
            @RequestParam(required = false) CefrLevel level) {
        return ResponseEntity.ok(listeningLabService.listExercises(level));
    }

    @GetMapping("/exercises/{id}")
    public ResponseEntity<ListeningExerciseDto> getExercise(@PathVariable UUID id) {
        return ResponseEntity.ok(listeningLabService.getExercise(id));
    }

    @PostMapping("/exercises/{id}/submit-gist")
    public ResponseEntity<Map<String, Object>> submitGist(
            @PathVariable UUID id,
            @RequestBody ListeningSubmissionDto submission) {
        return ResponseEntity.ok(listeningLabService.evaluateGist(id, submission.getSelectedOptionIndex()));
    }

    @PostMapping("/exercises/{id}/submit-targeted")
    public ResponseEntity<Map<String, Object>> submitTargeted(
            @PathVariable UUID id,
            @RequestBody ListeningSubmissionDto submission) {
        return ResponseEntity.ok(listeningLabService.evaluateTargeted(id, submission.getSelectedOptionIndex()));
    }

    @PostMapping("/exercises/{id}/submit-shadowing")
    public ResponseEntity<Map<String, Object>> submitShadowing(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int itemIndex,
            @RequestBody ListeningSubmissionDto submission) {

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

        return ResponseEntity.ok(listeningLabService.evaluateShadowing(
                profileId,
                id,
                itemIndex,
                submission.getTranscribedText()
        ));
    }
}
