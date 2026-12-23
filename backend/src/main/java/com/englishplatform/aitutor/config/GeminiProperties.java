package com.englishplatform.aitutor.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "application.ai.gemini")
public class GeminiProperties {

    private String apiKey = "";
    private String baseUrl = "https://generativelanguage.googleapis.com/v1beta";
    private String llmModel = "gemini-3.5-flash-lite";
    private String sttModel = "gemini-3.5-flash-lite";
    private String ttsModel = "gemini-2.5-flash-preview-tts";
    private String defaultVoice = "Kore";
    private int connectTimeoutMs = 5000;
    private int readTimeoutMs = 25000;
    private String ttsCacheDir = "./data/tts-cache";
    private int ttsCacheMaxMemoryEntries = 150;

    public boolean isConfigured() {
        return apiKey != null
                && !apiKey.isBlank()
                && !"mock-key".equalsIgnoreCase(apiKey.trim())
                && !"changeme".equalsIgnoreCase(apiKey.trim());
    }
}
