package com.englishplatform.student.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DailyGoalProgressDto {
    private int dailyGoalMinutes;
    private int todayStudiedMinutes;
    private int remainingMinutes;
    private int progressPercentage;
    private boolean isGoalAchieved;
    private int currentStreakDays;
    private int longestStreakDays;
    private LocalDate lastStudiedDate;
}

