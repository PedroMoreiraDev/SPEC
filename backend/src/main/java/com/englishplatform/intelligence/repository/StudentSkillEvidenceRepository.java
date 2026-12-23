package com.englishplatform.intelligence.repository;

import com.englishplatform.intelligence.domain.StudentSkillEvidence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudentSkillEvidenceRepository extends JpaRepository<StudentSkillEvidence, UUID> {
    List<StudentSkillEvidence> findByStudentProfileId(UUID studentProfileId);
    List<StudentSkillEvidence> findByStudentProfileIdAndCompetenceIdAndValidTrueOrderByCreatedAtAsc(UUID studentProfileId, String competenceId);
    Optional<StudentSkillEvidence> findByStudentProfileIdAndIdempotencyKey(UUID studentProfileId, String idempotencyKey);
}
