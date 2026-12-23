package com.englishplatform.aitutor.service;

import com.englishplatform.aitutor.config.GeminiProperties;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class GeminiAiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TtsAudioCacheService ttsAudioCacheService;

    @Test
    @DisplayName("Deve empacotar PCM 24kHz mono em container RIFF/WAV padrão de 44 bytes + payload")
    void shouldWrapRawPcmIntoValidWavContainer() {
        byte[] samplePcm = new byte[4800];
        byte[] wav = DefaultAudioClients.pcmToWav(samplePcm, 24000, 1, 16);

        assertThat(wav).hasSize(44 + samplePcm.length);
        assertThat(new String(wav, 0, 4, StandardCharsets.US_ASCII)).isEqualTo("RIFF");
        assertThat(new String(wav, 8, 4, StandardCharsets.US_ASCII)).isEqualTo("WAVE");
        assertThat(new String(wav, 12, 4, StandardCharsets.US_ASCII)).isEqualTo("fmt ");
        assertThat(new String(wav, 36, 4, StandardCharsets.US_ASCII)).isEqualTo("data");
    }

    @Test
    @DisplayName("Deve remover blocos markdown ```json ao limpar saída do Gemini")
    void shouldStripMarkdownCodeFences() {
        String fenced = "```json\n{\"spoken_response\": \"Hello!\"}\n```";
        assertThat(DefaultLlmClient.stripMarkdownCodeFences(fenced))
                .isEqualTo("{\"spoken_response\": \"Hello!\"}");
    }

    @Test
    @DisplayName("Deve armazenar e recuperar áudio WAV no cache L1/L2 e servir via /api/v1/tutor/audio/stream")
    void shouldCacheAndStreamWavAudio() throws Exception {
        byte[] wav = DefaultAudioClients.pcmToWav(new byte[2048], 24000, 1, 16);
        String key = ttsAudioCacheService.computeKey("Hello Dublin!", "Kore", 1.0);
        ttsAudioCacheService.put(key, wav);

        Optional<byte[]> hit = ttsAudioCacheService.get(key);
        assertThat(hit).isPresent();
        assertThat(hit.get()).hasSize(wav.length);

        mockMvc.perform(get("/api/v1/tutor/audio/stream").param("key", key))
                .andExpect(status().isOk())
                .andExpect(header().string("X-TTS-Cache", "HIT"))
                .andExpect(content().contentType("audio/wav"))
                .andExpect(content().bytes(wav));
    }

    @Test
    @DisplayName("Deve expor /api/v1/ai/status sem vazar segredos e retornar 204 no /tts sem chave configurada")
    @WithMockUser(roles = {"STUDENT"})
    void shouldExposeAiStatusAndReturnNoContentForTtsWhenUnconfigured() throws Exception {
        mockMvc.perform(get("/api/v1/ai/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.provider", is("GEMINI")))
                .andExpect(jsonPath("$.llmModel", containsString("gemini")))
                .andExpect(jsonPath("$.ttsModel", containsString("tts")))
                .andExpect(jsonPath("$.apiKey").doesNotExist());

        mockMvc.perform(post("/api/v1/ai/tts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Could I have a flat white, please?\",\"speed\":1.0}"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("GeminiProperties deve detectar corretamente chave ausente vs chave real")
    void shouldDetectConfiguredApiKey() {
        GeminiProperties props = new GeminiProperties();
        assertThat(props.isConfigured()).isFalse();
        props.setApiKey("mock-key");
        assertThat(props.isConfigured()).isFalse();
        props.setApiKey("AIzaSyRealKeyExample123456");
        assertThat(props.isConfigured()).isTrue();
    }
}
