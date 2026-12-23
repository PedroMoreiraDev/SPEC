package com.englishplatform.curriculum.service;

import com.englishplatform.curriculum.domain.Course;
import com.englishplatform.curriculum.domain.Lesson;
import com.englishplatform.curriculum.domain.LessonStep;
import com.englishplatform.curriculum.domain.StepType;
import com.englishplatform.curriculum.domain.StudentLessonCompletion;
import com.englishplatform.curriculum.dto.*;
import com.englishplatform.curriculum.repository.CourseRepository;
import com.englishplatform.curriculum.repository.LessonRepository;
import com.englishplatform.curriculum.repository.StudentLessonCompletionRepository;
import com.englishplatform.intelligence.domain.ActivityType;
import com.englishplatform.intelligence.domain.CurriculumCompetence;
import com.englishplatform.intelligence.domain.InteractionChannel;
import com.englishplatform.intelligence.domain.SkillCategory;
import com.englishplatform.intelligence.dto.LinguisticFeedbackDto;
import com.englishplatform.intelligence.dto.RecordEvidenceRequest;
import com.englishplatform.intelligence.repository.CurriculumCompetenceRepository;
import com.englishplatform.intelligence.service.LinguisticFeedbackService;
import com.englishplatform.intelligence.service.SkillsMasteryService;
import com.englishplatform.student.domain.CefrLevel;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.repository.StudentProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CurriculumService {

    private final CourseRepository courseRepository;
    private final LessonRepository lessonRepository;
    private final StudentLessonCompletionRepository completionRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final SkillsMasteryService skillsMasteryService;
    private final CurriculumCompetenceRepository competenceRepository;
    private final LinguisticFeedbackService linguisticFeedbackService;

    @Transactional(readOnly = true)
    public List<CourseSummaryDto> getAllCourses() {
        return getAllCourses(null);
    }

    @Transactional(readOnly = true)
    public List<CourseSummaryDto> getAllCourses(UUID studentProfileId) {
        List<Course> courses = courseRepository.findByPublishedTrueOrderBySortOrderAsc();
        Map<UUID, StudentLessonCompletion> completionsByLesson = loadCompletionsMap(studentProfileId);

        return courses.stream()
                .map(course -> {
                    List<ModuleSummaryDto> moduleDtos = course.getModules().stream()
                            .map(module -> ModuleSummaryDto.builder()
                                    .id(module.getId())
                                    .courseId(course.getId())
                                    .title(module.getTitle())
                                    .description(module.getDescription())
                                    .sortOrder(module.getSortOrder())
                                    .lessons(module.getLessons().stream()
                                            .filter(Lesson::isPublished)
                                            .map(lesson -> {
                                                StudentLessonCompletion comp = completionsByLesson.get(lesson.getId());
                                                return LessonSummaryDto.builder()
                                                        .id(lesson.getId())
                                                        .moduleId(module.getId())
                                                        .moduleTitle(module.getTitle())
                                                        .courseTitle(course.getTitle())
                                                        .targetCefrLevel(course.getTargetCefrLevel())
                                                        .title(lesson.getTitle())
                                                        .contextScenario(lesson.getContextScenario())
                                                        .estimatedDurationMin(lesson.getEstimatedDurationMin())
                                                        .sortOrder(lesson.getSortOrder())
                                                        .totalSteps(lesson.getSteps().size())
                                                        .completed(comp != null)
                                                        .bestScore(comp != null ? comp.getOverallScore() : null)
                                                        .lastCompletedAt(comp != null ? comp.getLastCompletedAt() : null)
                                                        .build();
                                            })
                                            .collect(Collectors.toList()))
                                    .build())
                            .collect(Collectors.toList());

                    int totalLessons = moduleDtos.stream()
                            .mapToInt(m -> m.getLessons() != null ? m.getLessons().size() : 0)
                            .sum();

                    return CourseSummaryDto.builder()
                            .id(course.getId())
                            .title(course.getTitle())
                            .description(course.getDescription())
                            .targetCefrLevel(course.getTargetCefrLevel())
                            .sortOrder(course.getSortOrder())
                            .totalLessonsCount(totalLessons)
                            .modules(moduleDtos)
                            .build();
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<LessonSummaryDto> getAllLessons() {
        return getAllLessons(null);
    }

    @Transactional(readOnly = true)
    public List<LessonSummaryDto> getAllLessons(UUID studentProfileId) {
        List<Lesson> lessons = lessonRepository.findAll();
        Map<UUID, StudentLessonCompletion> completionsByLesson = loadCompletionsMap(studentProfileId);

        return lessons.stream()
                .filter(Lesson::isPublished)
                .map(lesson -> {
                    StudentLessonCompletion comp = completionsByLesson.get(lesson.getId());
                    return LessonSummaryDto.builder()
                            .id(lesson.getId())
                            .moduleId(lesson.getModule() != null ? lesson.getModule().getId() : null)
                            .moduleTitle(lesson.getModule() != null ? lesson.getModule().getTitle() : null)
                            .courseTitle(lesson.getModule() != null && lesson.getModule().getCourse() != null
                                    ? lesson.getModule().getCourse().getTitle() : null)
                            .targetCefrLevel(lesson.getModule() != null && lesson.getModule().getCourse() != null
                                    ? lesson.getModule().getCourse().getTargetCefrLevel() : null)
                            .title(lesson.getTitle())
                            .contextScenario(lesson.getContextScenario())
                            .estimatedDurationMin(lesson.getEstimatedDurationMin())
                            .sortOrder(lesson.getSortOrder())
                            .totalSteps(lesson.getSteps() != null ? lesson.getSteps().size() : 0)
                            .completed(comp != null)
                            .bestScore(comp != null ? comp.getOverallScore() : null)
                            .lastCompletedAt(comp != null ? comp.getLastCompletedAt() : null)
                            .build();
                })
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public LessonDetailDto getLessonById(UUID lessonId) {
        return getLessonById(lessonId, null);
    }

    @Transactional(readOnly = true)
    public LessonDetailDto getLessonById(UUID lessonId, UUID studentProfileId) {
        Lesson lesson = lessonRepository.findWithDetailsById(lessonId)
                .orElseThrow(() -> new NoSuchElementException("Lição não encontrada com o ID: " + lessonId));

        StudentLessonCompletion comp = studentProfileId != null
                ? completionRepository.findByStudentProfileIdAndLessonId(studentProfileId, lessonId).orElse(null)
                : null;

        CefrLevel cefrLevel = lesson.getModule() != null && lesson.getModule().getCourse() != null
                ? lesson.getModule().getCourse().getTargetCefrLevel()
                : CefrLevel.A2;

        return LessonDetailDto.builder()
                .id(lesson.getId())
                .title(lesson.getTitle())
                .contextScenario(lesson.getContextScenario())
                .estimatedDurationMin(lesson.getEstimatedDurationMin())
                .sortOrder(lesson.getSortOrder())
                .moduleTitle(lesson.getModule() != null ? lesson.getModule().getTitle() : null)
                .courseTitle(lesson.getModule() != null && lesson.getModule().getCourse() != null
                        ? lesson.getModule().getCourse().getTitle() : null)
                .targetCefrLevel(cefrLevel)
                .completed(comp != null)
                .bestScore(comp != null ? comp.getOverallScore() : null)
                .lastCompletedAt(comp != null ? comp.getLastCompletedAt() : null)
                .steps(lesson.getSteps().stream()
                        .sorted(Comparator.comparingInt(s -> s.getStepOrder()))
                        .map(step -> LessonStepDto.builder()
                                .id(step.getId())
                                .stepType(step.getStepType())
                                .stepOrder(step.getStepOrder())
                                .title(step.getTitle())
                                .contentText(step.getContentText())
                                .audioAssetUrl(step.getAudioAssetUrl())
                                .payload(step.getPayload())
                                .build())
                        .collect(Collectors.toList()))
                .build();
    }

    @Transactional
    public LessonCompletionResponseDto completeLesson(
            UUID studentProfileId,
            UUID lessonId,
            CompleteLessonRequest request
    ) {
        StudentProfile profile = studentProfileRepository.findById(studentProfileId)
                .orElseThrow(() -> new NoSuchElementException("Perfil de estudante não encontrado: " + studentProfileId));

        Lesson lesson = lessonRepository.findWithDetailsById(lessonId)
                .orElseThrow(() -> new NoSuchElementException("Lição não encontrada com o ID: " + lessonId));

        int score = Math.max(0, Math.min(100, request.getOverallScore()));
        int duration = request.getDurationMinutes() > 0 ? request.getDurationMinutes() : lesson.getEstimatedDurationMin();
        int chunksSaved = Math.max(0, request.getChunksSaved());

        StudentLessonCompletion completion = completionRepository
                .findByStudentProfileIdAndLessonId(studentProfileId, lessonId)
                .map(existing -> {
                    existing.setOverallScore(Math.max(existing.getOverallScore(), score));
                    existing.setDurationMinutes(duration);
                    existing.setChunksSaved(Math.max(existing.getChunksSaved(), chunksSaved));
                    if (request.getProductionText() != null && !request.getProductionText().isBlank()) {
                        existing.setProductionText(request.getProductionText().trim());
                    }
                    existing.setAttemptsCount(existing.getAttemptsCount() + 1);
                    return existing;
                })
                .orElseGet(() -> StudentLessonCompletion.builder()
                        .studentProfile(profile)
                        .lesson(lesson)
                        .overallScore(score)
                        .durationMinutes(duration)
                        .chunksSaved(chunksSaved)
                        .productionText(request.getProductionText() != null ? request.getProductionText().trim() : null)
                        .attemptsCount(1)
                        .build());

        completion = completionRepository.save(completion);

        // Atualiza meta diária e sequência real de dias estudados
        profile.recordStudyTime(duration);
        studentProfileRepository.save(profile);

        // Registra evidência determinística no Learning Intelligence Engine (LIE)
        boolean lieRecorded = recordLessonLieEvidence(profile.getId(), lesson, score);

        return LessonCompletionResponseDto.builder()
                .lessonId(lesson.getId())
                .lessonTitle(lesson.getTitle())
                .completed(true)
                .overallScore(score)
                .bestScore(completion.getOverallScore())
                .durationMinutes(duration)
                .attemptsCount(completion.getAttemptsCount())
                .todayStudiedMinutes(profile.getTodayStudiedMinutes())
                .currentStreakDays(profile.getCurrentStreakDays())
                .lieEvidenceRecorded(lieRecorded)
                .completedAt(completion.getLastCompletedAt() != null ? completion.getLastCompletedAt() : Instant.now())
                .build();
    }

    @Transactional(readOnly = true)
    public LinguisticFeedbackDto evaluateLessonProduction(UUID lessonId, String studentText) {
        Lesson lesson = lessonRepository.findWithDetailsById(lessonId)
                .orElseThrow(() -> new NoSuchElementException("Lição não encontrada com o ID: " + lessonId));

        CefrLevel targetCefr = lesson.getModule() != null && lesson.getModule().getCourse() != null
                ? lesson.getModule().getCourse().getTargetCefrLevel()
                : CefrLevel.B1;

        LessonStep productionStep = lesson.getSteps().stream()
                .filter(s -> s.getStepType() == StepType.PRODUCTION)
                .findFirst()
                .orElse(null);

        String rubricPrompt = lesson.getTitle() + " — " + lesson.getContextScenario();
        List<String> expectedKeywords = new ArrayList<>();

        if (productionStep != null && productionStep.getPayload() != null) {
            Object rp = productionStep.getPayload().get("rubricPrompt");
            if (rp instanceof String s && !s.isBlank()) {
                rubricPrompt = lesson.getTitle() + ": " + s;
            }
            addKeywordList(expectedKeywords, productionStep.getPayload().get("intentKeywords"));
            addKeywordList(expectedKeywords, productionStep.getPayload().get("accuracyKeywords"));
            addKeywordList(expectedKeywords, productionStep.getPayload().get("pragmaticKeywords"));
        }

        return linguisticFeedbackService.evaluateProduction(
                studentText,
                rubricPrompt,
                targetCefr.name(),
                "LESSON_PRODUCTION",
                expectedKeywords
        );
    }

    private void addKeywordList(List<String> target, Object rawList) {
        if (rawList instanceof List<?> list) {
            for (Object item : list) {
                if (item != null && !item.toString().isBlank()) {
                    target.add(item.toString());
                }
            }
        }
    }

    private boolean recordLessonLieEvidence(UUID studentProfileId, Lesson lesson, int scorePercent) {
        try {
            CefrLevel targetCefr = lesson.getModule() != null && lesson.getModule().getCourse() != null
                    ? lesson.getModule().getCourse().getTargetCefrLevel()
                    : CefrLevel.A2;

            ensureCompetenceExists("listening.comprehension", SkillCategory.LISTENING, targetCefr,
                    "Situational Listening & Connected Speech",
                    "Ability to extract key facts and pragmatic cues from authentic spoken dialogues.");
            ensureCompetenceExists("writing.guided_production", SkillCategory.WRITING, targetCefr,
                    "Contextual Pragmatic Production",
                    "Ability to formulate natural, polite, and accurate responses in structured real-world scenarios.");

            float normalizedScore = Math.max(0.0f, Math.min(1.0f, scorePercent / 100.0f));
            String refId = "lesson:" + lesson.getId();

            skillsMasteryService.recordEvidence(RecordEvidenceRequest.builder()
                    .studentProfileId(studentProfileId)
                    .competenceId("listening.comprehension")
                    .interactionChannel(InteractionChannel.AUDIO_INPUT)
                    .activityType(ActivityType.MULTIPLE_CHOICE)
                    .score(Math.max(0.75f, normalizedScore))
                    .contextSource("LESSON")
                    .sourceReferenceId(refId)
                    .build());

            skillsMasteryService.recordEvidence(RecordEvidenceRequest.builder()
                    .studentProfileId(studentProfileId)
                    .competenceId("writing.guided_production")
                    .interactionChannel(InteractionChannel.TEXT_OUTPUT)
                    .activityType(ActivityType.OPEN_WRITING)
                    .score(normalizedScore)
                    .contextSource("LESSON")
                    .sourceReferenceId(refId)
                    .build());

            return true;
        } catch (Exception ex) {
            log.warn("Não foi possível registrar evidência LIE para a lição {}: {}", lesson.getId(), ex.getMessage());
            return false;
        }
    }

    private void ensureCompetenceExists(
            String competenceId,
            SkillCategory category,
            CefrLevel cefr,
            String title,
            String description
    ) {
        if (!competenceRepository.existsById(competenceId)) {
            competenceRepository.save(CurriculumCompetence.builder()
                    .id(competenceId)
                    .skillCategory(category)
                    .targetCefr(cefr)
                    .title(title)
                    .description(description)
                    .build());
        }
    }

    private Map<UUID, StudentLessonCompletion> loadCompletionsMap(UUID studentProfileId) {
        if (studentProfileId == null) {
            return Collections.emptyMap();
        }
        return completionRepository.findByStudentProfileId(studentProfileId).stream()
                .collect(Collectors.toMap(
                        c -> c.getLesson().getId(),
                        Function.identity(),
                        (a, b) -> a
                ));
    }
}
