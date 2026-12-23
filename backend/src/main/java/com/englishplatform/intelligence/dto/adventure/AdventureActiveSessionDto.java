package com.englishplatform.intelligence.dto.adventure;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public record AdventureActiveSessionDto(
        String storyId,
        String currentNodeId,
        int totalDecisions,
        int attemptNumber,
        List<Map<String, Object>> decisionHistory,
        Instant updatedAt
) {}
