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
public class StudentProgressOverviewDto {
    private UUID studentProfileId;
    private CefrLevel overallCefrLevel;
    private int currentStreakDays;
    private int longestStreakDays;
    private int todayStudiedMinutes;
    private int dailyGoalMinutes;

    private SkillRadarDto skillsRadar;
    private FsrsMetricsDto fsrsMetrics;
    private List<CompetenceMilestoneDto> recentMilestones;
    private List<DailyStudyConsistencyDto> last7DaysActivity;
}
