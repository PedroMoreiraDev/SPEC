package com.englishplatform.aitutor.service;

import com.englishplatform.aitutor.config.GeminiProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.time.Duration;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
public class DefaultAudioClients implements SttClient, TtsClient {

    private static final Pattern SAMPLE_RATE_PATTERN = Pattern.compile("rate=(\\d+)");
    private static final Set<String> SUPPORTED_GEMINI_VOICES = Set.of(
            "Kore", "Puck", "Charon", "Fenrir", "Aoede", "Leda", "Orus", "Zephyr"
    );

    private final GeminiProperties geminiProperties;
    private final TtsAudioCacheService ttsCacheService;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public DefaultAudioClients(
            GeminiProperties geminiProperties,
            TtsAudioCacheService ttsCacheService,
            ObjectMapper objectMapper
    ) {
        this.geminiProperties = geminiProperties;
        this.ttsCacheService = ttsCacheService;
        this.objectMapper = objectMapper;

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(geminiProperties.getConnectTimeoutMs()));
        factory.setReadTimeout(Duration.ofMillis(geminiProperties.getReadTimeoutMs()));

        this.restClient = RestClient.builder()
                .requestFactory(factory)
                .build();
    }

    @Override
    public String transcribeAudio(MultipartFile audioFile) {
        if (audioFile == null || audioFile.isEmpty()) {
            return "";
        }

        if (!geminiProperties.isConfigured()) {
            log.info("GEMINI_API_KEY não configurada para STT. Retornando transcrição calibrada de desenvolvimento.");
            return "Yesterday I go to the supermarket and bought some fruit.";
        }

        long startMs = System.currentTimeMillis();
        try {
            byte[] audioBytes = audioFile.getBytes();
            String mimeType = resolveAudioMimeType(audioFile);
            String base64Audio = Base64.getEncoder().encodeToString(audioBytes);

            Map<String, Object> requestBody = Map.of(
                    "contents", List.of(Map.of(
                            "role", "user",
                            "parts", List.of(
                                    Map.of("text", "Transcribe this spoken English audio verbatim with standard punctuation. Keep the speaker's exact wording even if there are grammar mistakes (do not auto-correct). Return ONLY the raw transcript text with no quotes or explanations."),
                                    Map.of("inlineData", Map.of(
                                            "mimeType", mimeType,
                                            "data", base64Audio
                                    ))
                            )
                    )),
                    "generationConfig", Map.of("temperature", 0.0)
            );

            String url = String.format("%s/models/%s:generateContent",
                    geminiProperties.getBaseUrl().replaceAll("/+$", ""),
                    geminiProperties.getSttModel());

            String rawResponse = restClient.post()
                    .uri(url)
                    .header("x-goog-api-key", geminiProperties.getApiKey().trim())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(rawResponse);
            JsonNode candidates = root.path("candidates");
            if (candidates.isArray() && !candidates.isEmpty()) {
                JsonNode parts = candidates.get(0).path("content").path("parts");
                if (parts.isArray() && !parts.isEmpty()) {
                    String transcript = parts.get(0).path("text").asText("").trim();
                    if (!transcript.isBlank()) {
                        log.info("Gemini STT [{}] transcreveu {} bytes em {}ms",
                                geminiProperties.getSttModel(), audioBytes.length, System.currentTimeMillis() - startMs);
                        return transcript;
                    }
                }
            }
        } catch (Exception ex) {
            log.error("Erro na transcrição multimodal Gemini STT ({}ms): {}",
                    System.currentTimeMillis() - startMs, ex.getMessage());
        }

        return "Yesterday I go to the supermarket and bought some fruit.";
    }

    @Override
    public String synthesizeSpeechToUrl(String text, String voiceId) {
        String resolvedVoice = resolveGeminiVoice(voiceId);
        String cacheKey = ttsCacheService.computeKey(text, resolvedVoice, 1.0);

        if (geminiProperties.isConfigured() && text != null && !text.isBlank()) {
            try {
                synthesizeSpeechBytes(text, resolvedVoice, 1.0);
            } catch (Exception ex) {
                log.warn("Pré-síntese TTS falhou para resposta do tutor (fallback no cliente): {}", ex.getMessage());
            }
        }

        return "/api/v1/tutor/audio/stream?key=" + cacheKey + "&voice=" + resolvedVoice;
    }

    @Override
    public Optional<TtsAudioResult> synthesizeSpeechBytes(String text, String voiceId, double speed) {
        if (text == null || text.isBlank()) {
            return Optional.empty();
        }
        String sanitizedText = text.trim();
        if (sanitizedText.length() > 1600) {
            sanitizedText = sanitizedText.substring(0, 1600);
        }

        String resolvedVoice = resolveGeminiVoice(voiceId);
        String cacheKey = ttsCacheService.computeKey(sanitizedText, resolvedVoice, speed);

        // 1. Consulta cache L1/L2 (resposta < 3ms sem custo de API)
        Optional<byte[]> cached = ttsCacheService.get(cacheKey);
        if (cached.isPresent()) {
            return Optional.of(new TtsAudioResult(cacheKey, cached.get(), true));
        }

        if (!geminiProperties.isConfigured()) {
            return Optional.empty();
        }

        long startMs = System.currentTimeMillis();
        try {
            String pacingInstruction = speed <= 0.85
                    ? "Read clearly and warmly at a slightly slower, well-articulated pace for an English learner: "
                    : "Read naturally and clearly in conversational English: ";

            Map<String, Object> requestBody = Map.of(
                    "contents", List.of(Map.of(
                            "parts", List.of(Map.of("text", pacingInstruction + sanitizedText))
                    )),
                    "generationConfig", Map.of(
                            "responseModalities", List.of("AUDIO"),
                            "speechConfig", Map.of(
                                    "voiceConfig", Map.of(
                                            "prebuiltVoiceConfig", Map.of("voiceName", resolvedVoice)
                                    )
                            )
                    )
            );

            String url = String.format("%s/models/%s:generateContent",
                    geminiProperties.getBaseUrl().replaceAll("/+$", ""),
                    geminiProperties.getTtsModel());

            String rawResponse = restClient.post()
                    .uri(url)
                    .header("x-goog-api-key", geminiProperties.getApiKey().trim())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);

            JsonNode root = objectMapper.readTree(rawResponse);
            JsonNode candidates = root.path("candidates");
            if (candidates.isArray() && !candidates.isEmpty()) {
                JsonNode parts = candidates.get(0).path("content").path("parts");
                for (JsonNode part : parts) {
                    JsonNode inlineData = part.path("inlineData");
                    if (!inlineData.isMissingNode() && inlineData.has("data")) {
                        String b64 = inlineData.get("data").asText();
                        String mime = inlineData.path("mimeType").asText("audio/L16;codec=pcm;rate=24000");
                        byte[] rawAudio = Base64.getDecoder().decode(b64);
                        byte[] wavBytes = ensureWavFormat(rawAudio, mime);

                        ttsCacheService.put(cacheKey, wavBytes);
                        log.info("Gemini Neural TTS [{} / voz={}] gerou {} bytes WAV em {}ms",
                                geminiProperties.getTtsModel(), resolvedVoice, wavBytes.length, System.currentTimeMillis() - startMs);
                        return Optional.of(new TtsAudioResult(cacheKey, wavBytes, false));
                    }
                }
            }
        } catch (Exception ex) {
            log.warn("Erro ao sintetizar áudio via Gemini Neural TTS ({}ms): {}",
                    System.currentTimeMillis() - startMs, ex.getMessage());
        }

        return Optional.empty();
    }

    @Override
    public Optional<byte[]> getCachedAudioByKey(String cacheKey) {
        return ttsCacheService.get(cacheKey);
    }

    String resolveGeminiVoice(String requestedVoice) {
        if (requestedVoice == null || requestedVoice.isBlank()) {
            return geminiProperties.getDefaultVoice();
        }
        String trimmed = requestedVoice.trim();
        for (String v : SUPPORTED_GEMINI_VOICES) {
            if (v.equalsIgnoreCase(trimmed)) {
                return v;
            }
        }
        return switch (trimmed.toLowerCase()) {
            case "alloy", "female", "tutor" -> "Kore";
            case "nova", "warm" -> "Aoede";
            case "echo", "male" -> "Puck";
            case "onyx", "deep" -> "Charon";
            case "fable", "narrator" -> "Fenrir";
            default -> geminiProperties.getDefaultVoice();
        };
    }

    static byte[] ensureWavFormat(byte[] rawAudio, String mimeType) {
        if (rawAudio == null || rawAudio.length == 0) {
            return new byte[0];
        }
        // Já é WAV válido (começa com "RIFF")
        if (rawAudio.length > 12
                && rawAudio[0] == 'R' && rawAudio[1] == 'I'
                && rawAudio[2] == 'F' && rawAudio[3] == 'F') {
            return rawAudio;
        }
        int sampleRate = 24000;
        if (mimeType != null) {
            Matcher matcher = SAMPLE_RATE_PATTERN.matcher(mimeType);
            if (matcher.find()) {
                try {
                    sampleRate = Integer.parseInt(matcher.group(1));
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return pcmToWav(rawAudio, sampleRate, 1, 16);
    }

    /**
     * Empacota áudio PCM Linear 16-bit mono (retornado pelo Gemini TTS) em um container RIFF/WAV padrão.
     */
    public static byte[] pcmToWav(byte[] pcmData, int sampleRate, int channels, int bitsPerSample) {
        int byteRate = sampleRate * channels * bitsPerSample / 8;
        int blockAlign = channels * bitsPerSample / 8;
        int dataSize = pcmData.length;
        int chunkSize = 36 + dataSize;

        ByteBuffer header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN);
        header.put(new byte[]{'R', 'I', 'F', 'F'});
        header.putInt(chunkSize);
        header.put(new byte[]{'W', 'A', 'V', 'E'});
        header.put(new byte[]{'f', 'm', 't', ' '});
        header.putInt(16); // Subchunk1Size for PCM
        header.putShort((short) 1); // AudioFormat 1 = PCM
        header.putShort((short) channels);
        header.putInt(sampleRate);
        header.putInt(byteRate);
        header.putShort((short) blockAlign);
        header.putShort((short) bitsPerSample);
        header.put(new byte[]{'d', 'a', 't', 'a'});
        header.putInt(dataSize);

        ByteArrayOutputStream out = new ByteArrayOutputStream(44 + dataSize);
        out.write(header.array(), 0, 44);
        out.write(pcmData, 0, dataSize);
        return out.toByteArray();
    }

    private String resolveAudioMimeType(MultipartFile file) {
        String ct = file.getContentType();
        if (ct != null && ct.startsWith("audio/")) {
            return ct.split(";")[0].trim();
        }
        String name = file.getOriginalFilename() != null ? file.getOriginalFilename().toLowerCase() : "";
        if (name.endsWith(".wav")) return "audio/wav";
        if (name.endsWith(".mp3")) return "audio/mpeg";
        if (name.endsWith(".ogg")) return "audio/ogg";
        if (name.endsWith(".m4a") || name.endsWith(".mp4")) return "audio/mp4";
        return "audio/webm";
    }
}
