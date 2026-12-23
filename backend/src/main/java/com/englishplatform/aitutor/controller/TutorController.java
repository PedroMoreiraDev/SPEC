package com.englishplatform.aitutor.controller;

import com.englishplatform.aitutor.dto.CreateSessionRequest;
import com.englishplatform.aitutor.dto.TutorInteractionRequest;
import com.englishplatform.aitutor.dto.TutorInteractionResponse;
import com.englishplatform.aitutor.dto.TutorSessionDto;
import com.englishplatform.aitutor.service.TtsClient;
import com.englishplatform.aitutor.service.TutorSessionService;
import com.englishplatform.auth.domain.User;
import com.englishplatform.auth.repository.UserRepository;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.repository.StudentProfileRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tutor")
@RequiredArgsConstructor
public class TutorController {

    private static final MediaType MEDIA_TYPE_WAV = MediaType.parseMediaType("audio/wav");

    private final TutorSessionService tutorSessionService;
    private final TtsClient ttsClient;
    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;

    @PostMapping("/sessions")
    public ResponseEntity<TutorSessionDto> createSession(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody CreateSessionRequest request
    ) {
        UUID profileId = getStudentProfileId(userDetails.getUsername());
        TutorSessionDto session = tutorSessionService.createSession(profileId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(session);
    }

    @GetMapping("/sessions/{id}")
    public ResponseEntity<TutorSessionDto> getSession(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id
    ) {
        UUID profileId = getStudentProfileId(userDetails.getUsername());
        TutorSessionDto session = tutorSessionService.getSessionDetails(profileId, id);
        return ResponseEntity.ok(session);
    }

    @PostMapping("/sessions/{id}/messages")
    public ResponseEntity<TutorInteractionResponse> sendMessage(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id,
            @Valid @RequestBody TutorInteractionRequest request
    ) {
        UUID profileId = getStudentProfileId(userDetails.getUsername());
        TutorInteractionResponse response = tutorSessionService.processTextMessage(profileId, id, request.getMessage());
        return ResponseEntity.ok(response);
    }

    @PostMapping(value = "/sessions/{id}/audio-message", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<TutorInteractionResponse> sendAudioMessage(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable UUID id,
            @RequestParam("audio") MultipartFile audioFile
    ) {
        UUID profileId = getStudentProfileId(userDetails.getUsername());
        TutorInteractionResponse response = tutorSessionService.processAudioMessage(profileId, id, audioFile);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/audio/stream")
    public ResponseEntity<byte[]> streamSynthesizedAudio(
            @RequestParam(value = "key", required = false) String cacheKey,
            @RequestParam(value = "text", required = false) String text,
            @RequestParam(value = "voice", required = false) String voice
    ) {
        if (cacheKey != null && !cacheKey.isBlank()) {
            Optional<byte[]> cached = ttsClient.getCachedAudioByKey(cacheKey);
            if (cached.isPresent()) {
                return ResponseEntity.ok()
                        .contentType(MEDIA_TYPE_WAV)
                        .cacheControl(CacheControl.maxAge(Duration.ofDays(7)).cachePublic())
                        .header("X-TTS-Cache", "HIT")
                        .body(cached.get());
            }
        }
        if (text != null && !text.isBlank()) {
            Optional<TtsClient.TtsAudioResult> generated = ttsClient.synthesizeSpeechBytes(text, voice, 1.0);
            if (generated.isPresent()) {
                return ResponseEntity.ok()
                        .contentType(MEDIA_TYPE_WAV)
                        .cacheControl(CacheControl.maxAge(Duration.ofDays(7)).cachePublic())
                        .header("X-TTS-Cache", generated.get().cacheHit() ? "HIT" : "MISS")
                        .body(generated.get().wavBytes());
            }
        }
        return ResponseEntity.noContent().build();
    }

    private UUID getStudentProfileId(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NoSuchElementException("Usuário não encontrado: " + email));
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new NoSuchElementException("Perfil de estudante não encontrado."));
        return profile.getId();
    }
}

