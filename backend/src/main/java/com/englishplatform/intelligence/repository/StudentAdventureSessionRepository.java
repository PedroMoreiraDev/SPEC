package com.englishplatform.intelligence.repository;

import com.englishplatform.intelligence.domain.AdventureSessionStatus;
import com.englishplatform.intelligence.domain.StudentAdventureSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudentAdventureSessionRepository extends JpaRepository<StudentAdventureSession, UUID> {

    Optional<StudentAdventureSession> findByStudentProfileIdAndStoryIdAndStatus(
            UUID studentProfileId,
            String storyId,
            AdventureSessionStatus status
    );

    List<StudentAdventureSession> findByStudentProfileIdAndStoryIdOrderByAttemptNumberDesc(
            UUID studentProfileId,
            String storyId
    );

    List<StudentAdventureSession> findByStudentProfileIdOrderByUpdatedAtDesc(UUID studentProfileId);

    List<StudentAdventureSession> findByStudentProfileId(UUID studentProfileId);

    long countByStudentProfileIdAndStoryId(UUID studentProfileId, String storyId);
}
