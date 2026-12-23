package com.englishplatform.intelligence.domain;

/**
 * Nível de suporte pedagógico (scaffolding) oferecido ao aluno antes ou durante a interação.
 * Utilizado pelo Learning Intelligence Engine para distinguir produções comunicativas
 * autônomas de repetições guiadas ou leitura de conteúdo fornecido.
 */
public enum ScaffoldingLevel {
    /**
     * Evidência histórica legada ou interação sem registro confiável de suporte pedagógico.
     * Padrão conservador para migrações e retrocompatibilidade (nunca promove a AUTONOMOUS).
     */
    NOT_RECORDED,

    /**
     * Produção comunicativa 100% independente e espontânea, sem palavras-chave,
     * sem modelo estrutural na tela e sem opções fechadas fornecidas.
     */
    AUTONOMOUS,

    /**
     * Apoio contextual mínimo ou conceitual (ex: imagem disparadora, tema ou intenção
     * comunicativa sugerida), sem pistas gramaticais ou lexicais explícitas.
     */
    LIGHT_SUPPORT,

    /**
     * Suporte parcial fornecido (ex: início de sentença fornecido, banco de palavras
     * de apoio, prompts com restrições sintáticas ou tradução parcial de apoio).
     */
    GUIDED,

    /**
     * Suporte total ou reprodução (ex: Read Aloud de texto exibido na íntegra,
     * Shadowing de áudio imediato, repetição coral ou resposta assistida por IA).
     * Não comprova autonomia de recuperação léxico-gramatical sob pressão.
     */
    FULL_SCAFFOLDING
}
