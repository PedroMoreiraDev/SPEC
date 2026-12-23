package com.englishplatform.intelligence.dto;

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
public class SpeakingPromptDto {
    private UUID id;
    private String topic;
    private CefrLevel targetCefr;
    private String scenarioDescription;
    private String questionPrompt;
    private int suggestedDurationSeconds;
    private List<String> targetVocabulary;
    private String tipsForFluency;
}
