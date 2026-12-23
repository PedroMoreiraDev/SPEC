package com.englishplatform.aitutor.service;

import org.springframework.web.multipart.MultipartFile;

public interface SttClient {
    String transcribeAudio(MultipartFile audioFile);
}

