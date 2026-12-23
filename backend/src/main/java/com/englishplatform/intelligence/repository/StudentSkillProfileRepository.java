package com.englishplatform.intelligence.repository;

import com.englishplatform.intelligence.domain.StudentSkillProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudentSkillProfileRepository extends JpaRepository<StudentSkillProfile, UUID> {
    Optional<StudentSkillProfile> findByStudentProfileId(UUID studentProfileId);
}
