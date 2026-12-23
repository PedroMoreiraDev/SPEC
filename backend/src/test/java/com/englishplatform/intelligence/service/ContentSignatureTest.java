package com.englishplatform.intelligence.service;

import com.englishplatform.intelligence.domain.ActivityType;
import com.englishplatform.intelligence.domain.InteractionChannel;
import com.englishplatform.intelligence.domain.MasteryStatus;
import com.englishplatform.intelligence.domain.ScaffoldingLevel;
import com.englishplatform.intelligence.domain.SkillCategory;
import com.englishplatform.intelligence.domain.StudentSkillEvidence;
import com.englishplatform.intelligence.dto.MasteryCalculationResult;
import com.englishplatform.intelligence.math.MasteryCalculator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ContentSignatureTest {

    private ContentSignatureGenerator generator;
    private MasteryCalculator calculator;

    @BeforeEach
    void setUp() {
        generator = new ContentSignatureGenerator();
        calculator = new MasteryCalculator();
    }

    @Test
    @DisplayName("ContentSignature: Mesmo conteúdo com IDs de fonte diferentes gera a mesma assinatura SHA-256")
    void shouldGenerateSameSignatureForSameContentWithDifferentSourceIds() {
        String prompt1 = "Have you ever traveled to Japan?";
        String prompt2 = "Have you ever traveled to Japan?";

        String sig1 = generator.generateSignature(prompt1);
        String sig2 = generator.generateSignature(prompt2);

        assertThat(sig1).isNotNull().isEqualTo(sig2);
    }

    @Test
    @DisplayName("ContentSignature: Pequenas alterações textuais (pontuação, maiúsculas, múltiplos espaços) produzem a mesma assinatura normalizada")
    void shouldProduceSameSignatureForMinorTextualVariations() {
        String variantA = "Where did you go on vacation?";
        String variantB = "where did you go on vacation??? ";
        String variantC = "  WHERE   DID   YOU   GO   ON   VACATION?  ";

        String sigA = generator.generateSignature(variantA);
        String sigB = generator.generateSignature(variantB);
        String sigC = generator.generateSignature(variantC);

        assertThat(sigA).isEqualTo(sigB);
        assertThat(sigB).isEqualTo(sigC);
    }

    @Test
    @DisplayName("ContentSignature / Limitação Documentada: Frases diferentes com estrutura sintática idêntica produzem assinaturas diferentes")
    void shouldProduceDifferentSignaturesForSameSyntacticPatternWithDifferentTokens() {
        // Limitação conhecida da normalização lexical: não há parser semântico por embeddings no cálculo síncrono
        String phrase1 = "I visited London in June.";
        String phrase2 = "I visited Paris in July.";

        String sig1 = generator.generateSignature(phrase1);
        String sig2 = generator.generateSignature(phrase2);

        assertThat(sig1).isNotEqualTo(sig2);
    }

    @Test
    @DisplayName("ContentSignature: Conteúdos em contextos comunicativos distintos produzem assinaturas distintas")
    void shouldProduceDifferentSignaturesForTrulyDistinctCommunicativeContexts() {
        String contextTravel = "Tell me about your favorite flight experience.";
        String contextJob = "Describe a challenging situation in your previous job.";

        String sigTravel = generator.generateSignature(contextTravel);
        String sigJob = generator.generateSignature(contextJob);

        assertThat(sigTravel).isNotNull();
        assertThat(sigJob).isNotNull();
        assertThat(sigTravel).isNotEqualTo(sigJob);
    }

    @Test
    @DisplayName("ContentSignature: Conteúdo nulo ou vazio retorna null")
    void shouldReturnNullForNullOrEmptyContent() {
        assertThat(generator.generateSignature(null)).isNull();
        assertThat(generator.generateSignature("")).isNull();
        assertThat(generator.generateSignature("   ")).isNull();
        assertThat(generator.generateSignature("!?,.")).isNull();
    }

    @Test
    @DisplayName("Transferência Contextual: Repetições do mesmo conteúdo com IDs diferentes contam como 1 único conteúdo e BLOQUEIAM MASTERED")
    void shouldBlockMasteredWhenEvidencesShareTheSameContentSignature() {
        String signature = generator.generateSignature("What would you do with a million dollars?");
        Instant now = Instant.now();
        List<StudentSkillEvidence> evidences = new ArrayList<>();

        // 10 produções autônomas perfeitas cobrindo modalidades orais, mas todas respondendo exatamente à mesma frase
        for (int i = 0; i < 10; i++) {
            ActivityType type = (i % 2 == 0) ? ActivityType.ORAL_CONVERSATION : ActivityType.SPEAKING_SIMULATION;
            evidences.add(StudentSkillEvidence.builder()
                    .score(1.0f)
                    .cognitiveDemand(1.0f)
                    .guessingFactor(0.0f)
                    .activityType(type)
                    .interactionChannel(InteractionChannel.AUDIO_OUTPUT)
                    .scaffoldingLevel(ScaffoldingLevel.AUTONOMOUS)
                    .contentSignature(signature)
                    .sourceReferenceId("session_msg_" + i) // IDs diferentes, mas mesma assinatura!
                    .evaluationConfidence(1.0f)
                    .createdAt(now.minus(10 - i, ChronoUnit.HOURS))
                    .valid(true)
                    .build());
        }

        MasteryCalculationResult result = calculator.calculateMastery(
                "speaking.conditional", SkillCategory.SPEAKING, evidences, now);

        assertThat(result.currentMastery()).isGreaterThanOrEqualTo(0.85);
        assertThat(result.confidenceScore()).isGreaterThanOrEqualTo(0.70);
        // Bloqueado em IN_PROGRESS devido à falta de transferência para pelo menos 2 conteúdos distintos!
        assertThat(result.status()).isNotEqualTo(MasteryStatus.MASTERED);
        assertThat(result.status()).isEqualTo(MasteryStatus.IN_PROGRESS);
    }

    @Test
    @DisplayName("Transferência Contextual: Duas produções autônomas com assinaturas distintas AUTORIZAM MASTERED")
    void shouldGrantMasteredWhenAtLeastTwoDistinctContentsAreDemonstrated() {
        String sig1 = generator.generateSignature("If I won the lottery, I would buy a house.");
        String sig2 = generator.generateSignature("If it rains tomorrow, we will cancel the picnic.");

        Instant now = Instant.now();
        List<StudentSkillEvidence> evidences = new ArrayList<>();

        // 5 tentativas com o conteúdo 1 (modalidades mistas de speaking)
        for (int i = 0; i < 5; i++) {
            ActivityType type = (i % 2 == 0) ? ActivityType.ORAL_CONVERSATION : ActivityType.SPEAKING_SIMULATION;
            evidences.add(StudentSkillEvidence.builder()
                    .score(1.0f)
                    .cognitiveDemand(1.0f)
                    .guessingFactor(0.0f)
                    .activityType(type)
                    .interactionChannel(InteractionChannel.AUDIO_OUTPUT)
                    .scaffoldingLevel(ScaffoldingLevel.AUTONOMOUS)
                    .contentSignature(sig1)
                    .sourceReferenceId("msg_sig1_" + i)
                    .evaluationConfidence(1.0f)
                    .createdAt(now.minus(10 - i, ChronoUnit.HOURS))
                    .valid(true)
                    .build());
        }

        // 5 tentativas com o conteúdo 2 (contexto diferente)
        for (int i = 0; i < 5; i++) {
            ActivityType type = (i % 2 == 0) ? ActivityType.ORAL_CONVERSATION : ActivityType.SPEAKING_SIMULATION;
            evidences.add(StudentSkillEvidence.builder()
                    .score(1.0f)
                    .cognitiveDemand(1.0f)
                    .guessingFactor(0.0f)
                    .activityType(type)
                    .interactionChannel(InteractionChannel.AUDIO_OUTPUT)
                    .scaffoldingLevel(ScaffoldingLevel.AUTONOMOUS)
                    .contentSignature(sig2)
                    .sourceReferenceId("msg_sig2_" + i)
                    .evaluationConfidence(1.0f)
                    .createdAt(now.minus(5 - i, ChronoUnit.HOURS))
                    .valid(true)
                    .build());
        }

        MasteryCalculationResult result = calculator.calculateMastery(
                "speaking.conditional", SkillCategory.SPEAKING, evidences, now);

        assertThat(result.currentMastery()).isGreaterThanOrEqualTo(0.85);
        assertThat(result.confidenceScore()).isGreaterThanOrEqualTo(0.70);
        // Duas assinaturas autônomas distintas comprovadas => MASTERED concedido!
        assertThat(result.status()).isEqualTo(MasteryStatus.MASTERED);
    }

    @Test
    @DisplayName("Transferência Contextual: Falta total de metadados de contexto (signature=null e ref=null) BLOQUEIA MASTERED")
    void shouldBlockMasteredWhenEvidenceLacksContextualMetadata() {
        Instant now = Instant.now();
        List<StudentSkillEvidence> evidences = new ArrayList<>();

        for (int i = 0; i < 10; i++) {
            ActivityType type = (i % 2 == 0) ? ActivityType.ORAL_CONVERSATION : ActivityType.SPEAKING_SIMULATION;
            evidences.add(StudentSkillEvidence.builder()
                    .score(1.0f)
                    .cognitiveDemand(1.0f)
                    .guessingFactor(0.0f)
                    .activityType(type)
                    .interactionChannel(InteractionChannel.AUDIO_OUTPUT)
                    .scaffoldingLevel(ScaffoldingLevel.AUTONOMOUS)
                    .contentSignature(null)
                    .sourceReferenceId(null) // Sem metadados de rastreio
                    .evaluationConfidence(1.0f)
                    .createdAt(now.minus(10 - i, ChronoUnit.HOURS))
                    .valid(true)
                    .build());
        }

        MasteryCalculationResult result = calculator.calculateMastery(
                "speaking.conditional", SkillCategory.SPEAKING, evidences, now);

        assertThat(result.status()).isNotEqualTo(MasteryStatus.MASTERED);
        assertThat(result.status()).isEqualTo(MasteryStatus.IN_PROGRESS);
    }
}
