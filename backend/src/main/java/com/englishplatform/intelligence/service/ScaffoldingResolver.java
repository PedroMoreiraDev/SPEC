package com.englishplatform.intelligence.service;

import com.englishplatform.intelligence.domain.ActivityType;
import com.englishplatform.intelligence.domain.InteractionChannel;
import com.englishplatform.intelligence.domain.ScaffoldingLevel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * Autoridade central de resolução de Scaffolding (suporte pedagógico).
 * O servidor é a autoridade exclusiva sobre o nível de autonomia;
 * declarações livres do cliente são desconsideradas e sobrepostas por
 * regras estruturais e metadados verificáveis da interação.
 */
@Slf4j
@Component
public class ScaffoldingResolver {

    /**
     * Resolve com autoridade determinística o nível de suporte pedagógico efetivo.
     * O frontend JAMAIS pode forçar AUTONOMOUS via payload.
     */
    public ScaffoldingLevel resolveScaffoldingLevel(
            ActivityType activityType,
            InteractionChannel channel,
            String contextSource,
            int hintsUsed,
            boolean modelProvided,
            boolean translationProvided,
            ScaffoldingLevel rawClientScaffolding
    ) {
        if (activityType == null) {
            return ScaffoldingLevel.NOT_RECORDED;
        }

        // 1. Salvaguarda de Intervenção: Presença de modelo, tradução ou dicas impede AUTONOMOUS
        if (modelProvided) {
            return (activityType == ActivityType.LESSON) 
                    ? ScaffoldingLevel.FULL_SCAFFOLDING 
                    : ScaffoldingLevel.GUIDED;
        }

        if (translationProvided) {
            return ScaffoldingLevel.GUIDED;
        }

        if (hintsUsed >= 2) {
            return ScaffoldingLevel.GUIDED;
        }

        if (hintsUsed == 1) {
            return ScaffoldingLevel.LIGHT_SUPPORT;
        }

        // 2. Classificação baseada na natureza estrutural da atividade
        switch (activityType) {
            case MULTIPLE_CHOICE:
            case CLOZE:
            case SRS_REVIEW:
                // Seleção ou preenchimento de opções: suporte inerente
                return ScaffoldingLevel.GUIDED;

            case LESSON:
                // Lição estruturada com texto ou reprodução (Read Aloud / Shadowing)
                return ScaffoldingLevel.FULL_SCAFFOLDING;

            case SYNTAX_RECONSTRUCTION:
                // Manipulação sintática guiada
                return ScaffoldingLevel.LIGHT_SUPPORT;

            case SPEAKING_SIMULATION:
                // Simulação com roteiro pré-definido
                return ScaffoldingLevel.LIGHT_SUPPORT;

            case MISTAKE_DRILL:
                // Exercício focado em correção de erro anterior
                return ScaffoldingLevel.GUIDED;

            case OPEN_WRITING:
                // Escrita autônoma legítima: apenas em ambientes auditados pelo servidor de geração livre
                if ("TUTOR_SESSION".equalsIgnoreCase(contextSource) || "WRITING_STUDIO".equalsIgnoreCase(contextSource)) {
                    return ScaffoldingLevel.AUTONOMOUS;
                }
                // Se o contexto for genérico, não auditado ou desconhecido, mantém conservadoramente NOT_RECORDED
                if (contextSource == null || contextSource.isBlank() || "DIRECT_ASSESSMENT".equalsIgnoreCase(contextSource)) {
                    return ScaffoldingLevel.NOT_RECORDED;
                }
                return ScaffoldingLevel.LIGHT_SUPPORT;

            case ORAL_CONVERSATION:
                // Diálogo livre sob pressão temporal com o Tutor IA em sessão auditada
                if ("TUTOR_SESSION".equalsIgnoreCase(contextSource) || "VOICE_CALL".equalsIgnoreCase(contextSource)) {
                    return ScaffoldingLevel.AUTONOMOUS;
                }
                if (contextSource == null || contextSource.isBlank() || "DIRECT_ASSESSMENT".equalsIgnoreCase(contextSource)) {
                    return ScaffoldingLevel.NOT_RECORDED;
                }
                return ScaffoldingLevel.LIGHT_SUPPORT;

            default:
                log.warn("ActivityType desconhecido '{}'. Atribuindo NOT_RECORDED.", activityType);
                return ScaffoldingLevel.NOT_RECORDED;
        }
    }

    /**
     * Sobrecarga de conveniência passando metadados de suporte.
     */
    public ScaffoldingLevel resolveScaffoldingLevel(
            ActivityType activityType,
            InteractionChannel channel,
            String contextSource,
            ScaffoldingLevel rawClientScaffolding
    ) {
        return resolveScaffoldingLevel(activityType, channel, contextSource, 0, false, false, rawClientScaffolding);
    }
}
