package com.englishplatform.intelligence.controller;

import com.englishplatform.auth.domain.User;
import com.englishplatform.auth.domain.UserRole;
import com.englishplatform.auth.repository.UserRepository;
import com.englishplatform.student.domain.CefrLevel;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.repository.StudentProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SpeakingStudioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    private User testUser;
    private StudentProfile studentProfile;
    private final UUID promptId = UUID.fromString("22222222-2222-2222-2222-222222222222");

    @BeforeEach
    void setUp() {
        String email = "speaking_student_" + UUID.randomUUID() + "@example.com";
        testUser = userRepository.save(User.builder()
                .email(email)
                .passwordHash("hashed_password")
                .fullName("Speaking Studio Explorer")
                .role(UserRole.ROLE_STUDENT)
                .active(true)
                .build());

        studentProfile = studentProfileRepository.save(StudentProfile.builder()
                .user(testUser)
                .currentCefrLevel(CefrLevel.A2)
                .dailyGoalMinutes(30)
                .build());
    }

    @Test
    @DisplayName("Deve listar prompts calibrados do Speaking Studio")
    @WithMockUser(roles = {"STUDENT"})
    void shouldListSpeakingPrompts() throws Exception {
        mockMvc.perform(get("/api/v1/speaking/prompts")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].topic").exists())
                .andExpect(jsonPath("$[0].questionPrompt").exists());
    }

    @Test
    @DisplayName("Deve recuperar prompt específico por ID")
    @WithMockUser(roles = {"STUDENT"})
    void shouldGetSpeakingPromptById() throws Exception {
        mockMvc.perform(get("/api/v1/speaking/prompts/" + promptId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(promptId.toString()))
                .andExpect(jsonPath("$.targetCefr").value("A2"))
                .andExpect(jsonPath("$.targetVocabulary", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    @DisplayName("Deve analisar fala com medição de hesitação e WPM, alimentando o LIE")
    void shouldAnalyzeSpeechWithHesitationAndWpm() throws Exception {
        String payload = String.format("""
                {
                    "promptId": "%s",
                    "transcribedText": "Sure, walk straight ahead for two blocks, then turn left and you will see it in ten minutes on your right.",
                    "hesitationMs": 1150,
                    "durationSeconds": 9.5
                }
                """, promptId);

        mockMvc.perform(post("/api/v1/speaking/analyze")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user(testUser.getEmail()).roles("STUDENT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.wpm").value(greaterThan(80.0)))
                .andExpect(jsonPath("$.hesitationMs").value(1150))
                .andExpect(jsonPath("$.fluencyBand").isNotEmpty())
                .andExpect(jsonPath("$.hesitationAssessment").value(containsString("Excelente prontidão")))
                .andExpect(jsonPath("$.usedTargetVocabulary", hasSize(greaterThanOrEqualTo(2))));
    }
}
