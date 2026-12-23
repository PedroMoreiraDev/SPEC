package com.englishplatform.immersion.controller;

import com.englishplatform.immersion.dto.ImmersionContentResponse;
import com.englishplatform.immersion.dto.ImmersionRequest;
import com.englishplatform.immersion.service.ImmersionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/immersion")
@RequiredArgsConstructor
public class ImmersionController {

    private final ImmersionService immersionService;

    @PostMapping("/generate")
    public ResponseEntity<ImmersionContentResponse> generateContent(@Valid @RequestBody ImmersionRequest request) {
        ImmersionContentResponse response = immersionService.generateContent(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/trending")
    public ResponseEntity<List<String>> getTrendingTopics() {
        return ResponseEntity.ok(immersionService.getTrendingTopics());
    }

    @PostMapping("/lookup")
    public ResponseEntity<com.englishplatform.immersion.dto.VocabularyChunkDto> lookupExpression(
            @Valid @RequestBody com.englishplatform.immersion.dto.LookupWordRequest request
    ) {
        return ResponseEntity.ok(immersionService.lookupExpression(request));
    }
}

