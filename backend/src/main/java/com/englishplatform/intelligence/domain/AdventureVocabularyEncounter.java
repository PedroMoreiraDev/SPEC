package com.englishplatform.intelligence.domain;

import com.englishplatform.srs.domain.SrsCard;
import com.englishplatform.student.domain.CefrLevel;
import com.englishplatform.student.domain.StudentProfile;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "adventure_vocabulary_encounters")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdventureVocabularyEncounter {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private StudentAdventureSession session;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_profile_id", nullable = false)
    private StudentProfile studentProfile;

    @Column(name = "word_or_chunk", nullable = false, length = 128)
    private String wordOrChunk;

    @Enumerated(EnumType.STRING)
    @Column(name = "cefr_level", nullable = false, length = 8)
    private CefrLevel cefrLevel;

    @Column(name = "context_sentence", nullable = false, columnDefinition = "TEXT")
    private String contextSentence;

    @Column(name = "is_mastered", nullable = false)
    @Builder.Default
    private Boolean isMastered = false;

    @Column(name = "sent_to_srs", nullable = false)
    @Builder.Default
    private Boolean sentToSrs = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "srs_card_id")
    private SrsCard srsCard;

    @CreationTimestamp
    @Column(name = "encountered_at", updatable = false)
    private Instant encounteredAt;
}
