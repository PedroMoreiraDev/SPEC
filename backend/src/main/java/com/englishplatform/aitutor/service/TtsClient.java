package com.englishplatform.aitutor.service;

import java.util.Optional;

public interface TtsClient {

    record TtsAudioResult(String cacheKey, byte[] wavBytes, boolean cacheHit) {}

    String synthesizeSpeechToUrl(String text, String voiceId);

    default Optional<TtsAudioResult> synthesizeSpeechBytes(String text, String voiceId, double speed) {
        return Optional.empty();
    }

    default Optional<byte[]> getCachedAudioByKey(String cacheKey) {
        return Optional.empty();
    }
}
