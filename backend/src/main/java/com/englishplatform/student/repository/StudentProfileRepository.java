package com.englishplatform.student.repository;

import com.englishplatform.student.domain.StudentProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface StudentProfileRepository extends JpaRepository<StudentProfile, UUID> {
    Optional<StudentProfile> findByUserId(UUID userId);

    /**
     * Adquire lock pessimista distribuído no nível do estudante (SELECT ... FOR UPDATE).
     * Serializa operações de escrita concorrentes entre múltiplos nós e réplicas.
     */
    @Query(value = "SELECT id FROM student_profiles WHERE id = :id FOR UPDATE", nativeQuery = true)
    Optional<Object> acquireStudentLock(@Param("id") UUID id);
}
