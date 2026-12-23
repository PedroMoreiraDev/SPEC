package com.englishplatform.intelligence.controller;

import com.englishplatform.intelligence.dto.EvaluateProductionRequest;
import com.englishplatform.intelligence.dto.LinguisticFeedbackDto;
import com.englishplatform.intelligence.service.LinguisticFeedbackService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/intelligence")
@RequiredArgsConstructor
public class LinguisticFeedbackController {

    private final LinguisticFeedbackService linguisticFeedbackService;

    @PostMapping("/evaluate-production")
    public ResponseEntity<LinguisticFeedbackDto> evaluateProduction(
            @Valid @RequestBody EvaluateProductionRequest request
    ) {
        LinguisticFeedbackDto feedback = linguisticFeedbackService.evaluateProduction(
                request.getStudentText(),
                request.getContextPrompt(),
                request.getTargetCefr(),
                request.getActivityMode(),
                request.getExpectedKeywords()
        );
        return ResponseEntity.ok(feedback);
    }
}
