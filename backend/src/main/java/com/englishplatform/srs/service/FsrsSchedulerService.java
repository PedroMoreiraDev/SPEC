package com.englishplatform.srs.service;

import com.englishplatform.srs.domain.SrsCard;
import com.englishplatform.srs.domain.SrsRating;
import com.englishplatform.srs.domain.SrsState;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
public class FsrsSchedulerService {

    // Pesos padrão calibrados para retenção alvo de 90%
    private static final float MIN_DIFFICULTY = 1.0f;
    private static final float MAX_DIFFICULTY = 10.0f;

    public SrsCard processReview(SrsCard card, SrsRating rating) {
        Instant now = Instant.now();
        int elapsedDays = 0;

        if (card.getLastReviewAt() != null) {
            long daysBetween = Duration.between(card.getLastReviewAt(), now).toDays();
            elapsedDays = Math.max(0, (int) daysBetween);
        }

        card.setElapsedDays(elapsedDays);
        card.setLastReviewAt(now);
        card.setReps(card.getReps() + 1);

        if (card.getState() == SrsState.NEW) {
            processNewCard(card, rating, now);
        } else {
            processReviewCard(card, rating, elapsedDays, now);
        }

        return card;
    }

    private void processNewCard(SrsCard card, SrsRating rating, Instant now) {
        float initialDifficulty;
        float initialStability;
        int nextIntervalDays;
        SrsState nextState;

        switch (rating) {
            case AGAIN -> {
                initialDifficulty = 7.0f;
                initialStability = 0.4f;
                nextIntervalDays = 1;
                nextState = SrsState.LEARNING;
                card.setLapses(card.getLapses() + 1);
            }
            case HARD -> {
                initialDifficulty = 6.0f;
                initialStability = 1.2f;
                nextIntervalDays = 1;
                nextState = SrsState.LEARNING;
            }
            case GOOD -> {
                initialDifficulty = 5.0f;
                initialStability = 2.8f;
                nextIntervalDays = 3;
                nextState = SrsState.REVIEW;
            }
            case EASY -> {
                initialDifficulty = 3.5f;
                initialStability = 5.5f;
                nextIntervalDays = 6;
                nextState = SrsState.REVIEW;
            }
            default -> throw new IllegalArgumentException("Avaliação inválida: " + rating);
        }

        card.setDifficulty(initialDifficulty);
        card.setStability(initialStability);
        card.setScheduledDays(nextIntervalDays);
        card.setState(nextState);
        card.setNextReviewAt(now.plus(Duration.ofDays(nextIntervalDays)));
    }

    private void processReviewCard(SrsCard card, SrsRating rating, int elapsedDays, Instant now) {
        float oldDifficulty = card.getDifficulty();
        float oldStability = card.getStability();

        // Atualização contínua da dificuldade
        float difficultyDelta = (rating.getValue() - 3) * 0.7f;
        float newDifficulty = Math.max(MIN_DIFFICULTY, Math.min(MAX_DIFFICULTY, oldDifficulty - difficultyDelta));
        card.setDifficulty(newDifficulty);

        if (rating == SrsRating.AGAIN) {
            card.setLapses(card.getLapses() + 1);
            card.setState(SrsState.RELEARNING);
            float newStability = Math.max(0.3f, oldStability * 0.25f);
            card.setStability(newStability);
            card.setScheduledDays(1);
            card.setNextReviewAt(now.plus(Duration.ofDays(1)));
            return;
        }

        // Fator de multiplicação de estabilidade
        float factor;
        switch (rating) {
            case HARD -> factor = 1.25f;
            case GOOD -> factor = 2.40f;
            case EASY -> factor = 3.80f;
            default -> factor = 2.0f;
        }

        // Ajuste pelo nível de dificuldade do card (cards mais difíceis expandem mais devagar)
        float difficultyModifier = (11.0f - newDifficulty) / 6.0f;
        float newStability = Math.max(1.0f, oldStability * factor * difficultyModifier);
        card.setStability(newStability);

        int nextIntervalDays = Math.max(1, Math.round(newStability));
        card.setScheduledDays(nextIntervalDays);
        card.setState(SrsState.REVIEW);
        card.setNextReviewAt(now.plus(Duration.ofDays(nextIntervalDays)));
    }
}

