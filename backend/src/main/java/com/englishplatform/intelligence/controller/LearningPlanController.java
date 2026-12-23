package com.englishplatform.intelligence.controller;

import com.englishplatform.auth.domain.User;
import com.englishplatform.auth.repository.UserRepository;
import com.englishplatform.intelligence.dto.CompleteActivityRequest;
import com.englishplatform.intelligence.dto.LearningPlanDto;
import com.englishplatform.intelligence.dto.PlannedActivityDto;
import com.englishplatform.intelligence.service.LearningPlanGeneratorService;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.repository.StudentProfileRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.ZoneId;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/learning-plan")
@RequiredArgsConstructor
public class LearningPlanController {

    private final LearningPlanGeneratorService learningPlanGeneratorService;
    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;

    @GetMapping("/today")
    public ResponseEntity<LearningPlanDto> getTodayPlan(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(required = false) String timeZone
    ) {
        UUID profileId = getStudentProfileId(userDetails.getUsername());
        ZoneId zone = null;
        if (timeZone != null && !timeZone.isBlank()) {
            try {
                zone = ZoneId.of(timeZone);
            } catch (Exception ignored) {
            }
        }

        LearningPlanDto plan = learningPlanGeneratorService.getOrCreateTodayPlan(profileId, zone);
        return ResponseEntity.ok(plan);
    }

    @PatchMapping("/activities/{activityId}/complete")
    public ResponseEntity<PlannedActivityDto> completeActivityPatch(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID activityId,
            @Valid @RequestBody(required = false) CompleteActivityRequest request
    ) {
        return completeActivityInternal(userDetails, activityId, request);
    }

    @PostMapping("/activities/{activityId}/complete")
    public ResponseEntity<PlannedActivityDto> completeActivityPost(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID activityId,
            @Valid @RequestBody(required = false) CompleteActivityRequest request
    ) {
        return completeActivityInternal(userDetails, activityId, request);
    }

    private ResponseEntity<PlannedActivityDto> completeActivityInternal(
            UserDetails userDetails,
            UUID activityId,
            CompleteActivityRequest request
    ) {
        UUID profileId = getStudentProfileId(userDetails.getUsername());
        Integer actualMinutes = (request != null) ? request.getActualMinutesStudied() : null;
        PlannedActivityDto dto = learningPlanGeneratorService.completeActivity(profileId, activityId, actualMinutes);
        return ResponseEntity.ok(dto);
    }

    private UUID getStudentProfileId(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException("Usuário não encontrado: " + email));
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new NoSuchElementException("Perfil de estudante não encontrado para o usuário: " + email));
        return profile.getId();
    }
}
