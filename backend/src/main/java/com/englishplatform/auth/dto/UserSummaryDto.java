package com.englishplatform.auth.dto;

import com.englishplatform.auth.domain.UserRole;
import com.englishplatform.student.domain.CefrLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserSummaryDto {
    private UUID id;
    private String email;
    private String fullName;
    private UserRole role;
    private CefrLevel currentCefrLevel;
    private int dailyGoalMinutes;
    private int currentStreakDays;
}

