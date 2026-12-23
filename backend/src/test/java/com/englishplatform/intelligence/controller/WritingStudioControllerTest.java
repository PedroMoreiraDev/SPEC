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
class WritingStudioControllerTest {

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
        String email = "writer_scholar_" + UUID.randomUUID() + "@example.com";
        testUser = userRepository.save(User.builder()
                .email(email)
                .passwordHash("hashed_password")
                .fullName("Scholar Writer Student")
                .role(UserRole.ROLE_STUDENT)
                .active(true)
                .build());

        studentProfile = studentProfileRepository.save(StudentProfile.builder()
                .user(testUser)
                .currentCefrLevel(CefrLevel.B2)
                .dailyGoalMinutes(30)
                .build());
    }

    @Test
    @DisplayName("Deve listar propostas de escrita com rubricas CEFR")
    @WithMockUser(roles = {"STUDENT"})
    void shouldListWritingPrompts() throws Exception {
        mockMvc.perform(get("/api/v1/writing/prompts")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(3))))
                .andExpect(jsonPath("$[0].id", is("wp-business-delay")))
                .andExpect(jsonPath("$[0].genre", is("BUSINESS_EMAIL")));
    }

    @Test
    @DisplayName("Deve carregar detalhes de uma proposta de escrita específica")
    @WithMockUser(roles = {"STUDENT"})
    void shouldGetWritingPromptById() throws Exception {
        mockMvc.perform(get("/api/v1/writing/prompts/wp-ai-essay")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is("wp-ai-essay")))
                .andExpect(jsonPath("$.targetCefr", is("C1")))
                .andExpect(jsonPath("$.minWords", is(100)))
                .andExpect(jsonPath("$.suggestedKeywords", hasItem("nevertheless")));
    }

    @Test
    @DisplayName("Deve analisar redação com 4 rubricas CEFR e detectar conectivos de coesão")
    @WithMockUser(username = "writer_scholar_mock@example.com", roles = {"STUDENT"})
    void shouldAnalyzeWritingWithRubricsAndConnectors() throws Exception {
        String essay = """
                Dear Vice President Anderson,
                I am writing to provide a transparent update regarding our cloud deployment timeline.
                Furthermore, we experienced unexpected hardware bottlenecks from our infrastructure provider.
                Consequently, we must extend the deliverable deadline by three weeks to properly mitigate system risks.
                We have reallocated senior engineers to guarantee high reliability.
                Sincerely,
                Senior Project Manager
                """;

        String payload = String.format("""
                {
                    "promptId": "wp-business-delay",
                    "studentText": "%s",
                    "writingTimeSeconds": 180
                }
                """, essay.replace("\n", "\\n"));

        mockMvc.perform(post("/api/v1/writing/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overallScore", greaterThan(50)))
                .andExpect(jsonPath("$.rubricScores", hasSize(4)))
                .andExpect(jsonPath("$.rubricScores[0].dimensionName", is("Task Achievement")))
                .andExpect(jsonPath("$.rubricScores[1].dimensionName", is("Coherence & Cohesion")))
                .andExpect(jsonPath("$.cohesionConnectorsDetected", hasItem("furthermore")))
                .andExpect(jsonPath("$.cohesionConnectorsDetected", hasItem("consequently")));
    }
}
