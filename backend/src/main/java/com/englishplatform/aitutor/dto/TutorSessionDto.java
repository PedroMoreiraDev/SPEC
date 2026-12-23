package com.englishplatform.aitutor.dto;

import com.englishplatform.aitutor.domain.ScenarioType;
import com.englishplatform.student.domain.CefrLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TutorSessionDto {
    private UUID id;
    private ScenarioType scenarioType;
    private String topic;
    private CefrLevel targetCefr;
    private Instant startedAt;
    private Instant endedAt;
    private List<TutorMessageDto> messages;
}

