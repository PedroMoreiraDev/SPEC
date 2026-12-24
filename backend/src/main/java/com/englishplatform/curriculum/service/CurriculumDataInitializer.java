package com.englishplatform.curriculum.service;

import com.englishplatform.curriculum.domain.Course;
import com.englishplatform.curriculum.domain.Lesson;
import com.englishplatform.curriculum.domain.LessonStep;
import com.englishplatform.curriculum.domain.Module;
import com.englishplatform.curriculum.domain.StepType;
import com.englishplatform.curriculum.repository.CourseRepository;
import com.englishplatform.curriculum.service.content.A1CurriculumContent;
import com.englishplatform.curriculum.service.content.A2CurriculumContent;
import com.englishplatform.curriculum.service.content.B1CurriculumContent;
import com.englishplatform.curriculum.service.content.B2CurriculumContent;
import com.englishplatform.curriculum.service.content.CurriculumStepBuilder.CourseSeed;
import com.englishplatform.curriculum.service.content.CurriculumStepBuilder.LessonSeed;
import com.englishplatform.curriculum.service.content.CurriculumStepBuilder.ModuleSeed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class CurriculumDataInitializer implements CommandLineRunner {

    private final CourseRepository courseRepository;
    private final JdbcTemplate jdbcTemplate;

    @Override
    @Transactional
    public void run(String... args) {
        if (isH2Database()) {
            dropStaleStepTypeCheckConstraints();
        }
        syncOfficialCurriculum();
    }

    private boolean isH2Database() {
        try {
            String product = jdbcTemplate.execute((java.sql.Connection conn) ->
                    conn.getMetaData().getDatabaseProductName());
            return product != null && product.toUpperCase().contains("H2");
        } catch (Exception ex) {
            return false;
        }
    }

    private void dropStaleStepTypeCheckConstraints() {
        dropStaleCheckConstraintsForTable("LESSON_STEPS");
        dropStaleCheckConstraintsForTable("ADVENTURE_STORIES");
        normalizeAdventureSessionJsonColumnsIfH2();
    }

    private void normalizeAdventureSessionJsonColumnsIfH2() {
        List<String> jsonCols = List.of(
                "CLUES_COLLECTED",
                "CHARACTERS_MET",
                "JOURNAL_ENTRIES",
                "DECISION_HISTORY",
                "FREE_INPUT_DIALOGUE_LOG",
                "VOCABULARY_DISCOVERED"
        );
        for (String col : jsonCols) {
            try {
                List<String> types = jdbcTemplate.queryForList(
                        "SELECT DATA_TYPE FROM INFORMATION_SCHEMA.COLUMNS " +
                        "WHERE UPPER(TABLE_NAME) = 'STUDENT_ADVENTURE_SESSIONS' AND UPPER(COLUMN_NAME) = ?",
                        String.class,
                        col
                );
                if (!types.isEmpty() && types.get(0) != null && types.get(0).toUpperCase().contains("JSON")) {
                    jdbcTemplate.execute(
                            "ALTER TABLE student_adventure_sessions ALTER COLUMN " + col.toLowerCase() + " CLOB"
                    );
                    log.info("Coluna JSON convertida para CLOB em student_adventure_sessions: {}", col.toLowerCase());
                }
            } catch (Exception ex) {
                log.debug("Ignorando normalização de coluna {} em student_adventure_sessions: {}", col, ex.getMessage());
            }
        }
    }

    private void dropStaleCheckConstraintsForTable(String tableName) {
        try {
            List<String> constraintNames = jdbcTemplate.queryForList(
                    "SELECT CONSTRAINT_NAME FROM INFORMATION_SCHEMA.TABLE_CONSTRAINTS " +
                    "WHERE UPPER(TABLE_NAME) = ? AND UPPER(CONSTRAINT_TYPE) = 'CHECK'",
                    String.class,
                    tableName.toUpperCase()
            );
            for (String name : constraintNames) {
                if (name != null && name.matches("[A-Za-z0-9_]+")) {
                    jdbcTemplate.execute("ALTER TABLE " + tableName.toLowerCase() + " DROP CONSTRAINT IF EXISTS " + name);
                    log.info("Constraint CHECK legado removido de {}: {}", tableName.toLowerCase(), name);
                }
            }
        } catch (Exception ex) {
            log.debug("Ignorando limpeza de constraint CHECK em {}: {}", tableName, ex.getMessage());
        }
    }

    /**
     * Idempotently synchronizes the complete A1 -> B2 curriculum (4 courses, 20 lessons x 8 cycles).
     * Existing courses and lessons preserve their UUIDs so student completion foreign keys remain intact.
     */
    private void syncOfficialCurriculum() {
        List<CourseSeed> officialSeeds = List.of(
                A1CurriculumContent.buildCourse(),
                A2CurriculumContent.buildCourse(),
                B1CurriculumContent.buildCourse(),
                B2CurriculumContent.buildCourse()
        );

        List<Course> existingCourses = courseRepository.findAll();
        int createdCourses = 0;
        int createdLessons = 0;
        int upgradedLessons = 0;

        for (CourseSeed courseSeed : officialSeeds) {
            Optional<Course> existingOpt = existingCourses.stream()
                    .filter(c -> c.getTargetCefrLevel() == courseSeed.cefrLevel())
                    .findFirst();

            Course course;
            if (existingOpt.isPresent()) {
                course = existingOpt.get();
                course.setTitle(courseSeed.title());
                course.setDescription(courseSeed.description());
                course.setSortOrder(courseSeed.sortOrder());
                course.setPublished(true);
            } else {
                course = Course.builder()
                        .title(courseSeed.title())
                        .description(courseSeed.description())
                        .targetCefrLevel(courseSeed.cefrLevel())
                        .sortOrder(courseSeed.sortOrder())
                        .published(true)
                        .build();
                createdCourses++;
            }

            for (ModuleSeed moduleSeed : courseSeed.modules()) {
                Module module = course.getModules().stream()
                        .filter(m -> m.getTitle() != null && m.getTitle().equalsIgnoreCase(moduleSeed.title()))
                        .findFirst()
                        .orElseGet(() -> {
                            Module created = Module.builder()
                                    .course(course)
                                    .title(moduleSeed.title())
                                    .description(moduleSeed.description())
                                    .sortOrder(moduleSeed.sortOrder())
                                    .build();
                            course.getModules().add(created);
                            return created;
                        });
                module.setDescription(moduleSeed.description());
                module.setSortOrder(moduleSeed.sortOrder());

                for (LessonSeed lessonSeed : moduleSeed.lessons()) {
                    Optional<Lesson> existingLessonOpt = course.getModules().stream()
                            .flatMap(m -> m.getLessons().stream())
                            .filter(l -> l.getTitle() != null && l.getTitle().equalsIgnoreCase(lessonSeed.title()))
                            .findFirst();

                    if (existingLessonOpt.isPresent()) {
                        Lesson existingLesson = existingLessonOpt.get();
                        existingLesson.setSortOrder(lessonSeed.sortOrder());
                        existingLesson.setPublished(true);

                        boolean needsStepUpgrade = existingLesson.getSteps().size() < 8
                                || existingLesson.getSteps().stream().noneMatch(s -> s.getStepType() == StepType.ROLEPLAY);
                        if (needsStepUpgrade) {
                            List<LessonStep> richSteps = lessonSeed.stepsBuilder().apply(existingLesson);
                            existingLesson.getSteps().clear();
                            existingLesson.getSteps().addAll(richSteps);
                            upgradedLessons++;
                        }
                    } else {
                        Lesson newLesson = Lesson.builder()
                                .module(module)
                                .title(lessonSeed.title())
                                .contextScenario(lessonSeed.contextScenario())
                                .estimatedDurationMin(lessonSeed.estimatedDurationMin())
                                .sortOrder(lessonSeed.sortOrder())
                                .published(true)
                                .build();
                        newLesson.getSteps().addAll(lessonSeed.stepsBuilder().apply(newLesson));
                        module.getLessons().add(newLesson);
                        createdLessons++;
                    }
                }
            }

            courseRepository.save(course);
        }

        if (createdCourses > 0 || createdLessons > 0 || upgradedLessons > 0) {
            log.info(
                    "Currículo pedagógico sincronizado (A1 -> B2): {} novos cursos, {} novas lições e {} lições atualizadas para 8 ciclos.",
                    createdCourses, createdLessons, upgradedLessons
            );
        } else {
            log.info("Currículo pedagógico oficial A1 -> B2 (4 cursos, 20 lições × 8 ciclos) já sincronizado.");
        }
    }
}
