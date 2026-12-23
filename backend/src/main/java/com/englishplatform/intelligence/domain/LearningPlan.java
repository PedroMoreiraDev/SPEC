package com.englishplatform.intelligence.domain;

import com.englishplatform.student.domain.StudentProfile;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(
    name = "learning_plans",
    uniqueConstraints = @UniqueConstraint(name = "uq_student_plan_date", columnNames = {"student_profile_id", "plan_date"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
public class LearningPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_profile_id", nullable = false)
    private StudentProfile studentProfile;

    @Column(name = "plan_date", nullable = false)
    private LocalDate planDate;

    @Column(name = "focus_objective", nullable = false)
    private String focusObjective;

    @Column(name = "estimated_total_minutes", nullable = false)
    @Builder.Default
    private int estimatedTotalMinutes = 30;

    @Column(name = "is_completed", nullable = false)
    @Builder.Default
    private boolean completed = false;

    @OneToMany(mappedBy = "learningPlan", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @OrderBy("priorityOrder ASC")
    private List<PlannedActivity> activities = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;
}
