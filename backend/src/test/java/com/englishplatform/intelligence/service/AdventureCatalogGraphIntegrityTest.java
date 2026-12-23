package com.englishplatform.intelligence.service;

import com.englishplatform.intelligence.dto.adventure.AdventureChoiceDto;
import com.englishplatform.intelligence.dto.adventure.AdventureNodeDto;
import com.englishplatform.intelligence.dto.adventure.AdventureStoryDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class AdventureCatalogGraphIntegrityTest {

    @Autowired
    private EnglishAdventureService adventureService;

    @Test
    @DisplayName("Todas as 20 histórias devem ter grafos válidos, chunks coerentes, >=11 nós e profundidade >=4 decisões sem finais abruptos")
    void allTwentyStoriesShouldHaveDeepCohesiveGraphsWithNoBrokenLinksOrAbruptEndings() {
        List<AdventureStoryDto> stories = adventureService.listStories();
        Map<String, Map<String, AdventureNodeDto>> catalog = adventureService.getNodeCatalogSnapshot();

        assertThat(stories).hasSize(20);

        List<String> violations = new ArrayList<>();

        for (AdventureStoryDto story : stories) {
            Map<String, AdventureNodeDto> nodes = catalog.get(story.id());
            if (nodes == null || nodes.isEmpty()) {
                violations.add(story.id() + ": missing node map");
                continue;
            }
            if (nodes.size() < 11) {
                violations.add(story.id() + ": only " + nodes.size() + " nodes (expected >= 11)");
            }
            if (!nodes.containsKey(story.initialNodeId())) {
                violations.add(story.id() + ": missing initialNodeId " + story.initialNodeId());
                continue;
            }

            // Check every node and choice
            for (AdventureNodeDto node : nodes.values()) {
                if (node.isTerminal()) {
                    if (!node.choices().isEmpty()) {
                        violations.add(story.id() + ":" + node.nodeId() + " is terminal but still has choices");
                    }
                } else {
                    if (node.choices().size() < 2) {
                        violations.add(story.id() + ":" + node.nodeId() + " has fewer than 2 choices");
                    }
                    for (AdventureChoiceDto choice : node.choices()) {
                        if (!nodes.containsKey(choice.nextNodeId())) {
                            violations.add(story.id() + ":" + node.nodeId() + " choice " + choice.choiceId()
                                    + " points to missing node " + choice.nextNodeId());
                        }
                        String spoken = choice.spokenPrompt() != null ? choice.spokenPrompt().toLowerCase() : "";
                        String chunk = choice.targetChunk() != null ? choice.targetChunk().toLowerCase() : "";
                        if (chunk.isBlank() || !spoken.contains(chunk)) {
                            violations.add(story.id() + ":" + node.nodeId() + " choice " + choice.choiceId()
                                    + " targetChunk '" + choice.targetChunk() + "' not in spokenPrompt");
                        }
                    }
                }
            }

            // BFS shortest distance from initialNodeId to all reachable terminals
            Map<String, Integer> minDepth = new HashMap<>();
            Queue<String> queue = new ArrayDeque<>();
            minDepth.put(story.initialNodeId(), 0);
            queue.add(story.initialNodeId());

            Set<String> reachableTerminals = new HashSet<>();
            int shortestTerminalDepth = Integer.MAX_VALUE;

            while (!queue.isEmpty()) {
                String currentId = queue.poll();
                int depth = minDepth.get(currentId);
                AdventureNodeDto node = nodes.get(currentId);
                if (node == null) continue;

                if (node.isTerminal()) {
                    reachableTerminals.add(currentId);
                    shortestTerminalDepth = Math.min(shortestTerminalDepth, depth);
                } else {
                    for (AdventureChoiceDto choice : node.choices()) {
                        if (!minDepth.containsKey(choice.nextNodeId())) {
                            minDepth.put(choice.nextNodeId(), depth + 1);
                            queue.add(choice.nextNodeId());
                        }
                    }
                }
            }

            if (reachableTerminals.size() < 3) {
                violations.add(story.id() + ": only " + reachableTerminals.size() + " reachable endings (expected >= 3)");
            }
            if (shortestTerminalDepth < 4) {
                violations.add(story.id() + ": shortest path to ending is only " + shortestTerminalDepth
                        + " decisions (expected >= 4 — no abrupt Turn 1-3 endings!)");
            }
        }

        assertThat(violations)
                .withFailMessage("Graph integrity violations found:\n - %s", String.join("\n - ", violations))
                .isEmpty();
    }
}
