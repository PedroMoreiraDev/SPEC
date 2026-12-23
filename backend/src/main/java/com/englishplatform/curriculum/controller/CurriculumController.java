package com.englishplatform.curriculum.controller;

import com.englishplatform.auth.domain.User;
import com.englishplatform.auth.repository.UserRepository;
import com.englishplatform.curriculum.dto.*;
import com.englishplatform.curriculum.service.CurriculumService;
import com.englishplatform.intelligence.dto.EvaluateProductionRequest;
import com.englishplatform.intelligence.dto.LinguisticFeedbackDto;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.repository.StudentProfileRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/curriculum")
@RequiredArgsConstructor
public class CurriculumController {

    private final CurriculumService curriculumService;
    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;

    @GetMapping("/courses")
    public ResponseEntity<List<CourseSummaryDto>> getAllCourses(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        UUID profileId = resolveProfileId(userDetails);
        List<CourseSummaryDto> courses = curriculumService.getAllCourses(profileId);
        return ResponseEntity.ok(courses);
    }

    @GetMapping("/lessons")
    public ResponseEntity<List<LessonSummaryDto>> getAllLessons(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        UUID profileId = resolveProfileId(userDetails);
        List<LessonSummaryDto> lessons = curriculumService.getAllLessons(profileId);
        return ResponseEntity.ok(lessons);
    }

    @GetMapping("/lessons/{id}")
    public ResponseEntity<LessonDetailDto> getLessonById(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id
    ) {
        UUID profileId = resolveProfileId(userDetails);
        LessonDetailDto lesson = curriculumService.getLessonById(id, profileId);
        return ResponseEntity.ok(lesson);
    }

    @PostMapping("/lessons/{id}/evaluate-production")
    public ResponseEntity<LinguisticFeedbackDto> evaluateLessonProduction(
            @PathVariable UUID id,
            @Valid @RequestBody EvaluateProductionRequest request
    ) {
        LinguisticFeedbackDto feedback = curriculumService.evaluateLessonProduction(id, request.getStudentText());
        return ResponseEntity.ok(feedback);
    }

    @PostMapping("/lessons/{id}/complete")
    public ResponseEntity<LessonCompletionResponseDto> completeLesson(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id,
            @Valid @RequestBody(required = false) CompleteLessonRequest request
    ) {
        UUID profileId = resolveProfileId(userDetails);
        if (profileId == null) {
            return ResponseEntity.badRequest().build();
        }
        CompleteLessonRequest payload = request != null ? request : CompleteLessonRequest.builder().build();
        LessonCompletionResponseDto response = curriculumService.completeLesson(profileId, id, payload);
        return ResponseEntity.ok(response);
    }

    private UUID resolveProfileId(UserDetails userDetails) {
        if (userDetails == null) return null;
        User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        if (user == null) return null;
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId()).orElse(null);
        return profile != null ? profile.getId() : null;
    }
}
