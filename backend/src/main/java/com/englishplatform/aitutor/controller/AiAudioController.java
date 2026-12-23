package com.englishplatform.aitutor.controller;

import com.englishplatform.aitutor.config.GeminiProperties;
import com.englishplatform.aitutor.dto.TtsRequest;
import com.englishplatform.aitutor.service.SttClient;
import com.englishplatform.aitutor.service.TtsAudioCacheService;
import com.englishplatform.aitutor.service.TtsClient;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/ai")
@RequiredArgsConstructor
public class AiAudioController {

    private static final MediaType MEDIA_TYPE_WAV = MediaType.parseMediaType("audio/wav");

    private final GeminiProperties geminiProperties;
    private final TtsClient ttsClient;
    private final SttClient sttClient;
    private final TtsAudioCacheService ttsAudioCacheService;

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getAiStatus() {
        Map<String, Object> status = new LinkedHashMap<>();
        status.put("provider", "GEMINI");
        status.put("configured", geminiProperties.isConfigured());
        status.put("llmModel", geminiProperties.getLlmModel());
        status.put("sttModel", geminiProperties.getSttModel());
        status.put("ttsModel", geminiProperties.getTtsModel());
        status.put("defaultVoice", geminiProperties.getDefaultVoice());
        status.put("cachedAudioClips", ttsAudioCacheService.getMemoryCachedCount());
        return ResponseEntity.ok(status);
    }

    @PostMapping("/tts")
    public ResponseEntity<byte[]> synthesizeSpeech(@Valid @RequestBody TtsRequest request) {
        Optional<TtsClient.TtsAudioResult> result = ttsClient.synthesizeSpeechBytes(
                request.getText(),
                request.getVoice(),
                request.getSpeed()
        );

        if (result.isEmpty()) {
            // 204 permite fallback silencioso e imediato para Web Speech API no cliente quando sem GEMINI_API_KEY
            return ResponseEntity.noContent().build();
        }

        TtsClient.TtsAudioResult audio = result.get();
        return ResponseEntity.ok()
                .contentType(MEDIA_TYPE_WAV)
                .cacheControl(CacheControl.maxAge(Duration.ofDays(7)).cachePublic())
                .header("X-TTS-Cache", audio.cacheHit() ? "HIT" : "MISS")
                .header("X-TTS-Key", audio.cacheKey())
                .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(audio.wavBytes().length))
                .body(audio.wavBytes());
    }

    @PostMapping(value = "/stt", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> transcribeSpeech(@RequestParam("audio") MultipartFile audioFile) {
        long startMs = System.currentTimeMillis();
        String transcript = sttClient.transcribeAudio(audioFile);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("transcript", transcript);
        body.put("configured", geminiProperties.isConfigured());
        body.put("model", geminiProperties.getSttModel());
        body.put("durationMs", System.currentTimeMillis() - startMs);
        return ResponseEntity.ok(body);
    }
}
