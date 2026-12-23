package com.englishplatform.intelligence.dto.adventure;

import java.util.List;
import java.util.Map;

public record AdventureProgressDto(
        Map<String, List<String>> unlockedEndingsByStory,
        Map<String, AdventureActiveSessionDto> activeSessionsByStory,
        int totalEndingsUnlocked,
        int totalDecisionsMade
) {}
