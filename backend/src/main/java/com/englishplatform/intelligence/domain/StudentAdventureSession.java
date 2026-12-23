package com.englishplatform.intelligence.domain;

import com.englishplatform.student.domain.StudentProfile;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "student_adventure_sessions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentAdventureSession {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_profile_id", nullable = false)
    private StudentProfile studentProfile;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "story_id", nullable = false)
    private AdventureStory story;

    @Column(name = "attempt_number", nullable = false)
    @Builder.Default
    private Integer attemptNumber = 1;

    @Column(name = "current_node_id", nullable = false, length = 64)
    private String currentNodeId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    @Builder.Default
    private AdventureSessionStatus status = AdventureSessionStatus.IN_PROGRESS;

    @Column(name = "total_decisions")
    @Builder.Default
    private Integer totalDecisions = 0;

    @Convert(converter = JsonListOfMapsConverter.class)
    @Column(name = "clues_collected", columnDefinition = "TEXT")
    @Builder.Default
    private List<Map<String, Object>> cluesCollected = new ArrayList<>();

    @Convert(converter = JsonListOfMapsConverter.class)
    @Column(name = "characters_met", columnDefinition = "TEXT")
    @Builder.Default
    private List<Map<String, Object>> charactersMet = new ArrayList<>();

    @Convert(converter = JsonListOfMapsConverter.class)
    @Column(name = "journal_entries", columnDefinition = "TEXT")
    @Builder.Default
    private List<Map<String, Object>> journalEntries = new ArrayList<>();

    @Convert(converter = JsonListOfMapsConverter.class)
    @Column(name = "decision_history", columnDefinition = "TEXT")
    @Builder.Default
    private List<Map<String, Object>> decisionHistory = new ArrayList<>();

    @Convert(converter = JsonListOfMapsConverter.class)
    @Column(name = "free_input_dialogue_log", columnDefinition = "TEXT")
    @Builder.Default
    private List<Map<String, Object>> freeInputDialogueLog = new ArrayList<>();

    @Convert(converter = JsonListOfMapsConverter.class)
    @Column(name = "vocabulary_discovered", columnDefinition = "TEXT")
    @Builder.Default
    private List<Map<String, Object>> vocabularyDiscovered = new ArrayList<>();

    @Version
    @Column(nullable = false)
    private Long version;

    @CreationTimestamp
    @Column(name = "started_at", updatable = false)
    private Instant startedAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "completed_at")
    private Instant completedAt;
}
