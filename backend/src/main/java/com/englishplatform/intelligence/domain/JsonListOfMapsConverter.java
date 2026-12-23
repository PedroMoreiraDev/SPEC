package com.englishplatform.intelligence.domain;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Resilient JPA AttributeConverter for List<Map<String, Object>> JSON payloads.
 * Works identically across PostgreSQL and H2 (including legacy H2 double-encoded JSON strings).
 */
@Converter
public class JsonListOfMapsConverter implements AttributeConverter<List<Map<String, Object>>, String> {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final TypeReference<List<Map<String, Object>>> LIST_OF_MAPS = new TypeReference<>() {};

    @Override
    public String convertToDatabaseColumn(List<Map<String, Object>> attribute) {
        if (attribute == null || attribute.isEmpty()) {
            return "[]";
        }
        try {
            return MAPPER.writeValueAsString(attribute);
        } catch (Exception e) {
            return "[]";
        }
    }

    @Override
    public List<Map<String, Object>> convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isBlank()) {
            return new ArrayList<>();
        }
        String raw = dbData.trim();
        try {
            // Unwrap legacy H2 double-encoded JSON strings (e.g. "\"[{...}]\"")
            if (raw.startsWith("\"") && raw.endsWith("\"")) {
                String unwrapped = MAPPER.readValue(raw, String.class);
                if (unwrapped != null && !unwrapped.isBlank()) {
                    raw = unwrapped.trim();
                }
            }
            if (!raw.startsWith("[")) {
                return new ArrayList<>();
            }
            List<Map<String, Object>> parsed = MAPPER.readValue(raw, LIST_OF_MAPS);
            return parsed != null ? new ArrayList<>(parsed) : new ArrayList<>();
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }
}
