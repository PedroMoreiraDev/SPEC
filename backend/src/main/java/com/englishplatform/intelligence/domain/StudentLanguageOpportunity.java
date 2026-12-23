package com.englishplatform.intelligence.domain;

import com.englishplatform.student.domain.StudentProfile;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "student_language_opportunities",
    uniqueConstraints = @UniqueConstraint(name = "uq_opportunity_student", columnNames = {"id", "student_profile_id"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
public class StudentLanguageOpportunity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_profile_id", nullable = false)
    private StudentProfile studentProfile;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "competence_id", nullable = false)
    private CurriculumCompetence competence;

    @Column(name = "sub_category", nullable = false, length = 100)
    private String subCategory;

    @Column(name = "context_source", nullable = false, length = 50)
    private String contextSource;

    @Column(name = "source_reference_id", length = 100)
    private String sourceReferenceId;

    @Column(name = "idempotency_key", length = 128)
    private String idempotencyKey;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OpportunityOutcome outcome;

    @Column(name = "is_valid", nullable = false)
    @Builder.Default
    private boolean valid = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;
}
