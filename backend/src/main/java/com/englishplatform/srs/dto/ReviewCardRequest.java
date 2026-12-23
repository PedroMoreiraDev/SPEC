package com.englishplatform.srs.dto;

import com.englishplatform.srs.domain.SrsRating;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewCardRequest {

    @NotNull(message = "A avaliação da revisão (rating) é obrigatória.")
    private SrsRating rating;
}

