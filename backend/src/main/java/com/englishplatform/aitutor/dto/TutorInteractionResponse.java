package com.englishplatform.aitutor.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TutorInteractionResponse {
    private UUID messageId;
    private String studentTranscript;
    private String spokenResponse;
    private String audioUrl;
    private Map<String, Object> pedagogicalFeedback;
    private List<AiTutorStructuredResponse.ExtractedVocabDto> extractedVocabulary;
    private Instant createdAt;
}

