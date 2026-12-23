package com.englishplatform.intelligence.service;

import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Gerador determinístico de assinatura de conteúdo executado exclusivamente no servidor.
 * Normaliza estímulos e enunciados linguísticos para detectar repetições mecânicas,
 * eliminando variações superficiais (caixa alta/baixa, pontuação, múltiplos espaços).
 */
@Component
public class ContentSignatureGenerator {

    /**
     * Gera a assinatura SHA-256 do conteúdo normalizado.
     * Retorna null caso o conteúdo seja nulo ou vazio.
     */
    public String generateSignature(String rawContent) {
        if (rawContent == null || rawContent.isBlank()) {
            return null;
        }

        String normalized = normalize(rawContent);
        if (normalized.isBlank()) {
            return null;
        }

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(normalized.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }

    /**
     * Normalização léxico-estrutural:
     * 1. Converte para caixa baixa.
     * 2. Remove pontuações comuns (, . ! ? ; : " ' - _ / \).
     * 3. Colapsa espaços múltiplos em um único espaço.
     * 4. Remove espaços nas extremidades.
     */
    public String normalize(String input) {
        if (input == null) {
            return "";
        }
        return input.toLowerCase()
                .replaceAll("[\\p{Punct}&&[^']]", " ") // substitui pontuação por espaço
                .replaceAll("'", "")                   // remove apóstrofos (ex: you're -> youre)
                .replaceAll("\\s+", " ")              // colapsa múltiplos espaços
                .trim();
    }
}
