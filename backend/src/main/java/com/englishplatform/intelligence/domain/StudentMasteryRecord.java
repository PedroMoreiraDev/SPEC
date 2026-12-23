package com.englishplatform.intelligence.domain;

import com.englishplatform.student.domain.StudentProfile;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "student_mastery_records",
    uniqueConstraints = @UniqueConstraint(name = "uq_student_competence", columnNames = {"student_profile_id", "competence_id"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
public class StudentMasteryRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_profile_id", nullable = false)
    private StudentProfile studentProfile;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "competence_id", nullable = false)
    private CurriculumCompetence competence;

    @Column(name = "mastery_score")
    private Float masteryScore;

    @Column(name = "confidence_score", nullable = false)
    @Builder.Default
    private float confidenceScore = 0.0f;

    @Column(name = "total_attempts", nullable = false)
    @Builder.Default
    private int totalAttempts = 0;

    @Column(name = "successful_attempts", nullable = false)
    @Builder.Default
    private int successfulAttempts = 0;

    @Column(name = "consecutive_successes", nullable = false)
    @Builder.Default
    private int consecutiveSuccesses = 0;

    @Column(name = "high_demand_attempts", nullable = false)
    @Builder.Default
    private int highDemandAttempts = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private MasteryStatus status = MasteryStatus.NOT_EVALUATED;

    @Column(name = "last_evaluated_at")
    private Instant lastEvaluatedAt;

    @Version
    @Column(nullable = false)
    @Builder.Default
    private long version = 0L;
}
