package com.englishplatform.intelligence.repository;

import com.englishplatform.intelligence.domain.StudentFossilizedPattern;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudentFossilizedPatternRepository extends JpaRepository<StudentFossilizedPattern, UUID> {
    Optional<StudentFossilizedPattern> findByStudentProfileIdAndSubCategory(UUID studentProfileId, String subCategory);
    List<StudentFossilizedPattern> findByStudentProfileIdAndFossilizedTrueAndResolvedFalse(UUID studentProfileId);
    List<StudentFossilizedPattern> findByStudentProfileIdOrderByLastDetectedAtDesc(UUID studentProfileId);
}
