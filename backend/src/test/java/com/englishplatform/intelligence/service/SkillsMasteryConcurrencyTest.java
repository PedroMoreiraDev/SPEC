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

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class SkillsMasteryConcurrencyTest {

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

    private StudentProfile student1;
    private StudentProfile student2;
    private CurriculumCompetence competence;

    @BeforeEach
    void setUp() {
        evidenceRepository.deleteAll();
        masteryRecordRepository.deleteAll();

        User user1 = userRepository.save(User.builder()
                .email("concurrent.tester1." + System.currentTimeMillis() + "@spec.com")
                .passwordHash("secret")
                .fullName("Concurrent Tester 1")
                .build());

        student1 = studentProfileRepository.save(StudentProfile.builder()
                .user(user1)
                .currentCefrLevel(CefrLevel.B1)
                .build());

        User user2 = userRepository.save(User.builder()
                .email("concurrent.tester2." + System.currentTimeMillis() + "@spec.com")
                .passwordHash("secret")
                .fullName("Concurrent Tester 2")
                .build());

        student2 = studentProfileRepository.save(StudentProfile.builder()
                .user(user2)
                .currentCefrLevel(CefrLevel.B2)
                .build());

        competence = competenceRepository.findById("grammar.past_simple")
                .orElseGet(() -> competenceRepository.save(CurriculumCompetence.builder()
                        .id("grammar.past_simple")
                        .skillCategory(SkillCategory.GRAMMAR)
                        .targetCefr(CefrLevel.A2)
                        .title("Past Simple Affirmative")
                        .description("Regular and irregular verbs")
                        .sortOrder(1)
                        .build()));
    }

    @Test
    @DisplayName("Concorrência Distribuída: Duas requisições simultâneas com a mesma chave devem resultar em 1 evidência gravada e 2 retornos de sucesso (sem HTTP 500)")
    void shouldHandleConcurrentRequestsWithSameIdempotencyKeyWithoutError500() throws Exception {
        String sharedKey = "concurrency-key-alpha-999";
        int threadCount = 2;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CyclicBarrier barrier = new CyclicBarrier(threadCount);

        List<MasteryScoreDto> results = Collections.synchronizedList(new ArrayList<>());
        List<Throwable> errors = Collections.synchronizedList(new ArrayList<>());

        Callable<Void> task = () -> {
            try {
                barrier.await(5, TimeUnit.SECONDS);
                RecordEvidenceRequest request = RecordEvidenceRequest.builder()
                        .studentProfileId(student1.getId())
                        .competenceId(competence.getId())
                        .interactionChannel(InteractionChannel.TEXT_INPUT)
                        .activityType(ActivityType.OPEN_WRITING)
                        .score(1.0f)
                        .cognitiveDemand(0.85f)
                        .guessingFactor(0.0f)
                        .contextSource("CONCURRENT_TEST")
                        .idempotencyKey(sharedKey)
                        .contentSignature("hash_content_concurrent_1")
                        .hintsUsed(0)
                        .modelProvided(false)
                        .translationProvided(false)
                        .evaluationConfidence(1.0f)
                        .build();

                MasteryScoreDto dto = skillsMasteryService.recordEvidence(request);
                results.add(dto);
            } catch (Throwable t) {
                errors.add(t);
            }
            return null;
        };

        List<Future<Void>> futures = executor.invokeAll(List.of(task, task));
        for (Future<Void> f : futures) {
            f.get(10, TimeUnit.SECONDS);
        }
        executor.shutdown();

        // Nenhuma das requisições deve falhar com exceção (zero erros 500)
        assertThat(errors).isEmpty();
        assertThat(results).hasSize(2);

        // Ambas devem ter recebido o DTO válido de projeção
        assertThat(results.get(0).getCompetenceId()).isEqualTo(competence.getId());
        assertThat(results.get(1).getCompetenceId()).isEqualTo(competence.getId());

        // No banco de dados, deve haver rigorosamente UMA ÚNICA evidência gravada
        List<StudentSkillEvidence> persistedEvidences = evidenceRepository
                .findByStudentProfileIdAndCompetenceIdAndValidTrueOrderByCreatedAtAsc(student1.getId(), competence.getId());
        assertThat(persistedEvidences).hasSize(1);
        assertThat(persistedEvidences.get(0).getIdempotencyKey()).isEqualTo(sharedKey);
    }

    @Test
    @DisplayName("Concorrência Distribuída: Duas requisições simultâneas com chaves distintas para o mesmo aluno serializam sob SELECT FOR UPDATE")
    void shouldHandleConcurrentRequestsWithDifferentKeysForSameCompetence() throws Exception {
        int threadCount = 2;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CyclicBarrier barrier = new CyclicBarrier(threadCount);

        List<MasteryScoreDto> results = Collections.synchronizedList(new ArrayList<>());
        List<Throwable> errors = Collections.synchronizedList(new ArrayList<>());

        for (int i = 0; i < threadCount; i++) {
            final String distinctKey = "distinct-key-" + i + "-" + System.nanoTime();
            final String contentSig = "hash_content_sig_" + i;
            executor.submit(() -> {
                try {
                    barrier.await(5, TimeUnit.SECONDS);
                    RecordEvidenceRequest request = RecordEvidenceRequest.builder()
                            .studentProfileId(student1.getId())
                            .competenceId(competence.getId())
                            .interactionChannel(InteractionChannel.TEXT_INPUT)
                            .activityType(ActivityType.SYNTAX_RECONSTRUCTION)
                            .score(1.0f)
                            .cognitiveDemand(0.70f)
                            .guessingFactor(0.0f)
                            .contextSource("CONCURRENT_TEST_DISTINCT")
                            .idempotencyKey(distinctKey)
                            .contentSignature(contentSig)
                            .hintsUsed(0)
                            .modelProvided(false)
                            .translationProvided(false)
                            .evaluationConfidence(1.0f)
                            .build();

                    MasteryScoreDto dto = skillsMasteryService.recordEvidence(request);
                    results.add(dto);
                } catch (Throwable t) {
                    errors.add(t);
                }
            });
        }

        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);

        assertThat(errors).isEmpty();
        assertThat(results).hasSize(2);

        // Ambas as evidências foram salvas
        List<StudentSkillEvidence> evidences = evidenceRepository
                .findByStudentProfileIdAndCompetenceIdAndValidTrueOrderByCreatedAtAsc(student1.getId(), competence.getId());
        assertThat(evidences).hasSize(2);

        // Registro de domínio consolidou as duas tentativas
        var recordOpt = masteryRecordRepository.findByStudentProfileIdAndCompetenceId(student1.getId(), competence.getId());
        assertThat(recordOpt).isPresent();
        assertThat(recordOpt.get().getTotalAttempts()).isEqualTo(2);
    }

    @Test
    @DisplayName("Concorrência Distribuída: Requisições simultâneas para estudantes diferentes executam sem bloqueio mútuo")
    void shouldHandleConcurrentRequestsForDifferentStudentsIndependently() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CyclicBarrier barrier = new CyclicBarrier(2);

        List<MasteryScoreDto> results = Collections.synchronizedList(new ArrayList<>());
        List<Throwable> errors = Collections.synchronizedList(new ArrayList<>());

        Callable<Void> taskStudent1 = () -> {
            try {
                barrier.await(5, TimeUnit.SECONDS);
                RecordEvidenceRequest req = RecordEvidenceRequest.builder()
                        .studentProfileId(student1.getId())
                        .competenceId(competence.getId())
                        .interactionChannel(InteractionChannel.TEXT_INPUT)
                        .activityType(ActivityType.OPEN_WRITING)
                        .score(1.0f)
                        .cognitiveDemand(0.9f)
                        .contextSource("STUDENT1_TEST")
                        .idempotencyKey("stud1_key_" + System.nanoTime())
                        .contentSignature("stud1_hash")
                        .build();
                results.add(skillsMasteryService.recordEvidence(req));
            } catch (Throwable t) {
                errors.add(t);
            }
            return null;
        };

        Callable<Void> taskStudent2 = () -> {
            try {
                barrier.await(5, TimeUnit.SECONDS);
                RecordEvidenceRequest req = RecordEvidenceRequest.builder()
                        .studentProfileId(student2.getId())
                        .competenceId(competence.getId())
                        .interactionChannel(InteractionChannel.TEXT_INPUT)
                        .activityType(ActivityType.OPEN_WRITING)
                        .score(1.0f)
                        .cognitiveDemand(0.9f)
                        .contextSource("STUDENT2_TEST")
                        .idempotencyKey("stud2_key_" + System.nanoTime())
                        .contentSignature("stud2_hash")
                        .build();
                results.add(skillsMasteryService.recordEvidence(req));
            } catch (Throwable t) {
                errors.add(t);
            }
            return null;
        };

        List<Future<Void>> futures = executor.invokeAll(List.of(taskStudent1, taskStudent2));
        for (Future<Void> f : futures) {
            f.get(10, TimeUnit.SECONDS);
        }
        executor.shutdown();

        assertThat(errors).isEmpty();
        assertThat(results).hasSize(2);

        // Cada estudante possui sua respectiva evidência e registro de domínio
        assertThat(evidenceRepository.findByStudentProfileId(student1.getId())).hasSize(1);
        assertThat(evidenceRepository.findByStudentProfileId(student2.getId())).hasSize(1);
    }

    @Test
    @DisplayName("Concorrência / Consistência Estrita: A projeção final consolidada em StudentMasteryRecord reflete exatamente todas as evidências válidas salvas concorrentemente")
    void shouldEnsureStrictConsistencyBetweenPersistedEvidencesAndMasteryProjection() throws Exception {
        int threadCount = 4;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CyclicBarrier barrier = new CyclicBarrier(threadCount);

        List<Throwable> errors = Collections.synchronizedList(new ArrayList<>());

        for (int i = 0; i < threadCount; i++) {
            final int index = i;
            executor.submit(() -> {
                try {
                    barrier.await(5, TimeUnit.SECONDS);
                    RecordEvidenceRequest req = RecordEvidenceRequest.builder()
                            .studentProfileId(student1.getId())
                            .competenceId(competence.getId())
                            .interactionChannel(InteractionChannel.TEXT_INPUT)
                            .activityType(ActivityType.SYNTAX_RECONSTRUCTION)
                            .score(1.0f)
                            .cognitiveDemand(0.70f)
                            .contextSource("CONCURRENT_CONSISTENCY")
                            .idempotencyKey("consistency-key-" + index + "-" + System.nanoTime())
                            .contentSignature("sig_consistency_" + index)
                            .hintsUsed(0)
                            .modelProvided(false)
                            .translationProvided(false)
                            .build();

                    skillsMasteryService.recordEvidence(req);
                } catch (Throwable t) {
                    errors.add(t);
                }
            });
        }

        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);

        assertThat(errors).isEmpty();

        // 1. Total de evidências no banco deve ser exatamente igual ao número de threads
        List<StudentSkillEvidence> persisted = evidenceRepository
                .findByStudentProfileIdAndCompetenceIdAndValidTrueOrderByCreatedAtAsc(student1.getId(), competence.getId());
        assertThat(persisted).hasSize(threadCount);

        // 2. Registro materializado de domínio deve coincidir estritamente com os dados persistidos
        var recordOpt = masteryRecordRepository.findByStudentProfileIdAndCompetenceId(student1.getId(), competence.getId());
        assertThat(recordOpt).isPresent();
        StudentMasteryRecord record = recordOpt.get();

        assertThat(record.getTotalAttempts()).isEqualTo(threadCount);
        assertThat(record.getSuccessfulAttempts()).isEqualTo(threadCount);
        assertThat(record.getConsecutiveSuccesses()).isEqualTo(threadCount);
        assertThat(record.getMasteryScore()).isNotNull().isGreaterThan(0.0f);
    }
}
