package com.englishplatform.intelligence.service;

import com.englishplatform.aitutor.service.LlmClient;
import com.englishplatform.intelligence.dto.LinguisticFeedbackDto;
import com.englishplatform.intelligence.dto.LinguisticFeedbackDto.L1TrapCorrectionDto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Evaluates student English production (written or transcribed speech) with
 * Brazilian Portuguese L1-transfer awareness ("Portugles vs Natural English").
 * Uses Gemini 2.5 Flash when configured, falling back to a deterministic L1-trap engine.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LinguisticFeedbackService {

    private final LlmClient llmClient;

    private static final String SYSTEM_PROMPT = """
            You are an Applied Linguist and SLA Coach specializing in Brazilian Portuguese (PT-BR) speakers learning English.
            Evaluate the student's English production honestly, warmly, and constructively.
            Focus heavily on real Brazilian Portuguese L1 transfer traps ("Portugles"):
            - Omitted subject ("Is very good" -> "It's very good")
            - Existence verb ("Have a subway near here?" -> "Is there a subway near here?")
            - Symptoms ("I am with fever" -> "I have a fever")
            - False friends ("actually" for "currently", "pretend" for "intend", "parents" for "relatives", "attend" for "answer", "support" for "can't stand", "prove" for "try on", "account" for "check/bill")
            - "I am agree" -> "I agree"
            - "make vs do" collocations ("make laundry" -> "do laundry", "do plans" -> "make plans")
            - "water without gas" -> "still water"
            - Present Simple with "since/for" ("I work here since 2022" -> "I've been working here since 2022")
            - Percentages ("increased in 20%" -> "increased by 20%")
            - Pragmatic politeness ("I want / Give me" at counters -> "I'd like / Could I get")

            Return ONLY valid JSON matching this exact schema (no markdown, no extra keys):
            {
              "communicativeIntent": 0-100 integer,
              "linguisticAccuracy": 0-100 integer,
              "pragmaticAppropriateness": 0-100 integer,
              "demonstratedCefr": "A1" | "A2" | "B1" | "B2" | "C1",
              "coachSummaryPtBr": "2 concise encouraging sentences in Brazilian Portuguese explaining the score and main next step.",
              "strengths": ["1 to 3 concrete strengths in Brazilian Portuguese"],
              "l1TrapsDetected": [
                {
                  "portugles": "exact awkward/incorrect phrase from student text",
                  "naturalEnglish": "natural idiomatic English correction",
                  "explanationPtBr": "brief clear explanation in Brazilian Portuguese of why natives say it this way"
                }
              ],
              "upgradedVersion": "A polished, natural i+1 English version preserving the student's exact intent."
            }

            Rules:
            - Only include items in l1TrapsDetected when there is a real grammatical, lexical, pragmatic, or Portugles issue (max 4 items; empty list [] if the English is already natural).
            - If the student wrote in Portuguese instead of English, set scores below 35 and explain gently in PT-BR.
            - Keep all explanations and coaching strictly in Brazilian Portuguese (PT-BR), and English examples in natural modern English.
            """;

    public LinguisticFeedbackDto evaluateProduction(
            String studentText,
            String contextPrompt,
            String targetCefr,
            String activityMode,
            List<String> expectedKeywords
    ) {
        String text = studentText != null ? studentText.trim() : "";
        String cefr = (targetCefr != null && !targetCefr.isBlank()) ? targetCefr.trim().toUpperCase() : "B1";

        if (text.length() < 12) {
            return LinguisticFeedbackDto.builder()
                    .communicativeIntent(25)
                    .linguisticAccuracy(30)
                    .pragmaticAppropriateness(25)
                    .overallScore(27)
                    .demonstratedCefr("A1")
                    .passed(false)
                    .poweredByAi(false)
                    .coachSummaryPtBr("Sua resposta ficou muito curta. Escreva pelo menos 1 ou 2 frases completas em inglês respondendo ao cenário proposto.")
                    .strengths(List.of())
                    .l1TrapsDetected(List.of())
                    .upgradedVersion("")
                    .build();
        }

        // 1. Try real Gemini 2.5 Flash structured evaluation
        String userPrompt = buildUserPrompt(text, contextPrompt, cefr, activityMode, expectedKeywords);
        Optional<AiEvaluationPayload> aiResult = llmClient.generateStructuredJson(
                SYSTEM_PROMPT,
                userPrompt,
                AiEvaluationPayload.class
        );

        if (aiResult.isPresent()) {
            return mapAiPayload(aiResult.get(), text, cefr);
        }

        // 2. Deterministic L1-transfer & rubric fallback (used in test profile or offline mode)
        return buildDeterministicFeedback(text, cefr, expectedKeywords);
    }

    private String buildUserPrompt(
            String studentText,
            String contextPrompt,
            String targetCefr,
            String activityMode,
            List<String> expectedKeywords
    ) {
        StringBuilder sb = new StringBuilder();
        sb.append("Activity Mode: ").append(activityMode != null ? activityMode : "LESSON_PRODUCTION").append('\n');
        sb.append("Target CEFR Level: ").append(targetCefr).append('\n');
        if (contextPrompt != null && !contextPrompt.isBlank()) {
            sb.append("Scenario / Prompt: ").append(contextPrompt).append('\n');
        }
        if (expectedKeywords != null && !expectedKeywords.isEmpty()) {
            sb.append("Recommended Chunks / Keywords: ").append(String.join(", ", expectedKeywords)).append('\n');
        }
        sb.append("Student Production:\n\"\"\"\n").append(studentText).append("\n\"\"\"");
        return sb.toString();
    }

    private LinguisticFeedbackDto mapAiPayload(AiEvaluationPayload ai, String originalText, String fallbackCefr) {
        int intent = clamp(ai.getCommunicativeIntent(), 0, 100);
        int accuracy = clamp(ai.getLinguisticAccuracy(), 0, 100);
        int pragmatic = clamp(ai.getPragmaticAppropriateness(), 0, 100);
        int overall = (int) Math.round(intent * 0.40 + accuracy * 0.35 + pragmatic * 0.25);

        String demonstrated = normalizeCefr(ai.getDemonstratedCefr(), fallbackCefr);

        List<L1TrapCorrectionDto> traps = new ArrayList<>();
        if (ai.getL1TrapsDetected() != null) {
            for (AiL1Trap trap : ai.getL1TrapsDetected()) {
                if (trap != null && trap.getPortugles() != null && !trap.getPortugles().isBlank()
                        && trap.getNaturalEnglish() != null && !trap.getNaturalEnglish().isBlank()) {
                    traps.add(L1TrapCorrectionDto.builder()
                            .portugles(trap.getPortugles().trim())
                            .naturalEnglish(trap.getNaturalEnglish().trim())
                            .explanationPtBr(trap.getExplanationPtBr() != null ? trap.getExplanationPtBr().trim() : "")
                            .build());
                }
            }
        }

        List<String> strengths = ai.getStrengths() != null
                ? ai.getStrengths().stream().filter(s -> s != null && !s.isBlank()).limit(3).toList()
                : List.of();

        String summary = (ai.getCoachSummaryPtBr() != null && !ai.getCoachSummaryPtBr().isBlank())
                ? ai.getCoachSummaryPtBr().trim()
                : (overall >= 75
                        ? "Ótima produção comunicativa! Confira abaixo os detalhes de naturalidade e a versão recomendada i+1."
                        : "Bom esforço! Veja os ajustes sugeridos abaixo para soar mais natural em inglês.");

        String upgraded = (ai.getUpgradedVersion() != null && !ai.getUpgradedVersion().isBlank())
                ? ai.getUpgradedVersion().trim()
                : originalText;

        return LinguisticFeedbackDto.builder()
                .communicativeIntent(intent)
                .linguisticAccuracy(accuracy)
                .pragmaticAppropriateness(pragmatic)
                .overallScore(overall)
                .demonstratedCefr(demonstrated)
                .passed(overall >= 75)
                .poweredByAi(true)
                .coachSummaryPtBr(summary)
                .strengths(strengths)
                .l1TrapsDetected(traps)
                .upgradedVersion(upgraded)
                .build();
    }

    /**
     * Deterministic Brazilian Portuguese L1-transfer detector + rubric scorer.
     */
    private LinguisticFeedbackDto buildDeterministicFeedback(
            String text,
            String targetCefr,
            List<String> expectedKeywords
    ) {
        String lower = text.toLowerCase();
        List<L1TrapCorrectionDto> traps = detectKnownL1Traps(lower);
        List<String> strengths = new ArrayList<>();

        int words = text.split("\\s+").length;
        int matchedKeywords = 0;
        if (expectedKeywords != null) {
            for (String kw : expectedKeywords) {
                if (kw != null && !kw.isBlank() && lower.contains(kw.toLowerCase())) {
                    matchedKeywords++;
                }
            }
        }

        int intent = Math.min(100, 62 + Math.min(25, words * 2) + matchedKeywords * 6);
        int accuracy = Math.max(40, Math.min(96, 88 - traps.size() * 14 + (words >= 12 ? 6 : 0)));
        int pragmatic = 72;
        if (lower.contains("please") || lower.contains("thank") || lower.contains("could ")
                || lower.contains("would ") || lower.contains("i'd like") || lower.contains("excuse me")
                || lower.contains("appreciate") || lower.contains("however")) {
            pragmatic = 92;
            strengths.add("Bom uso de marcadores de cortesia e atenuação pragmática em inglês.");
        }
        if (matchedKeywords > 0) {
            strengths.add("Você aplicou vocabulário e chunks relevantes ao contexto (" + matchedKeywords + " termo(s)-chave).");
        }
        if (words >= 15) {
            strengths.add("Boa extensão comunicativa, desenvolvendo ideias completas em inglês.");
        }
        if (strengths.isEmpty()) {
            strengths.add("Mensagem compreensível e alinhada à intenção comunicativa da proposta.");
        }

        int overall = (int) Math.round(intent * 0.40 + accuracy * 0.35 + pragmatic * 0.25);
        String upgraded = applyDeterministicUpgrades(text);

        String summary;
        if (!traps.isEmpty()) {
            summary = String.format(
                    "Sua mensagem comunicou bem a ideia (nota %d%%), mas detectamos %d padrão(ões) de interferência do português (Portuglês). Confira a comparação abaixo e tente incorporar a versão natural.",
                    overall, traps.size()
            );
        } else if (overall >= 85) {
            summary = String.format(
                    "Excelente produção (nota %d%%)! Sem armadilhas de Portuglês detectadas, com bom registro pragmático e clareza para o nível %s.",
                    overall, targetCefr
            );
        } else {
            summary = String.format(
                    "Boa produção (nota %d%%)! Para elevar ainda mais a fluidez ao nível %s, incorpore expressões idiomáticas e marcadores de polidez da proposta.",
                    overall, targetCefr
            );
        }

        return LinguisticFeedbackDto.builder()
                .communicativeIntent(intent)
                .linguisticAccuracy(accuracy)
                .pragmaticAppropriateness(pragmatic)
                .overallScore(overall)
                .demonstratedCefr(overall >= 82 ? targetCefr : (overall >= 65 ? "A2" : "A1"))
                .passed(overall >= 75)
                .poweredByAi(false)
                .coachSummaryPtBr(summary)
                .strengths(strengths)
                .l1TrapsDetected(traps)
                .upgradedVersion(upgraded)
                .build();
    }

    private List<L1TrapCorrectionDto> detectKnownL1Traps(String lower) {
        List<L1TrapCorrectionDto> traps = new ArrayList<>();

        if (Pattern.compile("\\b(i am|i'm)\\s+with\\s+(fever|headache|cold|flu|pain|sore throat|cough)").matcher(lower).find()) {
            traps.add(L1TrapCorrectionDto.builder()
                    .portugles("I am with fever / pain")
                    .naturalEnglish("I have a fever / a headache / a sore throat")
                    .explanationPtBr("Em inglês, sintomas nunca usam 'to be with' — usamos sempre 'have + a + sintoma'.")
                    .build());
        }
        if (Pattern.compile("\\b(i am|i'm)\\s+(not\\s+)?agree\\b").matcher(lower).find()) {
            traps.add(L1TrapCorrectionDto.builder()
                    .portugles("I am agree / I am not agree")
                    .naturalEnglish("I agree / I don't agree")
                    .explanationPtBr("'Agree' em inglês é um verbo principal (não adjetivo), por isso não leva 'am'.")
                    .build());
        }
        if (Pattern.compile("\\bhave\\s+a\\s+(subway|station|pharmacy|bank|hotel|restaurant|bus|park)\\b").matcher(lower).find()) {
            traps.add(L1TrapCorrectionDto.builder()
                    .portugles("Have a ... near here?")
                    .naturalEnglish("Is there a ... near here?")
                    .explanationPtBr("Para indicar existência de lugares, o inglês sempre usa 'There is / Is there' em vez de 'have'.")
                    .build());
        }
        if (Pattern.compile("(^|[.!?]\\s+)is\\s+(very|really|so|good|nice|cold|hot|great|important)\\b").matcher(lower).find()) {
            traps.add(L1TrapCorrectionDto.builder()
                    .portugles("Is very good / nice...")
                    .naturalEnglish("It's very good / nice...")
                    .explanationPtBr("Diferente do português, o inglês exige o sujeito explícito 'It' antes de 'is'.")
                    .build());
        }
        if (lower.contains("water without gas")) {
            traps.add(L1TrapCorrectionDto.builder()
                    .portugles("water without gas")
                    .naturalEnglish("still water")
                    .explanationPtBr("Em restaurantes, água sem gás é 'still water' (e com gás é 'sparkling water'). 'Gas' nos EUA significa gasolina.")
                    .build());
        }
        if (Pattern.compile("\\bpretend\\s+to\\s+(move|travel|study|work|live|go|buy|start)\\b").matcher(lower).find()) {
            traps.add(L1TrapCorrectionDto.builder()
                    .portugles("I pretend to travel / move")
                    .naturalEnglish("I intend to / I plan to travel / move")
                    .explanationPtBr("Falso cognato clássico: 'pretend' significa fingir; para 'pretender', use 'intend to' ou 'plan to'.")
                    .build());
        }
        if (Pattern.compile("\\b(make|made)\\s+(the\\s+)?(laundry|dishes|homework|exercise)\\b").matcher(lower).find()) {
            traps.add(L1TrapCorrectionDto.builder()
                    .portugles("make laundry / exercise")
                    .naturalEnglish("do the laundry / do some exercise")
                    .explanationPtBr("Tarefas rotineiras e exercícios usam a colocação 'do', enquanto criar/planejar usa 'make'.")
                    .build());
        }
        if (Pattern.compile("\\b(can't|cannot)\\s+support\\s+(traffic|noise|cold|heat|waiting)\\b").matcher(lower).find()) {
            traps.add(L1TrapCorrectionDto.builder()
                    .portugles("I can't support this noise / traffic")
                    .naturalEnglish("I can't stand this noise / traffic")
                    .explanationPtBr("'Support' significa apoiar/sustentar; para 'não suportar algo chato', nativos dizem 'can't stand'.")
                    .build());
        }
        if (Pattern.compile("\\b(increased|reduced|grew|dropped)\\b.*\\bin\\s+\\d+%").matcher(lower).find()) {
            traps.add(L1TrapCorrectionDto.builder()
                    .portugles("increased / reduced in X%")
                    .naturalEnglish("increased / reduced by X%")
                    .explanationPtBr("Antes de percentuais de variação, o inglês usa sempre a preposição 'by' ('reduced by 20%').")
                    .build());
        }
        if (lower.contains("do home office") || lower.contains("make home office")) {
            traps.add(L1TrapCorrectionDto.builder()
                    .portugles("do / make home office")
                    .naturalEnglish("work from home / work remotely")
                    .explanationPtBr("Em inglês, 'home office' é o cômodo da casa; o verbo natural para trabalho remoto é 'work from home'.")
                    .build());
        }

        return traps;
    }

    private String applyDeterministicUpgrades(String text) {
        String upgraded = text;
        upgraded = upgraded.replaceAll("(?i)\\b(i am|i'm)\\s+with\\s+fever\\b", "I have a fever");
        upgraded = upgraded.replaceAll("(?i)\\b(i am|i'm)\\s+agree\\b", "I agree");
        upgraded = upgraded.replaceAll("(?i)\\b(i am|i'm)\\s+not\\s+agree\\b", "I don't agree");
        upgraded = upgraded.replaceAll("(?i)\\bwater without gas\\b", "still water");
        upgraded = upgraded.replaceAll("(?i)\\b(do|make)\\s+home office\\b", "work from home");
        upgraded = upgraded.replaceAll("(?i)\\bmake\\s+(the\\s+)?laundry\\b", "do the laundry");
        return upgraded;
    }

    private int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private String normalizeCefr(String raw, String fallback) {
        if (raw == null) return fallback;
        String clean = raw.trim().toUpperCase();
        return switch (clean) {
            case "A1", "A2", "B1", "B2", "C1", "C2" -> clean;
            default -> fallback;
        };
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    static class AiEvaluationPayload {
        private int communicativeIntent;
        private int linguisticAccuracy;
        private int pragmaticAppropriateness;
        private String demonstratedCefr;
        private String coachSummaryPtBr;
        private List<String> strengths;
        private List<AiL1Trap> l1TrapsDetected;
        private String upgradedVersion;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    static class AiL1Trap {
        private String portugles;
        private String naturalEnglish;
        private String explanationPtBr;
    }
}
