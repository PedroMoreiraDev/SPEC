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
public class CourseSummaryDto {
    private UUID id;
    private String title;
    private String description;
    private CefrLevel targetCefrLevel;
    private int sortOrder;
    private int totalLessonsCount;
    private List<ModuleSummaryDto> modules;
}
