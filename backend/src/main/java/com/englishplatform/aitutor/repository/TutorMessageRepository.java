package com.englishplatform.aitutor.repository;

import com.englishplatform.aitutor.domain.TutorMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TutorMessageRepository extends JpaRepository<TutorMessage, UUID> {
    List<TutorMessage> findByTutorSessionIdOrderByCreatedAtAsc(UUID sessionId);
}

