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
class DirectAssociationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    private User testUser;
    private StudentProfile studentProfile;
    private final UUID challengeId = UUID.fromString("44444444-4444-4444-4444-444444444444");

    @BeforeEach
    void setUp() {
        String email = "thinking_student_" + UUID.randomUUID() + "@example.com";
        testUser = userRepository.save(User.builder()
                .email(email)
                .passwordHash("hashed_password")
                .fullName("Think In English Student")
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
    @DisplayName("Deve listar desafios de associação direta (Think in English)")
    @WithMockUser(roles = {"STUDENT"})
    void shouldListDirectAssociationChallenges() throws Exception {
        mockMvc.perform(get("/api/v1/direct-association/challenges")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].title").exists())
                .andExpect(jsonPath("$[0].thematicCategory").exists());
    }

    @Test
    @DisplayName("Deve recuperar desafio completo por ID")
    @WithMockUser(roles = {"STUDENT"})
    void shouldGetChallengeById() throws Exception {
        mockMvc.perform(get("/api/v1/direct-association/challenges/" + challengeId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(challengeId.toString()))
                .andExpect(jsonPath("$.items", hasSize(4)))
                .andExpect(jsonPath("$.items[0].timeLimitSeconds").value(5));
    }

    @Test
    @DisplayName("Deve avaliar respostas de associação direta e calcular score de automatização mental")
    void shouldEvaluateSubmissionAndCalculateAutomatizationScore() throws Exception {
        String payload = String.format("""
                {
                    "challengeId": "%s",
                    "responses": [
                        {"itemIndex": 0, "selectedOptionIndex": 0, "reactionTimeMs": 1450},
                        {"itemIndex": 1, "selectedOptionIndex": 1, "reactionTimeMs": 1820},
                        {"itemIndex": 2, "selectedOptionIndex": 0, "reactionTimeMs": 2100},
                        {"itemIndex": 3, "selectedOptionIndex": 1, "reactionTimeMs": 1650}
                    ]
                }
                """, challengeId);

        mockMvc.perform(post("/api/v1/direct-association/evaluate")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user(testUser.getEmail()).roles("STUDENT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(4))
                .andExpect(jsonPath("$.correctAnswers").value(4))
                .andExpect(jsonPath("$.automatizationScore").value(greaterThanOrEqualTo(80)))
                .andExpect(jsonPath("$.automatizationLevel").value("REFLEXIVE"))
                .andExpect(jsonPath("$.pedagogicalDiagnosis").value(containsString("sem tradução mental")));
    }
}
