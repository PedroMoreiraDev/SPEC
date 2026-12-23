package com.englishplatform.intelligence.service;

import com.englishplatform.intelligence.domain.ActivityType;
import com.englishplatform.intelligence.domain.InteractionChannel;
import com.englishplatform.intelligence.domain.ScaffoldingLevel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ScaffoldingResolverTest {

    private ScaffoldingResolver resolver;

    @BeforeEach
    void setUp() {
        resolver = new ScaffoldingResolver();
    }

    @Test
    @DisplayName("Segurança Pedagógica: Deve rejeitar declaração de AUTONOMOUS do cliente para Múltipla Escolha e rebaixar para GUIDED")
    void shouldRejectClientClaimOfAutonomousForMultipleChoice() {
        ScaffoldingLevel result = resolver.resolveScaffoldingLevel(
                ActivityType.MULTIPLE_CHOICE,
                InteractionChannel.TEXT_INPUT,
                "LESSON",
                ScaffoldingLevel.AUTONOMOUS // Cliente tenta forjar autonomia
        );

        assertThat(result).isEqualTo(ScaffoldingLevel.GUIDED);
    }

    @Test
    @DisplayName("Segurança Pedagógica: Deve rebaixar Read Aloud em lição para FULL_SCAFFOLDING mesmo se cliente enviar AUTONOMOUS")
    void shouldRejectClientClaimOfAutonomousForLessonReadAloud() {
        ScaffoldingLevel result = resolver.resolveScaffoldingLevel(
                ActivityType.LESSON,
                InteractionChannel.AUDIO_OUTPUT,
                "LESSON_STEP",
                ScaffoldingLevel.AUTONOMOUS
        );

        assertThat(result).isEqualTo(ScaffoldingLevel.FULL_SCAFFOLDING);
    }

    @Test
    @DisplayName("Segurança Pedagógica: Deve rebaixar Cloze / Word Bank para GUIDED mesmo se cliente alegar AUTONOMOUS")
    void shouldRejectClientClaimOfAutonomousForCloze() {
        ScaffoldingLevel result = resolver.resolveScaffoldingLevel(
                ActivityType.CLOZE,
                InteractionChannel.TEXT_INPUT,
                "LESSON_STEP",
                ScaffoldingLevel.AUTONOMOUS
        );

        assertThat(result).isEqualTo(ScaffoldingLevel.GUIDED);
    }

    @Test
    @DisplayName("Segurança Pedagógica: Deve rebaixar para LIGHT_SUPPORT se 1 dica foi utilizada, mesmo se cliente alegar AUTONOMOUS")
    void shouldDowngradeToLightSupportWhenOneHintUsed() {
        ScaffoldingLevel result = resolver.resolveScaffoldingLevel(
                ActivityType.OPEN_WRITING,
                InteractionChannel.TEXT_INPUT,
                "TUTOR_SESSION",
                1,      // 1 dica utilizada
                false,  // modelProvided
                false,  // translationProvided
                ScaffoldingLevel.AUTONOMOUS // tentativa de manipulação
        );

        assertThat(result).isEqualTo(ScaffoldingLevel.LIGHT_SUPPORT);
    }

    @Test
    @DisplayName("Segurança Pedagógica: Deve rebaixar para GUIDED se 2 ou mais dicas foram utilizadas")
    void shouldDowngradeToGuidedWhenTwoOrMoreHintsUsed() {
        ScaffoldingLevel result = resolver.resolveScaffoldingLevel(
                ActivityType.OPEN_WRITING,
                InteractionChannel.TEXT_INPUT,
                "TUTOR_SESSION",
                2,
                false,
                false,
                ScaffoldingLevel.AUTONOMOUS
        );

        assertThat(result).isEqualTo(ScaffoldingLevel.GUIDED);
    }

    @Test
    @DisplayName("Segurança Pedagógica: Deve rebaixar para GUIDED se tradução de apoio foi fornecida")
    void shouldDowngradeToGuidedWhenTranslationProvided() {
        ScaffoldingLevel result = resolver.resolveScaffoldingLevel(
                ActivityType.ORAL_CONVERSATION,
                InteractionChannel.AUDIO_OUTPUT,
                "TUTOR_SESSION",
                0,
                false,
                true, // tradução fornecida
                ScaffoldingLevel.AUTONOMOUS
        );

        assertThat(result).isEqualTo(ScaffoldingLevel.GUIDED);
    }

    @Test
    @DisplayName("Segurança Pedagógica: Deve rebaixar para GUIDED se modelo de resposta foi fornecido em produção aberta")
    void shouldDowngradeToGuidedWhenModelProvided() {
        ScaffoldingLevel result = resolver.resolveScaffoldingLevel(
                ActivityType.OPEN_WRITING,
                InteractionChannel.TEXT_INPUT,
                "WRITING_STUDIO",
                0,
                true, // texto modelo fornecido na tela
                false,
                ScaffoldingLevel.AUTONOMOUS
        );

        assertThat(result).isEqualTo(ScaffoldingLevel.GUIDED);
    }

    @Test
    @DisplayName("Segurança Pedagógica: Deve rejeitar AUTONOMOUS e retornar NOT_RECORDED quando o contexto não for auditado pelo servidor")
    void shouldRejectAutonomousWhenContextSourceIsUnverified() {
        ScaffoldingLevel result = resolver.resolveScaffoldingLevel(
                ActivityType.OPEN_WRITING,
                InteractionChannel.TEXT_INPUT,
                "DIRECT_ASSESSMENT", // contexto genérico sem sessão auditada
                0,
                false,
                false,
                ScaffoldingLevel.AUTONOMOUS
        );

        assertThat(result).isEqualTo(ScaffoldingLevel.NOT_RECORDED);
    }

    @Test
    @DisplayName("Deve autorizar AUTONOMOUS para conversação oral livre em sessão auditada do Tutor IA sem suporte")
    void shouldAuthorizeAutonomousForOralConversationInTutorSession() {
        ScaffoldingLevel result = resolver.resolveScaffoldingLevel(
                ActivityType.ORAL_CONVERSATION,
                InteractionChannel.AUDIO_OUTPUT,
                "TUTOR_SESSION",
                0,
                false,
                false,
                null
        );

        assertThat(result).isEqualTo(ScaffoldingLevel.AUTONOMOUS);
    }

    @Test
    @DisplayName("Deve autorizar AUTONOMOUS para produção escrita aberta no Writing Studio sem suporte")
    void shouldAuthorizeAutonomousForOpenWritingInWritingStudio() {
        ScaffoldingLevel result = resolver.resolveScaffoldingLevel(
                ActivityType.OPEN_WRITING,
                InteractionChannel.TEXT_INPUT,
                "WRITING_STUDIO",
                0,
                false,
                false,
                null
        );

        assertThat(result).isEqualTo(ScaffoldingLevel.AUTONOMOUS);
    }

    @Test
    @DisplayName("Deve retornar NOT_RECORDED quando metadados forem nulos ou insuficientes")
    void shouldReturnNotRecordedWhenMetadataIsInsufficient() {
        ScaffoldingLevel result = resolver.resolveScaffoldingLevel(
                null,
                null,
                null,
                null
        );

        assertThat(result).isEqualTo(ScaffoldingLevel.NOT_RECORDED);
    }
}
