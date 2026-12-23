package com.englishplatform.aitutor.service;

import com.englishplatform.aitutor.dto.AiTutorStructuredResponse;

import java.util.List;
import java.util.Optional;

public interface LlmClient {

    record ConversationTurn(String role, String text) {}

    AiTutorStructuredResponse generatePedagogicalResponse(String systemPrompt, String userMessage);

    default AiTutorStructuredResponse generatePedagogicalResponse(
            String systemPrompt,
            List<ConversationTurn> history,
            String userMessage
    ) {
        return generatePedagogicalResponse(systemPrompt, userMessage);
    }

    default <T> Optional<T> generateStructuredJson(String systemPrompt, String userPrompt, Class<T> responseType) {
        return Optional.empty();
    }
}
