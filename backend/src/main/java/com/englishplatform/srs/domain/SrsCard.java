package com.englishplatform.srs.domain;

import com.englishplatform.student.domain.StudentProfile;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "srs_cards")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
public class SrsCard {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_profile_id", nullable = false)
    private StudentProfile studentProfile;

    @Column(nullable = false)
    private String expression;

    @Column(name = "translation_pt", nullable = false)
    private String translationPt;

    @Column(name = "context_sentence", nullable = false, columnDefinition = "TEXT")
    private String contextSentence;

    @Column(name = "audio_url", length = 500)
    private String audioUrl;

    @Column(columnDefinition = "TEXT")
    private String notes;

    // Parâmetros matemáticos do FSRS (Free Spaced Repetition Scheduler)
    @Column(nullable = false)
    @Builder.Default
    private float stability = 1.0f;

    @Column(nullable = false)
    @Builder.Default
    private float difficulty = 5.0f;

    @Column(name = "elapsed_days", nullable = false)
    @Builder.Default
    private int elapsedDays = 0;

    @Column(name = "scheduled_days", nullable = false)
    @Builder.Default
    private int scheduledDays = 1;

    @Column(nullable = false)
    @Builder.Default
    private int reps = 0;

    @Column(nullable = false)
    @Builder.Default
    private int lapses = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private SrsState state = SrsState.NEW;

    // SLA & Learning Intelligence Engine Extensions
    @Enumerated(EnumType.STRING)
    @Column(name = "lexical_state", nullable = false, length = 30)
    @Builder.Default
    private com.englishplatform.intelligence.domain.LexicalState lexicalState = com.englishplatform.intelligence.domain.LexicalState.UNASSESSED;

    @Column(name = "exposure_count", nullable = false)
    @Builder.Default
    private int exposureCount = 1;

    @Column(name = "active_production_count", nullable = false)
    @Builder.Default
    private int activeProductionCount = 0;

    @Column(name = "last_produced_at")
    private Instant lastProducedAt;

    @Column(name = "last_review_at")
    private Instant lastReviewAt;

    @Column(name = "next_review_at", nullable = false)
    @Builder.Default
    private Instant nextReviewAt = Instant.now();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;
}

