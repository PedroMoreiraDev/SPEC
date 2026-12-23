package com.englishplatform.immersion.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImmersionExerciseDto {
    private String id;
    private String question;
    private List<String> options;
    private int correctOptionIndex;
    private String explanation;
}

