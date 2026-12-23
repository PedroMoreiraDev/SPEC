package com.englishplatform.aitutor.service;

import com.englishplatform.aitutor.domain.ScenarioType;
import com.englishplatform.aitutor.dto.CreateSessionRequest;
import com.englishplatform.aitutor.dto.TutorInteractionResponse;
import com.englishplatform.aitutor.dto.TutorSessionDto;
import com.englishplatform.auth.domain.User;
import com.englishplatform.auth.domain.UserRole;
import com.englishplatform.auth.repository.UserRepository;
import com.englishplatform.student.domain.CefrLevel;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.repository.StudentProfileRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class TutorIntegrationTest {

    @Autowired
    private TutorSessionService tutorSessionService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Test
    @DisplayName("Deve conduzir um turno de diálogo falado com o Professor IA com recasting e feedback pedagógico estruturado")
    void shouldConductDialogueTurnWithAiTutor() {
        // Arrange: Criar Aluno
        User user = userRepository.save(User.builder()
                .email("carlos.engineer@example.com")
                .passwordHash("hashedPass")
                .fullName("Carlos Engineer")
                .role(UserRole.ROLE_STUDENT)
                .active(true)
                .build());

        StudentProfile profile = studentProfileRepository.save(StudentProfile.builder()
                .user(user)
                .currentCefrLevel(CefrLevel.A2)
                .dailyGoalMinutes(30)
                .build());

        // 1. Criar Sessão de Conversação
        CreateSessionRequest sessionRequest = CreateSessionRequest.builder()
                .scenarioType(ScenarioType.SCENARIO_SIMULATION)
                .topic("Ordering at a Dublin coffee shop")
                .targetCefr(CefrLevel.A2)
                .build();

        TutorSessionDto session = tutorSessionService.createSession(profile.getId(), sessionRequest);
        assertThat(session.getId()).isNotNull();
        assertThat(session.getTopic()).isEqualTo("Ordering at a Dublin coffee shop");

        // 2. Aluno envia mensagem de texto com erro comum de passado
        TutorInteractionResponse response = tutorSessionService.processTextMessage(
                profile.getId(),
                session.getId(),
                "Yesterday I go to the supermarket and bought some fruit."
        );

        // 3. Validação da Resposta Estruturada da IA
        assertThat(response.getMessageId()).isNotNull();
        assertThat(response.getSpokenResponse()).isNotEmpty();
        assertThat(response.getAudioUrl()).contains("/api/v1/tutor/audio/stream");
        assertThat(response.getPedagogicalFeedback()).isNotNull();
        assertThat(response.getPedagogicalFeedback().get("status")).isEqualTo("CORRECTION_OFFERED");
        assertThat(response.getPedagogicalFeedback().get("suggested_segment")).isEqualTo("yesterday I went");
        assertThat(response.getExtractedVocabulary()).isNotEmpty();

        // 4. Aluno envia mensagem por áudio (arquivo simulado WebM/WAV)
        MockMultipartFile mockAudio = new MockMultipartFile(
                "audio",
                "voice_sample.webm",
                "audio/webm",
                "FAKE_AUDIO_SAMPLE_BYTES".getBytes()
        );

        TutorInteractionResponse audioTurnResponse = tutorSessionService.processAudioMessage(
                profile.getId(),
                session.getId(),
                mockAudio
        );

        assertThat(audioTurnResponse.getMessageId()).isNotNull();
        assertThat(audioTurnResponse.getSpokenResponse()).isNotEmpty();
    }
}

