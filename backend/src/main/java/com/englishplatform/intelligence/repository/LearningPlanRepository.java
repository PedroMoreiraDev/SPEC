package com.englishplatform.intelligence.repository;

import com.englishplatform.intelligence.domain.LearningPlan;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LearningPlanRepository extends JpaRepository<LearningPlan, UUID> {
    Optional<LearningPlan> findByStudentProfileIdAndPlanDate(UUID studentProfileId, LocalDate planDate);

    @EntityGraph(attributePaths = {"activities"})
    Optional<LearningPlan> findWithActivitiesByStudentProfileIdAndPlanDate(UUID studentProfileId, LocalDate planDate);

    @EntityGraph(attributePaths = {"activities"})
    Optional<LearningPlan> findWithActivitiesById(UUID id);
}
