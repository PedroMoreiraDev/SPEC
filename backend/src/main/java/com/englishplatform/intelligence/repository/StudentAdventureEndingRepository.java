package com.englishplatform.intelligence.repository;

import com.englishplatform.intelligence.domain.StudentAdventureEnding;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudentAdventureEndingRepository extends JpaRepository<StudentAdventureEnding, UUID> {

    List<StudentAdventureEnding> findByStudentProfileId(UUID studentProfileId);

    List<StudentAdventureEnding> findByStudentProfileIdAndStoryId(UUID studentProfileId, String storyId);

    Optional<StudentAdventureEnding> findByStudentProfileIdAndStoryIdAndEndingNodeId(
            UUID studentProfileId,
            String storyId,
            String endingNodeId
    );
}
