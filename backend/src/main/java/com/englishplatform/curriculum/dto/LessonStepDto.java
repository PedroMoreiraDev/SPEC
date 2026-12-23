package com.englishplatform.curriculum.dto;

import com.englishplatform.curriculum.domain.StepType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LessonStepDto {
    private UUID id;
    private StepType stepType;
    private int stepOrder;
    private String title;
    private String contentText;
    private String audioAssetUrl;
    private Map<String, Object> payload;
}

