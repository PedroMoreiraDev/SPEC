package com.englishplatform.intelligence.controller;

import com.englishplatform.auth.domain.User;
import com.englishplatform.auth.domain.UserRole;
import com.englishplatform.auth.repository.UserRepository;
import com.englishplatform.intelligence.domain.ActivityType;
import com.englishplatform.intelligence.domain.LearningPlan;
import com.englishplatform.intelligence.domain.PlannedActivity;
import com.englishplatform.intelligence.repository.LearningPlanRepository;
import com.englishplatform.intelligence.repository.PlannedActivityRepository;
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

import java.time.LocalDate;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class LearningPlanControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private LearningPlanRepository learningPlanRepository;

    @Autowired
    private PlannedActivityRepository plannedActivityRepository;

    private User testUser;
    private StudentProfile studentProfile;

    @BeforeEach
    void setUp() {
        testUser = userRepository.save(User.builder()
                .fullName("Pedro Student")
                .email("pedro.controller@test.com")
                .passwordHash("hashed")
                .role(UserRole.ROLE_STUDENT)
                .build());

        studentProfile = studentProfileRepository.save(StudentProfile.builder()
                .user(testUser)
                .currentCefrLevel(CefrLevel.A1)
                .dailyGoalMinutes(30)
                .todayStudiedMinutes(0)
                .build());
    }

    @Test
    @WithMockUser(username = "pedro.controller@test.com")
    @DisplayName("GET /api/v1/learning-plan/today - Deve retornar 200 OK com o plano diário do aluno autenticado")
    void shouldReturnTodayPlanForAuthenticatedStudent() throws Exception {
        mockMvc.perform(get("/api/v1/learning-plan/today")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.studentProfileId", is(studentProfile.getId().toString())))
                .andExpect(jsonPath("$.planDate", notNullValue()))
                .andExpect(jsonPath("$.completed", is(false)));
    }

    @Test
    @WithMockUser(username = "pedro.controller@test.com")
    @DisplayName("PATCH /api/v1/learning-plan/activities/{activityId}/complete - Deve marcar atividade como concluída e retornar 200")
    void shouldCompleteActivityViaPatch() throws Exception {
        LearningPlan plan = learningPlanRepository.save(LearningPlan.builder()
                .studentProfile(studentProfile)
                .planDate(LocalDate.now())
                .focusObjective("Objetivo de Teste")
                .estimatedTotalMinutes(15)
                .build());

        PlannedActivity activity = plannedActivityRepository.save(PlannedActivity.builder()
                .learningPlan(plan)
                .activityType(ActivityType.SRS_REVIEW)
                .title("Revisão Rápida")
                .estimatedMinutes(10)
                .priorityOrder(1)
                .completed(false)
                .build());

        String requestJson = "{\"actualMinutesStudied\": 12}";

        mockMvc.perform(patch("/api/v1/learning-plan/activities/" + activity.getId() + "/complete")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(activity.getId().toString())))
                .andExpect(jsonPath("$.completed", is(true)))
                .andExpect(jsonPath("$.actualMinutesStudied", is(12)))
                .andExpect(jsonPath("$.completedAt", notNullValue()));
    }

    @Test
    @WithMockUser(username = "pedro.controller@test.com")
    @DisplayName("POST /api/v1/learning-plan/activities/{activityId}/complete - Deve suportar POST com minutos padrão de estimativa")
    void shouldCompleteActivityViaPostWithoutExplicitMinutes() throws Exception {
        LearningPlan plan = learningPlanRepository.save(LearningPlan.builder()
                .studentProfile(studentProfile)
                .planDate(LocalDate.now())
                .focusObjective("Objetivo POST")
                .estimatedTotalMinutes(10)
                .build());

        PlannedActivity activity = plannedActivityRepository.save(PlannedActivity.builder()
                .learningPlan(plan)
                .activityType(ActivityType.MISTAKE_DRILL)
                .title("Drill de Erro")
                .estimatedMinutes(10)
                .priorityOrder(1)
                .completed(false)
                .build());

        mockMvc.perform(post("/api/v1/learning-plan/activities/" + activity.getId() + "/complete")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(activity.getId().toString())))
                .andExpect(jsonPath("$.completed", is(true)))
                .andExpect(jsonPath("$.actualMinutesStudied", is(10)));
    }

    @Test
    @DisplayName("GET /api/v1/learning-plan/today - Deve retornar 401/403 se o usuário não estiver autenticado")
    void shouldRejectUnauthenticatedRequest() throws Exception {
        mockMvc.perform(get("/api/v1/learning-plan/today")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }
}
