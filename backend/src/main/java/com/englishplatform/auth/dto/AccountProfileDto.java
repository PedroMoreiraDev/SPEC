package com.englishplatform.auth.dto;

import com.englishplatform.auth.domain.UserRole;
import com.englishplatform.student.domain.CefrLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AccountProfileDto {
    private UUID id;
    private String email;
    private String fullName;
    private UserRole role;
    private CefrLevel currentCefrLevel;
    private int dailyGoalMinutes;
    private int todayStudiedMinutes;
    private int currentStreakDays;
    private int longestStreakDays;
    private long completedLessonsCount;
    private long srsCardsCount;
    private long unlockedEndingsCount;
    private Instant createdAt;
}
