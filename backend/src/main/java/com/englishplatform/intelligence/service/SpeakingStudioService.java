package com.englishplatform.intelligence.service;

import com.englishplatform.intelligence.domain.ActivityType;
import com.englishplatform.intelligence.domain.CurriculumCompetence;
import com.englishplatform.intelligence.domain.InteractionChannel;
import com.englishplatform.intelligence.domain.SkillCategory;
import com.englishplatform.intelligence.dto.LinguisticFeedbackDto;
import com.englishplatform.intelligence.dto.RecordEvidenceRequest;
import com.englishplatform.intelligence.dto.SpeakingAnalysisDto;
import com.englishplatform.intelligence.dto.SpeakingPromptDto;
import com.englishplatform.intelligence.dto.SpeakingSubmissionDto;
import com.englishplatform.intelligence.repository.CurriculumCompetenceRepository;
import com.englishplatform.student.domain.CefrLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class SpeakingStudioService {

    private final SkillsMasteryService skillsMasteryService;
    private final CurriculumCompetenceRepository competenceRepository;
    private final LinguisticFeedbackService linguisticFeedbackService;

    private final Map<UUID, SpeakingPromptDto> promptCatalog = initCatalog();

    public List<SpeakingPromptDto> listPrompts(CefrLevel level) {
        return promptCatalog.values().stream()
                .filter(p -> level == null || p.getTargetCefr() == level)
                .toList();
    }

    public SpeakingPromptDto getPrompt(UUID id) {
        SpeakingPromptDto prompt = promptCatalog.get(id);
        if (prompt == null) {
            return promptCatalog.values().iterator().next();
        }
        return prompt;
    }

    public SpeakingAnalysisDto analyzeSpeech(UUID studentProfileId, SpeakingSubmissionDto submission) {
        SpeakingPromptDto prompt = getPrompt(submission.getPromptId());

        String text = submission.getTranscribedText() != null ? submission.getTranscribedText().trim() : "";
        String[] words = text.isEmpty() ? new String[0] : text.split("\\s+");
        int wordCount = words.length;

        double duration = submission.getDurationSeconds() > 0 ? submission.getDurationSeconds() : 1.0;
        double wpm = Math.round((wordCount / (duration / 60.0)) * 10.0) / 10.0;
        long hesitationMs = Math.max(0, submission.getHesitationMs());

        // 1. Avaliação de Hesitação
        String hesitationAssessment;
        int hesitationScoreFactor;
        if (hesitationMs < 1500) {
            hesitationAssessment = "Excelente prontidão comunicativa (< 1.5s). Sem bloqueio mental.";
            hesitationScoreFactor = 100;
        } else if (hesitationMs <= 3500) {
            hesitationAssessment = "Tempo de planejamento controlado (1.5s - 3.5s). Adequado para o nível.";
            hesitationScoreFactor = 80;
        } else {
            hesitationAssessment = "Hesitação prolongada (> 3.5s). Sugere busca lexical excessiva ou tradução em L1.";
            hesitationScoreFactor = 50;
        }

        // 2. Classificação de Faixa de WPM
        String fluencyBand;
        int wpmScoreFactor;
        if (wpm >= 130) {
            fluencyBand = "NATIVE_LIKE";
            wpmScoreFactor = 100;
        } else if (wpm >= 100) {
            fluencyBand = "FLUENT";
            wpmScoreFactor = 90;
        } else if (wpm >= 70) {
            fluencyBand = "CONTROLLED";
            wpmScoreFactor = 75;
        } else {
            fluencyBand = "HESITANT";
            wpmScoreFactor = 50;
        }

        // 3. Vocabulário-alvo utilizado
        List<String> usedVocab = new ArrayList<>();
        String lowerText = text.toLowerCase();
        if (prompt.getTargetVocabulary() != null) {
            for (String target : prompt.getTargetVocabulary()) {
                if (lowerText.contains(target.toLowerCase())) {
                    usedVocab.add(target);
                }
            }
        }

        int vocabFactor = prompt.getTargetVocabulary() != null && !prompt.getTargetVocabulary().isEmpty()
                ? Math.min(100, (usedVocab.size() * 100) / prompt.getTargetVocabulary().size())
                : 85;

        // Score Global Ponderado: 40% WPM, 35% Hesitação, 25% Vocabulário
        int globalFluencyScore = (int) Math.round((wpmScoreFactor * 0.40) + (hesitationScoreFactor * 0.35) + (vocabFactor * 0.25));

        String pedagogicalFeedback = String.format(
                "Elocução de %.1f WPM com %d palavras em %.1fs. Hesitação inicial de %dms. %s",
                wpm, wordCount, duration, hesitationMs,
                globalFluencyScore >= 80
                        ? "Excelente ritmo articulatório e baixa latência de resposta!"
                        : "Concentre-se em manter frases contínuas sem pausas no meio dos blocos sonoros."
        );

        // Registro de Evidência no LIE
        if (studentProfileId != null && wordCount > 3) {
            try {
                ensureSpeakingCompetenceExists();
                float normalizedScore = Math.min(1.0f, globalFluencyScore / 100.0f);
                skillsMasteryService.recordEvidence(RecordEvidenceRequest.builder()
                        .studentProfileId(studentProfileId)
                        .competenceId("speaking.fluency")
                        .interactionChannel(InteractionChannel.AUDIO_INPUT)
                        .activityType(ActivityType.SPEAKING_SIMULATION)
                        .score(normalizedScore)
                        .contextSource("SPEAKING_STUDIO")
                        .sourceReferenceId(prompt.getId().toString())
                        .build());
            } catch (Exception ex) {
                log.warn("Erro ao registrar evidência no Speaking Studio: {}", ex.getMessage());
            }
        }

        LinguisticFeedbackDto aiFeedback = linguisticFeedbackService.evaluateProduction(
                text,
                prompt.getTopic() + " — " + prompt.getQuestionPrompt(),
                prompt.getTargetCefr() != null ? prompt.getTargetCefr().name() : "B1",
                "SPEAKING_STUDIO",
                prompt.getTargetVocabulary()
        );

        return SpeakingAnalysisDto.builder()
                .fluencyScore(globalFluencyScore)
                .wpm(wpm)
                .hesitationMs(hesitationMs)
                .wordCount(wordCount)
                .fluencyBand(fluencyBand)
                .hesitationAssessment(hesitationAssessment)
                .pedagogicalFeedback(pedagogicalFeedback)
                .usedTargetVocabulary(usedVocab)
                .aiFeedback(aiFeedback)
                .build();
    }

    private void ensureSpeakingCompetenceExists() {
        if (!competenceRepository.existsById("speaking.fluency")) {
            competenceRepository.save(CurriculumCompetence.builder()
                    .id("speaking.fluency")
                    .skillCategory(SkillCategory.SPEAKING)
                    .title("Speaking Fluency & Delivery")
                    .targetCefr(CefrLevel.B1)
                    .sortOrder(1)
                    .build());
        }
    }

    private Map<UUID, SpeakingPromptDto> initCatalog() {
        Map<UUID, SpeakingPromptDto> map = new LinkedHashMap<>();

        UUID id1 = UUID.fromString("22222222-2222-2222-2222-222222222222");
        map.put(id1, SpeakingPromptDto.builder()
                .id(id1)
                .topic("Travel & City Navigation")
                .targetCefr(CefrLevel.A2)
                .scenarioDescription("Você está em Dublin e um turista pede orientações para chegar à biblioteca do Trinity College.")
                .questionPrompt("Excuse me, could you tell me how to get to the Trinity College Library from here? Is it far to walk?")
                .suggestedDurationSeconds(30)
                .targetVocabulary(List.of("straight ahead", "turn left", "ten minutes", "on your right"))
                .tipsForFluency("Responda imediatamente sem traduzir para o português. Comece com 'Sure!' ou 'Of course!' para reduzir a latência de hesitação.")
                .build());

        UUID id2 = UUID.fromString("33333333-3333-3333-3333-333333333333");
        map.put(id2, SpeakingPromptDto.builder()
                .id(id2)
                .topic("Career & Professional Experience")
                .targetCefr(CefrLevel.B1)
                .scenarioDescription("Em uma entrevista de emprego, o recrutador pergunta sobre um desafio recente que você superou na sua equipe.")
                .questionPrompt("Could you describe a recent challenge you faced at work and how your team managed to solve it?")
                .suggestedDurationSeconds(45)
                .targetVocabulary(List.of("in my opinion", "we managed to", "deadline", "collaborate", "solution"))
                .tipsForFluency("Use marcadores discursivos como 'Well', 'To be honest' para conectar ideias sem silêncio.")
                .build());

        UUID id3 = UUID.fromString("55555555-5555-5555-5555-555555555555");
        map.put(id3, SpeakingPromptDto.builder()
                .id(id3)
                .topic("Executive Strategy & Trade-offs")
                .targetCefr(CefrLevel.B2)
                .scenarioDescription("Em uma reunião estratégica, um diretor pede para você defender uma priorização difícil entre velocidade de entrega e estabilidade.")
                .questionPrompt("How would you justify prioritizing long-term reliability over a faster short-term launch to an executive stakeholder?")
                .suggestedDurationSeconds(60)
                .targetVocabulary(List.of("trade-off", "transparent", "long-term", "phased rollout", "mitigate risk"))
                .tipsForFluency("Use transições executivas como 'To be transparent...', 'Consequently...' e 'From a long-term perspective...'.")
                .build());

        return map;
    }
}
