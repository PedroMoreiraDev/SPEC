package com.englishplatform.intelligence.dto;

import com.englishplatform.intelligence.domain.ErrorCategory;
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
public class FossilDrillDto {
    private UUID patternId;
    private String subCategory;
    private ErrorCategory errorCategory;
    private String instruction;
    private String sentenceWithGap;
    private List<String> options;
    private String correctAnswer;
    private String explanation;
}
