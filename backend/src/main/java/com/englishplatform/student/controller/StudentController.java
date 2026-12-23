package com.englishplatform.student.controller;

import com.englishplatform.student.dto.DailyGoalProgressDto;
import com.englishplatform.student.dto.LogStudyTimeRequest;
import com.englishplatform.student.dto.UpdateCefrLevelRequest;
import com.englishplatform.student.dto.UpdateDailyGoalRequest;
import com.englishplatform.student.service.StudentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/student")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @GetMapping("/daily-goal")
    public ResponseEntity<DailyGoalProgressDto> getDailyGoalProgress(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        DailyGoalProgressDto dto = studentService.getDailyGoalProgress(userDetails.getUsername());
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/daily-goal/log-time")
    public ResponseEntity<DailyGoalProgressDto> logStudyTime(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody LogStudyTimeRequest request
    ) {
        DailyGoalProgressDto dto = studentService.logStudyTime(
                userDetails.getUsername(),
                request.getMinutes(),
                request.getActivity() != null ? request.getActivity() : "GENERAL_STUDY"
        );
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/daily-goal")
    public ResponseEntity<DailyGoalProgressDto> updateDailyGoal(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody UpdateDailyGoalRequest request
    ) {
        DailyGoalProgressDto dto = studentService.updateDailyGoal(
                userDetails.getUsername(),
                request.getDailyGoalMinutes()
        );
        return ResponseEntity.ok(dto);
    }

    @PutMapping("/cefr-level")
    public ResponseEntity<DailyGoalProgressDto> updateCefrLevel(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody UpdateCefrLevelRequest request
    ) {
        DailyGoalProgressDto dto = studentService.updateCefrLevel(
                userDetails.getUsername(),
                request.getCefrLevel(),
                request.getScore()
        );
        return ResponseEntity.ok(dto);
    }
}

