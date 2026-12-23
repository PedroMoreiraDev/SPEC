package com.englishplatform.intelligence;

import com.englishplatform.auth.domain.User;
import com.englishplatform.auth.repository.UserRepository;
import com.englishplatform.intelligence.domain.*;
import com.englishplatform.intelligence.repository.AdventureStoryRepository;
import com.englishplatform.intelligence.repository.AdventureVocabularyEncounterRepository;
import com.englishplatform.intelligence.repository.StudentAdventureSessionRepository;
import com.englishplatform.srs.domain.SrsCard;
import com.englishplatform.srs.repository.SrsCardRepository;
import com.englishplatform.student.domain.CefrLevel;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.repository.StudentProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class EnglishAdventurePersistenceIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private AdventureStoryRepository storyRepository;

    @Autowired
    private StudentAdventureSessionRepository sessionRepository;

    @Autowired
    private AdventureVocabularyEncounterRepository vocabRepository;

    @Autowired
    private SrsCardRepository srsCardRepository;

    private StudentProfile testStudent;
    private AdventureStory testStory;

    @BeforeEach
    void setUp() {
        String uniqueSuffix = UUID.randomUUID().toString().substring(0, 8);
        User user = userRepository.save(User.builder()
                .email("adventure.student." + uniqueSuffix + "@spec.edu")
                .passwordHash("hashed_password_123")
                .fullName("Detective Student")
                .build());

        testStudent = studentProfileRepository.save(StudentProfile.builder()
                .user(user)
                .currentCefrLevel(CefrLevel.B1)
                .build());

        testStory = storyRepository.findById("adv-missing-witness").orElseGet(() ->
                storyRepository.save(AdventureStory.builder()
                        .id("adv-missing-witness")
                        .title("The Missing Witness")
                        .synopsis("Investigative pilot in Soho, London.")
                        .genre(AdventureGenre.MYSTERY)
                        .targetCefr(CefrLevel.B1)
                        .estimatedMinutes(40)
                        .initialNodeId("soho-interview")
                        .totalNodes(6)
                        .build())
        );
    }

    @Test
    @DisplayName("Deve persistir e consultar histórias interativas do catálogo")
    void shouldPersistAndRetrieveAdventureStories() {
        Optional<AdventureStory> found = storyRepository.findById(testStory.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("The Missing Witness");
        assertThat(found.get().getGenre()).isEqualTo(AdventureGenre.MYSTERY);
        assertThat(found.get().getTargetCefr()).isEqualTo(CefrLevel.B1);

        List<AdventureStory> mysteries = storyRepository.findByGenre(AdventureGenre.MYSTERY);
        assertThat(mysteries).isNotEmpty();
    }

    @Test
    @DisplayName("Deve criar, persistir e retomar sessão de aventura com integridade de nós")
    void shouldCreateAndResumeAdventureSession() {
        StudentAdventureSession session = sessionRepository.save(StudentAdventureSession.builder()
                .studentProfile(testStudent)
                .story(testStory)
                .attemptNumber(1)
                .currentNodeId("soho-interview")
                .status(AdventureSessionStatus.IN_PROGRESS)
                .totalDecisions(0)
                .cluesCollected(List.of(
                        Map.of("id", "clue-torn-receipt", "title", "Torn Receipt", "details", "Platform 3 at 00:15")
                ))
                .charactersMet(List.of(
                        Map.of("name", "Sarah Lin", "role", "Neighbor", "cooperative", true)
                ))
                .journalEntries(List.of(
                        Map.of("chapter", 1, "text", "Spoke with Sarah outside Julian's apartment building.")
                ))
                .build());

        assertThat(session.getId()).isNotNull();

        Optional<StudentAdventureSession> activeSession = sessionRepository
                .findByStudentProfileIdAndStoryIdAndStatus(testStudent.getId(), testStory.getId(), AdventureSessionStatus.IN_PROGRESS);

        assertThat(activeSession).isPresent();
        assertThat(activeSession.get().getCurrentNodeId()).isEqualTo("soho-interview");
        assertThat(activeSession.get().getCluesCollected()).hasSize(1);
        assertThat(activeSession.get().getCharactersMet()).hasSize(1);
    }

    @Test
    @DisplayName("Deve permitir nova tentativa (attemptNumber = 2) quando a sessão anterior estiver concluída")
    void shouldAllowNewAttemptWhenPreviousSessionCompleted() {
        // Sessão 1: Concluída com sucesso
        StudentAdventureSession firstAttempt = sessionRepository.save(StudentAdventureSession.builder()
                .studentProfile(testStudent)
                .story(testStory)
                .attemptNumber(1)
                .currentNodeId("case-closed-victory")
                .status(AdventureSessionStatus.COMPLETED)
                .completedAt(Instant.now())
                .build());

        assertThat(firstAttempt.getStatus()).isEqualTo(AdventureSessionStatus.COMPLETED);

        // Sessão 2: Nova tentativa ativa
        StudentAdventureSession secondAttempt = sessionRepository.save(StudentAdventureSession.builder()
                .studentProfile(testStudent)
                .story(testStory)
                .attemptNumber(2)
                .currentNodeId("soho-interview")
                .status(AdventureSessionStatus.IN_PROGRESS)
                .build());

        assertThat(secondAttempt.getId()).isNotNull();
        assertThat(secondAttempt.getAttemptNumber()).isEqualTo(2);

        // O histórico deve conter ambas as tentativas ordenadas
        List<StudentAdventureSession> history = sessionRepository
                .findByStudentProfileIdAndStoryIdOrderByAttemptNumberDesc(testStudent.getId(), testStory.getId());

        assertThat(history).hasSize(2);
        assertThat(history.get(0).getAttemptNumber()).isEqualTo(2);
        assertThat(history.get(1).getAttemptNumber()).isEqualTo(1);
    }

    @Test
    @DisplayName("Deve registrar vocabulário encontrado na aventura e vincular ao baralho FSRS v4")
    void shouldTrackEncounteredVocabularyAndLinkToSrs() {
        StudentAdventureSession session = sessionRepository.save(StudentAdventureSession.builder()
                .studentProfile(testStudent)
                .story(testStory)
                .attemptNumber(1)
                .currentNodeId("soho-interview")
                .status(AdventureSessionStatus.IN_PROGRESS)
                .build());

        SrsCard srsCard = srsCardRepository.save(SrsCard.builder()
                .studentProfile(testStudent)
                .expression("alibi")
                .translationPt("álibi (comprovação de onde a pessoa estava)")
                .contextSentence("The witness had a solid alibi for midnight.")
                .build());

        AdventureVocabularyEncounter encounter = vocabRepository.save(AdventureVocabularyEncounter.builder()
                .session(session)
                .studentProfile(testStudent)
                .wordOrChunk("alibi")
                .cefrLevel(CefrLevel.B1)
                .contextSentence("Sarah mentioned Julian had an alibi.")
                .isMastered(false)
                .sentToSrs(true)
                .srsCard(srsCard)
                .build());

        assertThat(encounter.getId()).isNotNull();
        assertThat(encounter.getSrsCard()).isNotNull();
        assertThat(encounter.getSrsCard().getId()).isEqualTo(srsCard.getId());

        List<AdventureVocabularyEncounter> list = vocabRepository.findBySessionId(session.getId());
        assertThat(list).hasSize(1);
        assertThat(list.get(0).getWordOrChunk()).isEqualTo("alibi");
    }
}
