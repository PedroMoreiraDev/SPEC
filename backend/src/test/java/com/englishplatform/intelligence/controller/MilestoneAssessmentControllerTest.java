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
class MilestoneAssessmentControllerTest {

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
        String email = "cert_candidate_" + UUID.randomUUID() + "@example.com";
        testUser = userRepository.save(User.builder()
                .email(email)
                .passwordHash("hashed_password")
                .fullName("Certification Candidate")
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
    @DisplayName("Deve listar os 4 exames formais de marcos CEFR (A1, A2, B1, B2)")
    @WithMockUser(roles = {"STUDENT"})
    void shouldListMilestoneAssessments() throws Exception {
        mockMvc.perform(get("/api/v1/assessments")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(4)))
                .andExpect(jsonPath("$[0].targetCefr", is("A1")))
                .andExpect(jsonPath("$[0].totalQuestions", is(4)))
                .andExpect(jsonPath("$[0].passingScorePercentage", is(70)))
                .andExpect(jsonPath("$[1].targetCefr", is("A2")))
                .andExpect(jsonPath("$[1].totalQuestions", is(4)))
                .andExpect(jsonPath("$[2].targetCefr", is("B1")))
                .andExpect(jsonPath("$[3].targetCefr", is("B2")));
    }

    @Test
    @DisplayName("Deve carregar exame com questões divididas por seções")
    @WithMockUser(roles = {"STUDENT"})
    void shouldGetAssessmentById() throws Exception {
        mockMvc.perform(get("/api/v1/assessments/exam-b1-milestone")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is("exam-b1-milestone")))
                .andExpect(jsonPath("$.targetCefr", is("B1")))
                .andExpect(jsonPath("$.questions", hasSize(greaterThanOrEqualTo(4))));
    }

    @Test
    @DisplayName("Deve submeter exame com aprovação e emitir Certificado Oficial com código de autenticidade")
    @WithMockUser(username = "cert_candidate_mock@example.com", roles = {"STUDENT"})
    void shouldSubmitAssessmentAndIssueCertificateWhenPassed() throws Exception {
        String payload = """
                {
                    "assessmentId": "exam-b1-milestone",
                    "answers": {
                        "q-b1-list-1": 1,
                        "q-b1-read-1": 2,
                        "q-b1-gram-1": 1,
                        "q-b1-prag-1": 1
                    },
                    "timeSpentSeconds": 600
                }
                """;

        mockMvc.perform(post("/api/v1/assessments/exam-b1-milestone/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passed", is(true)))
                .andExpect(jsonPath("$.overallScore", is(100)))
                .andExpect(jsonPath("$.verificationCode", containsString("SPEC-B1-")))
                .andExpect(jsonPath("$.sectionScores.LISTENING", is(100)))
                .andExpect(jsonPath("$.sectionScores.READING", is(100)))
                .andExpect(jsonPath("$.sectionScores.GRAMMAR", is(100)))
                .andExpect(jsonPath("$.sectionScores.PRAGMATICS", is(100)));
    }

    @Test
    @DisplayName("Deve reprovar candidato quando pontuação for insuficiente")
    @WithMockUser(username = "cert_candidate_mock@example.com", roles = {"STUDENT"})
    void shouldFailAssessmentWhenScoreBelowThreshold() throws Exception {
        String payload = """
                {
                    "assessmentId": "exam-b1-milestone",
                    "answers": {
                        "q-b1-list-1": 0,
                        "q-b1-read-1": 0,
                        "q-b1-gram-1": 0,
                        "q-b1-prag-1": 0
                    },
                    "timeSpentSeconds": 120
                }
                """;

        mockMvc.perform(post("/api/v1/assessments/exam-b1-milestone/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passed", is(false)))
                .andExpect(jsonPath("$.overallScore", is(0)));
    }
}
