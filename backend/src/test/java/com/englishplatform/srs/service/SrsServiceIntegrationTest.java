package com.englishplatform.srs.service;

import com.englishplatform.auth.domain.User;
import com.englishplatform.auth.domain.UserRole;
import com.englishplatform.auth.repository.UserRepository;
import com.englishplatform.srs.domain.SrsCard;
import com.englishplatform.srs.domain.SrsRating;
import com.englishplatform.srs.domain.SrsState;
import com.englishplatform.srs.dto.CreateCardRequest;
import com.englishplatform.srs.dto.SrsCardDto;
import com.englishplatform.srs.repository.SrsCardRepository;
import com.englishplatform.student.domain.CefrLevel;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.repository.StudentProfileRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class SrsServiceIntegrationTest {

    @Autowired
    private SrsService srsService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private SrsCardRepository srsCardRepository;

    @Test
    @DisplayName("Deve criar um cartão de vocabulário e submeter revisão atualizando com o algoritmo FSRS")
    void shouldCreateCardAndSubmitReview() {
        // Arrange
        User user = userRepository.save(User.builder()
                .email("srs.student@example.com")
                .passwordHash("hashedPass")
                .fullName("SRS Student")
                .role(UserRole.ROLE_STUDENT)
                .active(true)
                .build());

        StudentProfile profile = studentProfileRepository.save(StudentProfile.builder()
                .user(user)
                .currentCefrLevel(CefrLevel.A1)
                .dailyGoalMinutes(30)
                .build());

        CreateCardRequest createRequest = CreateCardRequest.builder()
                .expression("on the other hand")
                .translationPt("por outro lado")
                .contextSentence("On the other hand, it might rain tomorrow.")
                .notes("Expressão de contraste")
                .build();

        // Act - Criar
        SrsCardDto createdCard = srsService.createCard(profile.getId(), createRequest);

        // Assert - Criação
        assertThat(createdCard.getId()).isNotNull();
        assertThat(createdCard.getExpression()).isEqualTo("on the other hand");
        assertThat(createdCard.getState()).isEqualTo(SrsState.NEW);

        // Act - Revisar com nota GOOD
        SrsCardDto reviewedCard = srsService.submitReview(profile.getId(), createdCard.getId(), SrsRating.GOOD);

        // Assert - Pós-revisão FSRS
        assertThat(reviewedCard.getState()).isEqualTo(SrsState.REVIEW);
        assertThat(reviewedCard.getScheduledDays()).isGreaterThanOrEqualTo(3);
        assertThat(reviewedCard.getReps()).isEqualTo(1);

        // Consulta de cards devidos
        List<SrsCardDto> dueCards = srsService.getDueCards(profile.getId(), 10);
        // O card foi agendado para o futuro (3 dias), então não deve estar vencido agora
        assertThat(dueCards.stream().anyMatch(c -> c.getId().equals(reviewedCard.getId()))).isFalse();
    }
}

