package com.englishplatform.intelligence.dto;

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
public class DirectAssociationSubmissionDto {
    private UUID challengeId;
    private List<ItemResponseDto> responses;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ItemResponseDto {
        private int itemIndex;
        private int selectedOptionIndex;
        private long reactionTimeMs;
    }
}
