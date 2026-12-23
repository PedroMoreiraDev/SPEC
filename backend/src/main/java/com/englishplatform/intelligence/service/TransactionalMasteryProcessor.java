package com.englishplatform.intelligence.service;

import com.englishplatform.intelligence.domain.*;
import com.englishplatform.intelligence.dto.MasteryCalculationResult;
import com.englishplatform.intelligence.dto.MasteryScoreDto;
import com.englishplatform.intelligence.dto.RecordEvidenceRequest;
import com.englishplatform.intelligence.math.MasteryCalculator;
import com.englishplatform.intelligence.repository.CurriculumCompetenceRepository;
import com.englishplatform.intelligence.repository.StudentMasteryRecordRepository;
import com.englishplatform.intelligence.repository.StudentSkillEvidenceRepository;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.repository.StudentProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

/**
 * Processador transacional dedicado para gravação de evidências e projeção de domínio.
 * Executa em proxy Spring independente para permitir isolamento transacional estrito
 * e retry seguro contra contenção de locks distribuídos no PostgreSQL 16.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionalMasteryProcessor {

    private final StudentProfileRepository studentProfileRepository;
    private final CurriculumCompetenceRepository competenceRepository;
    private final StudentSkillEvidenceRepository evidenceRepository;
    private final StudentMasteryRecordRepository masteryRecordRepository;
    private final MasteryCalculator masteryCalculator;
    private final ScaffoldingResolver scaffoldingResolver;
    private final ContentSignatureGenerator contentSignatureGenerator;

    /**
     * Execução transacional atômica com bloqueio pessimista do estudante no banco de dados.
     * Utiliza SELECT ... FOR UPDATE para serializar requisições concorrentes entre réplicas e pods.
     */
    @Transactional
    public MasteryScoreDto processEvidence(RecordEvidenceRequest request) {
        // 1. Lock pessimista distribuído no nível do estudante (SELECT ... FOR UPDATE)
        studentProfileRepository.acquireStudentLock(request.getStudentProfileId());

        StudentProfile student = studentProfileRepository.findById(request.getStudentProfileId())
                .orElseThrow(() -> new NoSuchElementException("Student profile not found: " + request.getStudentProfileId()));

        CurriculumCompetence competence = competenceRepository.findById(request.getCompetenceId())
                .orElseThrow(() -> new NoSuchElementException("Curriculum competence not found: " + request.getCompetenceId()));

        // 2. Idempotência estrita: se a chave já foi processada, retorna a projeção existente sem duplicar fato
        if (request.getIdempotencyKey() != null && !request.getIdempotencyKey().isBlank()) {
            Optional<StudentSkillEvidence> existing = evidenceRepository.findByStudentProfileIdAndIdempotencyKey(
                    student.getId(), request.getIdempotencyKey().trim());
            if (existing.isPresent()) {
                log.info("Idempotent request detected for key '{}'. Returning existing mastery projection.", request.getIdempotencyKey());
                return getMasteryRecord(student.getId(), competence.getId());
            }
        }

        float demand = request.getCognitiveDemand() != null && request.getCognitiveDemand() > 0
                ? request.getCognitiveDemand()
                : masteryCalculator.getDefaultCognitiveDemand(request.getActivityType());

        float guessing = request.getGuessingFactor() != null && request.getGuessingFactor() >= 0
                ? request.getGuessingFactor()
                : masteryCalculator.getDefaultGuessingFactor(request.getActivityType());

        String contextSource = (request.getContextSource() != null && !request.getContextSource().isBlank())
                ? request.getContextSource().trim()
                : "DIRECT_ASSESSMENT";

        // 3. Autoridade exclusiva do backend na determinação do ScaffoldingLevel
        ScaffoldingLevel authoritativeScaffolding = scaffoldingResolver.resolveScaffoldingLevel(
                request.getActivityType(),
                request.getInteractionChannel(),
                contextSource,
                request.getHintsUsed(),
                request.isModelProvided(),
                request.isTranslationProvided(),
                request.getScaffoldingLevel()
        );

        // 4. Assinatura de conteúdo gerada e normalizada exclusivamente no servidor
        String authoritativeContentSignature = null;
        if (request.getEvaluatedContent() != null && !request.getEvaluatedContent().isBlank()) {
            authoritativeContentSignature = contentSignatureGenerator.generateSignature(request.getEvaluatedContent());
        } else if (request.getContentSignature() != null && !request.getContentSignature().isBlank()) {
            authoritativeContentSignature = contentSignatureGenerator.generateSignature(request.getContentSignature());
        }

        StudentSkillEvidence evidence = StudentSkillEvidence.builder()
                .studentProfile(student)
                .competence(competence)
                .interactionChannel(request.getInteractionChannel())
                .activityType(request.getActivityType())
                .score(request.getScore())
                .cognitiveDemand(demand)
                .guessingFactor(guessing)
                .contextSource(contextSource)
                .scaffoldingLevel(authoritativeScaffolding)
                .sourceReferenceId(request.getSourceReferenceId())
                .contentSignature(authoritativeContentSignature)
                .hintsUsed(request.getHintsUsed())
                .modelProvided(request.isModelProvided())
                .translationProvided(request.isTranslationProvided())
                .idempotencyKey(request.getIdempotencyKey() != null ? request.getIdempotencyKey().trim() : null)
                .evaluationConfidence(request.getEvaluationConfidence())
                .evaluatorType(request.getEvaluatorType() != null ? request.getEvaluatorType() : EvaluatorType.DETERMINISTIC)
                .evaluatorVersion(request.getEvaluatorVersion() != null ? request.getEvaluatorVersion() : "v1.0")
                .valid(true)
                .build();

        evidenceRepository.save(evidence);

        log.debug("Evidência salva para aluno={} comp={} score={} demand={} scaffolding={}",
                student.getId(), competence.getId(), request.getScore(), demand, authoritativeScaffolding);

        return recalculateMastery(student.getId(), competence.getId());
    }

    /**
     * Recalcula deterministicamente o domínio de uma competência a partir de todas
     * as evidências ativas válidas no banco e atualiza a projeção materializada.
     */
    @Transactional
    public MasteryScoreDto recalculateMastery(UUID studentProfileId, String competenceId) {
        StudentProfile student = studentProfileRepository.findById(studentProfileId)
                .orElseThrow(() -> new NoSuchElementException("Student profile not found: " + studentProfileId));

        CurriculumCompetence competence = competenceRepository.findById(competenceId)
                .orElseThrow(() -> new NoSuchElementException("Curriculum competence not found: " + competenceId));

        List<StudentSkillEvidence> activeEvidences = evidenceRepository
                .findByStudentProfileIdAndCompetenceIdAndValidTrueOrderByCreatedAtAsc(studentProfileId, competenceId);

        MasteryCalculationResult result = masteryCalculator.calculateMastery(
                competenceId,
                competence.getSkillCategory(),
                activeEvidences,
                Instant.now());

        StudentMasteryRecord record = masteryRecordRepository
                .findByStudentProfileIdAndCompetenceId(studentProfileId, competenceId)
                .orElseGet(() -> StudentMasteryRecord.builder()
                        .studentProfile(student)
                        .competence(competence)
                        .build());

        Float finalMastery = result.currentMastery() != null ? result.currentMastery().floatValue() : null;
        record.setMasteryScore(finalMastery);
        record.setConfidenceScore((float) result.confidenceScore());
        record.setTotalAttempts(result.totalAttempts());
        record.setSuccessfulAttempts(result.successfulAttempts());
        record.setConsecutiveSuccesses(result.consecutiveSuccesses());
        record.setHighDemandAttempts(result.highDemandAttempts());
        record.setStatus(result.status());
        record.setLastEvaluatedAt(result.lastEvaluatedAt());

        StudentMasteryRecord saved = masteryRecordRepository.save(record);
        log.info("Projeção de domínio atualizada: aluno={} comp={} M_c={} conf={} status={}",
                studentProfileId, competenceId, finalMastery, result.confidenceScore(), result.status());

        return mapToDto(saved, competence, result.daysSinceLastPractice(), finalMastery);
    }

    /**
     * Consulta o registro de domínio de uma competência com aplicação de decaimento sob demanda.
     */
    @Transactional(readOnly = true)
    public MasteryScoreDto getMasteryRecord(UUID studentProfileId, String competenceId) {
        CurriculumCompetence competence = competenceRepository.findById(competenceId)
                .orElseThrow(() -> new NoSuchElementException("Curriculum competence not found: " + competenceId));

        Optional<StudentMasteryRecord> opt = masteryRecordRepository
                .findByStudentProfileIdAndCompetenceId(studentProfileId, competenceId);
        if (opt.isEmpty()) {
            return MasteryScoreDto.builder()
                    .studentProfileId(studentProfileId)
                    .competenceId(competenceId)
                    .competenceTitle(competence.getTitle())
                    .skillCategory(competence.getSkillCategory().name())
                    .targetCefr(competence.getTargetCefr().name())
                    .masteryScore(null)
                    .confidenceScore(0.0f)
                    .totalAttempts(0)
                    .successfulAttempts(0)
                    .consecutiveSuccesses(0)
                    .highDemandAttempts(0)
                    .status(MasteryStatus.NOT_EVALUATED)
                    .daysSinceLastPractice(0)
                    .decayedMasteryScore(null)
                    .build();
        }

        StudentMasteryRecord record = opt.get();
        int daysSince = 0;
        Float decayedScore = record.getMasteryScore();

        if (record.getLastEvaluatedAt() != null && record.getMasteryScore() != null) {
            long days = Duration.between(record.getLastEvaluatedAt(), Instant.now()).toDays();
            daysSince = (int) Math.max(0, days);
            if (daysSince > 0) {
                double retention = MasteryCalculator.GAMMA
                        + (1.0 - MasteryCalculator.GAMMA) * Math.exp(-MasteryCalculator.LAMBDA * daysSince);
                decayedScore = (float) (record.getMasteryScore() * retention);
            }
        }

        return mapToDto(record, competence, daysSince, decayedScore);
    }

    private MasteryScoreDto mapToDto(StudentMasteryRecord record, CurriculumCompetence competence, int daysSince, Float decayedScore) {
        return MasteryScoreDto.builder()
                .id(record.getId())
                .studentProfileId(record.getStudentProfile().getId())
                .competenceId(competence.getId())
                .competenceTitle(competence.getTitle())
                .skillCategory(competence.getSkillCategory() != null ? competence.getSkillCategory().name() : null)
                .targetCefr(competence.getTargetCefr() != null ? competence.getTargetCefr().name() : null)
                .masteryScore(record.getMasteryScore())
                .confidenceScore(record.getConfidenceScore())
                .totalAttempts(record.getTotalAttempts())
                .successfulAttempts(record.getSuccessfulAttempts())
                .consecutiveSuccesses(record.getConsecutiveSuccesses())
                .highDemandAttempts(record.getHighDemandAttempts())
                .status(record.getStatus())
                .lastEvaluatedAt(record.getLastEvaluatedAt())
                .daysSinceLastPractice(daysSince)
                .decayedMasteryScore(decayedScore)
                .build();
    }
}
