package com.englishplatform.curriculum.repository;

import com.englishplatform.curriculum.domain.Lesson;
import com.englishplatform.student.domain.CefrLevel;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LessonRepository extends JpaRepository<Lesson, UUID> {
    List<Lesson> findByModuleIdAndPublishedTrueOrderBySortOrderAsc(UUID moduleId);

    @EntityGraph(attributePaths = {"steps", "module", "module.course"})
    Optional<Lesson> findWithDetailsById(UUID id);

    @Query("SELECT l FROM Lesson l WHERE l.published = true AND l.module.course.targetCefrLevel = :cefrLevel AND l.module.course.published = true ORDER BY l.module.course.sortOrder ASC, l.module.sortOrder ASC, l.sortOrder ASC")
    List<Lesson> findPublishedLessonsByCefrLevel(@Param("cefrLevel") CefrLevel cefrLevel);

    @Query("SELECT l FROM Lesson l WHERE l.published = true AND l.module.course.published = true ORDER BY l.module.course.sortOrder ASC, l.module.sortOrder ASC, l.sortOrder ASC")
    List<Lesson> findAllPublishedLessons();
}

