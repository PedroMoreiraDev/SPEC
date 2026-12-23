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
import org.springframework.context.annotation.Lazy;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SkillsMasteryService {

    private final StudentProfileRepository studentProfileRepository;
    private final CurriculumCompetenceRepository competenceRepository;
    private final StudentSkillEvidenceRepository evidenceRepository;
    private final StudentMasteryRecordRepository masteryRecordRepository;
    private final MasteryCalculator masteryCalculator;
    private final ScaffoldingResolver scaffoldingResolver;

    @Lazy
    private final SkillsMasteryService self;

    // Pool de sincronização particionada por aluno (64 faixas) para serializar
    // requisições
    // concorrentes do mesmo perfil, garantindo idempotência e integridade atômica
    private final Object[] studentLocks = initLocks();

    public SkillsMasteryService(
            StudentProfileRepository studentProfileRepository,
            CurriculumCompetenceRepository competenceRepository,
            StudentSkillEvidenceRepository evidenceRepository,
            StudentMasteryRecordRepository masteryRecordRepository,
            MasteryCalculator masteryCalculator,
            ScaffoldingResolver scaffoldingResolver,
            @Lazy SkillsMasteryService self) {
        this.studentProfileRepository = studentProfileRepository;
        this.competenceRepository = competenceRepository;
        this.evidenceRepository = evidenceRepository;
        this.masteryRecordRepository = masteryRecordRepository;
        this.masteryCalculator = masteryCalculator;
        this.scaffoldingResolver = scaffoldingResolver;
        this.self = self != null ? self : this;
    }

    private static Object[] initLocks() {
        Object[] array = new Object[64];
        for (int i = 0; i < array.length; i++)
            array[i] = new Object();
        return array;
    }

    private Object getLock(UUID studentId) {
        if (studentId == null)
            return this;
        return studentLocks[Math.abs(studentId.hashCode() % studentLocks.length)];
    }

    /**
     * Ponto de entrada de gravação de evidência.
     * Envolve a execução transacional dentro do lock em nível de estudante,
     * garantindo que a transação inteira (início, flush e commit) finalize antes
     * que uma thread concorrente do mesmo aluno prossiga.
     */
    @Retryable(retryFor = {
            ObjectOptimisticLockingFailureException.class }, maxAttempts = 3, backoff = @Backoff(delay = 50, multiplier = 1.5))
    public MasteryScoreDto recordEvidence(RecordEvidenceRequest request) {
        synchronized (getLock(request.getStudentProfileId())) {
            return self.recordEvidenceTransactional(request);
        }
    }

    /**
     * Execução transacional atômica da gravação da evidência e projeção de domínio.
     * O backend atua como autoridade exclusiva na determinação de ScaffoldingLevel.
     */
    @Transactional
    public MasteryScoreDto recordEvidenceTransactional(RecordEvidenceRequest request) {
        StudentProfile student = studentProfileRepository.findById(request.getStudentProfileId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Student profile not found: " + request.getStudentProfileId()));

        CurriculumCompetence competence = competenceRepository.findById(request.getCompetenceId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Curriculum competence not found: " + request.getCompetenceId()));

        // Idempotência estrita: se a chave já foi processada, retorna a projeção
        // existente sem duplicar fato
        if (request.getIdempotencyKey() != null && !request.getIdempotencyKey().isBlank()) {
            Optional<StudentSkillEvidence> existing = evidenceRepository.findByStudentProfileIdAndIdempotencyKey(
                    student.getId(), request.getIdempotencyKey().trim());
            if (existing.isPresent()) {
                log.info("Idempotent request detected for key '{}'. Returning existing mastery projection.",
                        request.getIdempotencyKey());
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

        // Autoridade do servidor: o ScaffoldingLevel é derivado com base no tipo da
        // atividade e contexto
        ScaffoldingLevel authoritativeScaffolding = scaffoldingResolver.resolveScaffoldingLevel(
                request.getActivityType(),
                request.getInteractionChannel(),
                contextSource,
                request.getScaffoldingLevel());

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
                .idempotencyKey(request.getIdempotencyKey() != null ? request.getIdempotencyKey().trim() : null)
                .evaluationConfidence(request.getEvaluationConfidence())
                .evaluatorType(
                        request.getEvaluatorType() != null ? request.getEvaluatorType() : EvaluatorType.DETERMINISTIC)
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
     * Consulta o registro de domínio de uma competência, aplicando decaimento sob
     * demanda
     * caso haja inatividade decorrida desde a última avaliação.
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

    /**
     * Retorna a lista de todas as competências avaliadas ou em acompanhamento do
     * estudante.
     */
    @Transactional(readOnly = true)
    public List<MasteryScoreDto> getStudentMasterySummary(UUID studentProfileId) {
        List<StudentMasteryRecord> records = masteryRecordRepository.findByStudentProfileId(studentProfileId);
        return records.stream().map(r -> {
            int days = 0;
            Float decayed = r.getMasteryScore();
            if (r.getLastEvaluatedAt() != null && r.getMasteryScore() != null) {
                long d = Duration.between(r.getLastEvaluatedAt(), Instant.now()).toDays();
                days = (int) Math.max(0, d);
                if (days > 0) {
                    double ret = MasteryCalculator.GAMMA
                            + (1.0 - MasteryCalculator.GAMMA) * Math.exp(-MasteryCalculator.LAMBDA * days);
                    decayed = (float) (r.getMasteryScore() * ret);
                }
            }
            return mapToDto(r, r.getCompetence(), days, decayed);
        }).collect(Collectors.toList());
    }

    /**
     * Invalidação suave auditável: desativa uma evidência (sem DELETE) e recalcula
     * o domínio determinístico a partir do histórico limpo.
     */
    @Transactional
    public MasteryScoreDto invalidateEvidence(UUID evidenceId, String reason) {
        return invalidateEvidence(evidenceId, reason, "SYSTEM");
    }

    /**
     * Invalidação suave auditável com identificação explícita do operador/sistema.
     */
    @Transactional
    public MasteryScoreDto invalidateEvidence(UUID evidenceId, String reason, String invalidatedBy) {
        StudentSkillEvidence evidence = evidenceRepository.findById(evidenceId)
                .orElseThrow(() -> new NoSuchElementException("Evidence not found: " + evidenceId));

        evidence.setValid(false);
        evidence.setInvalidatedAt(Instant.now());
        evidence.setInvalidationReason(reason);
        evidence.setInvalidatedBy(invalidatedBy != null ? invalidatedBy : "SYSTEM");

        evidenceRepository.save(evidence);
        log.warn("Evidência {} invalidada por '{}'. Motivo: '{}'. Recalculando domínio.", evidenceId, invalidatedBy,
                reason);

        return recalculateMastery(evidence.getStudentProfile().getId(), evidence.getCompetence().getId());
    }

    /**
     * Retorna a lista de competências do estudante filtradas pelo status de
     * domínio.
     */
    @Transactional(readOnly = true)
    public List<MasteryScoreDto> getStudentMasteriesByStatus(UUID studentProfileId, MasteryStatus status) {
        List<StudentMasteryRecord> records = masteryRecordRepository.findByStudentProfileIdAndStatus(studentProfileId,
                status);
        return records.stream().map(r -> {
            int days = 0;
            Float decayed = r.getMasteryScore();
            if (r.getLastEvaluatedAt() != null && r.getMasteryScore() != null) {
                long d = Duration.between(r.getLastEvaluatedAt(), Instant.now()).toDays();
                days = (int) Math.max(0, d);
                if (days > 0) {
                    double ret = MasteryCalculator.GAMMA
                            + (1.0 - MasteryCalculator.GAMMA) * Math.exp(-MasteryCalculator.LAMBDA * days);
                    decayed = (float) (r.getMasteryScore() * ret);
                }
            }
            return mapToDto(r, r.getCompetence(), days, decayed);
        }).collect(Collectors.toList());
    }

    private MasteryScoreDto mapToDto(StudentMasteryRecord record, CurriculumCompetence competence, int daysSince,
            Float decayedScore) {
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
