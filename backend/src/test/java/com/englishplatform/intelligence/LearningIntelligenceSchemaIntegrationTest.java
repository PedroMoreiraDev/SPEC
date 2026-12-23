package com.englishplatform.intelligence;

import com.englishplatform.auth.domain.User;
import com.englishplatform.auth.repository.UserRepository;
import com.englishplatform.intelligence.domain.*;
import com.englishplatform.intelligence.repository.*;
import com.englishplatform.student.domain.CefrLevel;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.repository.StudentProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class LearningIntelligenceSchemaIntegrationTest {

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

    @Autowired
    private StudentLanguageOpportunityRepository opportunityRepository;

    @Autowired
    private StudentMistakeOccurrenceRepository mistakeOccurrenceRepository;

    @Autowired
    private StudentFossilizedPatternRepository fossilizedPatternRepository;

    @Autowired
    private StudentSkillProfileRepository skillProfileRepository;

    @Autowired
    private LearningPlanRepository learningPlanRepository;

    private StudentProfile studentA;
    private StudentProfile studentB;
    private CurriculumCompetence competence;

    @BeforeEach
    void setUp() {
        User userA = userRepository.save(User.builder()
                .email("student.a@spec.com")
                .passwordHash("hash")
                .fullName("Student Alpha")
                .build());

        studentA = studentProfileRepository.save(StudentProfile.builder()
                .user(userA)
                .currentCefrLevel(CefrLevel.A2)
                .build());

        User userB = userRepository.save(User.builder()
                .email("student.b@spec.com")
                .passwordHash("hash")
                .fullName("Student Beta")
                .build());

        studentB = studentProfileRepository.save(StudentProfile.builder()
                .user(userB)
                .currentCefrLevel(CefrLevel.B1)
                .build());

        competence = competenceRepository.save(CurriculumCompetence.builder()
                .id("grammar.past_simple")
                .skillCategory(SkillCategory.GRAMMAR)
                .targetCefr(CefrLevel.A2)
                .title("Past Simple Affirmative and Negative")
                .description("Regular and irregular verbs in the past simple")
                .sortOrder(1)
                .build());
    }

    @Test
    @DisplayName("Deve persistir evidência individual de aprendizagem e consultar por estudante")
    void shouldPersistAndRetrieveEvidence() {
        StudentSkillEvidence evidence = evidenceRepository.save(StudentSkillEvidence.builder()
                .studentProfile(studentA)
                .competence(competence)
                .interactionChannel(InteractionChannel.AUDIO_OUTPUT)
                .activityType(ActivityType.ORAL_CONVERSATION)
                .score(0.95f)
                .cognitiveDemand(1.0f)
                .guessingFactor(0.0f)
                .contextSource("TUTOR_SESSION")
                .idempotencyKey("idemp-test-001")
                .evaluationConfidence(0.98f)
                .build());

        assertThat(evidence.getId()).isNotNull();

        var list = evidenceRepository.findByStudentProfileIdAndCompetenceIdAndValidTrueOrderByCreatedAtAsc(
                studentA.getId(), competence.getId());
        assertThat(list).hasSize(1);
        assertThat(list.get(0).getScore()).isEqualTo(0.95f);
        assertThat(list.get(0).getActivityType()).isEqualTo(ActivityType.ORAL_CONVERSATION);
    }

    @Test
    @DisplayName("Deve persistir StudentMasteryRecord com locking otimista version=0")
    void shouldPersistMasteryRecordWithOptimisticLocking() {
        StudentMasteryRecord record = masteryRecordRepository.save(StudentMasteryRecord.builder()
                .studentProfile(studentA)
                .competence(competence)
                .masteryScore(0.85f)
                .confidenceScore(0.79f)
                .totalAttempts(8)
                .successfulAttempts(7)
                .consecutiveSuccesses(5)
                .highDemandAttempts(4)
                .status(MasteryStatus.MASTERED)
                .build());

        assertThat(record.getId()).isNotNull();
        assertThat(record.getVersion()).isEqualTo(0L);

        Optional<StudentMasteryRecord> retrieved = masteryRecordRepository.findByStudentProfileIdAndCompetenceId(
                studentA.getId(), competence.getId());
        assertThat(retrieved).isPresent();
        assertThat(retrieved.get().getStatus()).isEqualTo(MasteryStatus.MASTERED);
    }

    @Test
    @DisplayName("Deve registrar oportunidade linguística e ocorrência de desvio vinculada")
    void shouldPersistOpportunityAndMistakeOccurrence() {
        StudentLanguageOpportunity opportunity = opportunityRepository.save(StudentLanguageOpportunity.builder()
                .studentProfile(studentA)
                .competence(competence)
                .subCategory("past_simple_regular_ed")
                .contextSource("TUTOR_SESSION")
                .outcome(OpportunityOutcome.ERROR)
                .build());

        StudentMistakeOccurrence mistake = mistakeOccurrenceRepository.save(StudentMistakeOccurrence.builder()
                .opportunity(opportunity)
                .studentProfile(studentA)
                .errorCategory(ErrorCategory.VERB_TENSE)
                .subCategory("past_simple_regular_ed")
                .originalSegment("I walk yesterday")
                .suggestedSegment("I walked yesterday")
                .contextPhrase("Yesterday I walk in the park")
                .severity(MistakeSeverity.MEDIUM)
                .build());

        assertThat(mistake.getId()).isNotNull();
        assertThat(mistake.getOpportunity().getId()).isEqualTo(opportunity.getId());
        assertThat(mistake.getStudentProfile().getId()).isEqualTo(studentA.getId());
    }

    @Test
    @DisplayName("Deve impedir exclusão individual de oportunidade se houver ocorrência associada (ON DELETE RESTRICT)")
    void shouldPreventOpportunityDeletionWhenMistakeOccurrenceExists() {
        StudentLanguageOpportunity opportunity = opportunityRepository.save(StudentLanguageOpportunity.builder()
                .studentProfile(studentA)
                .competence(competence)
                .subCategory("past_simple_regular_ed")
                .contextSource("TUTOR_SESSION")
                .outcome(OpportunityOutcome.ERROR)
                .build());

        mistakeOccurrenceRepository.save(StudentMistakeOccurrence.builder()
                .opportunity(opportunity)
                .studentProfile(studentA)
                .errorCategory(ErrorCategory.VERB_TENSE)
                .subCategory("past_simple_regular_ed")
                .originalSegment("She goed")
                .suggestedSegment("She went")
                .build());

        // Tentar excluir a oportunidade diretamente deve disparar violação de integridade por RESTRICT
        assertThatThrownBy(() -> {
            opportunityRepository.delete(opportunity);
            opportunityRepository.flush();
        }).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("Deve persistir StudentSkillProfile não avaliado com escores nulos e status UNASSESSED")
    void shouldPersistUnassessedSkillProfile() {
        StudentSkillProfile profile = skillProfileRepository.save(StudentSkillProfile.builder()
                .studentProfile(studentA)
                .status(SkillProfileStatus.UNASSESSED)
                .readingCefr(null)
                .readingScore(null)
                .readingConfidence(0.0f)
                .listeningCefr(null)
                .listeningScore(null)
                .listeningConfidence(0.0f)
                .speakingCefr(null)
                .speakingScore(null)
                .speakingConfidence(0.0f)
                .writingCefr(null)
                .writingScore(null)
                .writingConfidence(0.0f)
                .build());

        assertThat(profile.getId()).isNotNull();
        assertThat(profile.getStatus()).isEqualTo(SkillProfileStatus.UNASSESSED);
        assertThat(profile.getReadingScore()).isNull();
        assertThat(profile.getReadingCefr()).isNull();
    }

    @Test
    @DisplayName("Deve persistir LearningPlan e PlannedActivities associadas")
    void shouldPersistLearningPlanWithActivities() {
        LearningPlan plan = LearningPlan.builder()
                .studentProfile(studentA)
                .planDate(LocalDate.now())
                .focusObjective("Consolidar Past Simple e vocabulário de viagem")
                .estimatedTotalMinutes(35)
                .build();

        PlannedActivity act1 = PlannedActivity.builder()
                .learningPlan(plan)
                .activityType(ActivityType.SRS_REVIEW)
                .title("Revisão de Flashcards de Vocabulário")
                .estimatedMinutes(10)
                .priorityOrder(1)
                .build();

        PlannedActivity act2 = PlannedActivity.builder()
                .learningPlan(plan)
                .activityType(ActivityType.ORAL_CONVERSATION)
                .title("Simulação com Tutor: Hotel Check-in")
                .estimatedMinutes(15)
                .priorityOrder(2)
                .build();

        plan.getActivities().add(act1);
        plan.getActivities().add(act2);

        LearningPlan saved = learningPlanRepository.save(plan);
        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getActivities()).hasSize(2);
    }
}
