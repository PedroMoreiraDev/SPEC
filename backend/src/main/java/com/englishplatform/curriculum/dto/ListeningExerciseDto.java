package com.englishplatform.curriculum.dto;

import com.englishplatform.student.domain.CefrLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ListeningExerciseDto {
    private UUID id;
    private String title;
    private CefrLevel cefrLevel;
    private String contextDescription;
    private String audioText;
    private int estimatedDurationSeconds;

    // Pass 1: Gist Listening
    private GistQuestionDto gistQuestion;

    // Pass 2: Targeted Listening
    private TargetedQuestionDto targetedQuestion;

    // Pass 3: Sincronização Frase a Frase
    private List<TimedSegmentDto> timedTranscript;

    // Pass 4: Frases para Shadowing Guiado
    private List<ShadowingItemDto> shadowingItems;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class GistQuestionDto {
        private String prompt;
        private List<String> options;
        private int correctOptionIndex;
        private String explanation;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TargetedQuestionDto {
        private String prompt;
        private List<String> options;
        private int correctOptionIndex;
        private String explanation;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TimedSegmentDto {
        private int segmentOrder;
        private String speaker;
        private String text;
        private double startSeconds;
        private double endSeconds;
        private List<String> highlightedChunks;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ShadowingItemDto {
        private int order;
        private String textToShadow;
        private String nativeTranslation;
        private String phoneticFocus;
    }
}
