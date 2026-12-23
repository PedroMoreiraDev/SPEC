package com.englishplatform.intelligence.dto;

import com.englishplatform.intelligence.domain.ActivityType;
import com.englishplatform.intelligence.domain.EvaluatorType;
import com.englishplatform.intelligence.domain.InteractionChannel;
import com.englishplatform.intelligence.domain.ScaffoldingLevel;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecordEvidenceRequest {

    @NotNull(message = "studentProfileId is mandatory")
    private UUID studentProfileId;

    @NotBlank(message = "competenceId is mandatory")
    private String competenceId;

    @NotNull(message = "interactionChannel is mandatory")
    private InteractionChannel interactionChannel;

    @NotNull(message = "activityType is mandatory")
    private ActivityType activityType;

    @Min(value = 0, message = "score must be >= 0.0")
    @Max(value = 1, message = "score must be <= 1.0")
    private float score;

    /**
     * Demanda cognitiva C_k opcional. Se não informada, o MasteryCalculator deduz pelo activityType.
     */
    private Float cognitiveDemand;

    /**
     * Fator de chute g_k opcional. Se não informado, o MasteryCalculator deduz pelo activityType.
     */
    private Float guessingFactor;

    @NotBlank(message = "contextSource is mandatory (e.g. LESSON, TUTOR_SESSION, EXPLORE_ARTICLE)")
    private String contextSource;

    private String sourceReferenceId;

    /**
     * Texto ou estímulo avaliado. O backend calcula a assinatura canônica SHA-256 a partir dele.
     */
    private String evaluatedContent;

    /**
     * Assinatura legada/opcional de conteúdo. O backend valida e normaliza via ContentSignatureGenerator.
     */
    private String contentSignature;

    @Builder.Default
    private int hintsUsed = 0;

    @Builder.Default
    private boolean modelProvided = false;

    @Builder.Default
    private boolean translationProvided = false;

    private String idempotencyKey;

    @Builder.Default
    @Min(value = 0, message = "evaluationConfidence must be >= 0.0")
    @Max(value = 1, message = "evaluationConfidence must be <= 1.0")
    private float evaluationConfidence = 1.0f;

    @Builder.Default
    private EvaluatorType evaluatorType = EvaluatorType.DETERMINISTIC;

    @Builder.Default
    private String evaluatorVersion = "v1.0";

    @Builder.Default
    private ScaffoldingLevel scaffoldingLevel = ScaffoldingLevel.NOT_RECORDED;
}
