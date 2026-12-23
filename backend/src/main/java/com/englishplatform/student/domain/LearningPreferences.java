package com.englishplatform.student.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class LearningPreferences implements Serializable {
    @Builder.Default
    private String accent = "AMERICAN";
    
    @Builder.Default
    private List<String> interests = new ArrayList<>(List.of("GENERAL", "CAREER"));

    @Builder.Default
    private String timeZone = "America/Sao_Paulo";

    public java.time.ZoneId resolveZoneId() {
        if (timeZone == null || timeZone.isBlank()) {
            return java.time.ZoneId.of("America/Sao_Paulo");
        }
        try {
            return java.time.ZoneId.of(timeZone);
        } catch (Exception e) {
            return java.time.ZoneId.of("America/Sao_Paulo");
        }
    }

    @com.fasterxml.jackson.annotation.JsonCreator(mode = com.fasterxml.jackson.annotation.JsonCreator.Mode.DELEGATING)
    public static LearningPreferences fromJsonString(String json) {
        if (json == null || json.isBlank()) {
            return new LearningPreferences();
        }
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper().readValue(json, LearningPreferences.class);
        } catch (Exception e) {
            return new LearningPreferences();
        }
    }
}

