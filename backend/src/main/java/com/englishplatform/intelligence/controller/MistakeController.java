package com.englishplatform.intelligence.controller;

import com.englishplatform.auth.domain.User;
import com.englishplatform.auth.repository.UserRepository;
import com.englishplatform.intelligence.dto.FossilDrillDto;
import com.englishplatform.intelligence.dto.FossilizedPatternDto;
import com.englishplatform.intelligence.dto.MistakeOccurrenceDto;
import com.englishplatform.intelligence.dto.PracticeDrillSubmission;
import com.englishplatform.intelligence.service.MistakeIntelligenceService;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.repository.StudentProfileRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/mistakes")
@RequiredArgsConstructor
public class MistakeController {

    private final MistakeIntelligenceService mistakeService;
    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;

    @GetMapping("/patterns")
    public ResponseEntity<List<FossilizedPatternDto>> getAllPatterns(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        UUID profileId = getStudentProfileId(userDetails.getUsername());
        List<FossilizedPatternDto> patterns = mistakeService.getAllPatterns(profileId);
        return ResponseEntity.ok(patterns);
    }

    @GetMapping("/recent")
    public ResponseEntity<List<MistakeOccurrenceDto>> getRecentMistakes(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "20") int limit
    ) {
        UUID profileId = getStudentProfileId(userDetails.getUsername());
        List<MistakeOccurrenceDto> mistakes = mistakeService.getRecentMistakes(profileId, limit);
        return ResponseEntity.ok(mistakes);
    }

    @GetMapping("/patterns/{patternId}/drill")
    public ResponseEntity<FossilDrillDto> getDrill(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID patternId
    ) {
        UUID profileId = getStudentProfileId(userDetails.getUsername());
        FossilDrillDto drill = mistakeService.generateDrill(profileId, patternId);
        return ResponseEntity.ok(drill);
    }

    @PostMapping("/patterns/{patternId}/practice")
    public ResponseEntity<FossilizedPatternDto> submitPractice(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID patternId,
            @Valid @RequestBody PracticeDrillSubmission submission
    ) {
        UUID profileId = getStudentProfileId(userDetails.getUsername());
        FossilizedPatternDto updatedPattern = mistakeService.submitDrillPractice(
                profileId, patternId, submission.getAnswer());
        return ResponseEntity.ok(updatedPattern);
    }

    private UUID getStudentProfileId(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException("Usuário não encontrado: " + email));
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new NoSuchElementException("Perfil de estudante não encontrado para: " + email));
        return profile.getId();
    }
}
