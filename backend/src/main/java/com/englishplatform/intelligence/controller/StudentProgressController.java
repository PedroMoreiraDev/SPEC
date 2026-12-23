package com.englishplatform.intelligence.controller;

import com.englishplatform.auth.domain.User;
import com.englishplatform.auth.repository.UserRepository;
import com.englishplatform.intelligence.dto.StudentProgressOverviewDto;
import com.englishplatform.intelligence.service.StudentProgressService;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.repository.StudentProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/progress")
@RequiredArgsConstructor
public class StudentProgressController {

    private final StudentProgressService progressService;
    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;

    @GetMapping("/overview")
    public ResponseEntity<StudentProgressOverviewDto> fetchCurrentUserProgress(
            @AuthenticationPrincipal UserDetails userDetails) {
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new NoSuchElementException("Usuário não encontrado: " + userDetails.getUsername()));
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new NoSuchElementException("Perfil não localizado para " + userDetails.getUsername()));

        return ResponseEntity.ok(progressService.getStudentProgressOverview(profile.getId()));
    }

    @GetMapping("/overview/{studentProfileId}")
    public ResponseEntity<StudentProgressOverviewDto> fetchProgressByProfileId(
            @PathVariable UUID studentProfileId) {
        return ResponseEntity.ok(progressService.getStudentProgressOverview(studentProfileId));
    }
}
