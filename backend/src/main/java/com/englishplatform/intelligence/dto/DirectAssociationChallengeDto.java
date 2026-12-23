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
public class DirectAssociationChallengeDto {
    private UUID id;
    private String title;
    private CefrLevel targetCefr;
    private String thematicCategory;
    private List<ChallengeItemDto> items;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChallengeItemDto {
        private int itemIndex;
        private String visualCue; // Nome do ícone conceitual ou cena
        private String conceptClue; // Frase explicativa em inglês sem tradução
        private List<String> options;
        private int correctOptionIndex;
        private String targetChunk;
        private int timeLimitSeconds;
    }
}
