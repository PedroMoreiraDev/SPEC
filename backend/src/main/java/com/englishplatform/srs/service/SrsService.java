package com.englishplatform.srs.service;

import com.englishplatform.srs.domain.SrsCard;
import com.englishplatform.srs.domain.SrsRating;
import com.englishplatform.srs.domain.SrsState;
import com.englishplatform.srs.dto.CreateCardRequest;
import com.englishplatform.srs.dto.SrsCardDto;
import com.englishplatform.srs.dto.SrsStatsDto;
import com.englishplatform.srs.repository.SrsCardRepository;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.repository.StudentProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SrsService {

    private final SrsCardRepository srsCardRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final FsrsSchedulerService fsrsSchedulerService;

    @Transactional(readOnly = true)
    public List<SrsCardDto> getDueCards(UUID profileId, int limit) {
        Instant now = Instant.now();
        List<SrsCard> cards = srsCardRepository.findDueCards(profileId, now, PageRequest.of(0, Math.min(limit, 50)));
        return cards.stream().map(this::toDto).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public SrsStatsDto getStats(UUID profileId) {
        Instant now = Instant.now();
        long dueCount = srsCardRepository.countDueCards(profileId, now);
        long totalCount = srsCardRepository.count();
        return SrsStatsDto.builder()
                .dueCardsCount(dueCount)
                .totalCardsCount(totalCount)
                .build();
    }

    @Transactional
    public SrsCardDto createCard(UUID profileId, CreateCardRequest request) {
        StudentProfile profile = studentProfileRepository.findById(profileId)
                .orElseThrow(() -> new NoSuchElementException("Perfil de estudante não encontrado."));

        if (srsCardRepository.existsByStudentProfileIdAndExpressionIgnoreCase(profileId, request.getExpression().trim())) {
            throw new IllegalArgumentException("Esta expressão já está cadastrada no seu vocabulário.");
        }

        SrsCard card = SrsCard.builder()
                .studentProfile(profile)
                .expression(request.getExpression().trim())
                .translationPt(request.getTranslationPt().trim())
                .contextSentence(request.getContextSentence().trim())
                .audioUrl(request.getAudioUrl())
                .notes(request.getNotes())
                .stability(1.0f)
                .difficulty(5.0f)
                .scheduledDays(1)
                .state(SrsState.NEW)
                .nextReviewAt(Instant.now())
                .build();

        SrsCard saved = srsCardRepository.save(card);
        return toDto(saved);
    }

    @Transactional
    public SrsCardDto submitReview(UUID profileId, UUID cardId, SrsRating rating) {
        SrsCard card = srsCardRepository.findById(cardId)
                .orElseThrow(() -> new NoSuchElementException("Cartão de vocabulário não encontrado com o ID: " + cardId));

        if (!card.getStudentProfile().getId().equals(profileId)) {
            throw new IllegalArgumentException("Você não tem permissão para revisar este cartão.");
        }

        SrsCard updatedCard = fsrsSchedulerService.processReview(card, rating);
        SrsCard saved = srsCardRepository.save(updatedCard);

        // Registra 1 minuto de prática na meta diária do aluno
        StudentProfile profile = card.getStudentProfile();
        profile.recordStudyTime(1);
        studentProfileRepository.save(profile);

        return toDto(saved);
    }

    private SrsCardDto toDto(SrsCard card) {
        return SrsCardDto.builder()
                .id(card.getId())
                .expression(card.getExpression())
                .translationPt(card.getTranslationPt())
                .contextSentence(card.getContextSentence())
                .audioUrl(card.getAudioUrl())
                .notes(card.getNotes())
                .stability(card.getStability())
                .difficulty(card.getDifficulty())
                .scheduledDays(card.getScheduledDays())
                .reps(card.getReps())
                .state(card.getState())
                .nextReviewAt(card.getNextReviewAt())
                .build();
    }
}

