package com.englishplatform.intelligence.repository;

import com.englishplatform.intelligence.domain.ErrorCategory;
import com.englishplatform.intelligence.domain.StudentMistakeOccurrence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface StudentMistakeOccurrenceRepository extends JpaRepository<StudentMistakeOccurrence, UUID> {
    List<StudentMistakeOccurrence> findByStudentProfileIdAndSubCategoryAndValidTrue(UUID studentProfileId, String subCategory);
    List<StudentMistakeOccurrence> findByStudentProfileIdAndErrorCategoryAndValidTrueOrderByCreatedAtDesc(UUID studentProfileId, ErrorCategory errorCategory);
    List<StudentMistakeOccurrence> findByStudentProfileIdAndValidTrueOrderByCreatedAtDesc(UUID studentProfileId);
    long countByStudentProfileIdAndSubCategoryAndValidTrue(UUID studentProfileId, String subCategory);
    long countByStudentProfileIdAndSubCategoryAndValidTrueAndCreatedAtAfter(UUID studentProfileId, String subCategory, Instant after);
}
