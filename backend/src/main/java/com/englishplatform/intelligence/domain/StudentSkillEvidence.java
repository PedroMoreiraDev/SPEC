package com.englishplatform.intelligence.domain;

import com.englishplatform.student.domain.StudentProfile;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "student_skill_evidence")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
public class StudentSkillEvidence {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_profile_id", nullable = false)
    private StudentProfile studentProfile;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "competence_id", nullable = false)
    private CurriculumCompetence competence;

    @Enumerated(EnumType.STRING)
    @Column(name = "interaction_channel", nullable = false, length = 50)
    private InteractionChannel interactionChannel;

    @Enumerated(EnumType.STRING)
    @Column(name = "activity_type", nullable = false, length = 50)
    private ActivityType activityType;

    @Column(nullable = false)
    private float score;

    @Column(name = "cognitive_demand", nullable = false)
    private float cognitiveDemand;

    @Column(name = "guessing_factor", nullable = false)
    @Builder.Default
    private float guessingFactor = 0.0f;

    @Column(name = "context_source", nullable = false, length = 50)
    private String contextSource;

    @Enumerated(EnumType.STRING)
    @Column(name = "scaffolding_level", nullable = false, length = 30)
    @Builder.Default
    private ScaffoldingLevel scaffoldingLevel = ScaffoldingLevel.NOT_RECORDED;

    @Column(name = "source_reference_id", length = 100)
    private String sourceReferenceId;

    @Column(name = "content_signature", length = 128)
    private String contentSignature;

    @Column(name = "hints_used", nullable = false)
    @Builder.Default
    private int hintsUsed = 0;

    @Column(name = "model_provided", nullable = false)
    @Builder.Default
    private boolean modelProvided = false;

    @Column(name = "translation_provided", nullable = false)
    @Builder.Default
    private boolean translationProvided = false;

    @Column(name = "idempotency_key", length = 128)
    private String idempotencyKey;

    @Column(name = "evaluation_confidence", nullable = false)
    @Builder.Default
    private float evaluationConfidence = 1.0f;

    @Enumerated(EnumType.STRING)
    @Column(name = "evaluator_type", nullable = false, length = 50)
    @Builder.Default
    private EvaluatorType evaluatorType = EvaluatorType.DETERMINISTIC;

    @Column(name = "evaluator_version", nullable = false, length = 20)
    @Builder.Default
    private String evaluatorVersion = "v1.0";

    @Column(name = "is_valid", nullable = false)
    @Builder.Default
    private boolean valid = true;

    @Column(name = "invalidated_at")
    private Instant invalidatedAt;

    @Column(name = "invalidated_by", length = 100)
    private String invalidatedBy;

    @Column(name = "invalidation_reason", columnDefinition = "TEXT")
    private String invalidationReason;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;
}
