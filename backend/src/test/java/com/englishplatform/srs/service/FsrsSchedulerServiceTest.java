package com.englishplatform.srs.service;

import com.englishplatform.srs.domain.SrsCard;
import com.englishplatform.srs.domain.SrsRating;
import com.englishplatform.srs.domain.SrsState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class FsrsSchedulerServiceTest {

    private FsrsSchedulerService fsrsSchedulerService;

    @BeforeEach
    void setUp() {
        fsrsSchedulerService = new FsrsSchedulerService();
    }

    @Test
    @DisplayName("Novo cartão avaliado como AGAIN deve entrar em LEARNING com 1 dia e lapse registrado")
    void newCardAgainRating() {
        SrsCard card = SrsCard.builder()
                .expression("look forward to")
                .translationPt("estar ansioso por")
                .contextSentence("I look forward to my vacation.")
                .state(SrsState.NEW)
                .build();

        SrsCard result = fsrsSchedulerService.processReview(card, SrsRating.AGAIN);

        assertThat(result.getState()).isEqualTo(SrsState.LEARNING);
        assertThat(result.getScheduledDays()).isEqualTo(1);
        assertThat(result.getLapses()).isEqualTo(1);
        assertThat(result.getReps()).isEqualTo(1);
        assertThat(result.getNextReviewAt()).isAfter(Instant.now().plus(Duration.ofHours(23)));
    }

    @Test
    @DisplayName("Novo cartão avaliado como GOOD deve entrar em REVIEW com intervalo de 3 dias")
    void newCardGoodRating() {
        SrsCard card = SrsCard.builder()
                .expression("make a decision")
                .translationPt("tomar uma decisão")
                .contextSentence("We need to make a decision today.")
                .state(SrsState.NEW)
                .build();

        SrsCard result = fsrsSchedulerService.processReview(card, SrsRating.GOOD);

        assertThat(result.getState()).isEqualTo(SrsState.REVIEW);
        assertThat(result.getScheduledDays()).isEqualTo(3);
        assertThat(result.getLapses()).isEqualTo(0);
        assertThat(result.getStability()).isGreaterThan(2.0f);
    }

    @Test
    @DisplayName("Cartão em REVIEW avaliado como EASY deve expandir significativamente a estabilidade e o intervalo")
    void reviewCardEasyExpandsInterval() {
        SrsCard card = SrsCard.builder()
                .expression("take a break")
                .translationPt("fazer uma pausa")
                .contextSentence("Let's take a break.")
                .state(SrsState.REVIEW)
                .stability(3.0f)
                .difficulty(4.5f)
                .lastReviewAt(Instant.now().minus(Duration.ofDays(3)))
                .build();

        SrsCard result = fsrsSchedulerService.processReview(card, SrsRating.EASY);

        assertThat(result.getState()).isEqualTo(SrsState.REVIEW);
        assertThat(result.getScheduledDays()).isGreaterThan(7);
        assertThat(result.getDifficulty()).isLessThan(4.5f); // Dificuldade deve diminuir
        assertThat(result.getStability()).isGreaterThan(3.0f);
    }

    @Test
    @DisplayName("Cartão em REVIEW avaliado como AGAIN deve resetar estabilidade e ir para RELEARNING")
    void reviewCardAgainLapses() {
        SrsCard card = SrsCard.builder()
                .expression("catch a cold")
                .translationPt("pegar um resfriado")
                .contextSentence("Dress warmly or you will catch a cold.")
                .state(SrsState.REVIEW)
                .stability(8.0f)
                .difficulty(5.0f)
                .lastReviewAt(Instant.now().minus(Duration.ofDays(8)))
                .build();

        SrsCard result = fsrsSchedulerService.processReview(card, SrsRating.AGAIN);

        assertThat(result.getState()).isEqualTo(SrsState.RELEARNING);
        assertThat(result.getScheduledDays()).isEqualTo(1);
        assertThat(result.getLapses()).isEqualTo(1);
        assertThat(result.getStability()).isLessThan(3.0f); // Estabilidade deve colapsar
    }
}

