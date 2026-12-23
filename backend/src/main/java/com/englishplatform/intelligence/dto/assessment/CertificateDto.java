package com.englishplatform.intelligence.dto.assessment;

import java.time.Instant;
import java.util.Map;

public record CertificateDto(
    String certificateId,
    String verificationCode,
    String studentName,
    String targetCefr,
    String title,
    Instant issuedAt,
    int overallScore,
    boolean passed,
    Map<String, Integer> sectionScores,
    String pedagogicalVerdict
) {}
