package com.englishplatform.intelligence.service;

import com.englishplatform.auth.domain.User;
import com.englishplatform.auth.repository.UserRepository;
import com.englishplatform.intelligence.domain.*;
import com.englishplatform.intelligence.dto.MasteryScoreDto;
import com.englishplatform.intelligence.dto.RecordEvidenceRequest;
import com.englishplatform.intelligence.repository.CurriculumCompetenceRepository;
import com.englishplatform.intelligence.repository.StudentMasteryRecordRepository;
import com.englishplatform.intelligence.repository.StudentSkillEvidenceRepository;
import com.englishplatform.student.domain.CefrLevel;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.repository.StudentProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class SkillsMasteryServiceIntegrationTest {

    @Autowired
    private SkillsMasteryService skillsMasteryService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private CurriculumCompetenceRepository competenceRepository;

    @Autowired
    private StudentSkillEvidenceRepository evidenceRepository;

    @Autowired
    private StudentMasteryRecordRepository masteryRecordRepository;

    private StudentProfile student;
    private CurriculumCompetence grammarCompetence;
    private CurriculumCompetence listeningCompetence;

    @BeforeEach
    void setUp() {
        User user = userRepository.save(User.builder()
                .email("mastery.tester@spec.com")
                .passwordHash("secret")
                .fullName("Mastery Tester")
                .build());

        student = studentProfileRepository.save(StudentProfile.builder()
                .user(user)
                .currentCefrLevel(CefrLevel.B1)
                .build());

        grammarCompetence = competenceRepository.save(CurriculumCompetence.builder()
                .id("grammar.present_perfect")
                .skillCategory(SkillCategory.GRAMMAR)
                .targetCefr(CefrLevel.B1)
                .title("Present Perfect Simple")
                .description("Use present perfect for experience and unfinished past")
                .sortOrder(1)
                .build());

        listeningCompetence = competenceRepository.save(CurriculumCompetence.builder()
                .id("listening.main_idea")
                .skillCategory(SkillCategory.LISTENING)
                .targetCefr(CefrLevel.B1)
                .title("Identify Main Idea in Audio")
                .description("Identify main ideas in spoken discourse")
                .sortOrder(2)
                .build());
    }

    @Test
    @DisplayName("Deve registrar evidência e calcular projeção inicial de domínio com sucesso")
    void shouldRecordEvidenceAndCalculateInitialMastery() {
        RecordEvidenceRequest request = RecordEvidenceRequest.builder()
                .studentProfileId(student.getId())
                .competenceId(grammarCompetence.getId())
                .interactionChannel(InteractionChannel.TEXT_INPUT)
                .activityType(ActivityType.OPEN_WRITING)
                .score(1.0f)
                .cognitiveDemand(1.0f)
                .guessingFactor(0.0f)
                .contextSource("Exercise Session")
                .idempotencyKey("key-initial-1")
                .evaluationConfidence(0.95f)
                .build();

        MasteryScoreDto result = skillsMasteryService.recordEvidence(request);

        assertThat(result).isNotNull();
        assertThat(result.getStudentProfileId()).isEqualTo(student.getId());
        assertThat(result.getCompetenceId()).isEqualTo(grammarCompetence.getId());
        assertThat(result.getTotalAttempts()).isEqualTo(1);
        assertThat(result.getSuccessfulAttempts()).isEqualTo(1);
        assertThat(result.getHighDemandAttempts()).isEqualTo(1);
        assertThat(result.getStatus()).isEqualTo(MasteryStatus.INSUFFICIENT_EVIDENCE);
        assertThat(result.getMasteryScore()).isNotNull().isGreaterThan(0.50f);

        // Verifica persistência no banco
        var persistedRecords = masteryRecordRepository.findByStudentProfileId(student.getId());
        assertThat(persistedRecords).hasSize(1);
        assertThat(persistedRecords.get(0).getCompetence().getId()).isEqualTo(grammarCompetence.getId());
    }

    @Test
    @DisplayName("Deve ser idempotente: requisição repetida com mesma chave não duplica evidência nem altera contadores")
    void shouldBeIdempotentOnDuplicateKey() {
        String idempotencyKey = "key-unique-test-123";

        RecordEvidenceRequest request = RecordEvidenceRequest.builder()
                .studentProfileId(student.getId())
                .competenceId(grammarCompetence.getId())
                .interactionChannel(InteractionChannel.TEXT_INPUT)
                .activityType(ActivityType.CLOZE)
                .score(1.0f)
                .cognitiveDemand(0.8f)
                .guessingFactor(0.0f)
                .idempotencyKey(idempotencyKey)
                .evaluationConfidence(1.0f)
                .build();

        // 1ª execução
        MasteryScoreDto firstCall = skillsMasteryService.recordEvidence(request);
        assertThat(firstCall.getTotalAttempts()).isEqualTo(1);

        // 2ª execução com a mesma chave de idempotência
        MasteryScoreDto secondCall = skillsMasteryService.recordEvidence(request);
        assertThat(secondCall.getTotalAttempts()).isEqualTo(1);

        // Verifica que no banco há apenas 1 evidência gravada
        List<StudentSkillEvidence> evidences = evidenceRepository
                .findByStudentProfileIdAndCompetenceIdAndValidTrueOrderByCreatedAtAsc(student.getId(), grammarCompetence.getId());
        assertThat(evidences).hasSize(1);
    }

    @Test
    @DisplayName("Deve invalidar suavemente evidência espúria e recalcular domínio sem ela")
    void shouldSoftInvalidateEvidenceAndRecalculate() {
        RecordEvidenceRequest req1 = RecordEvidenceRequest.builder()
                .studentProfileId(student.getId())
                .competenceId(grammarCompetence.getId())
                .interactionChannel(InteractionChannel.TEXT_INPUT)
                .activityType(ActivityType.MULTIPLE_CHOICE)
                .score(0.0f)
                .cognitiveDemand(0.5f)
                .guessingFactor(0.25f)
                .contextSource("Exercise Session")
                .idempotencyKey("fail-1")
                .evaluationConfidence(1.0f)
                .build();

        skillsMasteryService.recordEvidence(req1);

        List<StudentSkillEvidence> evidences = evidenceRepository
                .findByStudentProfileIdAndCompetenceIdAndValidTrueOrderByCreatedAtAsc(student.getId(), grammarCompetence.getId());
        assertThat(evidences).hasSize(1);
        UUID evidenceToInvalidate = evidences.get(0).getId();

        // Invalidação suave
        MasteryScoreDto updated = skillsMasteryService.invalidateEvidence(evidenceToInvalidate, "Activity bug detected");

        assertThat(updated.getTotalAttempts()).isEqualTo(0);
        assertThat(updated.getStatus()).isEqualTo(MasteryStatus.NOT_EVALUATED);
        assertThat(updated.getMasteryScore()).isNull();

        // Evidência permanece no banco com valid=false
        StudentSkillEvidence rawEvidence = evidenceRepository.findById(evidenceToInvalidate).orElseThrow();
        assertThat(rawEvidence.isValid()).isFalse();
    }

    @Test
    @DisplayName("Deve aplicar decaimento sob demanda após 45 dias de inatividade até o piso assimptótico de retenção")
    void shouldApplyOnDemandRetentionDecay() {
        // Registra uma evidência com score máximo em canal de áudio
        RecordEvidenceRequest req = RecordEvidenceRequest.builder()
                .studentProfileId(student.getId())
                .competenceId(grammarCompetence.getId())
                .interactionChannel(InteractionChannel.AUDIO_INPUT)
                .activityType(ActivityType.ORAL_CONVERSATION)
                .score(1.0f)
                .cognitiveDemand(1.0f)
                .guessingFactor(0.0f)
                .idempotencyKey("high-perf-1")
                .evaluationConfidence(0.95f)
                .build();

        MasteryScoreDto initial = skillsMasteryService.recordEvidence(req);
        float initialScore = initial.getMasteryScore();

        // Simula passagem de 45 dias no registro
        StudentMasteryRecord record = masteryRecordRepository
                .findByStudentProfileIdAndCompetenceId(student.getId(), grammarCompetence.getId())
                .orElseThrow();
        Instant past45Days = Instant.now().minus(45, ChronoUnit.DAYS);
        record.setLastEvaluatedAt(past45Days);
        masteryRecordRepository.save(record);

        // Consulta sob demanda
        MasteryScoreDto decayed = skillsMasteryService.getMasteryRecord(student.getId(), grammarCompetence.getId());

        assertThat(decayed.getDaysSinceLastPractice()).isGreaterThanOrEqualTo(44);
        assertThat(decayed.getMasteryScore()).isEqualTo(initialScore); // Score base intocado
        assertThat(decayed.getDecayedMasteryScore()).isLessThan(initialScore); // Projeção decaída

        // O decaimento deve respeitar a retenção esperada: ~78.2% do valor inicial após 45 dias
        float retentionFactor = decayed.getDecayedMasteryScore() / initialScore;
        assertThat(retentionFactor).isBetween(0.75f, 0.82f);
    }

    @Test
    @DisplayName("Deve filtrar masteries por status do estudante")
    void shouldFilterMasteriesByStatus() {
        // Registra evidência na gramática
        skillsMasteryService.recordEvidence(RecordEvidenceRequest.builder()
                .studentProfileId(student.getId())
                .competenceId(grammarCompetence.getId())
                .interactionChannel(InteractionChannel.TEXT_INPUT)
                .activityType(ActivityType.CLOZE)
                .score(1.0f)
                .cognitiveDemand(0.8f)
                .guessingFactor(0.0f)
                .evaluationConfidence(1.0f)
                .build());

        List<MasteryScoreDto> inProgressOrInsufficient = skillsMasteryService
                .getStudentMasteriesByStatus(student.getId(), MasteryStatus.INSUFFICIENT_EVIDENCE);

        assertThat(inProgressOrInsufficient).hasSize(1);
        assertThat(inProgressOrInsufficient.get(0).getCompetenceId()).isEqualTo(grammarCompetence.getId());

        List<MasteryScoreDto> masteredList = skillsMasteryService
                .getStudentMasteriesByStatus(student.getId(), MasteryStatus.MASTERED);
        assertThat(masteredList).isEmpty();
    }
}
