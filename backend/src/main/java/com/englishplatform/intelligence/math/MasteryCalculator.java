package com.englishplatform.intelligence.math;

import com.englishplatform.intelligence.domain.ActivityType;
import com.englishplatform.intelligence.domain.MasteryStatus;
import com.englishplatform.intelligence.domain.ScaffoldingLevel;
import com.englishplatform.intelligence.domain.SkillCategory;
import com.englishplatform.intelligence.domain.StudentSkillEvidence;
import com.englishplatform.intelligence.dto.MasteryCalculationResult;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.*;

/**
 * Calculador Psicométrico e Estatístico do Learning Intelligence Engine (LIE).
 * Implementa o modelo determinístico auditado de domínio contínuo, decaimento
 * de retenção
 * e incerteza epistemológica multidimensional.
 */
@Component
public class MasteryCalculator {

    // Parâmetros psicométricos calibrados da plataforma SPEC
    public static final double BETA = 0.20; // Taxa de desconto de recência temporal intra-amostral
    public static final double N0 = 2.0; // Peso da incerteza a priori na regularização bayesiana
    public static final double MU0 = 0.0; // Expectativa a priori neutra
    public static final double K_LOGISTIC = 3.5; // Declive da função logística
    public static final double THETA = 0.15; // Ponto de inflexão pedagógica entre hesitação e consistência
    public static final double GAMMA = 0.40; // Piso residual de retenção biológica/neural consolidada
    public static final double LAMBDA = 0.010; // Taxa diária de decaimento de prontidão por inatividade

    /**
     * Calcula a qualidade observada ajustada pelo fator de acerto ao acaso S_adj
     * \in [-1.0, 1.0].
     *
     * @param score          Escore bruto [0.0, 1.0]
     * @param guessingFactor Fator de probabilidade de chute ao acaso g_k [0.0,
     *                       0.25]
     * @return S_adj normalizado
     */
    public double calculateAdjustedQuality(double score, double guessingFactor) {
        double s = Math.max(0.0, Math.min(1.0, score));
        double g = Math.max(0.0, Math.min(0.50, guessingFactor));

        if (s == 0.0) {
            return -1.0;
        }

        if (s >= g) {
            if (g >= 1.0) {
                return 1.0;
            }
            return (s - g) / (1.0 - g);
        } else {
            if (g > 0.0) {
                return (s - g) / g;
            } else {
                return -1.0;
            }
        }
    }

    /**
     * Calcula a Demanda Cognitiva C_k padrão caso não informada na evidência.
     */
    public float getDefaultCognitiveDemand(ActivityType activityType) {
        if (activityType == null)
            return 0.50f;
        return switch (activityType) {
            case MULTIPLE_CHOICE -> 0.40f;
            case CLOZE -> 0.55f;
            case SYNTAX_RECONSTRUCTION -> 0.70f;
            case OPEN_WRITING -> 0.85f;
            case ORAL_CONVERSATION -> 1.00f;
            case SRS_REVIEW -> 0.50f;
            case LESSON -> 0.60f;
            case SPEAKING_SIMULATION -> 0.90f;
            case MISTAKE_DRILL -> 0.75f;
        };
    }

    /**
     * Calcula o Fator de Chute g_k padrão caso não informado na evidência.
     */
    public float getDefaultGuessingFactor(ActivityType activityType) {
        if (activityType == null)
            return 0.0f;
        return switch (activityType) {
            case MULTIPLE_CHOICE -> 0.25f;
            case CLOZE -> 0.10f;
            case SYNTAX_RECONSTRUCTION -> 0.00f;
            case OPEN_WRITING -> 0.00f;
            case ORAL_CONVERSATION -> 0.00f;
            case SRS_REVIEW -> 0.15f;
            case LESSON -> 0.10f;
            case SPEAKING_SIMULATION -> 0.00f;
            case MISTAKE_DRILL -> 0.05f;
        };
    }

    /**
     * Retorna o conjunto de tipos de atividade pedagogicamente pertinentes para
     * avaliar uma macro-habilidade.
     */
    public Set<ActivityType> getPertinentActivities(SkillCategory category) {
        if (category == null) {
            return EnumSet.allOf(ActivityType.class);
        }
        return switch (category) {
            case READING -> EnumSet.of(ActivityType.MULTIPLE_CHOICE, ActivityType.CLOZE, ActivityType.LESSON);
            case LISTENING -> EnumSet.of(ActivityType.MULTIPLE_CHOICE, ActivityType.CLOZE, ActivityType.LESSON);
            case WRITING ->
                EnumSet.of(ActivityType.SYNTAX_RECONSTRUCTION, ActivityType.OPEN_WRITING, ActivityType.MISTAKE_DRILL);
            case SPEAKING -> EnumSet.of(ActivityType.ORAL_CONVERSATION, ActivityType.SPEAKING_SIMULATION);
            case GRAMMAR, VOCABULARY -> EnumSet.of(ActivityType.CLOZE, ActivityType.SYNTAX_RECONSTRUCTION,
                    ActivityType.MULTIPLE_CHOICE, ActivityType.OPEN_WRITING, ActivityType.SRS_REVIEW,
                    ActivityType.MISTAKE_DRILL);
        };
    }

    /**
     * Executa o cálculo integral de domínio, retenção temporal e confiança
     * estatística
     * a partir de uma lista cronológica de evidências ativas.
     *
     * @param competenceId      Identificador da competência
     * @param skillCategory     Categoria macro da habilidade
     * @param rawEvidences      Lista cronológica de evidências ativas (is_valid =
     *                          true)
     * @param evaluationInstant Momento temporal de avaliação (agora)
     * @return Resultado matemático completo e auditável
     */
    public MasteryCalculationResult calculateMastery(
            String competenceId,
            SkillCategory skillCategory,
            List<StudentSkillEvidence> rawEvidences,
            Instant evaluationInstant) {
        if (rawEvidences == null || rawEvidences.isEmpty()) {
            return MasteryCalculationResult.builder()
                    .competenceId(competenceId)
                    .totalAttempts(0)
                    .successfulAttempts(0)
                    .consecutiveSuccesses(0)
                    .highDemandAttempts(0)
                    .effectiveSampleSize(0.0)
                    .weightedEvidence(0.0)
                    .regularizedEvidence(0.0)
                    .intrinsicMastery(0.0)
                    .retentionFactor(1.0)
                    .currentMastery(null)
                    .evaluatorConfidence(0.0)
                    .diversityFactor(0.60)
                    .confidenceScore(0.0)
                    .status(MasteryStatus.NOT_EVALUATED)
                    .daysSinceLastPractice(0)
                    .lastEvaluatedAt(null)
                    .build();
        }

        // Ordenar evidências cronologicamente por createdAt (mais antiga para mais
        // recente)
        List<StudentSkillEvidence> evidences = new ArrayList<>(rawEvidences);
        evidences.sort(Comparator.comparing(e -> e.getCreatedAt() != null ? e.getCreatedAt() : Instant.EPOCH));

        int n = evidences.size();
        Instant lastEvaluatedAt = evidences.get(n - 1).getCreatedAt();
        if (lastEvaluatedAt == null) {
            lastEvaluatedAt = evaluationInstant != null ? evaluationInstant : Instant.now();
        }

        // 1. Ponderação Exponencial Normalizada por Recência
        double[] u = new double[n];
        double sumU = 0.0;
        for (int i = 0; i < n; i++) {
            int k = n - 1 - i; // 0 é a evidência mais recente
            u[i] = Math.exp(-BETA * k);
            sumU += u[i];
        }

        double[] w = new double[n];
        double sumWSquared = 0.0;
        for (int i = 0; i < n; i++) {
            w[i] = u[i] / sumU;
            sumWSquared += w[i] * w[i];
        }

        // 2. Tamanho Amostral Efetivo de Kish
        double nEff = sumWSquared > 0.0 ? (1.0 / sumWSquared) : 0.0;

        // 3. Média Ponderada da Evidência e Confiabilidade do Avaliador
        double weightedEvidence = 0.0;
        double evaluatorConfidenceAvg = 0.0;
        int successfulAttempts = 0;
        int highDemandAttempts = 0;
        Set<String> distinctAutonomousContents = new HashSet<>();
        Set<String> distinctIndependentReceptiveContents = new HashSet<>();
        Set<ActivityType> observedActivities = new HashSet<>();

        for (int i = 0; i < n; i++) {
            StudentSkillEvidence ev = evidences.get(i);
            float demand = ev.getCognitiveDemand() > 0 ? ev.getCognitiveDemand()
                    : getDefaultCognitiveDemand(ev.getActivityType());
            float guessing = ev.getGuessingFactor() >= 0 ? ev.getGuessingFactor()
                    : getDefaultGuessingFactor(ev.getActivityType());
            float evalConf = ev.getEvaluationConfidence() > 0 ? ev.getEvaluationConfidence() : 1.0f;
            ScaffoldingLevel scaffolding = ev.getScaffoldingLevel() != null ? ev.getScaffoldingLevel()
                    : ScaffoldingLevel.NOT_RECORDED;

            double sAdj = calculateAdjustedQuality(ev.getScore(), guessing);
            double eVal = demand * sAdj;

            weightedEvidence += w[i] * eVal;
            evaluatorConfidenceAvg += w[i] * evalConf;

            if (ev.getScore() >= 0.75f) {
                successfulAttempts++;
            }
            if (demand >= 0.85f) {
                highDemandAttempts++;
            }

            // Resolução de chave canônica de conteúdo para auditoria de independência real:
            // 1. contentSignature identifica o item/conteúdo exato avaliado (evita
            // repetições do mesmo prompt com IDs diferentes)
            // 2. sourceReferenceId identifica o contexto da sessão/atividade
            // Se ambos forem nulos, a evidência carece de metadados de contexto confiáveis
            // e NÃO conta para autonomia
            String contentKey = null;
            if (ev.getContentSignature() != null && !ev.getContentSignature().isBlank()) {
                contentKey = "content:" + ev.getContentSignature().trim();
            } else if (ev.getSourceReferenceId() != null && !ev.getSourceReferenceId().isBlank()) {
                contentKey = "ref:" + ev.getSourceReferenceId().trim();
            }

            if (contentKey != null) {
                // Produção autônoma legítima: alta demanda, AUTONOMOUS, sucesso e conteúdo não
                // redundante
                if (demand >= 0.85f && scaffolding == ScaffoldingLevel.AUTONOMOUS && ev.getScore() >= 0.75f) {
                    distinctAutonomousContents.add(contentKey);
                }

                // Compreensão receptiva independente: leitura/escuta sem revelação de resposta
                // e conteúdo não redundante
                if ((skillCategory == SkillCategory.READING || skillCategory == SkillCategory.LISTENING)
                        && (scaffolding == ScaffoldingLevel.AUTONOMOUS || scaffolding == ScaffoldingLevel.LIGHT_SUPPORT)
                        && ev.getScore() >= 0.75f) {
                    distinctIndependentReceptiveContents.add(contentKey);
                }
            }

            if (ev.getActivityType() != null) {
                observedActivities.add(ev.getActivityType());
            }
        }

        // 4. Sequência Ininterrupta Final de Sucessos
        int consecutiveSuccesses = 0;
        for (int i = n - 1; i >= 0; i--) {
            if (evidences.get(i).getScore() >= 0.75f) {
                consecutiveSuccesses++;
            } else {
                break;
            }
        }

        // 5. Regularização Bayesiana com n_eff
        double regularizedEvidence = (nEff * weightedEvidence + N0 * MU0) / (nEff + N0);

        // 6. Projeção Logística de Domínio Intrínseco D_c
        double intrinsicMastery = 1.0 / (1.0 + Math.exp(-K_LOGISTIC * (regularizedEvidence - THETA)));

        // 7. Decaimento Temporal com Piso Residual de Retenção R(\Delta t)
        Instant now = evaluationInstant != null ? evaluationInstant : Instant.now();
        long daysDiff = 0;
        if (now.isAfter(lastEvaluatedAt)) {
            daysDiff = Duration.between(lastEvaluatedAt, now).toDays();
        }
        int daysSinceLastPractice = (int) Math.max(0, daysDiff);

        double retentionFactor = GAMMA + (1.0 - GAMMA) * Math.exp(-LAMBDA * daysSinceLastPractice);
        double currentMastery = intrinsicMastery * retentionFactor;

        // 8. Fator de Diversidade Modal H_div(c) Contextualizado por Competência
        Set<ActivityType> pertinentActivities = getPertinentActivities(skillCategory);
        Set<ActivityType> intersection = new HashSet<>(observedActivities);
        intersection.retainAll(pertinentActivities);

        int denom = Math.min(2, Math.max(1, pertinentActivities.size()));
        double diversityFactor = Math.min(1.0, 0.60 + 0.40 * ((double) intersection.size() / denom));

        // 9. Confiança Estatística Multidimensional Conf_c
        double sampleVolumeComponent = nEff / (nEff + N0);
        double confidenceScore = Math.min(1.0, sampleVolumeComponent * evaluatorConfidenceAvg * diversityFactor);

        // 10. Classificação Formal de Estado de Domínio
        MasteryStatus status = classifyStatus(
                skillCategory,
                currentMastery,
                confidenceScore,
                regularizedEvidence,
                highDemandAttempts,
                distinctAutonomousContents.size(),
                distinctIndependentReceptiveContents.size(),
                n);

        return MasteryCalculationResult.builder()
                .competenceId(competenceId)
                .totalAttempts(n)
                .successfulAttempts(successfulAttempts)
                .consecutiveSuccesses(consecutiveSuccesses)
                .highDemandAttempts(highDemandAttempts)
                .effectiveSampleSize(nEff)
                .weightedEvidence(weightedEvidence)
                .regularizedEvidence(regularizedEvidence)
                .intrinsicMastery(intrinsicMastery)
                .retentionFactor(retentionFactor)
                .currentMastery(currentMastery)
                .evaluatorConfidence(evaluatorConfidenceAvg)
                .diversityFactor(diversityFactor)
                .confidenceScore(confidenceScore)
                .status(status)
                .daysSinceLastPractice(daysSinceLastPractice)
                .lastEvaluatedAt(lastEvaluatedAt)
                .build();
    }

    /**
     * Classifica o estado da competência conforme regras pedagógicas inegociáveis.
     */
    private MasteryStatus classifyStatus(
            SkillCategory skillCategory,
            double currentMastery,
            double confidenceScore,
            double regularizedEvidence,
            int highDemandAttempts,
            int autonomousHighDemandAttempts,
            int independentReceptiveAttempts,
            int totalAttempts) {
        if (totalAttempts == 0) {
            return MasteryStatus.NOT_EVALUATED;
        }

        // MASTERED exige domínio >= 0.85, confiança >= 0.70 e comprovação de autonomia
        if (currentMastery >= 0.85 && confidenceScore >= 0.70) {
            if (skillCategory == SkillCategory.READING || skillCategory == SkillCategory.LISTENING) {
                // Habilidades receptivas: exige 2 compreensões autônomas ou com apoio leve
                if (independentReceptiveAttempts >= 2) {
                    return MasteryStatus.MASTERED;
                }
            } else {
                // Habilidades produtivas: exige pelo menos 2 produções AUTÔNOMAS de alta
                // demanda (sem Read Aloud)
                if (autonomousHighDemandAttempts >= 2) {
                    return MasteryStatus.MASTERED;
                }
            }
        }

        // STRUGGLING exige domínio < 0.50 com confiança >= 0.50 E evidência
        // regularizada negativa (não atribuído a chute neutro!)
        if (currentMastery < 0.50 && confidenceScore >= 0.50 && regularizedEvidence < 0.0) {
            return MasteryStatus.STRUGGLING;
        }

        // IN_PROGRESS: em construção ativa
        if (currentMastery >= 0.50 && confidenceScore >= 0.40) {
            return MasteryStatus.IN_PROGRESS;
        }

        // INSUFFICIENT_EVIDENCE: poucas evidências ou evidências neutras
        return MasteryStatus.INSUFFICIENT_EVIDENCE;
    }
}
