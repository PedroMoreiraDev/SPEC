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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class StudentProgressControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    private User testUser;
    private StudentProfile studentProfile;

    @BeforeEach
    void setUp() {
        String email = "progress_student_" + UUID.randomUUID() + "@example.com";
        testUser = userRepository.save(User.builder()
                .email(email)
                .passwordHash("hashed_password")
                .fullName("Progress Explorer Student")
                .role(UserRole.ROLE_STUDENT)
                .active(true)
                .build());

        studentProfile = studentProfileRepository.save(StudentProfile.builder()
                .user(testUser)
                .currentCefrLevel(CefrLevel.B1)
                .dailyGoalMinutes(35)
                .currentStreakDays(4)
                .longestStreakDays(12)
                .build());
    }

    @Test
    @DisplayName("Deve retornar panorama analítico multidimensional de progresso para o estudante autenticado")
    void shouldReturnProgressOverviewForCurrentUser() throws Exception {
        mockMvc.perform(get("/api/v1/progress/overview")
                        .with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user(testUser.getEmail()).roles("STUDENT"))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentProfileId").value(studentProfile.getId().toString()))
                .andExpect(jsonPath("$.overallCefrLevel").value("B1"))
                .andExpect(jsonPath("$.currentStreakDays").value(4))
                .andExpect(jsonPath("$.longestStreakDays").value(12))
                .andExpect(jsonPath("$.dailyGoalMinutes").value(35))
                .andExpect(jsonPath("$.skillsRadar.reading.scorePercentage").isNumber())
                .andExpect(jsonPath("$.skillsRadar.listening.scorePercentage").isNumber())
                .andExpect(jsonPath("$.skillsRadar.speaking.scorePercentage").isNumber())
                .andExpect(jsonPath("$.skillsRadar.writing.scorePercentage").isNumber())
                .andExpect(jsonPath("$.skillsRadar.grammar.scorePercentage").isNumber())
                .andExpect(jsonPath("$.skillsRadar.vocabulary.scorePercentage").isNumber())
                .andExpect(jsonPath("$.fsrsMetrics.totalCards").isNumber())
                .andExpect(jsonPath("$.fsrsMetrics.estimatedRetentionRate").isNumber())
                .andExpect(jsonPath("$.recentMilestones", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.last7DaysActivity", hasSize(7)));
    }

    @Test
    @DisplayName("Deve retornar visão de progresso por ID do perfil")
    @WithMockUser(username = "admin@example.com", roles = {"STUDENT"})
    void shouldReturnProgressOverviewByProfileId() throws Exception {
        mockMvc.perform(get("/api/v1/progress/overview/" + studentProfile.getId())
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentProfileId").value(studentProfile.getId().toString()))
                .andExpect(jsonPath("$.overallCefrLevel").value("B1"))
                .andExpect(jsonPath("$.skillsRadar").exists());
    }

    @Test
    @DisplayName("Deve negar acesso quando não autenticado")
    void shouldReturnForbiddenWhenNotAuthenticated() throws Exception {
        mockMvc.perform(get("/api/v1/progress/overview")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }
}
