package com.englishplatform.intelligence.service;

import com.englishplatform.auth.domain.User;
import com.englishplatform.auth.domain.UserRole;
import com.englishplatform.auth.repository.UserRepository;
import com.englishplatform.curriculum.domain.Course;
import com.englishplatform.curriculum.domain.Lesson;
import com.englishplatform.curriculum.domain.Module;
import com.englishplatform.curriculum.repository.CourseRepository;
import com.englishplatform.curriculum.repository.LessonRepository;
import com.englishplatform.curriculum.repository.ModuleRepository;
import com.englishplatform.intelligence.domain.ActivityType;
import com.englishplatform.intelligence.domain.ErrorCategory;
import com.englishplatform.intelligence.domain.LearningPlan;
import com.englishplatform.intelligence.domain.PlannedActivity;
import com.englishplatform.intelligence.domain.StudentFossilizedPattern;
import com.englishplatform.intelligence.dto.LearningPlanDto;
import com.englishplatform.intelligence.dto.PlannedActivityDto;
import com.englishplatform.intelligence.repository.LearningPlanRepository;
import com.englishplatform.intelligence.repository.PlannedActivityRepository;
import com.englishplatform.intelligence.repository.StudentFossilizedPatternRepository;
import com.englishplatform.srs.domain.SrsCard;
import com.englishplatform.srs.domain.SrsState;
import com.englishplatform.srs.repository.SrsCardRepository;
import com.englishplatform.student.domain.CefrLevel;
import com.englishplatform.student.domain.LearningPreferences;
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
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class LearningPlanGeneratorServiceTest {

    @Autowired
    private LearningPlanGeneratorService learningPlanService;

    @Autowired
    private LearningPlanRepository learningPlanRepository;

    @Autowired
    private PlannedActivityRepository plannedActivityRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SrsCardRepository srsCardRepository;

    @Autowired
    private StudentFossilizedPatternRepository fossilizedPatternRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ModuleRepository moduleRepository;

    @Autowired
    private LessonRepository lessonRepository;

    private StudentProfile studentProfile;
    private User user;

    @BeforeEach
    void setUp() {
        user = userRepository.save(User.builder()
                .fullName("Pedro Test")
                .email("pedro.plan." + UUID.randomUUID() + "@test.com")
                .passwordHash("hashed")
                .role(UserRole.ROLE_STUDENT)
                .build());

        studentProfile = studentProfileRepository.save(StudentProfile.builder()
                .user(user)
                .currentCefrLevel(CefrLevel.A1)
                .dailyGoalMinutes(30)
                .todayStudiedMinutes(0)
                .currentStreakDays(0)
                .learningPreferences(LearningPreferences.builder()
                        .timeZone("America/Sao_Paulo")
                        .build())
                .build());
    }

    @Test
    @DisplayName("Deve gerar plano diário com as 4 prioridades pedagógicas na ordem correta")
    void shouldGeneratePlanWithCompletePrioritiesWhenAllAvailable() {
        // 1. Cadastra flashcard vencido
        srsCardRepository.save(SrsCard.builder()
                .studentProfile(studentProfile)
                .expression("break a leg")
                .translationPt("boa sorte")
                .contextSentence("Break a leg tonight!")
                .stability(1.0f)
                .difficulty(5.0f)
                .scheduledDays(1)
                .state(SrsState.REVIEW)
                .nextReviewAt(Instant.now().minus(1, ChronoUnit.HOURS))
                .build());

        // 2. Cadastra padrão fóssil ativo
        fossilizedPatternRepository.save(StudentFossilizedPattern.builder()
                .studentProfile(studentProfile)
                .errorCategory(ErrorCategory.VERB_TENSE)
                .subCategory("THIRD_PERSON_SINGULAR_S")
                .errorRate(0.75f)
                .fossilized(true)
                .resolved(false)
                .consecutiveCorrectUses(0)
                .build());

        // 3. Cadastra curso e lição
        studentProfile.setDailyGoalMinutes(45);
        studentProfileRepository.save(studentProfile);

        Course course = courseRepository.save(Course.builder()
                .title("A1 Foundation English")
                .targetCefrLevel(CefrLevel.A1)
                .sortOrder(1)
                .published(true)
                .build());

        Module module = moduleRepository.save(Module.builder()
                .course(course)
                .title("Greetings & Introductions")
                .sortOrder(1)
                .build());

        Lesson lesson = lessonRepository.save(Lesson.builder()
                .module(module)
                .title("Saying Hello in Context")
                .contextScenario("Arriving at the hotel reception")
                .estimatedDurationMin(15)
                .sortOrder(1)
                .published(true)
                .build());

        // Geração do plano
        LearningPlanDto plan = learningPlanService.getOrCreateTodayPlan(studentProfile.getId(), null);

        assertThat(plan).isNotNull();
        assertThat(plan.getPlanDate()).isEqualTo(LocalDate.now(ZoneId.of("America/Sao_Paulo")));
        assertThat(plan.isCompleted()).isFalse();
        assertThat(plan.getActivities()).hasSize(4);

        // Verificação estrita das prioridades
        assertThat(plan.getActivities().get(0).getActivityType()).isEqualTo(ActivityType.SRS_REVIEW);
        assertThat(plan.getActivities().get(0).getPriorityOrder()).isEqualTo(1);

        assertThat(plan.getActivities().get(1).getActivityType()).isEqualTo(ActivityType.MISTAKE_DRILL);
        assertThat(plan.getActivities().get(1).getPriorityOrder()).isEqualTo(2);

        assertThat(plan.getActivities().get(2).getActivityType()).isEqualTo(ActivityType.LESSON);
        assertThat(plan.getActivities().get(2).getPriorityOrder()).isEqualTo(3);
        assertThat(plan.getActivities().get(2).getReferenceId()).isEqualTo(lesson.getId().toString());

        assertThat(plan.getActivities().get(3).getActivityType()).isEqualTo(ActivityType.SPEAKING_SIMULATION);
        assertThat(plan.getActivities().get(3).getPriorityOrder()).isEqualTo(4);

        assertThat(plan.getEstimatedTotalMinutes()).isGreaterThanOrEqualTo(30);
    }

    @Test
    @DisplayName("Deve retornar o plano existente de forma idempotente em chamadas repetidas no mesmo dia")
    void shouldReturnExistingPlanIdempotentlyWhenCalledMultipleTimesOnSameDay() {
        LearningPlanDto firstCall = learningPlanService.getOrCreateTodayPlan(studentProfile.getId(), null);
        LearningPlanDto secondCall = learningPlanService.getOrCreateTodayPlan(studentProfile.getId(), null);

        assertThat(firstCall.getId()).isEqualTo(secondCall.getId());
        assertThat(firstCall.getPlanDate()).isEqualTo(secondCall.getPlanDate());
        assertThat(firstCall.getActivities()).hasSameSizeAs(secondCall.getActivities());

        long count = learningPlanRepository.findAll().stream()
                .filter(p -> p.getStudentProfile().getId().equals(studentProfile.getId()))
                .count();
        assertThat(count).isEqualTo(1);
    }

    @Test
    @DisplayName("Deve lidar graciosamente com ausência de conteúdo curricular sem quebrar")
    void shouldHandleAbsenceOfCurriculumGracefully() {
        // Marca todas as lições existentes do catálogo como já concluídas pelo aluno em planos anteriores
        LearningPlan previousPlan = learningPlanRepository.save(LearningPlan.builder()
                .studentProfile(studentProfile)
                .planDate(LocalDate.now().minusDays(1))
                .focusObjective("Plano Anterior")
                .build());

        for (Lesson l : lessonRepository.findAll()) {
            plannedActivityRepository.save(PlannedActivity.builder()
                    .learningPlan(previousPlan)
                    .activityType(ActivityType.LESSON)
                    .referenceId(l.getId().toString())
                    .title("Concluída: " + l.getTitle())
                    .completed(true)
                    .build());
        }

        // Aluno apenas com flashcard vencido, sem lições curriculares pendentes
        srsCardRepository.save(SrsCard.builder()
                .studentProfile(studentProfile)
                .expression("piece of cake")
                .translationPt("muito fácil")
                .contextSentence("The test was a piece of cake.")
                .stability(1.0f)
                .difficulty(5.0f)
                .scheduledDays(1)
                .state(SrsState.REVIEW)
                .nextReviewAt(Instant.now().minus(2, ChronoUnit.HOURS))
                .build());

        LearningPlanDto plan = learningPlanService.getOrCreateTodayPlan(studentProfile.getId(), null);

        assertThat(plan).isNotNull();
        assertThat(plan.getActivities()).isNotEmpty();
        boolean hasLesson = plan.getActivities().stream().anyMatch(a -> a.getActivityType() == ActivityType.LESSON);
        assertThat(hasLesson).isFalse();
    }

    @Test
    @DisplayName("Deve lidar com ausência total de atividades sem lançar erro nem inventar mocks vazios")
    void shouldHandleEmptyPlanGracefullyWhenNoActivitiesAvailable() {
        // Marca todas as lições como já concluídas pelo aluno
        LearningPlan previousPlan = learningPlanRepository.save(LearningPlan.builder()
                .studentProfile(studentProfile)
                .planDate(LocalDate.now().minusDays(1))
                .focusObjective("Plano Anterior")
                .build());

        for (Lesson l : lessonRepository.findAll()) {
            plannedActivityRepository.save(PlannedActivity.builder()
                    .learningPlan(previousPlan)
                    .activityType(ActivityType.LESSON)
                    .referenceId(l.getId().toString())
                    .title("Concluída: " + l.getTitle())
                    .completed(true)
                    .build());
        }

        // Estudante sem cartões SRS, sem erros fósseis e sem lições pendentes
        LearningPlanDto plan = learningPlanService.getOrCreateTodayPlan(studentProfile.getId(), null);

        assertThat(plan).isNotNull();
        assertThat(plan.getActivities()).isEmpty();
        assertThat(plan.getEstimatedTotalMinutes()).isEqualTo(0);
        assertThat(plan.getFocusObjective()).contains("Nenhuma atividade pendente");
    }

    @Test
    @DisplayName("Deve concluir atividade de forma idempotente e registrar minutos apenas uma vez")
    void shouldCompleteActivityIdempotentlyAndRecordMinutesOnlyOnce() {
        // Criar plano com uma atividade
        LearningPlan plan = learningPlanRepository.save(LearningPlan.builder()
                .studentProfile(studentProfile)
                .planDate(LocalDate.now())
                .focusObjective("Teste de Conclusão")
                .estimatedTotalMinutes(10)
                .completed(false)
                .build());

        PlannedActivity activity = plannedActivityRepository.save(PlannedActivity.builder()
                .learningPlan(plan)
                .activityType(ActivityType.SRS_REVIEW)
                .title("Revisão de Vocabulário")
                .estimatedMinutes(10)
                .actualMinutesStudied(0)
                .priorityOrder(1)
                .completed(false)
                .build());

        // 1ª Conclusão com 15 minutos reais
        PlannedActivityDto firstCompletion = learningPlanService.completeActivity(
                studentProfile.getId(), activity.getId(), 15);

        assertThat(firstCompletion.isCompleted()).isTrue();
        assertThat(firstCompletion.getActualMinutesStudied()).isEqualTo(15);
        assertThat(firstCompletion.getCompletedAt()).isNotNull();

        StudentProfile updatedProfile = studentProfileRepository.findById(studentProfile.getId()).orElseThrow();
        assertThat(updatedProfile.getTodayStudiedMinutes()).isEqualTo(15);

        Instant firstCompletedAt = firstCompletion.getCompletedAt();

        // 2ª Conclusão (tentativa duplicada / retry com minutos diferentes)
        PlannedActivityDto secondCompletion = learningPlanService.completeActivity(
                studentProfile.getId(), activity.getId(), 25);

        assertThat(secondCompletion.isCompleted()).isTrue();
        assertThat(secondCompletion.getActualMinutesStudied()).isEqualTo(15); // Mantém o original
        assertThat(secondCompletion.getCompletedAt()).isEqualTo(firstCompletedAt); // Timestamp inalterado

        StudentProfile profileAfterRetry = studentProfileRepository.findById(studentProfile.getId()).orElseThrow();
        assertThat(profileAfterRetry.getTodayStudiedMinutes()).isEqualTo(15); // Não somou duas vezes!
    }

    @Test
    @DisplayName("Deve atualizar status do plano para completed quando todas as atividades forem concluídas")
    void shouldUpdatePlanCompletedStatusWhenAllActivitiesAreCompleted() {
        LearningPlan plan = learningPlanRepository.save(LearningPlan.builder()
                .studentProfile(studentProfile)
                .planDate(LocalDate.now())
                .focusObjective("Conclusão Integral")
                .estimatedTotalMinutes(20)
                .completed(false)
                .build());

        PlannedActivity act1 = plannedActivityRepository.save(PlannedActivity.builder()
                .learningPlan(plan)
                .activityType(ActivityType.SRS_REVIEW)
                .title("Atividade 1")
                .estimatedMinutes(10)
                .priorityOrder(1)
                .completed(false)
                .build());

        PlannedActivity act2 = plannedActivityRepository.save(PlannedActivity.builder()
                .learningPlan(plan)
                .activityType(ActivityType.LESSON)
                .title("Atividade 2")
                .estimatedMinutes(10)
                .priorityOrder(2)
                .completed(false)
                .build());

        plan.setActivities(new ArrayList<>(List.of(act1, act2)));
        learningPlanRepository.save(plan);

        // Conclui atividade 1
        learningPlanService.completeActivity(studentProfile.getId(), act1.getId(), 10);
        LearningPlan planMidway = learningPlanRepository.findById(plan.getId()).orElseThrow();
        assertThat(planMidway.isCompleted()).isFalse();

        // Conclui atividade 2
        learningPlanService.completeActivity(studentProfile.getId(), act2.getId(), 10);
        LearningPlan planFinished = learningPlanRepository.findById(plan.getId()).orElseThrow();
        assertThat(planFinished.isCompleted()).isTrue();
    }

    @Test
    @DisplayName("Deve lançar exceção ao tentar concluir atividade de outro estudante")
    void shouldThrowExceptionWhenCompletingActivityOfAnotherStudent() {
        User otherUser = userRepository.save(User.builder()
                .fullName("Other User")
                .email("other." + UUID.randomUUID() + "@test.com")
                .passwordHash("hash")
                .role(UserRole.ROLE_STUDENT)
                .build());

        StudentProfile otherProfile = studentProfileRepository.save(StudentProfile.builder()
                .user(otherUser)
                .currentCefrLevel(CefrLevel.A1)
                .build());

        LearningPlan plan = learningPlanRepository.save(LearningPlan.builder()
                .studentProfile(studentProfile)
                .planDate(LocalDate.now())
                .focusObjective("Plano Aluno A")
                .build());

        PlannedActivity activity = plannedActivityRepository.save(PlannedActivity.builder()
                .learningPlan(plan)
                .activityType(ActivityType.SRS_REVIEW)
                .title("Atividade Aluno A")
                .priorityOrder(1)
                .build());

        assertThatThrownBy(() -> learningPlanService.completeActivity(otherProfile.getId(), activity.getId(), 10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("não pertence");
    }

    @Test
    @DisplayName("Deve calcular a data do plano respeitando rigorosamente o fuso horário do aluno")
    void shouldHandleTimezoneAndDateRolloverCorrectly() {
        // Aluno em fuso horário do Pacífico Ocidental (Kiritimati, UTC+14)
        ZoneId kiritimati = ZoneId.of("Pacific/Kiritimati");
        LocalDate expectedDate = LocalDate.now(kiritimati);

        LearningPlanDto plan = learningPlanService.getOrCreateTodayPlan(studentProfile.getId(), kiritimati);

        assertThat(plan.getPlanDate()).isEqualTo(expectedDate);
    }
}
