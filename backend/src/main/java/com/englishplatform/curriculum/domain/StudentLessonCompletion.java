package com.englishplatform.curriculum.domain;

import com.englishplatform.student.domain.StudentProfile;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "student_lesson_completions",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_student_lesson_completion",
                columnNames = {"student_profile_id", "lesson_id"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
public class StudentLessonCompletion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_profile_id", nullable = false)
    private StudentProfile studentProfile;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "lesson_id", nullable = false)
    private Lesson lesson;

    @Column(name = "overall_score", nullable = false)
    @Builder.Default
    private int overallScore = 100;

    @Column(name = "duration_minutes", nullable = false)
    @Builder.Default
    private int durationMinutes = 15;

    @Column(name = "chunks_saved", nullable = false)
    @Builder.Default
    private int chunksSaved = 0;

    @Column(name = "production_text", columnDefinition = "TEXT")
    private String productionText;

    @Column(name = "attempts_count", nullable = false)
    @Builder.Default
    private int attemptsCount = 1;

    @CreationTimestamp
    @Column(name = "first_completed_at", updatable = false)
    private Instant firstCompletedAt;

    @UpdateTimestamp
    @Column(name = "last_completed_at")
    private Instant lastCompletedAt;
}
