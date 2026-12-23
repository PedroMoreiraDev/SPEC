package com.englishplatform.aitutor.service;

import com.englishplatform.aitutor.domain.ScenarioType;
import com.englishplatform.aitutor.domain.SenderType;
import com.englishplatform.aitutor.domain.TutorMessage;
import com.englishplatform.aitutor.domain.TutorSession;
import com.englishplatform.aitutor.dto.*;
import com.englishplatform.aitutor.repository.TutorMessageRepository;
import com.englishplatform.aitutor.repository.TutorSessionRepository;
import com.englishplatform.student.domain.CefrLevel;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.repository.StudentProfileRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TutorSessionService {

    private final TutorSessionRepository sessionRepository;
    private final TutorMessageRepository messageRepository;
    private final StudentProfileRepository profileRepository;
    private final AiTutorOrchestrator orchestrator;
    private final SttClient sttClient;
    private final TtsClient ttsClient;
    private final ObjectMapper objectMapper;

    @Transactional
    public TutorSessionDto createSession(UUID profileId, CreateSessionRequest request) {
        StudentProfile profile = profileRepository.findById(profileId)
                .orElseThrow(() -> new NoSuchElementException("Perfil de estudante não encontrado."));

        CefrLevel targetCefr = request.getTargetCefr() != null
                ? request.getTargetCefr()
                : profile.getCurrentCefrLevel();

        TutorSession session = TutorSession.builder()
                .studentProfile(profile)
                .scenarioType(request.getScenarioType())
                .topic(request.getTopic())
                .targetCefr(targetCefr)
                .build();

        TutorSession savedSession = sessionRepository.save(session);
        return toSessionDto(savedSession);
    }

    @Transactional(readOnly = true)
    public TutorSessionDto getSessionDetails(UUID profileId, UUID sessionId) {
        TutorSession session = sessionRepository.findWithMessagesById(sessionId)
                .orElseThrow(() -> new NoSuchElementException("Sessão não encontrada: " + sessionId));

        if (!session.getStudentProfile().getId().equals(profileId)) {
            throw new IllegalArgumentException("Acesso negado para esta sessão.");
        }

        return toSessionDto(session);
    }

    @Transactional
    public TutorInteractionResponse processTextMessage(UUID profileId, UUID sessionId, String studentMessageText) {
        TutorSession session = sessionRepository.findWithMessagesById(sessionId)
                .orElseThrow(() -> new NoSuchElementException("Sessão não encontrada: " + sessionId));

        if (!session.getStudentProfile().getId().equals(profileId)) {
            throw new IllegalArgumentException("Acesso negado para esta sessão.");
        }

        // 1. Salvar mensagem do aluno
        TutorMessage studentMsg = TutorMessage.builder()
                .tutorSession(session)
                .senderType(SenderType.STUDENT)
                .content(studentMessageText.trim())
                .build();
        messageRepository.save(studentMsg);

        // 2. Orquestrar resposta da IA com System Prompt dinâmico
        AiTutorStructuredResponse aiResponse = orchestrator.processDialogueTurn(session, studentMessageText);

        // 3. Gerar áudio TTS da resposta falada
        String audioUrl = ttsClient.synthesizeSpeechToUrl(aiResponse.getSpokenResponse(), "alloy");

        Map<String, Object> feedbackMap = null;
        if (aiResponse.getPedagogicalFeedback() != null) {
            feedbackMap = objectMapper.convertValue(aiResponse.getPedagogicalFeedback(), new TypeReference<>() {});
        }

        // 4. Salvar mensagem do Tutor IA
        TutorMessage tutorMsg = TutorMessage.builder()
                .tutorSession(session)
                .senderType(SenderType.AI_TUTOR)
                .content(aiResponse.getSpokenResponse())
                .audioUrl(audioUrl)
                .pedagogicalFeedback(feedbackMap)
                .build();
        TutorMessage savedTutorMsg = messageRepository.save(tutorMsg);

        return TutorInteractionResponse.builder()
                .messageId(savedTutorMsg.getId())
                .spokenResponse(savedTutorMsg.getContent())
                .audioUrl(audioUrl)
                .pedagogicalFeedback(feedbackMap)
                .extractedVocabulary(aiResponse.getExtractedVocabulary())
                .createdAt(savedTutorMsg.getCreatedAt())
                .build();
    }

    @Transactional
    public TutorInteractionResponse processAudioMessage(UUID profileId, UUID sessionId, MultipartFile audioFile) {
        // Transcrever áudio via Gemini Multimodal STT
        String transcribedText = sttClient.transcribeAudio(audioFile);
        log.info("Áudio transcrito com sucesso: '{}'", transcribedText);

        TutorInteractionResponse response = processTextMessage(profileId, sessionId, transcribedText);
        response.setStudentTranscript(transcribedText);
        return response;
    }

    private TutorSessionDto toSessionDto(TutorSession session) {
        return TutorSessionDto.builder()
                .id(session.getId())
                .scenarioType(session.getScenarioType())
                .topic(session.getTopic())
                .targetCefr(session.getTargetCefr())
                .startedAt(session.getStartedAt())
                .endedAt(session.getEndedAt())
                .messages(session.getMessages().stream()
                        .map(msg -> TutorMessageDto.builder()
                                .id(msg.getId())
                                .senderType(msg.getSenderType())
                                .content(msg.getContent())
                                .audioUrl(msg.getAudioUrl())
                                .pedagogicalFeedback(msg.getPedagogicalFeedback())
                                .createdAt(msg.getCreatedAt())
                                .build())
                        .collect(Collectors.toList()))
                .build();
    }
}

