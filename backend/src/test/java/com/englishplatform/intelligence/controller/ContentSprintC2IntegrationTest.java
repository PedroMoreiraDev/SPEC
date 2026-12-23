package com.englishplatform.intelligence.controller;

import com.englishplatform.curriculum.domain.Lesson;
import com.englishplatform.curriculum.repository.LessonRepository;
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

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ContentSprintC2IntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private LessonRepository lessonRepository;

    @Test
    @DisplayName("Deve detectar armadilhas de Portuglês (L1) na avaliação híbrida de produção")
    @WithMockUser(roles = {"STUDENT"})
    void shouldDetectBrazilianL1TrapsInProductionEvaluation() throws Exception {
        String payload = """
                {
                  "studentText": "Hello! I am with fever since yesterday. Have a pharmacy near here? I am agree we need medicine and water without gas.",
                  "contextPrompt": "Describe your symptoms and ask for directions to a pharmacy.",
                  "targetCefr": "A2",
                  "activityMode": "DIAGNOSTIC",
                  "expectedKeywords": ["fever", "pharmacy", "medicine"]
                }
                """;

        mockMvc.perform(post("/api/v1/intelligence/evaluate-production")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overallScore", greaterThan(0)))
                .andExpect(jsonPath("$.coachSummaryPtBr", not(emptyOrNullString())))
                .andExpect(jsonPath("$.l1TrapsDetected", hasSize(greaterThanOrEqualTo(3))))
                .andExpect(jsonPath("$.upgradedVersion", containsStringIgnoringCase("I have a fever")))
                .andExpect(jsonPath("$.upgradedVersion", containsStringIgnoringCase("still water")));
    }

    @Test
    @DisplayName("Deve avaliar produção da Etapa 8 de uma lição estruturada pelo endpoint dedicado")
    @WithMockUser(roles = {"STUDENT"})
    void shouldEvaluateLessonStepEightProduction() throws Exception {
        Lesson pharmacyLesson = lessonRepository.findAll().stream()
                .filter(l -> l.getTitle().contains("Pharmacy"))
                .findFirst()
                .orElseThrow();

        String payload = """
                {
                  "studentText": "Hello! I have a sore throat and a mild fever since yesterday. Could you recommend something over the counter? How often should I take it?"
                }
                """;

        mockMvc.perform(post("/api/v1/curriculum/lessons/" + pharmacyLesson.getId() + "/evaluate-production")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.overallScore", greaterThanOrEqualTo(75)))
                .andExpect(jsonPath("$.passed", is(true)))
                .andExpect(jsonPath("$.l1TrapsDetected", hasSize(0)))
                .andExpect(jsonPath("$.strengths", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    @DisplayName("Deve gerar artigo de imersão no Explore com vocabulário destacado e exercícios")
    @WithMockUser(roles = {"STUDENT"})
    void shouldGenerateExploreImmersionContent() throws Exception {
        String payload = """
                {
                  "topic": "Specialty Coffee Roasting",
                  "targetCefr": "B1"
                }
                """;

        mockMvc.perform(post("/api/v1/immersion/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", not(emptyOrNullString())))
                .andExpect(jsonPath("$.cefrLevel", is("B1")))
                .andExpect(jsonPath("$.paragraphs", hasSize(greaterThanOrEqualTo(3))))
                .andExpect(jsonPath("$.highlightedVocabulary", hasSize(greaterThanOrEqualTo(2))))
                .andExpect(jsonPath("$.exercises", hasSize(greaterThanOrEqualTo(1))));
    }
}
