package com.englishplatform.intelligence.repository;

import com.englishplatform.intelligence.domain.ActivityType;
import com.englishplatform.intelligence.domain.PlannedActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PlannedActivityRepository extends JpaRepository<PlannedActivity, UUID> {
    List<PlannedActivity> findByLearningPlanIdOrderByPriorityOrderAsc(UUID learningPlanId);

    @Query("SELECT pa.referenceId FROM PlannedActivity pa WHERE pa.learningPlan.studentProfile.id = :studentProfileId AND pa.activityType = :activityType AND pa.completed = true AND pa.referenceId IS NOT NULL")
    List<String> findCompletedReferenceIdsByStudentAndType(@Param("studentProfileId") UUID studentProfileId, @Param("activityType") ActivityType activityType);
}
