package com.englishplatform.intelligence.service;

import com.englishplatform.curriculum.domain.Course;
import com.englishplatform.curriculum.domain.Lesson;
import com.englishplatform.curriculum.domain.Module;
import com.englishplatform.curriculum.repository.CourseRepository;
import com.englishplatform.curriculum.repository.LessonRepository;
import com.englishplatform.intelligence.domain.ActivityType;
import com.englishplatform.intelligence.domain.LearningPlan;
import com.englishplatform.intelligence.domain.PlannedActivity;
import com.englishplatform.intelligence.domain.StudentFossilizedPattern;
import com.englishplatform.intelligence.dto.LearningPlanDto;
import com.englishplatform.intelligence.dto.PlannedActivityDto;
import com.englishplatform.intelligence.repository.LearningPlanRepository;
import com.englishplatform.intelligence.repository.PlannedActivityRepository;
import com.englishplatform.intelligence.repository.StudentFossilizedPatternRepository;
import com.englishplatform.srs.repository.SrsCardRepository;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.repository.StudentProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LearningPlanGeneratorService {

    private final LearningPlanRepository learningPlanRepository;
    private final PlannedActivityRepository plannedActivityRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final SrsCardRepository srsCardRepository;
    private final StudentFossilizedPatternRepository studentFossilizedPatternRepository;
    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;

    /**
     * Recupera o plano de estudos do dia para o estudante ou gera um novo de forma idempotente e protegida.
     * Preserva planos já existentes sem reconstrução automática.
     */
    public LearningPlanDto getOrCreateTodayPlan(UUID studentProfileId, ZoneId optionalZoneOverride) {
        StudentProfile profile = studentProfileRepository.findById(studentProfileId)
                .orElseThrow(() -> new NoSuchElementException("Perfil de estudante não encontrado: " + studentProfileId));

        ZoneId zoneId = (optionalZoneOverride != null) 
                ? optionalZoneOverride 
                : profile.getLearningPreferences().resolveZoneId();

        LocalDate today = LocalDate.now(zoneId);

        // 1. Leitura inicial sem lock (fast-path idempotente)
        Optional<LearningPlan> existingPlan = learningPlanRepository
                .findWithActivitiesByStudentProfileIdAndPlanDate(studentProfileId, today);

        if (existingPlan.isPresent()) {
            return toDto(existingPlan.get());
        }

        // 2. Geração transacional com concorrência protegida
        try {
            return toDto(generatePlanTransactional(profile, today));
        } catch (DataIntegrityViolationException e) {
            log.info("Colisão concorrente na criação do plano diário para perfil {} na data {}. Recuperando plano existente.",
                    studentProfileId, today);
            return learningPlanRepository.findWithActivitiesByStudentProfileIdAndPlanDate(studentProfileId, today)
                    .map(this::toDto)
                    .orElseThrow(() -> new IllegalStateException("Falha ao recuperar plano após colisão de chave única", e));
        }
    }

    /**
     * Executa a geração atômica com lock pessimista no perfil do estudante para evitar duplicatas em cluster.
     */
    @Transactional
    public LearningPlan generatePlanTransactional(StudentProfile profile, LocalDate planDate) {
        UUID studentProfileId = profile.getId();
        studentProfileRepository.acquireStudentLock(studentProfileId);

        // Double-check após aquisição do lock
        Optional<LearningPlan> existing = learningPlanRepository
                .findWithActivitiesByStudentProfileIdAndPlanDate(studentProfileId, planDate);
        if (existing.isPresent()) {
            return existing.get();
        }

        List<PlannedActivity> activities = new ArrayList<>();
        int priorityOrder = 1;
        String focusObjective = null;

        // PRIORIDADE 1: SRS_REVIEW (Vocabulário vencido no FSRS)
        long dueCards = srsCardRepository.countDueCards(studentProfileId, Instant.now());
        if (dueCards > 0) {
            int estMinutes = Math.min(15, Math.max(5, (int) Math.ceil((dueCards * 30.0) / 60.0)));
            activities.add(PlannedActivity.builder()
                    .activityType(ActivityType.SRS_REVIEW)
                    .title("Revisão Espaçada FSRS (" + dueCards + " cartões pendentes)")
                    .referenceId("FSRS_DUE")
                    .estimatedMinutes(estMinutes)
                    .priorityOrder(priorityOrder++)
                    .build());
            focusObjective = "Revisar vocabulário vencido no FSRS";
        }

        // PRIORIDADE 2: MISTAKE_DRILL (Desbloqueio de Erro Fóssil Ativo)
        List<StudentFossilizedPattern> fossils = studentFossilizedPatternRepository
                .findByStudentProfileIdAndFossilizedTrueAndResolvedFalse(studentProfileId);

        if (!fossils.isEmpty()) {
            // Seleciona o padrão mais crítico por taxa de erro e recorrência
            StudentFossilizedPattern topFossil = fossils.stream()
                    .max(Comparator.comparingDouble(StudentFossilizedPattern::getErrorRate)
                            .thenComparing(StudentFossilizedPattern::getLastDetectedAt))
                    .orElse(fossils.get(0));

            activities.add(PlannedActivity.builder()
                    .activityType(ActivityType.MISTAKE_DRILL)
                    .title("Treino de Recuperação: " + topFossil.getSubCategory())
                    .referenceId(topFossil.getId().toString())
                    .estimatedMinutes(10)
                    .priorityOrder(priorityOrder++)
                    .build());

            focusObjective = (focusObjective == null)
                    ? "Superar padrão fóssil em " + topFossil.getSubCategory()
                    : focusObjective + " e superar erro fóssil";
        }

        // PRIORIDADE 3: LESSON (Próxima lição curricular canônica)
        List<String> completedLessonIds = plannedActivityRepository
                .findCompletedReferenceIdsByStudentAndType(studentProfileId, ActivityType.LESSON);

        List<Lesson> candidates = lessonRepository
                .findPublishedLessonsByCefrLevel(profile.getCurrentCefrLevel());

        if (candidates.isEmpty()) {
            candidates = lessonRepository.findAllPublishedLessons();
        }

        Lesson nextLesson = candidates.stream()
                .filter(l -> !completedLessonIds.contains(l.getId().toString()))
                .findFirst()
                .orElse(null);

        if (nextLesson != null) {
            int lessonMinutes = Math.max(5, nextLesson.getEstimatedDurationMin());
            activities.add(PlannedActivity.builder()
                    .activityType(ActivityType.LESSON)
                    .title("Lição Curricular: " + nextLesson.getTitle())
                    .referenceId(nextLesson.getId().toString())
                    .estimatedMinutes(lessonMinutes)
                    .priorityOrder(priorityOrder++)
                    .build());

            focusObjective = (focusObjective == null)
                    ? "Avançar na lição: " + nextLesson.getTitle()
                    : focusObjective + " e avançar no currículo";
        }

        // PRIORIDADE 4: SPEAKING_SIMULATION (Prática comunicativa autônoma condicional)
        int currentTotalMinutes = activities.stream().mapToInt(PlannedActivity::getEstimatedMinutes).sum();
        int dailyGoal = profile.getDailyGoalMinutes();

        if (currentTotalMinutes < dailyGoal && (nextLesson != null || !activities.isEmpty())) {
            int remainingMinutes = Math.min(15, Math.max(5, dailyGoal - currentTotalMinutes));
            activities.add(PlannedActivity.builder()
                    .activityType(ActivityType.SPEAKING_SIMULATION)
                    .title("Imersão de Conversação com Professor IA")
                    .referenceId("ORAL_SIMULATION")
                    .estimatedMinutes(remainingMinutes)
                    .priorityOrder(priorityOrder++)
                    .build());
        }

        if (focusObjective == null) {
            focusObjective = activities.isEmpty() 
                    ? "Nenhuma atividade pendente para hoje. Bom descanso!"
                    : "Prática personalizada diária";
        }

        int totalEstimated = activities.stream().mapToInt(PlannedActivity::getEstimatedMinutes).sum();

        LearningPlan plan = LearningPlan.builder()
                .studentProfile(profile)
                .planDate(planDate)
                .focusObjective(focusObjective)
                .estimatedTotalMinutes(totalEstimated)
                .completed(false)
                .build();

        for (PlannedActivity act : activities) {
            act.setLearningPlan(plan);
        }
        plan.setActivities(activities);

        return learningPlanRepository.save(plan);
    }

    /**
     * Registra a conclusão de uma atividade de forma estritamente idempotente.
     * Se já concluída, não incrementa minutos nem altera timestamp.
     */
    @Transactional
    public PlannedActivityDto completeActivity(UUID studentProfileId, UUID activityId, Integer actualMinutesStudied) {
        studentProfileRepository.acquireStudentLock(studentProfileId);

        PlannedActivity activity = plannedActivityRepository.findById(activityId)
                .orElseThrow(() -> new NoSuchElementException("Atividade planejada não encontrada: " + activityId));

        LearningPlan plan = activity.getLearningPlan();
        if (!plan.getStudentProfile().getId().equals(studentProfileId)) {
            throw new IllegalArgumentException("A atividade não pertence ao estudante autenticado.");
        }

        // IDEMPOTÊNCIA: Se já foi concluída anteriormente, retorna o estado existente sem duplicar minutos
        if (activity.isCompleted()) {
            log.info("Atividade {} já concluída anteriormente em {}. Ignorando duplicação.",
                    activityId, activity.getCompletedAt());
            return toActivityDto(activity);
        }

        // Primeira conclusão
        activity.setCompleted(true);
        activity.setCompletedAt(Instant.now());

        int minutesToAdd = (actualMinutesStudied != null && actualMinutesStudied > 0)
                ? actualMinutesStudied
                : activity.getEstimatedMinutes();

        activity.setActualMinutesStudied(minutesToAdd);

        StudentProfile profile = plan.getStudentProfile();
        profile.recordStudyTime(minutesToAdd);
        studentProfileRepository.save(profile);

        // Verifica se todas as atividades do plano foram finalizadas
        boolean allCompleted = plan.getActivities().stream().allMatch(PlannedActivity::isCompleted);
        if (allCompleted) {
            plan.setCompleted(true);
            learningPlanRepository.save(plan);
        }

        plannedActivityRepository.save(activity);
        return toActivityDto(activity);
    }

    public LearningPlanDto toDto(LearningPlan plan) {
        List<PlannedActivityDto> activityDtos = plan.getActivities().stream()
                .map(this::toActivityDto)
                .collect(Collectors.toList());

        return LearningPlanDto.builder()
                .id(plan.getId())
                .studentProfileId(plan.getStudentProfile().getId())
                .planDate(plan.getPlanDate())
                .focusObjective(plan.getFocusObjective())
                .estimatedTotalMinutes(plan.getEstimatedTotalMinutes())
                .completed(plan.isCompleted())
                .activities(activityDtos)
                .build();
    }

    public PlannedActivityDto toActivityDto(PlannedActivity activity) {
        return PlannedActivityDto.builder()
                .id(activity.getId())
                .activityType(activity.getActivityType())
                .referenceId(activity.getReferenceId())
                .title(activity.getTitle())
                .estimatedMinutes(activity.getEstimatedMinutes())
                .actualMinutesStudied(activity.getActualMinutesStudied())
                .priorityOrder(activity.getPriorityOrder())
                .completed(activity.isCompleted())
                .completedAt(activity.getCompletedAt())
                .build();
    }
}
