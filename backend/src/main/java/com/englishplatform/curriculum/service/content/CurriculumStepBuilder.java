package com.englishplatform.curriculum.service.content;

import com.englishplatform.curriculum.domain.Lesson;
import com.englishplatform.curriculum.domain.LessonStep;
import com.englishplatform.curriculum.domain.StepType;
import com.englishplatform.student.domain.CefrLevel;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Shared immutable seed definitions and builder helpers for structured 8-cycle curriculum lessons.
 */
public final class CurriculumStepBuilder {

    private CurriculumStepBuilder() {
    }

    public record LessonSeed(
            String title,
            String contextScenario,
            int estimatedDurationMin,
            int sortOrder,
            Function<Lesson, List<LessonStep>> stepsBuilder
    ) {
    }

    public record ModuleSeed(
            String title,
            String description,
            int sortOrder,
            List<LessonSeed> lessons
    ) {
    }

    public record CourseSeed(
            CefrLevel cefrLevel,
            String title,
            String description,
            int sortOrder,
            List<ModuleSeed> modules
    ) {
    }

    public static LessonStep step(
            Lesson lesson,
            StepType type,
            int order,
            String title,
            String contentText,
            Map<String, Object> payload
    ) {
        return LessonStep.builder()
                .lesson(lesson)
                .stepType(type)
                .stepOrder(order)
                .title(title)
                .contentText(contentText)
                .payload(payload)
                .build();
    }

    public static Map<String, Object> mapOf(Object... keyValues) {
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put((String) keyValues[i], keyValues[i + 1]);
        }
        return map;
    }
}
