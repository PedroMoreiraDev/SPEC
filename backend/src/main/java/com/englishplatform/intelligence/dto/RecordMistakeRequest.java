package com.englishplatform.intelligence.dto;

import com.englishplatform.intelligence.domain.ErrorCategory;
import com.englishplatform.intelligence.domain.MistakeSeverity;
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
public class RecordMistakeRequest {

    @NotNull(message = "studentProfileId is mandatory")
    private UUID studentProfileId;

    @NotBlank(message = "competenceId is mandatory")
    private String competenceId;

    @NotNull(message = "errorCategory is mandatory")
    private ErrorCategory errorCategory;

    @NotBlank(message = "subCategory is mandatory")
    private String subCategory;

    @NotBlank(message = "originalSegment is mandatory")
    private String originalSegment;

    @NotBlank(message = "suggestedSegment is mandatory")
    private String suggestedSegment;

    private String contextPhrase;

    @Builder.Default
    private MistakeSeverity severity = MistakeSeverity.MEDIUM;

    @NotBlank(message = "contextSource is mandatory")
    private String contextSource;

    private String sourceReferenceId;

    private String idempotencyKey;

    @Builder.Default
    private float evaluationConfidence = 1.0f;
}
