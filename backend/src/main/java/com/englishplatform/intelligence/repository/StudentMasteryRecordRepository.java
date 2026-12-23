package com.englishplatform.intelligence.repository;

import com.englishplatform.intelligence.domain.MasteryStatus;
import com.englishplatform.intelligence.domain.StudentMasteryRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudentMasteryRecordRepository extends JpaRepository<StudentMasteryRecord, UUID> {
    Optional<StudentMasteryRecord> findByStudentProfileIdAndCompetenceId(UUID studentProfileId, String competenceId);
    List<StudentMasteryRecord> findByStudentProfileId(UUID studentProfileId);
    List<StudentMasteryRecord> findByStudentProfileIdAndStatus(UUID studentProfileId, MasteryStatus status);
}
