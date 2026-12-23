package com.englishplatform.intelligence.domain;

import com.englishplatform.student.domain.CefrLevel;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "curriculum_competencies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
public class CurriculumCompetence {

    @Id
    @Column(length = 100)
    private String id;

    @Enumerated(EnumType.STRING)
    @Column(name = "skill_category", nullable = false, length = 50)
    private SkillCategory skillCategory;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_cefr", nullable = false, length = 10)
    private CefrLevel targetCefr;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "prerequisite_competence_id")
    private CurriculumCompetence prerequisiteCompetence;

    @Column(name = "sort_order", nullable = false)
    @Builder.Default
    private int sortOrder = 0;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;
}
