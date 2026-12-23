package com.englishplatform.intelligence.dto;

import com.englishplatform.intelligence.domain.ErrorCategory;
import com.englishplatform.intelligence.domain.MistakeSeverity;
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
public class MistakeOccurrenceDto {
    private UUID id;
    private ErrorCategory errorCategory;
    private String subCategory;
    private String originalSegment;
    private String suggestedSegment;
    private String contextPhrase;
    private MistakeSeverity severity;
    private Instant createdAt;
}
