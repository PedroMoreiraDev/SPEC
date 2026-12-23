package com.englishplatform.intelligence.domain;

import com.englishplatform.student.domain.StudentProfile;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
        name = "student_adventure_endings",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_student_adventure_ending",
                columnNames = {"student_profile_id", "story_id", "ending_node_id"}
        )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
public class StudentAdventureEnding {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_profile_id", nullable = false)
    private StudentProfile studentProfile;

    @Column(name = "story_id", nullable = false, length = 64)
    private String storyId;

    @Column(name = "ending_node_id", nullable = false, length = 64)
    private String endingNodeId;

    @Column(name = "resolution_type", length = 64)
    private String resolutionType;

    @CreationTimestamp
    @Column(name = "unlocked_at", updatable = false)
    private Instant unlockedAt;
}
