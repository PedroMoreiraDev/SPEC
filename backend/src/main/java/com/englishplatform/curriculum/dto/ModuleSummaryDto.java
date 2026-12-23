package com.englishplatform.curriculum.dto;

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
public class ModuleSummaryDto {
    private UUID id;
    private UUID courseId;
    private String title;
    private String description;
    private int sortOrder;
    private List<LessonSummaryDto> lessons;
}
