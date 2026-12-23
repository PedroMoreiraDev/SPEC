package com.englishplatform.aitutor.repository;

import com.englishplatform.aitutor.domain.TutorSession;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TutorSessionRepository extends JpaRepository<TutorSession, UUID> {
    List<TutorSession> findByStudentProfileIdOrderByStartedAtDesc(UUID profileId, Pageable pageable);

    @EntityGraph(attributePaths = {"messages", "studentProfile", "studentProfile.user"})
    Optional<TutorSession> findWithMessagesById(UUID id);
}

