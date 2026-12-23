package com.englishplatform.auth.service;

import com.englishplatform.auth.domain.User;
import com.englishplatform.auth.dto.AccountProfileDto;
import com.englishplatform.auth.dto.ChangePasswordRequest;
import com.englishplatform.auth.dto.DeleteAccountRequest;
import com.englishplatform.auth.dto.UpdateProfileRequest;
import com.englishplatform.auth.repository.PasswordResetTokenRepository;
import com.englishplatform.auth.repository.RefreshTokenRepository;
import com.englishplatform.auth.repository.UserRepository;
import com.englishplatform.curriculum.domain.StudentLessonCompletion;
import com.englishplatform.curriculum.repository.StudentLessonCompletionRepository;
import com.englishplatform.intelligence.domain.StudentAdventureEnding;
import com.englishplatform.intelligence.repository.StudentAdventureEndingRepository;
import com.englishplatform.intelligence.repository.StudentAdventureSessionRepository;
import com.englishplatform.srs.domain.SrsCard;
import com.englishplatform.srs.repository.SrsCardRepository;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.repository.StudentProfileRepository;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountService {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final StudentLessonCompletionRepository lessonCompletionRepository;
    private final SrsCardRepository srsCardRepository;
    private final StudentAdventureEndingRepository adventureEndingRepository;
    private final StudentAdventureSessionRepository adventureSessionRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthService authService;

    @Transactional(readOnly = true)
    public AccountProfileDto getProfile(String email) {
        User user = findUserByEmail(email);
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId()).orElse(null);
        return buildProfileDto(user, profile);
    }

    @Transactional
    public AccountProfileDto updateProfile(String email, UpdateProfileRequest request) {
        User user = findUserByEmail(email);
        user.setFullName(request.getFullName().trim());
        userRepository.save(user);

        StudentProfile profile = studentProfileRepository.findByUserId(user.getId()).orElse(null);
        if (profile != null) {
            profile.setDailyGoalMinutes(request.getDailyGoalMinutes());
            studentProfileRepository.save(profile);
        }

        return buildProfileDto(user, profile);
    }

    @Transactional
    public void changePassword(String email, ChangePasswordRequest request) {
        User user = findUserByEmail(email);
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new BadCredentialsException("A senha atual informada está incorreta.");
        }
        if (passwordEncoder.matches(request.getNewPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("A nova senha deve ser diferente da senha atual.");
        }

        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        // Revoga todos os refresh tokens existentes após alteração de senha
        refreshTokenRepository.revokeAllActiveByUserId(user.getId(), Instant.now());
    }

    /**
     * Portabilidade e Acesso aos Dados Pessoais — LGPD (Lei nº 13.709/2018, Art. 18).
     */
    @Transactional(readOnly = true)
    public Map<String, Object> exportPersonalData(String email) {
        User user = findUserByEmail(email);
        StudentProfile profile = studentProfileRepository.findByUserId(user.getId()).orElse(null);

        Map<String, Object> export = new LinkedHashMap<>();
        export.put("platform", "SPEC — Plataforma Inteligente de Inglês");
        export.put("legalBasis", "LGPD (Lei nº 13.709/2018, Art. 18 — Acesso e Portabilidade)");
        export.put("exportedAt", Instant.now().toString());

        Map<String, Object> accountData = new LinkedHashMap<>();
        accountData.put("id", user.getId().toString());
        accountData.put("email", user.getEmail());
        accountData.put("fullName", user.getFullName());
        accountData.put("role", user.getRole().name());
        accountData.put("createdAt", user.getCreatedAt() != null ? user.getCreatedAt().toString() : null);
        export.put("account", accountData);

        if (profile != null) {
            Map<String, Object> learningProfile = new LinkedHashMap<>();
            learningProfile.put("currentCefrLevel", profile.getCurrentCefrLevel() != null ? profile.getCurrentCefrLevel().name() : null);
            learningProfile.put("dailyGoalMinutes", profile.getDailyGoalMinutes());
            learningProfile.put("todayStudiedMinutes", profile.getTodayStudiedMinutes());
            learningProfile.put("currentStreakDays", profile.getCurrentStreakDays());
            learningProfile.put("longestStreakDays", profile.getLongestStreakDays());
            export.put("learningProfile", learningProfile);

            List<Map<String, Object>> completedLessons = lessonCompletionRepository
                    .findByStudentProfileId(profile.getId()).stream()
                    .map(c -> {
                        Map<String, Object> row = new LinkedHashMap<>();
                        row.put("lessonId", c.getLesson().getId().toString());
                        row.put("lessonTitle", c.getLesson().getTitle());
                        row.put("overallScore", c.getOverallScore());
                        row.put("attemptsCount", c.getAttemptsCount());
                        row.put("lastCompletedAt", c.getLastCompletedAt() != null ? c.getLastCompletedAt().toString() : null);
                        return row;
                    }).toList();
            export.put("completedLessons", completedLessons);

            List<Map<String, Object>> srsCards = srsCardRepository
                    .findByStudentProfileId(profile.getId()).stream()
                    .map(card -> {
                        Map<String, Object> row = new LinkedHashMap<>();
                        row.put("expression", card.getExpression());
                        row.put("translationPt", card.getTranslationPt());
                        row.put("contextSentence", card.getContextSentence());
                        row.put("state", card.getState().name());
                        row.put("reps", card.getReps());
                        row.put("stabilityDays", card.getStability());
                        return row;
                    }).toList();
            export.put("srsVocabularyDeck", srsCards);

            List<Map<String, Object>> adventureEndings = adventureEndingRepository
                    .findByStudentProfileId(profile.getId()).stream()
                    .map(e -> {
                        Map<String, Object> row = new LinkedHashMap<>();
                        row.put("storyId", e.getStoryId());
                        row.put("endingNodeId", e.getEndingNodeId());
                        row.put("resolutionType", e.getResolutionType());
                        row.put("unlockedAt", e.getUnlockedAt() != null ? e.getUnlockedAt().toString() : null);
                        return row;
                    }).toList();
            export.put("adventureUnlockedEndings", adventureEndings);
        }

        return export;
    }

    /**
     * Eliminação definitiva de dados pessoais — LGPD (Lei nº 13.709/2018, Art. 18, VI).
     */
    @Transactional
    public void deleteAccount(String email, DeleteAccountRequest request, HttpServletResponse response) {
        User user = findUserByEmail(email);
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new BadCredentialsException("Senha incorreta. A exclusão da conta foi cancelada.");
        }

        refreshTokenRepository.deleteByUserId(user.getId());
        passwordResetTokenRepository.deleteByUserId(user.getId());

        studentProfileRepository.findByUserId(user.getId()).ifPresent(profile -> {
            List<StudentLessonCompletion> completions = lessonCompletionRepository.findByStudentProfileId(profile.getId());
            if (!completions.isEmpty()) lessonCompletionRepository.deleteAll(completions);

            List<StudentAdventureEnding> endings = adventureEndingRepository.findByStudentProfileId(profile.getId());
            if (!endings.isEmpty()) adventureEndingRepository.deleteAll(endings);

            var sessions = adventureSessionRepository.findByStudentProfileId(profile.getId());
            if (!sessions.isEmpty()) adventureSessionRepository.deleteAll(sessions);

            List<SrsCard> cards = srsCardRepository.findByStudentProfileId(profile.getId());
            if (!cards.isEmpty()) srsCardRepository.deleteAll(cards);

            studentProfileRepository.delete(profile);
        });

        userRepository.delete(user);
        authService.clearRefreshCookie(response);
        log.info("Conta excluída definitivamente a pedido do titular (LGPD): userId={}", user.getId());
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email.toLowerCase().trim())
                .orElseThrow(() -> new NoSuchElementException("Usuário não encontrado."));
    }

    private AccountProfileDto buildProfileDto(User user, StudentProfile profile) {
        long completedLessons = 0;
        long srsCards = 0;
        long unlockedEndings = 0;

        if (profile != null) {
            completedLessons = lessonCompletionRepository.findByStudentProfileId(profile.getId()).size();
            srsCards = srsCardRepository.countByStudentProfileId(profile.getId());
            unlockedEndings = adventureEndingRepository.findByStudentProfileId(profile.getId()).size();
        }

        return AccountProfileDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .currentCefrLevel(profile != null ? profile.getCurrentCefrLevel() : null)
                .dailyGoalMinutes(profile != null ? profile.getDailyGoalMinutes() : 30)
                .todayStudiedMinutes(profile != null ? profile.getTodayStudiedMinutes() : 0)
                .currentStreakDays(profile != null ? profile.getCurrentStreakDays() : 0)
                .longestStreakDays(profile != null ? profile.getLongestStreakDays() : 0)
                .completedLessonsCount(completedLessons)
                .srsCardsCount(srsCards)
                .unlockedEndingsCount(unlockedEndings)
                .createdAt(user.getCreatedAt())
                .build();
    }
}
