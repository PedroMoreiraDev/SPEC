package com.englishplatform.intelligence.repository;

import com.englishplatform.intelligence.domain.AdventureVocabularyEncounter;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AdventureVocabularyEncounterRepository extends JpaRepository<AdventureVocabularyEncounter, UUID> {

    List<AdventureVocabularyEncounter> findBySessionId(UUID sessionId);

    @Query("SELECT e FROM AdventureVocabularyEncounter e WHERE e.studentProfile.id = :studentProfileId AND LOWER(e.wordOrChunk) = LOWER(:wordOrChunk)")
    Optional<AdventureVocabularyEncounter> findByStudentProfileIdAndWordOrChunk(
            @Param("studentProfileId") UUID studentProfileId,
            @Param("wordOrChunk") String wordOrChunk
    );

    List<AdventureVocabularyEncounter> findByStudentProfileIdAndSentToSrsFalse(UUID studentProfileId);
}
