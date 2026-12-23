package com.englishplatform.intelligence.controller;

import com.englishplatform.auth.domain.User;
import com.englishplatform.auth.domain.UserRole;
import com.englishplatform.auth.repository.UserRepository;
import com.englishplatform.intelligence.domain.ErrorCategory;
import com.englishplatform.intelligence.domain.StudentFossilizedPattern;
import com.englishplatform.intelligence.repository.StudentFossilizedPatternRepository;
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
class MistakeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private StudentFossilizedPatternRepository fossilizedPatternRepository;

    private User testUser;
    private StudentProfile studentProfile;
    private StudentFossilizedPattern pattern;

    @BeforeEach
    void setUp() {
        testUser = userRepository.save(User.builder()
                .fullName("Mistake Student")
                .email("mistake.user@test.com")
                .passwordHash("hash")
                .role(UserRole.ROLE_STUDENT)
                .build());

        studentProfile = studentProfileRepository.save(StudentProfile.builder()
                .user(testUser)
                .currentCefrLevel(CefrLevel.A2)
                .dailyGoalMinutes(30)
                .build());

        pattern = fossilizedPatternRepository.save(StudentFossilizedPattern.builder()
                .studentProfile(studentProfile)
                .errorCategory(ErrorCategory.VERB_TENSE)
                .subCategory("THIRD_PERSON_SINGULAR_S")
                .errorRate(0.80f)
                .fossilized(true)
                .resolved(false)
                .consecutiveCorrectUses(2)
                .build());
    }

    @Test
    @WithMockUser(username = "mistake.user@test.com")
    @DisplayName("GET /api/v1/mistakes/patterns - Deve listar os padrões do aluno")
    void shouldListPatternsForStudent() throws Exception {
        mockMvc.perform(get("/api/v1/mistakes/patterns")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[0].subCategory", is("THIRD_PERSON_SINGULAR_S")))
                .andExpect(jsonPath("$[0].consecutiveCorrectUses", is(2)));
    }

    @Test
    @WithMockUser(username = "mistake.user@test.com")
    @DisplayName("GET /api/v1/mistakes/patterns/{id}/drill - Deve gerar exercício focado para o padrão fóssil")
    void shouldGenerateDrillForPattern() throws Exception {
        mockMvc.perform(get("/api/v1/mistakes/patterns/" + pattern.getId() + "/drill")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.patternId", is(pattern.getId().toString())))
                .andExpect(jsonPath("$.correctAnswer", is("works")))
                .andExpect(jsonPath("$.options", hasSize(4)));
    }

    @Test
    @WithMockUser(username = "mistake.user@test.com")
    @DisplayName("POST /api/v1/mistakes/patterns/{id}/practice - Deve aceitar resposta correta e incrementar acertos consecutivos")
    void shouldSubmitCorrectPracticeAnswer() throws Exception {
        String submissionJson = "{\"answer\": \"works\"}";

        mockMvc.perform(post("/api/v1/mistakes/patterns/" + pattern.getId() + "/practice")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(submissionJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.consecutiveCorrectUses", is(3))); // 2 + 1 = 3
    }
}
