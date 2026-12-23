package com.englishplatform.intelligence.controller;

import com.englishplatform.auth.domain.User;
import com.englishplatform.auth.repository.UserRepository;
import com.englishplatform.intelligence.dto.DirectAssociationChallengeDto;
import com.englishplatform.intelligence.dto.DirectAssociationResultDto;
import com.englishplatform.intelligence.dto.DirectAssociationSubmissionDto;
import com.englishplatform.intelligence.service.DirectAssociationService;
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
@RequestMapping("/api/v1/direct-association")
@RequiredArgsConstructor
public class DirectAssociationController {

    private final DirectAssociationService directAssociationService;
    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;

    @GetMapping("/challenges")
    public ResponseEntity<List<DirectAssociationChallengeDto>> listChallenges(@RequestParam(required = false) CefrLevel level) {
        return ResponseEntity.ok(directAssociationService.listChallenges(level));
    }

    @GetMapping("/challenges/{id}")
    public ResponseEntity<DirectAssociationChallengeDto> getChallenge(@PathVariable UUID id) {
        return ResponseEntity.ok(directAssociationService.getChallenge(id));
    }

    @PostMapping("/evaluate")
    public ResponseEntity<DirectAssociationResultDto> evaluateChallenge(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody DirectAssociationSubmissionDto submission) {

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

        DirectAssociationResultDto result = directAssociationService.evaluateChallenge(profileId, submission);
        return ResponseEntity.ok(result);
    }
}
