package com.englishplatform.intelligence.repository;

import com.englishplatform.intelligence.domain.OpportunityOutcome;
import com.englishplatform.intelligence.domain.StudentLanguageOpportunity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudentLanguageOpportunityRepository extends JpaRepository<StudentLanguageOpportunity, UUID> {
    List<StudentLanguageOpportunity> findByStudentProfileIdAndSubCategoryAndValidTrue(UUID studentProfileId, String subCategory);
    Optional<StudentLanguageOpportunity> findByStudentProfileIdAndIdempotencyKey(UUID studentProfileId, String idempotencyKey);
    long countByStudentProfileIdAndSubCategoryAndValidTrueAndOutcomeIn(UUID studentProfileId, String subCategory, Collection<OpportunityOutcome> outcomes);
}
