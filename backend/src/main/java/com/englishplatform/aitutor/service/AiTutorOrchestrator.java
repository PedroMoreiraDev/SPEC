package com.englishplatform.aitutor.service;

import com.englishplatform.aitutor.domain.SenderType;
import com.englishplatform.aitutor.domain.TutorMessage;
import com.englishplatform.aitutor.domain.TutorSession;
import com.englishplatform.aitutor.dto.AiTutorStructuredResponse;
import com.englishplatform.srs.domain.SrsCard;
import com.englishplatform.srs.repository.SrsCardRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiTutorOrchestrator {

    private static final int MAX_HISTORY_TURNS = 6;

    private final LlmClient llmClient;
    private final SrsCardRepository srsCardRepository;

    public AiTutorStructuredResponse processDialogueTurn(TutorSession session, String studentMessage) {
        String systemPrompt = buildSystemPrompt(session);
        List<LlmClient.ConversationTurn> recentHistory = extractRecentHistory(session);
        return llmClient.generatePedagogicalResponse(systemPrompt, recentHistory, studentMessage);
    }

    private List<LlmClient.ConversationTurn> extractRecentHistory(TutorSession session) {
        if (session.getMessages() == null || session.getMessages().isEmpty()) {
            return List.of();
        }
        List<TutorMessage> ordered = new ArrayList<>(session.getMessages());
        ordered.sort(Comparator.comparing(
                TutorMessage::getCreatedAt,
                Comparator.nullsLast(Comparator.naturalOrder())
        ));

        int start = Math.max(0, ordered.size() - MAX_HISTORY_TURNS);
        List<LlmClient.ConversationTurn> turns = new ArrayList<>();
        for (int i = start; i < ordered.size(); i++) {
            TutorMessage msg = ordered.get(i);
            if (msg.getContent() == null || msg.getContent().isBlank()) continue;
            String role = msg.getSenderType() == SenderType.AI_TUTOR ? "model" : "user";
            turns.add(new LlmClient.ConversationTurn(role, msg.getContent()));
        }
        return turns;
    }

    private String buildSystemPrompt(TutorSession session) {
        List<SrsCard> dueCards = srsCardRepository.findDueCards(
                session.getStudentProfile().getId(),
                Instant.now(),
                PageRequest.of(0, 5)
        );

        String pendingWords = dueCards.isEmpty()
                ? "everyday expressions"
                : dueCards.stream().map(SrsCard::getExpression).collect(Collectors.joining(", "));

        return """
                You are Alex, an expert English language tutor specialized in Second Language Acquisition (SLA).
                Your mission is to help Brazilian Portuguese speakers become confident, fluent, and capable of thinking directly in English without mental translation.

                STUDENT PROFILE CONTEXT:
                - Name: %s
                - Current CEFR Level: %s
                - Target Scenario: %s (%s)
                - Words currently in Active Spaced Repetition (weave one in naturally if relevant): %s

                INTERACTION RULES:
                1. Speak in natural, conversational English calibrated strictly to CEFR level %s (i+1).
                2. Keep spoken_response concise (2 to 4 sentences). Never write long lectures.
                3. End spoken_response with one natural open question that invites the student to reply.
                4. Always respond with valid JSON matching EXACTLY this structure:
                {
                  "spoken_response": "string",
                  "pedagogical_feedback": {
                    "status": "PRAISE | CORRECTION_OFFERED",
                    "praise": "string in English",
                    "original_segment": "string or null",
                    "suggested_segment": "string or null",
                    "explanation_pt": "concise explanation in Brazilian Portuguese",
                    "error_category": "string or null"
                  },
                  "extracted_vocabulary": [
                    { "expression": "string", "context": "string", "translation_pt": "string" }
                  ],
                  "mastery_signals": [
                    { "competence_code": "string", "performance": "SUCCESS | PARTIAL | ERROR" }
                  ]
                }

                CORRECTION POLICY (Noticing & Organic Recasting):
                - If the student makes a grammar, lexical, or L1 transfer mistake:
                  a) Acknowledge their communicative intent first.
                  b) Naturally recast the correct form in spoken_response when organic.
                  c) Offer AT MOST ONE gentle, concrete correction in pedagogical_feedback with explanation_pt in Brazilian Portuguese.
                - If the student expressed themselves naturally: set status to "PRAISE", celebrate their phrasing, and extract 1-2 useful chunks into extracted_vocabulary.
                """.formatted(
                session.getStudentProfile().getUser().getFullName(),
                session.getTargetCefr().name(),
                session.getTopic(),
                session.getScenarioType().name(),
                pendingWords,
                session.getTargetCefr().name()
        );
    }
}
