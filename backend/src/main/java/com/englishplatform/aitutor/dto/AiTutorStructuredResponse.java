package com.englishplatform.aitutor.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiTutorStructuredResponse {

    @JsonProperty("spoken_response")
    private String spokenResponse;

    @JsonProperty("pedagogical_feedback")
    private PedagogicalFeedbackDto pedagogicalFeedback;

    @JsonProperty("extracted_vocabulary")
    @Builder.Default
    private List<ExtractedVocabDto> extractedVocabulary = new ArrayList<>();

    @JsonProperty("mastery_signals")
    @Builder.Default
    private List<MasterySignalDto> masterySignals = new ArrayList<>();

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PedagogicalFeedbackDto {
        private String status;
        private String praise;
        @JsonProperty("original_segment")
        private String originalSegment;
        @JsonProperty("suggested_segment")
        private String suggestedSegment;
        @JsonProperty("explanation_pt")
        private String explanationPt;
        @JsonProperty("error_category")
        private String errorCategory;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ExtractedVocabDto {
        private String expression;
        private String context;
        @JsonProperty("translation_pt")
        private String translationPt;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MasterySignalDto {
        @JsonProperty("competence_code")
        private String competenceCode;
        private String performance;
    }
}

