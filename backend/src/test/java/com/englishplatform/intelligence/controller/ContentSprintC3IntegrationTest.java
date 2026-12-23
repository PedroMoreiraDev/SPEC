package com.englishplatform.intelligence.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ContentSprintC3IntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("Listening Lab deve disponibilizar 9 áudios cobrindo A1, A2, B1 e B2")
    @WithMockUser(roles = {"STUDENT"})
    void shouldExposeNineListeningExercisesAcrossA1ToB2() throws Exception {
        mockMvc.perform(get("/api/v1/listening/exercises").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(9)))
                .andExpect(jsonPath("$[*].cefrLevel", hasItems("A1", "A2", "B1", "B2")));
    }

    @Test
    @DisplayName("Think in English deve disponibilizar 10 drills cobrindo A1, A2, B1 e B2")
    @WithMockUser(roles = {"STUDENT"})
    void shouldExposeTenDirectAssociationDrillsAcrossA1ToB2() throws Exception {
        mockMvc.perform(get("/api/v1/direct-association/challenges").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(10)))
                .andExpect(jsonPath("$[*].targetCefr", hasItems("A1", "A2", "B1", "B2")));
    }

    @Test
    @DisplayName("Adventures deve conter 20 histórias em 5 atos (A1 a C2), incluindo 'First Morning in Dublin' completa")
    @WithMockUser(roles = {"STUDENT"})
    void shouldExposeA1DublinAdventureWithoutDuplicateViennaAndPlayThrough() throws Exception {
        mockMvc.perform(get("/api/v1/adventures").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(20)))
                .andExpect(jsonPath("$[*].id", hasItems(
                        "adv-dublin-morning",
                        "adv-kingdom-of-ashes",
                        "adv-last-signal-earth",
                        "adv-thirty-days-fall",
                        "adv-rise-of-emperor",
                        "adv-lost-city-eldoria",
                        "adv-operation-black-mirror",
                        "adv-house-that-remembers",
                        "adv-letters-never-sent",
                        "adv-terrible-week-london",
                        "adv-beyond-reasonable-doubt",
                        "adv-ashes-chronicles-ep2",
                        "adv-black-mirror-ep2",
                        "adv-europa-echoes-ep2",
                        "adv-old-bailey-appeal-ep2"
                )))
                .andExpect(jsonPath("$[*].id", not(hasItem("adv-vienna-express"))))
                .andExpect(jsonPath("$[*].genre", hasItems(
                        "FANTASY",
                        "SCI_FI",
                        "SURVIVAL",
                        "HISTORICAL",
                        "ADVENTURE",
                        "ESPIONAGE",
                        "HORROR",
                        "ROMANCE_DRAMA",
                        "COMEDY_SLICE_OF_LIFE",
                        "CRIME_LEGAL"
                )))
                .andExpect(jsonPath("$[*].targetCefr", hasItems("A1", "A2", "B1", "B2", "C1", "C2")));

        // Turno 1: pedir direções -> breakfast-cafe-counter
        mockMvc.perform(post("/api/v1/adventures/adv-dublin-morning/nodes/bus-plaza-arrival/decide")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"selectedChoiceId\":\"polite-directions\",\"studentSpokenText\":\"Good morning! Excuse me, is there a nice café near Ha'penny Bridge?\",\"reactionTimeMs\":1800}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nextNode.nodeId", is("breakfast-cafe-counter")))
                .andExpect(jsonPath("$.usedTargetChunk", is(true)));

        // Percorre os 5 atos completos até o desfecho final
        PlaythroughResult result = playToEnding("adv-dublin-morning", "breakfast-cafe-counter", 1);
        assertThat(result.decisions()).isGreaterThanOrEqualTo(5);
        assertThat(result.terminalNode().get("isTerminal").asBoolean()).isTrue();
    }

    @Test
    @DisplayName("Nova história C2 Ep. 2 ('Black Mirror: Vienna Protocol') deve percorrer 5 atos até desfecho e ler progresso sem erro JSON")
    @WithMockUser(roles = {"STUDENT"})
    void shouldPlayThroughC2SequelAndReadProgressCleanly() throws Exception {
        PlaythroughResult result = playToEnding("adv-black-mirror-ep2", "vienna-cipher-colonnade", 0);
        assertThat(result.decisions()).isGreaterThanOrEqualTo(5);
        assertThat(result.terminalNode().get("isTerminal").asBoolean()).isTrue();

        mockMvc.perform(get("/api/v1/adventures/progress").accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Nova história de Fantasia A2 ('The Last Kingdom of Ashes') deve percorrer 5 atos completos até desfecho ouro")
    @WithMockUser(roles = {"STUDENT"})
    void shouldPlayThroughFantasyAdventureToGoldenEnding() throws Exception {
        PlaythroughResult result = playToEnding("adv-kingdom-of-ashes", "citadel-war-council", 0);
        assertThat(result.decisions()).isGreaterThanOrEqualTo(5);
        assertThat(result.terminalNode().get("isTerminal").asBoolean()).isTrue();
        assertThat(result.terminalNode().get("resolutionType").asText()).isEqualTo("VICTORY_DEAL");
    }

    private PlaythroughResult playToEnding(String storyId, String startNodeId, int initialDecisions) throws Exception {
        String firstBody = mockMvc.perform(get("/api/v1/adventures/" + storyId + "/nodes/" + startNodeId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);

        JsonNode current = objectMapper.readTree(firstBody);
        int decisions = initialDecisions;

        while (!current.get("isTerminal").asBoolean() && decisions < 12) {
            JsonNode choice = current.get("choices").get(0);
            String payload = objectMapper.writeValueAsString(Map.of(
                    "selectedChoiceId", choice.get("choiceId").asText(),
                    "studentSpokenText", choice.get("spokenPrompt").asText(),
                    "reactionTimeMs", 1800
            ));
            String resp = mockMvc.perform(post("/api/v1/adventures/" + storyId + "/nodes/" + current.get("nodeId").asText() + "/decide")
                            .contentType(MediaType.APPLICATION_JSON)
                            .characterEncoding("UTF-8")
                            .content(payload))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.usedTargetChunk", is(true)))
                    .andReturn().getResponse().getContentAsString(StandardCharsets.UTF_8);
            current = objectMapper.readTree(resp).get("nextNode");
            decisions++;
        }

        return new PlaythroughResult(decisions, current);
    }

    private record PlaythroughResult(int decisions, JsonNode terminalNode) {}
}
