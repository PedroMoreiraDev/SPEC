package com.englishplatform.immersion.dto;

import com.englishplatform.student.domain.CefrLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImmersionContentResponse {
    private String id;
    private String topic;
    private String title;
    private CefrLevel cefrLevel;
    private int readTimeMinutes;
    private String summary;
    private List<String> paragraphs;
    private String youtubeVideoId;
    private List<VocabularyChunkDto> highlightedVocabulary;
    private List<ImmersionExerciseDto> exercises;
    private boolean poweredByAi;
}

