package com.englishplatform.intelligence.controller;

import com.englishplatform.auth.domain.User;
import com.englishplatform.auth.domain.UserRole;
import com.englishplatform.auth.repository.UserRepository;
import com.englishplatform.student.domain.CefrLevel;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.repository.StudentProfileRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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
class EnglishAdventureControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private User testUser;
    private StudentProfile studentProfile;

    @BeforeEach
    void setUp() {
        String email = "adventure_explorer_" + UUID.randomUUID() + "@example.com";
        testUser = userRepository.save(User.builder()
                .email(email)
                .passwordHash("hashed_password")
                .fullName("Adventure Explorer Student")
                .role(UserRole.ROLE_STUDENT)
                .active(true)
                .build());

        studentProfile = studentProfileRepository.save(StudentProfile.builder()
                .user(testUser)
                .currentCefrLevel(CefrLevel.B1)
                .dailyGoalMinutes(30)
                .build());
    }

    @Test
    @DisplayName("Deve listar aventuras interativas disponíveis com níveis CEFR")
    @WithMockUser(roles = {"STUDENT"})
    void shouldListAdventures() throws Exception {
        mockMvc.perform(get("/api/v1/adventures")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(3))))
                .andExpect(jsonPath("$[0].id", is("adv-heathrow-01")))
                .andExpect(jsonPath("$[0].title", containsString("Heathrow")))
                .andExpect(jsonPath("$[0].targetCefr", is("B1")));
    }

    @Test
    @DisplayName("Deve carregar detalhes de uma aventura específica")
    @WithMockUser(roles = {"STUDENT"})
    void shouldGetAdventureById() throws Exception {
        mockMvc.perform(get("/api/v1/adventures/adv-silicon-pitch")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is("adv-silicon-pitch")))
                .andExpect(jsonPath("$.targetCefr", is("B2")))
                .andExpect(jsonPath("$.genre", is("BUSINESS_NEGOTIATION")));
    }

    @Test
    @DisplayName("Deve carregar nó específico da narrativa da aventura")
    @WithMockUser(roles = {"STUDENT"})
    void shouldGetAdventureNode() throws Exception {
        mockMvc.perform(get("/api/v1/adventures/adv-heathrow-01/nodes/lost-property-desk")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nodeId", is("lost-property-desk")))
                .andExpect(jsonPath("$.characterName", is("Officer Davies")))
                .andExpect(jsonPath("$.choices", hasSize(2)))
                .andExpect(jsonPath("$.choices[0].choiceId", is("polite-inquiry")));
    }

    @Test
    @DisplayName("Deve processar decisão pragmática do aluno e ramificar narrativa")
    @WithMockUser(username = "adventure_explorer_mock@example.com", roles = {"STUDENT"})
    void shouldProcessPragmaticDecisionAndBranchStory() throws Exception {
        String payload = """
                {
                    "selectedChoiceId": "polite-inquiry",
                    "studentSpokenText": "Could you please check if a charcoal leather briefcase was handed in?",
                    "reactionTimeMs": 2400
                }
                """;

        mockMvc.perform(post("/api/v1/adventures/adv-heathrow-01/nodes/lost-property-desk/decide")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nextNode.nodeId", is("cctv-room")))
                .andExpect(jsonPath("$.usedTargetChunk", is(true)))
                .andExpect(jsonPath("$.pragmaticMatchScore", is(1.0)))
                .andExpect(jsonPath("$.feedbackTitle", containsString("Excelente")));
    }

    @Test
    @DisplayName("Deve persistir finais desbloqueados e histórico de sessão no banco via /progress e permitir reset preservando finais")
    @WithMockUser(username = "adventure_persist_user@example.com", roles = {"STUDENT"})
    void shouldPersistUnlockedEndingsAndResetSessionPreservingEndings() throws Exception {
        User persistUser = userRepository.save(User.builder()
                .email("adventure_persist_user@example.com")
                .passwordHash("hashed")
                .fullName("Persist Explorer")
                .role(UserRole.ROLE_STUDENT)
                .active(true)
                .build());
        studentProfileRepository.save(StudentProfile.builder()
                .user(persistUser)
                .currentCefrLevel(CefrLevel.B1)
                .dailyGoalMinutes(30)
                .build());

        // Passo 1 -> cctv-room (sessão ativa)
        mockMvc.perform(post("/api/v1/adventures/adv-heathrow-01/nodes/lost-property-desk/decide")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"selectedChoiceId\":\"polite-inquiry\",\"studentSpokenText\":\"Could you please check my briefcase?\",\"reactionTimeMs\":1200}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nextNode.nodeId", is("cctv-room")));

        mockMvc.perform(get("/api/v1/adventures/progress"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeSessionsByStory['adv-heathrow-01'].currentNodeId", is("cctv-room")))
                .andExpect(jsonPath("$.totalDecisionsMade", greaterThanOrEqualTo(1)));

        // Passo 2 -> gate-a14-intercept (Ato III — arco de 5 atos!)
        String body = mockMvc.perform(post("/api/v1/adventures/adv-heathrow-01/nodes/cctv-room/decide")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"selectedChoiceId\":\"collaborative-followup\",\"studentSpokenText\":\"Would you mind contacting Gate A14?\",\"reactionTimeMs\":1500}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nextNode.nodeId", is("gate-a14-intercept")))
                .andExpect(jsonPath("$.nextNode.isTerminal", is(false)))
                .andReturn().getResponse().getContentAsString();

        JsonNode currentNode = objectMapper.readTree(body).get("nextNode");
        int steps = 2;
        while (!currentNode.get("isTerminal").asBoolean() && steps < 10) {
            JsonNode firstChoice = currentNode.get("choices").get(0);
            String req = objectMapper.writeValueAsString(java.util.Map.of(
                    "selectedChoiceId", firstChoice.get("choiceId").asText(),
                    "studentSpokenText", firstChoice.get("spokenPrompt").asText(),
                    "reactionTimeMs", 1500
            ));
            String nextResp = mockMvc.perform(post("/api/v1/adventures/adv-heathrow-01/nodes/" + currentNode.get("nodeId").asText() + "/decide")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(req))
                    .andExpect(status().isOk())
                    .andReturn().getResponse().getContentAsString();
            currentNode = objectMapper.readTree(nextResp).get("nextNode");
            steps++;
        }

        String finalEndingId = currentNode.get("nodeId").asText();
        org.assertj.core.api.Assertions.assertThat(steps).isGreaterThanOrEqualTo(5);
        org.assertj.core.api.Assertions.assertThat(currentNode.get("isTerminal").asBoolean()).isTrue();

        mockMvc.perform(get("/api/v1/adventures/progress"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unlockedEndingsByStory['adv-heathrow-01']", hasItem(finalEndingId)))
                .andExpect(jsonPath("$.totalEndingsUnlocked", is(1)));

        // Reset mantém os finais desbloqueados intactos
        mockMvc.perform(post("/api/v1/adventures/adv-heathrow-01/reset"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/adventures/progress"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unlockedEndingsByStory['adv-heathrow-01']", hasItem(finalEndingId)));
    }
}
