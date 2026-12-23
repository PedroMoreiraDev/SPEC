package com.englishplatform.srs.dto;

import com.englishplatform.srs.domain.SrsState;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SrsCardDto {
    private UUID id;
    private String expression;
    private String translationPt;
    private String contextSentence;
    private String audioUrl;
    private String notes;
    private float stability;
    private float difficulty;
    private int scheduledDays;
    private int reps;
    private SrsState state;
    private Instant nextReviewAt;
}

