package com.englishplatform.intelligence.domain;

import com.englishplatform.student.domain.CefrLevel;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "adventure_stories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdventureStory {

    @Id
    @Column(length = 64)
    private String id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String synopsis;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 64)
    private AdventureGenre genre;

    @Enumerated(EnumType.STRING)
    @Column(name = "target_cefr", nullable = false, length = 8)
    private CefrLevel targetCefr;

    @Column(name = "cover_image_url", length = 512)
    private String coverImageUrl;

    @Column(name = "estimated_minutes", nullable = false)
    private Integer estimatedMinutes;

    @Column(name = "initial_node_id", nullable = false, length = 64)
    private String initialNodeId;

    @Column(name = "total_nodes", nullable = false)
    @Builder.Default
    private Integer totalNodes = 1;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;
}
