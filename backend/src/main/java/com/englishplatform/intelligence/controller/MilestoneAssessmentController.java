package com.englishplatform.intelligence.controller;

import com.englishplatform.auth.domain.User;
import com.englishplatform.auth.repository.UserRepository;
import com.englishplatform.intelligence.dto.assessment.AssessmentSubmissionRequest;
import com.englishplatform.intelligence.dto.assessment.CertificateDto;
import com.englishplatform.intelligence.dto.assessment.MilestoneAssessmentDto;
import com.englishplatform.intelligence.service.MilestoneAssessmentService;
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
@RequestMapping("/api/v1/assessments")
@RequiredArgsConstructor
public class MilestoneAssessmentController {

    private final MilestoneAssessmentService assessmentService;
    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;

    @GetMapping
    public ResponseEntity<List<MilestoneAssessmentDto>> listAssessments() {
        return ResponseEntity.ok(assessmentService.listAssessments());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MilestoneAssessmentDto> getAssessment(@PathVariable String id) {
        return ResponseEntity.ok(assessmentService.getAssessment(id));
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<CertificateDto> submitAssessment(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String id,
            @RequestBody AssessmentSubmissionRequest request) {

        UUID profileId = null;
        String studentName = "SPEC Scholar";

        if (userDetails != null) {
            User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
            if (user != null) {
                studentName = user.getFullName();
                StudentProfile profile = studentProfileRepository.findByUserId(user.getId()).orElse(null);
                if (profile != null) {
                    profileId = profile.getId();
                }
            }
        }

        CertificateDto certificate = assessmentService.submitAssessment(profileId, studentName, request);
        return ResponseEntity.ok(certificate);
    }

    @GetMapping("/certificates/{verificationCode}")
    public ResponseEntity<CertificateDto> getCertificate(@PathVariable String verificationCode) {
        CertificateDto cert = assessmentService.getCertificateByCode(verificationCode);
        if (cert == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(cert);
    }
}
