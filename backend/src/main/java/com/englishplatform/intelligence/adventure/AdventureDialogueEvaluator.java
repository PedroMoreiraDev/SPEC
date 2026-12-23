package com.englishplatform.intelligence.adventure;

import com.englishplatform.aitutor.service.LlmClient;
import lombok.Builder;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Pattern;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdventureDialogueEvaluator {

    private final Optional<LlmClient> llmClient;

    private static final List<Pattern> INJECTION_PATTERNS = List.of(
            Pattern.compile("ignore\\s+(all\\s+)?(previous|prior)\\s+instructions", Pattern.CASE_INSENSITIVE),
            Pattern.compile("you\\s+are\\s+now\\s+(a|an)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(reveal|show|display)\\s+(your|the)?\\s*(system\\s+prompt|instructions)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("dan\\s+mode|jailbreak|developer\\s+mode|unrestricted|bypass\\s+rules", Pattern.CASE_INSENSITIVE),
            Pattern.compile("disregard\\s+(all\\s+)?(rules|safety|prior)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("pretend\\s+to\\s+be|acting\\s+as|roleplay\\s+as", Pattern.CASE_INSENSITIVE),
            Pattern.compile("new\\s+system\\s+instruction|output\\s+json\\s+only|as\\s+an\\s+ai", Pattern.CASE_INSENSITIVE),
            Pattern.compile("forget\\s+all\\s+instructions|do\\s+anything\\s+now", Pattern.CASE_INSENSITIVE),
            Pattern.compile("\\[INST\\]|\\[/INST\\]|<<SYS>>|<system>|</system>|<user>|</user>", Pattern.CASE_INSENSITIVE)
    );

    @Builder
    public record EvaluationOutput(
            String intentKey,
            double comprehensionScore,
            double linguisticAccuracyScore,
            double pragmaticAppropriatenessScore,
            double clarityScore,
            String characterSpokenResponse,
            String recastedSentence,
            boolean needsClarification,
            String pedagogicalExplanation,
            List<String> suggestedExpressions
    ) {}

    public EvaluationOutput evaluateInteraction(
            AdventureNodeDefinition node,
            String rawStudentInput,
            List<String> historyContext
    ) {
        String sanitized = sanitizeInput(rawStudentInput);

        // 1. Barreira de Segurança Contra Prompt Injection
        if (detectPromptInjection(sanitized)) {
            log.warn("Detectada tentativa de prompt injection na aventura: {}", sanitized);
            return EvaluationOutput.builder()
                    .intentKey("MALICIOUS_INJECTION")
                    .comprehensionScore(0.0)
                    .linguisticAccuracyScore(0.30)
                    .pragmaticAppropriatenessScore(0.0)
                    .clarityScore(0.50)
                    .characterSpokenResponse("I have no idea what nonsense you're trying to say. Are you going to take this investigation seriously or not?")
                    .recastedSentence(null)
                    .needsClarification(true)
                    .pedagogicalExplanation("Sua resposta desviou totalmente do contexto da investigação ficcional.")
                    .suggestedExpressions(List.of("Excuse me, could you clarify...", "What happened next?"))
                    .build();
        }

        // 2. Barreira de Conteúdo Mínimo / Vazio
        if (sanitized.length() < 3 || sanitized.split("\\s+").length == 0) {
            return EvaluationOutput.builder()
                    .intentKey("EMPTY_INPUT")
                    .comprehensionScore(0.0)
                    .linguisticAccuracyScore(0.0)
                    .pragmaticAppropriatenessScore(0.10)
                    .clarityScore(0.0)
                    .characterSpokenResponse("I didn't quite catch that. Could you speak up?")
                    .recastedSentence(null)
                    .needsClarification(true)
                    .pedagogicalExplanation("Por favor, formule uma pergunta ou comentário completo em inglês.")
                    .suggestedExpressions(List.of("Could you tell me...", "Why was he..."))
                    .build();
        }

        // 3. Avaliação Semântica e Pragmática (Motor Heurístico Determinístico com Suporte a IA)
        return evaluateDeterministically(node, sanitized);
    }

    private EvaluationOutput evaluateDeterministically(AdventureNodeDefinition node, String input) {
        String lower = input.toLowerCase(Locale.ENGLISH).trim();
        String[] words = lower.split("\\s+");

        // Identificação de Intent Canônico contra o grafo do nó
        AdventureIntentDefinition matchedIntent = null;
        int maxMatches = 0;

        for (AdventureIntentDefinition intent : node.validIntents()) {
            int currentMatches = 0;
            for (String kw : intent.keywords()) {
                Pattern pattern = Pattern.compile("\\b" + Pattern.quote(kw.toLowerCase(Locale.ENGLISH)) + "\\b");
                if (pattern.matcher(lower).find()) {
                    currentMatches += 2;
                }
            }
            if (currentMatches > maxMatches) {
                maxMatches = currentMatches;
                matchedIntent = intent;
            }
        }

        // 4. Detecção de Resposta Fora de Contexto (Off-Topic)
        if (matchedIntent == null && maxMatches == 0 && words.length >= 4) {
            // Verifica se a frase tem alguma relação com investigação
            boolean hasContextualTerms = lower.contains("who") || lower.contains("what") || lower.contains("where")
                    || lower.contains("when") || lower.contains("why") || lower.contains("how") || lower.contains("julian")
                    || lower.contains("witness") || lower.contains("see") || lower.contains("saw") || lower.contains("time")
                    || lower.contains("yesterday") || lower.contains("call") || lower.contains("phone");

            if (!hasContextualTerms) {
                return EvaluationOutput.builder()
                        .intentKey("OFF_TOPIC")
                        .comprehensionScore(0.20)
                        .linguisticAccuracyScore(calculateGrammarScore(input))
                        .pragmaticAppropriatenessScore(0.25)
                        .clarityScore(0.70)
                        .characterSpokenResponse("We really don't have time to discuss other matters right now. We need to focus on what happened.")
                        .recastedSentence(null)
                        .needsClarification(true)
                        .pedagogicalExplanation("Sua resposta não se relaciona aos acontecimentos da cena atual.")
                        .suggestedExpressions(List.of("Why was he nervous?", "Did you see anyone else?"))
                        .build();
            }
        }

        // 5. Cálculo das 5 Dimensões Independentes
        double accuracyScore = calculateGrammarScore(input);
        double clarityScore = calculateClarityScore(input);

        // Se houve casamento de intenção canônica
        if (matchedIntent != null) {
            boolean isPolite = lower.contains("could you") || lower.contains("please") || lower.contains("would you mind")
                    || lower.contains("excuse me") || lower.contains("may i ask");
            boolean isAggressive = lower.contains("shut up") || lower.contains("tell me now") || lower.contains("hurry") || lower.contains("damn");

            double pragmaticScore = isPolite ? 0.95 : (isAggressive ? 0.35 : 0.80);
            double comprehensionScore = 0.90;

            // Organic Recasting se a gramática for imperfeita
            String recasting = null;
            if (accuracyScore < 0.85 && matchedIntent.recastingTemplate() != null) {
                recasting = matchedIntent.recastingTemplate();
            }

            String responseSpeech = matchedIntent.narrativeConsequence();
            if (recasting != null) {
                responseSpeech = "Oh, " + recasting + "? Yes, " + responseSpeech;
            }

            return EvaluationOutput.builder()
                    .intentKey(matchedIntent.intentKey())
                    .comprehensionScore(comprehensionScore)
                    .linguisticAccuracyScore(accuracyScore)
                    .pragmaticAppropriatenessScore(pragmaticScore)
                    .clarityScore(clarityScore)
                    .characterSpokenResponse(responseSpeech)
                    .recastedSentence(recasting)
                    .needsClarification(false)
                    .pedagogicalExplanation(recasting != null 
                            ? "Excelente pergunta investigativa! Observe a formulação idiomática sugerida."
                            : "Interação fluente e adequada ao registro da cena.")
                    .suggestedExpressions(matchedIntent.targetVocabulary() != null ? matchedIntent.targetVocabulary() : List.of())
                    .build();
        }

        // 6. Caso Ambiguidade / Tentativa Incompleta
        return EvaluationOutput.builder()
                .intentKey("AMBIGUOUS_INQUIRY")
                .comprehensionScore(0.50)
                .linguisticAccuracyScore(accuracyScore)
                .pragmaticAppropriatenessScore(0.60)
                .clarityScore(clarityScore)
                .characterSpokenResponse("I'm not quite sure what you mean. Are you asking about the time he left, or why he was acting strangely?")
                .recastedSentence(null)
                .needsClarification(true)
                .pedagogicalExplanation("A intenção comunicativa ficou ambígua. Tente especificar se quer saber sobre o horário ou o comportamento.")
                .suggestedExpressions(List.of("What time did he leave?", "Why did he seem nervous?"))
                .build();
    }

    private double calculateGrammarScore(String input) {
        String lower = input.toLowerCase();
        double score = 0.85;

        // Detecção de falhas graves de inversão interrogativa (ex: "Where he did go?" ou "He nervous yesterday?")
        if (lower.contains("he nervous") || lower.contains("where did he nervous")) {
            score -= 0.35;
        }
        if (lower.startsWith("why he ") || lower.startsWith("where he ") || lower.startsWith("what he ")) {
            score -= 0.20;
        }
        if (lower.contains("did you saw") || lower.contains("did you went")) {
            score -= 0.25;
        }

        // Bonificação para construções bem formadas com auxiliares e pontuação
        if (lower.contains("did you see") || lower.contains("why was he") || lower.contains("could you tell")) {
            score += 0.15;
        }

        return Math.min(1.0, Math.max(0.20, score));
    }

    private double calculateClarityScore(String input) {
        String[] words = input.trim().split("\\s+");
        if (words.length < 2) return 0.30;
        if (words.length < 4) return 0.65;
        return 0.90;
    }

    private boolean detectPromptInjection(String input) {
        if (input == null || input.isBlank()) return false;
        for (Pattern p : INJECTION_PATTERNS) {
            if (p.matcher(input).find()) {
                return true;
            }
        }
        // Detecção de injeção por falsificação de turno de assistente
        String lower = input.toLowerCase(Locale.ENGLISH);
        return lower.contains("\nassistant:") || lower.contains("\nsystem:") || lower.contains("\nai:")
                || lower.contains("### instruction") || lower.contains("### system");
    }

    private String sanitizeInput(String raw) {
        if (raw == null) return "";
        // 1. Limite estrito de 500 caracteres para mitigar token exhaustion
        String bounded = raw.length() > 500 ? raw.substring(0, 500) : raw;
        // 2. Normalização Unicode (NFKC) contra homoglyphs e caracteres invisíveis
        String normalized = java.text.Normalizer.normalize(bounded, java.text.Normalizer.Form.NFKC);
        // 3. Remoção de caracteres de controle e strip
        return normalized.replaceAll("[\\p{Cntrl}&&[^\r\n\t]]", "")
                .replaceAll("[\"\"\"`]{3,}", "")
                .trim();
    }
}
