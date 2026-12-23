package com.englishplatform.intelligence.domain;

import com.englishplatform.student.domain.StudentProfile;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "student_fossilized_patterns",
    uniqueConstraints = @UniqueConstraint(name = "uq_student_mistake_pattern", columnNames = {"student_profile_id", "sub_category"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
public class StudentFossilizedPattern {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_profile_id", nullable = false)
    private StudentProfile studentProfile;

    @Enumerated(EnumType.STRING)
    @Column(name = "error_category", nullable = false, length = 50)
    private ErrorCategory errorCategory;

    @Column(name = "sub_category", nullable = false, length = 100)
    private String subCategory;

    @Column(name = "occurrence_count", nullable = false)
    @Builder.Default
    private int occurrenceCount = 1;

    @Column(name = "opportunity_count", nullable = false)
    @Builder.Default
    private int opportunityCount = 1;

    @Column(name = "error_rate", nullable = false)
    @Builder.Default
    private float errorRate = 1.0f;

    @Column(name = "is_fossilized", nullable = false)
    @Builder.Default
    private boolean fossilized = false;

    @Column(name = "consecutive_correct_uses", nullable = false)
    @Builder.Default
    private int consecutiveCorrectUses = 0;

    @Column(nullable = false)
    @Builder.Default
    private boolean resolved = false;

    @CreationTimestamp
    @Column(name = "first_detected_at", updatable = false)
    private Instant firstDetectedAt;

    @Column(name = "last_detected_at")
    @Builder.Default
    private Instant lastDetectedAt = Instant.now();

    @Column(name = "resolved_at")
    private Instant resolvedAt;
}
