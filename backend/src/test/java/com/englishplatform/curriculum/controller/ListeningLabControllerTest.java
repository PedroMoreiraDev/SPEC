package com.englishplatform.curriculum.controller;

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
class ListeningLabControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    private User testUser;
    private StudentProfile studentProfile;
    private final UUID exerciseId = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @BeforeEach
    void setUp() {
        String email = "listening_student_" + UUID.randomUUID() + "@example.com";
        testUser = userRepository.save(User.builder()
                .email(email)
                .passwordHash("hashed_password")
                .fullName("Listening Explorer Student")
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
    @DisplayName("Deve listar exercícios do Listening Lab")
    @WithMockUser(roles = {"STUDENT"})
    void shouldListListeningExercises() throws Exception {
        mockMvc.perform(get("/api/v1/listening/exercises")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].title").exists())
                .andExpect(jsonPath("$[0].cefrLevel").value("A2"));
    }

    @Test
    @DisplayName("Deve recuperar exercício detalhado por ID com as 4 etapas do protocolo Multi-Pass")
    @WithMockUser(roles = {"STUDENT"})
    void shouldGetListeningExerciseById() throws Exception {
        mockMvc.perform(get("/api/v1/listening/exercises/" + exerciseId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(exerciseId.toString()))
                .andExpect(jsonPath("$.gistQuestion").exists())
                .andExpect(jsonPath("$.targetedQuestion").exists())
                .andExpect(jsonPath("$.timedTranscript", hasSize(5)))
                .andExpect(jsonPath("$.shadowingItems", hasSize(3)));
    }

    @Test
    @DisplayName("Deve avaliar submissão do Pass 1 (Gist Listening)")
    @WithMockUser(roles = {"STUDENT"})
    void shouldEvaluateGistSubmission() throws Exception {
        mockMvc.perform(post("/api/v1/listening/exercises/" + exerciseId + "/submit-gist")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"selectedOptionIndex\": 1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correct").value(true))
                .andExpect(jsonPath("$.explanation").exists());
    }

    @Test
    @DisplayName("Deve avaliar submissão do Pass 2 (Targeted Listening)")
    @WithMockUser(roles = {"STUDENT"})
    void shouldEvaluateTargetedSubmission() throws Exception {
        mockMvc.perform(post("/api/v1/listening/exercises/" + exerciseId + "/submit-targeted")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"selectedOptionIndex\": 1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correct").value(true));
    }

    @Test
    @DisplayName("Deve avaliar submissão do Pass 4 (Shadowing Guiado) com cálculo de acurácia fonética")
    void shouldEvaluateShadowingSubmission() throws Exception {
        mockMvc.perform(post("/api/v1/listening/exercises/" + exerciseId + "/submit-shadowing?itemIndex=0")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user(testUser.getEmail()).roles("STUDENT"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"transcribedText\": \"just a quick flat white with oat milk please\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passed").value(true))
                .andExpect(jsonPath("$.accuracyScore").value(greaterThanOrEqualTo(70)));
    }
}
