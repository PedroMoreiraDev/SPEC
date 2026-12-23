package com.englishplatform.intelligence.service;

import com.englishplatform.intelligence.domain.ActivityType;
import com.englishplatform.intelligence.domain.CurriculumCompetence;
import com.englishplatform.intelligence.domain.InteractionChannel;
import com.englishplatform.intelligence.domain.SkillCategory;
import com.englishplatform.intelligence.dto.LinguisticFeedbackDto;
import com.englishplatform.intelligence.dto.RecordEvidenceRequest;
import com.englishplatform.intelligence.dto.writing.*;
import com.englishplatform.intelligence.repository.CurriculumCompetenceRepository;
import com.englishplatform.student.domain.CefrLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class WritingStudioService {

    private final SkillsMasteryService skillsMasteryService;
    private final CurriculumCompetenceRepository competenceRepository;
    private final LinguisticFeedbackService linguisticFeedbackService;

    private static final List<String> CANONICAL_CONNECTORS = List.of(
            "furthermore", "moreover", "however", "consequently", "nevertheless",
            "in addition", "specifically", "on the other hand", "in conclusion",
            "therefore", "as a result", "subsequently", "in light of", "regarding"
    );

    private final Map<String, WritingPromptDto> promptCatalog = initPrompts();

    public List<WritingPromptDto> listPrompts(CefrLevel level) {
        return promptCatalog.values().stream()
                .filter(p -> level == null || p.targetCefr().equalsIgnoreCase(level.name()))
                .toList();
    }

    public WritingPromptDto getPrompt(String promptId) {
        WritingPromptDto prompt = promptCatalog.get(promptId);
        if (prompt == null) {
            return promptCatalog.values().iterator().next();
        }
        return prompt;
    }

    public WritingAnalysisDto analyzeWriting(UUID studentProfileId, WritingSubmissionDto submission) {
        WritingPromptDto prompt = getPrompt(submission.promptId());
        String text = submission.studentText() != null ? submission.studentText().trim() : "";

        String[] rawWords = text.isEmpty() ? new String[0] : text.split("\\s+");
        int wordCount = rawWords.length;

        // 1. Conectivos de Coesão Detectados
        String lowerText = text.toLowerCase();
        List<String> detectedConnectors = CANONICAL_CONNECTORS.stream()
                .filter(lowerText::contains)
                .toList();

        // 2. Cálculo da Rubrica 1: Task Achievement (0 - 100)
        double lengthRatio = prompt.minWords() > 0 ? Math.min(1.0, (double) wordCount / prompt.minWords()) : 1.0;
        long keywordsUsed = prompt.suggestedKeywords().stream()
                .filter(k -> lowerText.contains(k.toLowerCase()))
                .count();
        double keywordRatio = prompt.suggestedKeywords().isEmpty() ? 1.0 : (double) keywordsUsed / prompt.suggestedKeywords().size();
        int taskScore = (int) Math.round((lengthRatio * 60.0) + (keywordRatio * 40.0));
        taskScore = Math.max(10, Math.min(100, taskScore));

        // 3. Cálculo da Rubrica 2: Coherence & Cohesion (0 - 100)
        int cohesionScore = Math.min(100, (detectedConnectors.size() * 20) + (wordCount >= prompt.minWords() ? 30 : 15));
        cohesionScore = Math.max(15, cohesionScore);

        // 4. Cálculo da Rubrica 3: Lexical Resource (0 - 100)
        Set<String> uniqueWords = new HashSet<>(Arrays.asList(rawWords));
        double typeTokenRatio = wordCount > 0 ? (double) uniqueWords.size() / wordCount : 0.0;
        int lexicalScore = (int) Math.round((typeTokenRatio * 50.0) + (keywordsUsed * 12.0) + 20);
        lexicalScore = Math.max(20, Math.min(100, lexicalScore));

        // 5. Cálculo da Rubrica 4: Grammatical Accuracy (0 - 100)
        int punctuationMarks = (int) text.chars().filter(ch -> ch == '.' || ch == '?' || ch == '!').count();
        int estimatedSentences = Math.max(1, punctuationMarks);
        double wordsPerSentence = (double) wordCount / estimatedSentences;
        int grammarScore = (wordsPerSentence >= 7 && wordsPerSentence <= 25) ? 90 : 75;
        if (wordCount < 15) {
            grammarScore = 40;
        }

        // Pontuação Global
        int overallScore = (int) Math.round((taskScore * 0.35) + (cohesionScore * 0.25) + (lexicalScore * 0.20) + (grammarScore * 0.20));

        // Nível CEFR Estimado
        String estimatedCefr;
        if (overallScore >= 85) {
            estimatedCefr = prompt.targetCefr();
        } else if (overallScore >= 65) {
            estimatedCefr = prompt.targetCefr().equals("C1") ? "B2" : (prompt.targetCefr().equals("B2") ? "B1" : "A2");
        } else {
            estimatedCefr = "A2";
        }

        // Rubricas Formatadas
        List<RubricScoreDto> rubricScores = List.of(
                new RubricScoreDto("Task Achievement", taskScore, estimatedCefr,
                        "Cumprimento da proposta com " + wordCount + " palavras de " + prompt.minWords() + " mínimas solicitadas."),
                new RubricScoreDto("Coherence & Cohesion", cohesionScore, estimatedCefr,
                        "Identificados " + detectedConnectors.size() + " marcadores discursivos e conectivos lógicos."),
                new RubricScoreDto("Lexical Resource", lexicalScore, estimatedCefr,
                        "Diversidade vocabular (TTR: " + String.format(Locale.US, "%.2f", typeTokenRatio) + ") com uso de jargão contextual."),
                new RubricScoreDto("Grammatical Accuracy", grammarScore, estimatedCefr,
                        "Controle sintático estruturado com média de " + String.format(Locale.US, "%.1f", wordsPerSentence) + " palavras por oração.")
        );

        // Sugestões de Estilo
        List<String> suggestions = new ArrayList<>();
        if (detectedConnectors.isEmpty()) {
            suggestions.add("Incorpore conectivos transicionais como 'Furthermore' ou 'Consequently' para articular argumentos.");
        }
        if (keywordsUsed < prompt.suggestedKeywords().size()) {
            suggestions.add("Explore palavras-chave contextuais do briefing para demonstrar domínio terminológico.");
        }
        if (wordCount < prompt.minWords()) {
            suggestions.add("Desenvolva mais a justificativa técnica para atingir a extensão mínima exigida (" + prompt.minWords() + " palavras).");
        } else {
            suggestions.add("Excelente extensão textual e foco comunicativo alinhado ao padrão editorial executivo.");
        }

        String pedagogicalFeedback = "Sua produção escrita demonstra clara consciência do registro " + prompt.genre().replace('_', ' ') +
                ". O texto alcançou " + overallScore + "/100 na avaliação dimensional, validando competência comunicativa CEFR " + estimatedCefr + ".";

        // Registro de Evidência Pedagógica no LIE
        boolean lieEvidenceRecorded = false;
        if (studentProfileId != null && wordCount >= 10) {
            try {
                ensureWritingCompetenceExists();
                float normalizedScore = Math.min(1.0f, overallScore / 100.0f);
                skillsMasteryService.recordEvidence(RecordEvidenceRequest.builder()
                        .studentProfileId(studentProfileId)
                        .competenceId("writing.composition")
                        .interactionChannel(InteractionChannel.TEXT_INPUT)
                        .activityType(ActivityType.OPEN_WRITING)
                        .score(normalizedScore)
                        .contextSource("WRITING_STUDIO")
                        .sourceReferenceId(prompt.id())
                        .build());
                lieEvidenceRecorded = true;
            } catch (Exception ex) {
                log.warn("Erro ao registrar evidência no Writing Studio: {}", ex.getMessage());
            }
        }

        LinguisticFeedbackDto aiFeedback = linguisticFeedbackService.evaluateProduction(
                text,
                prompt.title() + " — " + prompt.promptInstructions(),
                prompt.targetCefr(),
                "WRITING_STUDIO",
                prompt.suggestedKeywords()
        );

        return new WritingAnalysisDto(
                overallScore,
                estimatedCefr,
                wordCount,
                rubricScores,
                detectedConnectors,
                suggestions,
                pedagogicalFeedback,
                lieEvidenceRecorded,
                aiFeedback
        );
    }

    private void ensureWritingCompetenceExists() {
        if (!competenceRepository.existsById("writing.composition")) {
            competenceRepository.save(CurriculumCompetence.builder()
                    .id("writing.composition")
                    .skillCategory(SkillCategory.WRITING)
                    .targetCefr(CefrLevel.B2)
                    .title("Written Composition & Academic/Business Register")
                    .description("Capacity to produce structured essays, executive emails and analytical reports respecting coherence, lexical variety and syntactic precision.")
                    .build());
        }
    }

    private static Map<String, WritingPromptDto> initPrompts() {
        Map<String, WritingPromptDto> map = new LinkedHashMap<>();

        map.put("wp-business-delay", new WritingPromptDto(
                "wp-business-delay",
                "Renegotiating a Project Milestone with an International Client",
                "Write a professional email (80-160 words) to your client VP explaining a 3-week delay due to infrastructure bottlenecks, proposing a mitigation plan, and reassuring quality standards.",
                "BUSINESS_EMAIL",
                "B2",
                80,
                160,
                "You are a Senior Project Manager at a tech consultancy. Cloud provider outages delayed the core deployment.",
                List.of("furthermore", "mitigate", "timeline", "transparent", "deliverables", "consequently")
        ));

        map.put("wp-ai-essay", new WritingPromptDto(
                "wp-ai-essay",
                "The Impact of Generative AI on Professional Workflows",
                "Compose an analytical essay (100-200 words) examining the dual impact of AI automation on intellectual productivity and the risk of cognitive atrophy.",
                "ACADEMIC_ESSAY",
                "C1",
                100,
                200,
                "University academic forum on technology ethics and future of knowledge work.",
                List.of("nevertheless", "substantial", "cognitive", "paradigm", "in conclusion", "predominantly")
        ));

        map.put("wp-customer-dispute", new WritingPromptDto(
                "wp-customer-dispute",
                "Formal Inquiry Regarding Disputed Hotel Billing",
                "Write a courteous but assertive email (60-120 words) to hotel accounting requesting the refund of an unauthorized minibar and conference charge.",
                "BUSINESS_EMAIL",
                "B1",
                60,
                120,
                "You attended a conference in London and noticed a 150 GBP discrepancy on your corporate receipt.",
                List.of("inquire", "discrepancy", "promptly", "appreciation", "receipt")
        ));

        map.put("wp-travel-request", new WritingPromptDto(
                "wp-travel-request",
                "Requesting Schedule Adjustments for an International Trip",
                "Write a short, polite message (40-80 words) to your project lead requesting to reschedule two team meetings due to your flight schedule.",
                "WORK_COMMUNICATION",
                "A2",
                40,
                80,
                "You are traveling to attend a workshop in Chicago and need to rearrange meeting times.",
                List.of("schedule", "meeting", "available", "apologize", "update")
        ));

        return map;
    }
}
