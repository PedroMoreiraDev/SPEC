package com.englishplatform.intelligence.domain;

import com.englishplatform.student.domain.CefrLevel;
import com.englishplatform.student.domain.StudentProfile;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "student_skill_profiles")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
public class StudentSkillProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_profile_id", nullable = false, unique = true)
    private StudentProfile studentProfile;

    @Enumerated(EnumType.STRING)
    @Column(name = "reading_cefr", length = 10)
    private CefrLevel readingCefr;

    @Column(name = "reading_score")
    private Float readingScore;

    @Column(name = "reading_confidence", nullable = false)
    @Builder.Default
    private float readingConfidence = 0.0f;

    @Enumerated(EnumType.STRING)
    @Column(name = "listening_cefr", length = 10)
    private CefrLevel listeningCefr;

    @Column(name = "listening_score")
    private Float listeningScore;

    @Column(name = "listening_confidence", nullable = false)
    @Builder.Default
    private float listeningConfidence = 0.0f;

    @Enumerated(EnumType.STRING)
    @Column(name = "speaking_cefr", length = 10)
    private CefrLevel speakingCefr;

    @Column(name = "speaking_score")
    private Float speakingScore;

    @Column(name = "speaking_confidence", nullable = false)
    @Builder.Default
    private float speakingConfidence = 0.0f;

    @Enumerated(EnumType.STRING)
    @Column(name = "writing_cefr", length = 10)
    private CefrLevel writingCefr;

    @Column(name = "writing_score")
    private Float writingScore;

    @Column(name = "writing_confidence", nullable = false)
    @Builder.Default
    private float writingConfidence = 0.0f;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @Builder.Default
    private SkillProfileStatus status = SkillProfileStatus.UNASSESSED;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private Instant updatedAt;
}
