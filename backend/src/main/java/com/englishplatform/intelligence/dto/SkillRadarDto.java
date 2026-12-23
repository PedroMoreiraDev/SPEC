package com.englishplatform.intelligence.dto;

import com.englishplatform.student.domain.CefrLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SkillRadarDto {
    private SkillDimensionDto reading;
    private SkillDimensionDto listening;
    private SkillDimensionDto speaking;
    private SkillDimensionDto writing;
    private SkillDimensionDto grammar;
    private SkillDimensionDto vocabulary;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SkillDimensionDto {
        private String skillName;
        private int scorePercentage; // 0 a 100
        private CefrLevel estimatedCefr;
        private int confidencePercentage; // 0 a 100
        private int masteredCompetenciesCount;
    }
}
