package com.englishplatform.srs.repository;

import com.englishplatform.srs.domain.SrsCard;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface SrsCardRepository extends JpaRepository<SrsCard, UUID> {

    @Query("SELECT c FROM SrsCard c WHERE c.studentProfile.id = :profileId AND c.nextReviewAt <= :now ORDER BY c.nextReviewAt ASC")
    List<SrsCard> findDueCards(@Param("profileId") UUID profileId, @Param("now") Instant now, Pageable pageable);

    @Query("SELECT COUNT(c) FROM SrsCard c WHERE c.studentProfile.id = :profileId AND c.nextReviewAt <= :now")
    long countDueCards(@Param("profileId") UUID profileId, @Param("now") Instant now);

    List<SrsCard> findByStudentProfileIdOrderByCreatedAtDesc(UUID profileId, Pageable pageable);

    List<SrsCard> findByStudentProfileId(UUID profileId);

    long countByStudentProfileId(UUID profileId);

    long countByStudentProfileIdAndStabilityGreaterThanEqual(UUID profileId, float stability);

    boolean existsByStudentProfileIdAndExpressionIgnoreCase(UUID profileId, String expression);
}

