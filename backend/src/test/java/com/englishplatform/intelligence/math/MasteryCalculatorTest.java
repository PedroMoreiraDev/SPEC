package com.englishplatform.intelligence.math;

import com.englishplatform.intelligence.domain.ActivityType;
import com.englishplatform.intelligence.domain.InteractionChannel;
import com.englishplatform.intelligence.domain.MasteryStatus;
import com.englishplatform.intelligence.domain.ScaffoldingLevel;
import com.englishplatform.intelligence.domain.SkillCategory;
import com.englishplatform.intelligence.domain.StudentSkillEvidence;
import com.englishplatform.intelligence.dto.MasteryCalculationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class MasteryCalculatorTest {

    private MasteryCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new MasteryCalculator();
    }

    @Test
    @DisplayName("Deve calcular qualidade ajustada S_adj corretamente em todas as regiões psicométricas")
    void shouldCalculateAdjustedQualityCorrectly() {
        double g = 0.25;

        // 1. Acerto pleno
        assertThat(calculator.calculateAdjustedQuality(1.0, g)).isCloseTo(1.0, within(0.0001));

        // 2. Desempenho exatamente igual ao acaso (evidência neutra)
        assertThat(calculator.calculateAdjustedQuality(0.25, g)).isCloseTo(0.0, within(0.0001));

        // 3. Erro total
        assertThat(calculator.calculateAdjustedQuality(0.0, g)).isCloseTo(-1.0, within(0.0001));

        // 4. Desempenho pior que o acaso (distrator atraente / L1 transfer)
        assertThat(calculator.calculateAdjustedQuality(0.125, g)).isCloseTo(-0.50, within(0.0001));

        // 5. Crédito parcial acima do acaso
        // (0.75 - 0.25) / (1.0 - 0.25) = 0.50 / 0.75 = 0.6667
        assertThat(calculator.calculateAdjustedQuality(0.75, g)).isCloseTo(0.6667, within(0.001));

        // 6. Sem adivinhação (g = 0.0)
        assertThat(calculator.calculateAdjustedQuality(0.80, 0.0)).isCloseTo(0.80, within(0.0001));
        assertThat(calculator.calculateAdjustedQuality(0.0, 0.0)).isCloseTo(-1.0, within(0.0001));
    }

    @Test
    @DisplayName("Cenário 1: Aluno com domínio alto em Speaking e decaimento após 45 dias de inatividade")
    void shouldSimulateHighMasteryAnd45DaysDecay() {
        Instant now = Instant.now();
        Instant pastPractice = now.minus(45, ChronoUnit.DAYS);

        // 8 produções orais perfeitas (4 conversações com tutor IA + 4 simulações de
        // fala, C_k = 1.0, g_k = 0.0, score = 1.0)
        List<StudentSkillEvidence> evidences = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            ActivityType type = (i % 2 == 0) ? ActivityType.ORAL_CONVERSATION : ActivityType.SPEAKING_SIMULATION;
            evidences.add(StudentSkillEvidence.builder()
                    .score(1.0f)
                    .cognitiveDemand(1.0f)
                    .guessingFactor(0.0f)
                    .activityType(type)
                    .interactionChannel(InteractionChannel.AUDIO_OUTPUT)
                    .scaffoldingLevel(ScaffoldingLevel.AUTONOMOUS)
                    .sourceReferenceId("tutor-turn-" + i)
                    .evaluationConfidence(1.0f)
                    .createdAt(pastPractice.plus(i * 10, ChronoUnit.MINUTES))
                    .valid(true)
                    .build());
        }

        // Avaliação no momento da prática (sem inatividade)
        MasteryCalculationResult activeResult = calculator.calculateMastery(
                "grammar.past_simple", SkillCategory.SPEAKING, evidences, pastPractice.plus(80, ChronoUnit.MINUTES));

        assertThat(activeResult.intrinsicMastery()).isCloseTo(0.9068, within(0.01));
        assertThat(activeResult.currentMastery()).isCloseTo(0.9068, within(0.01));
        assertThat(activeResult.confidenceScore()).isGreaterThanOrEqualTo(0.70);
        assertThat(activeResult.status()).isEqualTo(MasteryStatus.MASTERED);

        // Avaliação 45 dias depois (inativo)
        MasteryCalculationResult decayedResult = calculator.calculateMastery(
                "grammar.past_simple", SkillCategory.SPEAKING, evidences, now);

        // Fator de retenção R(45) = 0.40 + 0.60 * e^(-0.45) = 0.7826
        // M_c(45) = 0.9068 * 0.7826 = 0.7096
        assertThat(decayedResult.retentionFactor()).isCloseTo(0.7826, within(0.005));
        assertThat(decayedResult.currentMastery()).isCloseTo(0.7096, within(0.005));
        // Status decai para IN_PROGRESS por falta de prontidão diária
        assertThat(decayedResult.status()).isEqualTo(MasteryStatus.IN_PROGRESS);
    }

    @Test
    @DisplayName("Cenário 3: Aluno com poucos dados disponíveis (1 único acerto em Múltipla Escolha)")
    void shouldSimulateSparseDataSingleCorrectMultipleChoice() {
        List<StudentSkillEvidence> evidences = List.of(StudentSkillEvidence.builder()
                .score(1.0f)
                .cognitiveDemand(0.40f)
                .guessingFactor(0.25f)
                .activityType(ActivityType.MULTIPLE_CHOICE)
                .interactionChannel(InteractionChannel.TEXT_INPUT)
                .evaluationConfidence(1.0f)
                .createdAt(Instant.now())
                .valid(true)
                .build());

        MasteryCalculationResult result = calculator.calculateMastery(
                "reading.main_idea", SkillCategory.READING, evidences, Instant.now());

        // Com apenas 1 tentativa, n_eff = 1.0, confiança muito baixa (< 0.40)
        assertThat(result.confidenceScore()).isLessThan(0.40);
        // Status DEVE ser INSUFFICIENT_EVIDENCE para evitar falso domínio prematuro
        assertThat(result.status()).isEqualTo(MasteryStatus.INSUFFICIENT_EVIDENCE);
    }

    @Test
    @DisplayName("Cenário 4: 10 acertos consecutivos em Múltipla Escolha nunca concedem MASTERED")
    void shouldNeverGrantMasteredToPassiveMultipleChoiceOnly() {
        List<StudentSkillEvidence> evidences = new ArrayList<>();
        Instant now = Instant.now();

        for (int i = 0; i < 10; i++) {
            evidences.add(StudentSkillEvidence.builder()
                    .score(1.0f)
                    .cognitiveDemand(0.40f)
                    .guessingFactor(0.25f)
                    .activityType(ActivityType.MULTIPLE_CHOICE)
                    .interactionChannel(InteractionChannel.TEXT_INPUT)
                    .evaluationConfidence(1.0f)
                    .createdAt(now.minus(10 - i, ChronoUnit.HOURS))
                    .valid(true)
                    .build());
        }

        MasteryCalculationResult result = calculator.calculateMastery(
                "grammar.passive_recognition", SkillCategory.GRAMMAR, evidences, now);

        assertThat(result.intrinsicMastery()).isCloseTo(0.6551, within(0.02));
        // Nunca atinge MASTERED porque C_k é baixo (0.40) e highDemandAttempts = 0
        assertThat(result.status()).isNotEqualTo(MasteryStatus.MASTERED);
        assertThat(result.status()).isEqualTo(MasteryStatus.IN_PROGRESS);
    }

    @Test
    @DisplayName("Cenário 4B: Desempenho exato ao acaso em Múltipla Escolha (s = 0.25, g = 0.25) resulta em evidência neutra e NÃO STRUGGLING")
    void shouldHandlePureGuessingAsNeutralAndNeverStruggling() {
        List<StudentSkillEvidence> evidences = new ArrayList<>();
        Instant now = Instant.now();

        // 20 tentativas onde o aluno acerta exatamente a taxa do chute (s = 0.25)
        for (int i = 0; i < 20; i++) {
            evidences.add(StudentSkillEvidence.builder()
                    .score(0.25f)
                    .cognitiveDemand(0.40f)
                    .guessingFactor(0.25f)
                    .activityType(ActivityType.MULTIPLE_CHOICE)
                    .interactionChannel(InteractionChannel.TEXT_INPUT)
                    .evaluationConfidence(1.0f)
                    .createdAt(now.minus(20 - i, ChronoUnit.HOURS))
                    .valid(true)
                    .build());
        }

        MasteryCalculationResult result = calculator.calculateMastery(
                "grammar.pronouns", SkillCategory.GRAMMAR, evidences, now);

        // Evidência regularizada deve convergir para 0.0
        assertThat(result.regularizedEvidence()).isCloseTo(0.0, within(0.0001));
        // D_c logístico em z = -0.525 é ~ 0.3717
        assertThat(result.intrinsicMastery()).isCloseTo(0.3717, within(0.005));
        // Status NUNCA pode ser STRUGGLING para quem pontua no chute neutro
        assertThat(result.status()).isEqualTo(MasteryStatus.INSUFFICIENT_EVIDENCE);
        assertThat(result.status()).isNotEqualTo(MasteryStatus.STRUGGLING);
    }

    @Test
    @DisplayName("Cenário 5: Erros sistemáticos e persistentes abaixo do acaso classificam como STRUGGLING")
    void shouldClassifyAsStrugglingWhenEvidenceIsConsistentlyNegative() {
        List<StudentSkillEvidence> evidences = new ArrayList<>();
        Instant now = Instant.now();

        // 12 tentativas com erro sistemático e distratores de L1 (score = 0.0, g = 0.25
        // => S_adj = -1.0)
        for (int i = 0; i < 12; i++) {
            evidences.add(StudentSkillEvidence.builder()
                    .score(0.0f)
                    .cognitiveDemand(0.70f)
                    .guessingFactor(0.0f)
                    .activityType(ActivityType.SYNTAX_RECONSTRUCTION)
                    .interactionChannel(InteractionChannel.TEXT_OUTPUT)
                    .evaluationConfidence(1.0f)
                    .createdAt(now.minus(12 - i, ChronoUnit.HOURS))
                    .valid(true)
                    .build());
        }

        MasteryCalculationResult result = calculator.calculateMastery(
                "grammar.false_friends", SkillCategory.GRAMMAR, evidences, now);

        assertThat(result.regularizedEvidence()).isLessThan(0.0);
        assertThat(result.intrinsicMastery()).isLessThan(0.50);
        assertThat(result.confidenceScore()).isGreaterThanOrEqualTo(0.50);
        // Evidência negativa consistente E confiança adequada => STRUGGLING
        assertThat(result.status()).isEqualTo(MasteryStatus.STRUGGLING);
    }

    @Test
    @DisplayName("Deve verificar os valores determinísticos de n_eff da soma discreta finita para beta=0.20")
    void shouldVerifyDeterministicValuesOfEffectiveSampleSize() {
        int[] sampleSizes = { 1, 3, 8, 15, 50, 100 };
        double[] expectedNEff = { 1.0000, 2.9228, 6.6625, 9.0816, 10.0324, 10.0333 };

        Instant now = Instant.now();

        for (int idx = 0; idx < sampleSizes.length; idx++) {
            int n = sampleSizes[idx];
            List<StudentSkillEvidence> evidences = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                evidences.add(StudentSkillEvidence.builder()
                        .score(0.80f)
                        .cognitiveDemand(0.50f)
                        .guessingFactor(0.0f)
                        .activityType(ActivityType.CLOZE)
                        .createdAt(now.minus(n - i, ChronoUnit.HOURS))
                        .valid(true)
                        .build());
            }

            MasteryCalculationResult result = calculator.calculateMastery(
                    "vocab.b1", SkillCategory.VOCABULARY, evidences, now);

            assertThat(result.effectiveSampleSize())
                    .as("Verificação de n_eff para n=" + n)
                    .isCloseTo(expectedNEff[idx], within(0.005));
        }
    }

    @Test
    @DisplayName("Não deve conceder MASTERED para atividades guiadas ou Read Aloud (FULL_SCAFFOLDING)")
    void shouldNotGrantMasteredForFullScaffoldingOrReadAloud() {
        Instant now = Instant.now();
        List<StudentSkillEvidence> evidences = new ArrayList<>();

        // 8 leituras guiadas em voz alta perfeitas (Read Aloud com texto exibido)
        for (int i = 0; i < 8; i++) {
            ActivityType type = (i % 2 == 0) ? ActivityType.ORAL_CONVERSATION : ActivityType.SPEAKING_SIMULATION;
            evidences.add(StudentSkillEvidence.builder()
                    .score(1.0f)
                    .cognitiveDemand(1.0f)
                    .guessingFactor(0.0f)
                    .activityType(type)
                    .interactionChannel(InteractionChannel.AUDIO_OUTPUT)
                    .scaffoldingLevel(ScaffoldingLevel.FULL_SCAFFOLDING) // Suporte total
                    .evaluationConfidence(1.0f)
                    .createdAt(now.minus(8 - i, ChronoUnit.HOURS))
                    .valid(true)
                    .build());
        }

        MasteryCalculationResult result = calculator.calculateMastery(
                "speaking.fluency", SkillCategory.SPEAKING, evidences, now);

        assertThat(result.currentMastery()).isGreaterThanOrEqualTo(0.85);
        assertThat(result.confidenceScore()).isGreaterThanOrEqualTo(0.70);
        // Mesmo com escore alto e confiança alta, a falta de autonomia impede o status
        // MASTERED!
        assertThat(result.status()).isNotEqualTo(MasteryStatus.MASTERED);
        assertThat(result.status()).isEqualTo(MasteryStatus.IN_PROGRESS);
    }

    @Test
    @DisplayName("Segurança Pedagógica: Repetições da mesma atividade com o mesmo sourceReferenceId não satisfazem o critério de contextos distintos para MASTERED")
    void shouldNotGrantMasteredWhenRepetitionsShareTheSameContextId() {
        Instant now = Instant.now();
        List<StudentSkillEvidence> evidences = new ArrayList<>();

        // 8 produções autônomas perfeitas, mas todas repetindo a mesma frase do mesmo
        // exercício ("exercise-static-101")
        for (int i = 0; i < 8; i++) {
            ActivityType type = (i % 2 == 0) ? ActivityType.ORAL_CONVERSATION : ActivityType.SPEAKING_SIMULATION;
            evidences.add(StudentSkillEvidence.builder()
                    .score(1.0f)
                    .cognitiveDemand(1.0f)
                    .guessingFactor(0.0f)
                    .activityType(type)
                    .interactionChannel(InteractionChannel.AUDIO_OUTPUT)
                    .scaffoldingLevel(ScaffoldingLevel.AUTONOMOUS)
                    .sourceReferenceId("exercise-static-101") // Mesmo contexto repetido 8 vezes!
                    .evaluationConfidence(1.0f)
                    .createdAt(now.minus(8 - i, ChronoUnit.HOURS))
                    .valid(true)
                    .build());
        }

        MasteryCalculationResult result = calculator.calculateMastery(
                "speaking.fluency", SkillCategory.SPEAKING, evidences, now);

        assertThat(result.currentMastery()).isGreaterThanOrEqualTo(0.85);
        assertThat(result.confidenceScore()).isGreaterThanOrEqualTo(0.70);
        // Exige pelo menos 2 contextos DISTINTOS de produção autônoma!
        assertThat(result.status()).isNotEqualTo(MasteryStatus.MASTERED);
        assertThat(result.status()).isEqualTo(MasteryStatus.IN_PROGRESS);
    }
}
