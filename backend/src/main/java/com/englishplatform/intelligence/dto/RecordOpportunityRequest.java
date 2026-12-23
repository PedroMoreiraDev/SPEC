package com.englishplatform.intelligence.dto;

import com.englishplatform.intelligence.domain.OpportunityOutcome;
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
public class RecordOpportunityRequest {

    @NotNull(message = "studentProfileId is mandatory")
    private UUID studentProfileId;

    @NotBlank(message = "competenceId is mandatory")
    private String competenceId;

    @NotBlank(message = "subCategory is mandatory")
    private String subCategory;

    @NotBlank(message = "contextSource is mandatory")
    private String contextSource;

    private String sourceReferenceId;

    private String idempotencyKey;

    @NotNull(message = "outcome is mandatory")
    private OpportunityOutcome outcome;
}
