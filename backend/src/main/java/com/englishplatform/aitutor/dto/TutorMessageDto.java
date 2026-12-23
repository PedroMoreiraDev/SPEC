package com.englishplatform.aitutor.dto;

import com.englishplatform.aitutor.domain.SenderType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TutorMessageDto {
    private UUID id;
    private SenderType senderType;
    private String content;
    private String audioUrl;
    private Map<String, Object> pedagogicalFeedback;
    private Instant createdAt;
}

