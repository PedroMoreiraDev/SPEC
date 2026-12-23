package com.englishplatform.srs.controller;

import com.englishplatform.auth.domain.User;
import com.englishplatform.auth.repository.UserRepository;
import com.englishplatform.srs.dto.CreateCardRequest;
import com.englishplatform.srs.dto.ReviewCardRequest;
import com.englishplatform.srs.dto.SrsCardDto;
import com.englishplatform.srs.dto.SrsStatsDto;
import com.englishplatform.srs.service.SrsService;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.repository.StudentProfileRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/srs")
@RequiredArgsConstructor
public class SrsController {

    private final SrsService srsService;
    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;

    @GetMapping("/cards/due")
    public ResponseEntity<List<SrsCardDto>> getDueCards(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(defaultValue = "20") int limit
    ) {
        UUID profileId = getStudentProfileId(userDetails.getUsername());
        List<SrsCardDto> dueCards = srsService.getDueCards(profileId, limit);
        return ResponseEntity.ok(dueCards);
    }

    @GetMapping("/stats")
    public ResponseEntity<SrsStatsDto> getStats(@AuthenticationPrincipal UserDetails userDetails) {
        UUID profileId = getStudentProfileId(userDetails.getUsername());
        SrsStatsDto stats = srsService.getStats(profileId);
        return ResponseEntity.ok(stats);
    }

    @PostMapping("/cards")
    public ResponseEntity<SrsCardDto> createCard(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody CreateCardRequest request
    ) {
        UUID profileId = getStudentProfileId(userDetails.getUsername());
        SrsCardDto card = srsService.createCard(profileId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(card);
    }

    @PostMapping("/cards/{id}/review")
    public ResponseEntity<SrsCardDto> submitReview(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id,
            @Valid @RequestBody ReviewCardRequest request
    ) {
        UUID profileId = getStudentProfileId(userDetails.getUsername());
        SrsCardDto card = srsService.submitReview(profileId, id, request.getRating());
        return ResponseEntity.ok(card);
    }

    private UUID getStudentProfileId(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException("Usuário não encontrado: " + email));
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new NoSuchElementException("Perfil de estudante não encontrado."));
        return profile.getId();
    }
}

