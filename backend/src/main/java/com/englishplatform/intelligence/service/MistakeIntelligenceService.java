package com.englishplatform.intelligence.service;

import com.englishplatform.intelligence.domain.*;
import com.englishplatform.intelligence.dto.FossilizedPatternDto;
import com.englishplatform.intelligence.dto.RecordMistakeRequest;
import com.englishplatform.intelligence.dto.RecordOpportunityRequest;
import com.englishplatform.intelligence.repository.*;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.repository.StudentProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Subsistema de Mistake Intelligence & Detecção de Erros Fósseis (TASK-018).
 * Gerencia oportunidades linguísticas, ocorrências de desvios e projeções de fossilização
 * com recálculo determinístico e suporte a invalidação suave auditável.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MistakeIntelligenceService {

    public static final int FOSSILIZATION_THRESHOLD_OCCURRENCES = 3;
    public static final int FOSSILIZATION_WINDOW_DAYS = 7;
    public static final int RESOLUTION_CONSECUTIVE_SUCCESSES = 5;

    private static final List<OpportunityOutcome> VALID_OPPORTUNITY_OUTCOMES = List.of(
            OpportunityOutcome.SUCCESS,
            OpportunityOutcome.ERROR,
            OpportunityOutcome.VALID_VARIATION
    );

    private final StudentProfileRepository studentProfileRepository;
    private final CurriculumCompetenceRepository competenceRepository;
    private final StudentLanguageOpportunityRepository opportunityRepository;
    private final StudentMistakeOccurrenceRepository mistakeRepository;
    private final StudentFossilizedPatternRepository fossilizedPatternRepository;

    /**
     * Registra atomicamente uma oportunidade com resultado ERROR e o respectivo desvio,
     * atualizando deterministicamente a projeção de padrão fóssil do estudante.
     */
    @Transactional
    public FossilizedPatternDto recordMistake(RecordMistakeRequest request) {
        StudentProfile student = studentProfileRepository.findById(request.getStudentProfileId())
                .orElseThrow(() -> new NoSuchElementException("Student profile not found: " + request.getStudentProfileId()));

        CurriculumCompetence competence = competenceRepository.findById(request.getCompetenceId())
                .orElseThrow(() -> new NoSuchElementException("Curriculum competence not found: " + request.getCompetenceId()));

        // Idempotência estrita: se a chave já foi processada, retorna a projeção existente sem duplicar fato
        if (request.getIdempotencyKey() != null && !request.getIdempotencyKey().isBlank()) {
            Optional<StudentLanguageOpportunity> existing = opportunityRepository.findByStudentProfileIdAndIdempotencyKey(
                    student.getId(), request.getIdempotencyKey().trim());
            if (existing.isPresent()) {
                log.info("Idempotent mistake request detected for key '{}'. Returning existing pattern.", request.getIdempotencyKey());
                return getPatternDto(student.getId(), request.getSubCategory());
            }
        }

        // 1. Grava a oportunidade linguística (fato da tentativa com desvio)
        StudentLanguageOpportunity opportunity = StudentLanguageOpportunity.builder()
                .studentProfile(student)
                .competence(competence)
                .subCategory(request.getSubCategory().trim())
                .contextSource(request.getContextSource().trim())
                .sourceReferenceId(request.getSourceReferenceId())
                .idempotencyKey(request.getIdempotencyKey() != null ? request.getIdempotencyKey().trim() : null)
                .outcome(OpportunityOutcome.ERROR)
                .valid(true)
                .build();
        opportunityRepository.save(opportunity);

        // 2. Grava a ocorrência atômica do desvio com vínculo de integridade referencial
        StudentMistakeOccurrence mistake = StudentMistakeOccurrence.builder()
                .opportunity(opportunity)
                .studentProfile(student)
                .errorCategory(request.getErrorCategory())
                .subCategory(request.getSubCategory().trim())
                .originalSegment(request.getOriginalSegment().trim())
                .suggestedSegment(request.getSuggestedSegment().trim())
                .contextPhrase(request.getContextPhrase())
                .severity(request.getSeverity() != null ? request.getSeverity() : MistakeSeverity.MEDIUM)
                .evaluationConfidence(request.getEvaluationConfidence())
                .valid(true)
                .build();
        mistakeRepository.save(mistake);

        log.debug("Desvio gravado: aluno={} cat={} sub={} seg='{}'",
                student.getId(), request.getErrorCategory(), request.getSubCategory(), request.getOriginalSegment());

        // 3. Atualiza ou cria a projeção materializada de padrão fóssil
        return recalculatePattern(student, request.getErrorCategory(), request.getSubCategory().trim());
    }

    /**
     * Registra uma oportunidade de uso com sucesso (SUCCESS ou VALID_VARIATION),
     * incrementando a sequência de acertos e avaliando a superação do erro fóssil.
     */
    @Transactional
    public FossilizedPatternDto recordSuccessfulUsage(RecordOpportunityRequest request) {
        StudentProfile student = studentProfileRepository.findById(request.getStudentProfileId())
                .orElseThrow(() -> new NoSuchElementException("Student profile not found: " + request.getStudentProfileId()));

        CurriculumCompetence competence = competenceRepository.findById(request.getCompetenceId())
                .orElseThrow(() -> new NoSuchElementException("Curriculum competence not found: " + request.getCompetenceId()));

        if (request.getIdempotencyKey() != null && !request.getIdempotencyKey().isBlank()) {
            Optional<StudentLanguageOpportunity> existing = opportunityRepository.findByStudentProfileIdAndIdempotencyKey(
                    student.getId(), request.getIdempotencyKey().trim());
            if (existing.isPresent()) {
                log.info("Idempotent opportunity request detected for key '{}'. Returning existing pattern.", request.getIdempotencyKey());
                return getPatternDto(student.getId(), request.getSubCategory());
            }
        }

        StudentLanguageOpportunity opportunity = StudentLanguageOpportunity.builder()
                .studentProfile(student)
                .competence(competence)
                .subCategory(request.getSubCategory().trim())
                .contextSource(request.getContextSource().trim())
                .sourceReferenceId(request.getSourceReferenceId())
                .idempotencyKey(request.getIdempotencyKey() != null ? request.getIdempotencyKey().trim() : null)
                .outcome(request.getOutcome())
                .valid(true)
                .build();
        opportunityRepository.save(opportunity);

        Optional<StudentFossilizedPattern> optPattern = fossilizedPatternRepository
                .findByStudentProfileIdAndSubCategory(student.getId(), request.getSubCategory().trim());

        if (optPattern.isEmpty()) {
            return null; // Não há padrão negativo pré-existente
        }

        StudentFossilizedPattern pattern = optPattern.get();
        pattern.setConsecutiveCorrectUses(pattern.getConsecutiveCorrectUses() + 1);

        // Se atingir limiar pedagógico consecutivo de superação, marca como resolvido
        if (pattern.getConsecutiveCorrectUses() >= RESOLUTION_CONSECUTIVE_SUCCESSES) {
            pattern.setResolved(true);
            pattern.setResolvedAt(Instant.now());
            log.info("Padrão fóssil SUPERADO: aluno={} sub={} consec={}",
                    student.getId(), pattern.getSubCategory(), pattern.getConsecutiveCorrectUses());
        }

        return updatePatternMetrics(student, pattern);
    }

    /**
     * Invalidação suave auditável: desativa uma ocorrência de erro e recalcula
     * o padrão fóssil correspondente a partir do histórico expurgado.
     */
    @Transactional
    public FossilizedPatternDto invalidateMistake(UUID mistakeOccurrenceId, String reason, String invalidatedBy) {
        StudentMistakeOccurrence mistake = mistakeRepository.findById(mistakeOccurrenceId)
                .orElseThrow(() -> new NoSuchElementException("Mistake occurrence not found: " + mistakeOccurrenceId));

        mistake.setValid(false);
        mistake.setInvalidatedAt(Instant.now());
        mistake.setInvalidatedBy(invalidatedBy != null ? invalidatedBy : "SYSTEM");
        mistake.setInvalidationReason(reason);
        mistakeRepository.save(mistake);

        if (mistake.getOpportunity() != null) {
            StudentLanguageOpportunity opp = mistake.getOpportunity();
            opp.setValid(false);
            opportunityRepository.save(opp);
        }

        log.warn("Desvio {} invalidado por '{}'. Motivo: '{}'. Recalculando padrão fóssil.",
                mistakeOccurrenceId, invalidatedBy, reason);

        return recalculatePattern(mistake.getStudentProfile(), mistake.getErrorCategory(), mistake.getSubCategory());
    }

    /**
     * Recalcula deterministicamente todas as contagens e taxas do padrão fóssil.
     */
    @Transactional
    public FossilizedPatternDto recalculatePattern(StudentProfile student, ErrorCategory errorCategory, String subCategory) {
        StudentFossilizedPattern pattern = fossilizedPatternRepository
                .findByStudentProfileIdAndSubCategory(student.getId(), subCategory)
                .orElseGet(() -> StudentFossilizedPattern.builder()
                        .studentProfile(student)
                        .errorCategory(errorCategory)
                        .subCategory(subCategory)
                        .firstDetectedAt(Instant.now())
                        .build());

        pattern.setLastDetectedAt(Instant.now());
        pattern.setConsecutiveCorrectUses(0);
        pattern.setResolved(false);
        pattern.setResolvedAt(null);

        return updatePatternMetrics(student, pattern);
    }

    private FossilizedPatternDto updatePatternMetrics(StudentProfile student, StudentFossilizedPattern pattern) {
        String subCategory = pattern.getSubCategory();

        long validMistakes = mistakeRepository
                .countByStudentProfileIdAndSubCategoryAndValidTrue(student.getId(), subCategory);

        long validOpportunities = opportunityRepository
                .countByStudentProfileIdAndSubCategoryAndValidTrueAndOutcomeIn(student.getId(), subCategory, VALID_OPPORTUNITY_OUTCOMES);

        Instant sevenDaysAgo = Instant.now().minus(FOSSILIZATION_WINDOW_DAYS, ChronoUnit.DAYS);
        long mistakesInLast7Days = mistakeRepository
                .countByStudentProfileIdAndSubCategoryAndValidTrueAndCreatedAtAfter(student.getId(), subCategory, sevenDaysAgo);

        // Regra Pedagógica: Fóssil se >= 3 desvios na janela móvel de 7 dias
        boolean isFossilized = (mistakesInLast7Days >= FOSSILIZATION_THRESHOLD_OCCURRENCES);

        float errorRate = validOpportunities > 0
                ? (float) validMistakes / (float) validOpportunities
                : 1.0f;

        pattern.setOccurrenceCount((int) validMistakes);
        pattern.setOpportunityCount((int) validOpportunities);
        pattern.setErrorRate(errorRate);
        pattern.setFossilized(isFossilized);

        StudentFossilizedPattern saved = fossilizedPatternRepository.save(pattern);

        log.debug("Padrão atualizado: aluno={} sub={} erros={} opps={} rate={} fossil={}",
                student.getId(), subCategory, validMistakes, validOpportunities, errorRate, isFossilized);

        return toDto(saved);
    }

    /**
     * Retorna a lista de padrões fósseis ativos (não resolvidos) do estudante.
     */
    @Transactional(readOnly = true)
    public List<FossilizedPatternDto> getActiveFossilizedPatterns(UUID studentProfileId) {
        return fossilizedPatternRepository
                .findByStudentProfileIdAndFossilizedTrueAndResolvedFalse(studentProfileId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Retorna o DTO de um padrão ou null se não existir.
     */
    @Transactional(readOnly = true)
    public FossilizedPatternDto getPatternDto(UUID studentProfileId, String subCategory) {
        return fossilizedPatternRepository
                .findByStudentProfileIdAndSubCategory(studentProfileId, subCategory)
                .map(this::toDto)
                .orElse(null);
    }

    /**
     * Retorna o histórico de ocorrências ativas de uma subcategoria.
     */
    @Transactional(readOnly = true)
    public List<StudentMistakeOccurrence> getMistakesBySubCategory(UUID studentProfileId, String subCategory) {
        return mistakeRepository.findByStudentProfileIdAndSubCategoryAndValidTrue(studentProfileId, subCategory);
    }

    /**
     * Retorna a lista de todos os padrões fósseis (ativos ou resolvidos) do estudante.
     */
    @Transactional(readOnly = true)
    public List<FossilizedPatternDto> getAllPatterns(UUID studentProfileId) {
        return fossilizedPatternRepository
                .findByStudentProfileIdOrderByLastDetectedAtDesc(studentProfileId)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Retorna a lista das ocorrências de desvios mais recentes do estudante.
     */
    @Transactional(readOnly = true)
    public List<com.englishplatform.intelligence.dto.MistakeOccurrenceDto> getRecentMistakes(UUID studentProfileId, int limit) {
        return mistakeRepository.findByStudentProfileIdAndValidTrueOrderByCreatedAtDesc(studentProfileId)
                .stream()
                .limit(Math.min(limit, 50))
                .map(m -> com.englishplatform.intelligence.dto.MistakeOccurrenceDto.builder()
                        .id(m.getId())
                        .errorCategory(m.getErrorCategory())
                        .subCategory(m.getSubCategory())
                        .originalSegment(m.getOriginalSegment())
                        .suggestedSegment(m.getSuggestedSegment())
                        .contextPhrase(m.getContextPhrase())
                        .severity(m.getSeverity())
                        .createdAt(m.getCreatedAt())
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * Gera um exercício cirúrgico de recuperação adaptado ao erro fóssil do aluno.
     */
    @Transactional(readOnly = true)
    public com.englishplatform.intelligence.dto.FossilDrillDto generateDrill(UUID studentProfileId, UUID patternId) {
        StudentFossilizedPattern pattern = fossilizedPatternRepository.findById(patternId)
                .orElseThrow(() -> new NoSuchElementException("Padrão fóssil não encontrado: " + patternId));

        if (!pattern.getStudentProfile().getId().equals(studentProfileId)) {
            throw new IllegalArgumentException("O padrão fóssil não pertence ao estudante autenticado.");
        }

        String sub = pattern.getSubCategory().toUpperCase();
        if (sub.contains("THIRD_PERSON") || sub.contains("SINGULAR")) {
            return com.englishplatform.intelligence.dto.FossilDrillDto.builder()
                    .patternId(patternId)
                    .subCategory(pattern.getSubCategory())
                    .errorCategory(pattern.getErrorCategory())
                    .instruction("Complete com a conjugação correta da 3ª pessoa do singular no presente simples:")
                    .sentenceWithGap("She ___ (work) as a senior software architect in London.")
                    .options(List.of("works", "work", "is work", "working"))
                    .correctAnswer("works")
                    .explanation("Na 3ª pessoa do singular (he/she/it) no Present Simple, o verbo recebe o sufixo -s ou -es: 'She works'.")
                    .build();
        } else if (sub.contains("PREPOSITION") || sub.contains("IN_ON_AT")) {
            return com.englishplatform.intelligence.dto.FossilDrillDto.builder()
                    .patternId(patternId)
                    .subCategory(pattern.getSubCategory())
                    .errorCategory(pattern.getErrorCategory())
                    .instruction("Selecione a preposição exata para indicar horário ou localização específica:")
                    .sentenceWithGap("The strategic product review begins exactly ___ 2:30 PM.")
                    .options(List.of("at", "in", "on", "to"))
                    .correctAnswer("at")
                    .explanation("Utilizamos a preposição 'at' para horas e momentos pontuais: 'at 2:30 PM'.")
                    .build();
        } else if (sub.contains("PERFECT") || sub.contains("PAST")) {
            return com.englishplatform.intelligence.dto.FossilDrillDto.builder()
                    .patternId(patternId)
                    .subCategory(pattern.getSubCategory())
                    .errorCategory(pattern.getErrorCategory())
                    .instruction("Escolha a forma verbal que conecta a ação do passado com o presente:")
                    .sentenceWithGap("We ___ (live) in this neighborhood since 2021.")
                    .options(List.of("have lived", "lived", "are living", "were lived"))
                    .correctAnswer("have lived")
                    .explanation("Ações que iniciaram no passado e continuam no presente com 'since' exigem o Present Perfect: 'have lived'.")
                    .build();
        } else {
            // Drill contextual dinâmico baseado na ocorrência real do aluno
            List<StudentMistakeOccurrence> mistakes = mistakeRepository
                    .findByStudentProfileIdAndSubCategoryAndValidTrue(studentProfileId, pattern.getSubCategory());

            String gapSentence = "I need to choose the correct expression here: ___";
            String correct = "correct option";
            if (!mistakes.isEmpty()) {
                StudentMistakeOccurrence m = mistakes.get(0);
                gapSentence = (m.getContextPhrase() != null && !m.getContextPhrase().isBlank())
                        ? m.getContextPhrase().replace(m.getOriginalSegment(), "___")
                        : "Complete corretamente: ___ (" + m.getSuggestedSegment() + ")";
                correct = m.getSuggestedSegment();
            }

            return com.englishplatform.intelligence.dto.FossilDrillDto.builder()
                    .patternId(patternId)
                    .subCategory(pattern.getSubCategory())
                    .errorCategory(pattern.getErrorCategory())
                    .instruction("Complete a sentença eliminando a transferência de L1 ou desvio:")
                    .sentenceWithGap(gapSentence)
                    .options(List.of(correct, "incorrect form", "literal translation"))
                    .correctAnswer(correct)
                    .explanation("A forma recomendada de uso autêntico em inglês é: '" + correct + "'.")
                    .build();
        }
    }

    /**
     * Submete a prática de um drill, atualizando deterministicamente a sequência de acertos e o padrão fóssil.
     */
    @Transactional
    public FossilizedPatternDto submitDrillPractice(UUID studentProfileId, UUID patternId, String answer) {
        StudentFossilizedPattern pattern = fossilizedPatternRepository.findById(patternId)
                .orElseThrow(() -> new NoSuchElementException("Padrão fóssil não encontrado: " + patternId));

        if (!pattern.getStudentProfile().getId().equals(studentProfileId)) {
            throw new IllegalArgumentException("O padrão fóssil não pertence ao estudante autenticado.");
        }

        com.englishplatform.intelligence.dto.FossilDrillDto drill = generateDrill(studentProfileId, patternId);
        boolean isCorrect = (answer != null && answer.trim().equalsIgnoreCase(drill.getCorrectAnswer().trim()));

        // Competência de vinculação
        List<CurriculumCompetence> comps = competenceRepository.findAll();
        String competenceId;
        if (!comps.isEmpty()) {
            competenceId = comps.get(0).getId();
        } else {
            CurriculumCompetence fallbackComp = competenceRepository.save(CurriculumCompetence.builder()
                    .id("grammar.general")
                    .skillCategory(SkillCategory.GRAMMAR)
                    .title("General Grammar")
                    .targetCefr(com.englishplatform.student.domain.CefrLevel.A1)
                    .sortOrder(0)
                    .build());
            competenceId = fallbackComp.getId();
        }

        if (isCorrect) {
            RecordOpportunityRequest req = RecordOpportunityRequest.builder()
                    .studentProfileId(studentProfileId)
                    .competenceId(competenceId)
                    .subCategory(pattern.getSubCategory())
                    .contextSource("MISTAKE_DRILL")
                    .sourceReferenceId(patternId.toString())
                    .outcome(OpportunityOutcome.SUCCESS)
                    .build();
            return recordSuccessfulUsage(req);
        } else {
            RecordMistakeRequest req = RecordMistakeRequest.builder()
                    .studentProfileId(studentProfileId)
                    .competenceId(competenceId)
                    .errorCategory(pattern.getErrorCategory())
                    .subCategory(pattern.getSubCategory())
                    .originalSegment(answer != null ? answer : "blank")
                    .suggestedSegment(drill.getCorrectAnswer())
                    .contextPhrase(drill.getSentenceWithGap())
                    .contextSource("MISTAKE_DRILL")
                    .sourceReferenceId(patternId.toString())
                    .evaluationConfidence(0.95f)
                    .build();
            return recordMistake(req);
        }
    }

    private FossilizedPatternDto toDto(StudentFossilizedPattern entity) {
        return FossilizedPatternDto.builder()
                .id(entity.getId())
                .studentProfileId(entity.getStudentProfile().getId())
                .errorCategory(entity.getErrorCategory())
                .subCategory(entity.getSubCategory())
                .occurrenceCount(entity.getOccurrenceCount())
                .opportunityCount(entity.getOpportunityCount())
                .errorRate(entity.getErrorRate())
                .fossilized(entity.isFossilized())
                .consecutiveCorrectUses(entity.getConsecutiveCorrectUses())
                .resolved(entity.isResolved())
                .firstDetectedAt(entity.getFirstDetectedAt())
                .lastDetectedAt(entity.getLastDetectedAt())
                .resolvedAt(entity.getResolvedAt())
                .build();
    }
}
