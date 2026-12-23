package com.englishplatform.curriculum.repository;

import com.englishplatform.curriculum.domain.StudentLessonCompletion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudentLessonCompletionRepository extends JpaRepository<StudentLessonCompletion, UUID> {

    Optional<StudentLessonCompletion> findByStudentProfileIdAndLessonId(UUID studentProfileId, UUID lessonId);

    List<StudentLessonCompletion> findByStudentProfileId(UUID studentProfileId);
}
