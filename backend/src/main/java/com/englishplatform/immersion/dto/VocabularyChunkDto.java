package com.englishplatform.immersion.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VocabularyChunkDto {
    private String expression;
    private String translationPt;
    private String contextSentence;
    private String explanation;
}

