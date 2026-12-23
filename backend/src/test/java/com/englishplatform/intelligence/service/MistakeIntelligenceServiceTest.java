package com.englishplatform.intelligence.service;

import com.englishplatform.auth.domain.User;
import com.englishplatform.auth.repository.UserRepository;
import com.englishplatform.intelligence.domain.*;
import com.englishplatform.intelligence.dto.FossilizedPatternDto;
import com.englishplatform.intelligence.dto.RecordMistakeRequest;
import com.englishplatform.intelligence.dto.RecordOpportunityRequest;
import com.englishplatform.intelligence.repository.*;
import com.englishplatform.student.domain.CefrLevel;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.repository.StudentProfileRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class MistakeIntelligenceServiceTest {

    @Autowired
    private MistakeIntelligenceService mistakeService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StudentProfileRepository studentProfileRepository;

    @Autowired
    private CurriculumCompetenceRepository competenceRepository;

    @Autowired
    private StudentLanguageOpportunityRepository opportunityRepository;

    @Autowired
    private StudentMistakeOccurrenceRepository mistakeRepository;

    @Autowired
    private StudentFossilizedPatternRepository fossilizedPatternRepository;

    private StudentProfile student;
    private CurriculumCompetence competence;

    @BeforeEach
    void setUp() {
        User user = userRepository.save(User.builder()
                .email("mistake.tester." + System.currentTimeMillis() + "@spec.com")
                .passwordHash("secret")
                .fullName("Mistake Tester")
                .build());

        student = studentProfileRepository.save(StudentProfile.builder()
                .user(user)
                .currentCefrLevel(CefrLevel.B1)
                .build());

        competence = competenceRepository.findById("grammar.prepositions")
                .orElseGet(() -> competenceRepository.save(CurriculumCompetence.builder()
                        .id("grammar.prepositions")
                        .skillCategory(SkillCategory.GRAMMAR)
                        .targetCefr(CefrLevel.A2)
                        .title("Prepositions of Place & Time")
                        .description("In, On, At usage")
                        .sortOrder(1)
                        .build()));
    }

    @Test
    @DisplayName("Deve registrar desvio linguístico inicial, persistir oportunidade ERROR e criar projeção do padrão")
    void shouldRecordMistakeAndCreateInitialPattern() {
        RecordMistakeRequest request = RecordMistakeRequest.builder()
                .studentProfileId(student.getId())
                .competenceId(competence.getId())
                .errorCategory(ErrorCategory.PREPOSITION)
                .subCategory("preposition.in_vs_on")
                .originalSegment("I arrived in the airport")
                .suggestedSegment("I arrived at the airport")
                .contextPhrase("Yesterday I arrived in the airport on time.")
                .severity(MistakeSeverity.MEDIUM)
                .contextSource("TUTOR_SESSION")
                .sourceReferenceId("turn-101")
                .evaluationConfidence(0.95f)
                .build();

        FossilizedPatternDto dto = mistakeService.recordMistake(request);

        assertThat(dto).isNotNull();
        assertThat(dto.getStudentProfileId()).isEqualTo(student.getId());
        assertThat(dto.getSubCategory()).isEqualTo("preposition.in_vs_on");
        assertThat(dto.getOccurrenceCount()).isEqualTo(1);
        assertThat(dto.getOpportunityCount()).isEqualTo(1);
        assertThat(dto.getErrorRate()).isEqualTo(1.0f);
        assertThat(dto.isFossilized()).isFalse(); // 1 único desvio ainda não é fóssil
        assertThat(dto.isResolved()).isFalse();

        // Verifica persistência física
        List<StudentLanguageOpportunity> opps = opportunityRepository.findByStudentProfileIdAndSubCategoryAndValidTrue(
                student.getId(), "preposition.in_vs_on");
        assertThat(opps).hasSize(1);
        assertThat(opps.get(0).getOutcome()).isEqualTo(OpportunityOutcome.ERROR);

        List<StudentMistakeOccurrence> mistakes = mistakeRepository.findByStudentProfileIdAndSubCategoryAndValidTrue(
                student.getId(), "preposition.in_vs_on");
        assertThat(mistakes).hasSize(1);
        assertThat(mistakes.get(0).getOpportunity().getId()).isEqualTo(opps.get(0).getId());
    }

    @Test
    @DisplayName("Idempotência: Requisição de desvio duplicada com mesma chave não duplica oportunidade nem desvio")
    void shouldBeIdempotentOnDuplicateMistakeRequest() {
        String key = "idempotent-mistake-key-555";
        RecordMistakeRequest request = RecordMistakeRequest.builder()
                .studentProfileId(student.getId())
                .competenceId(competence.getId())
                .errorCategory(ErrorCategory.L1_TRANSFER)
                .subCategory("l1.depend_of")
                .originalSegment("It depends of the weather")
                .suggestedSegment("It depends on the weather")
                .contextSource("WRITING_SESSION")
                .idempotencyKey(key)
                .build();

        // 1ª chamada
        FossilizedPatternDto first = mistakeService.recordMistake(request);
        assertThat(first.getOccurrenceCount()).isEqualTo(1);

        // 2ª chamada com mesma chave
        FossilizedPatternDto second = mistakeService.recordMistake(request);
        assertThat(second.getOccurrenceCount()).isEqualTo(1);

        assertThat(opportunityRepository.findByStudentProfileIdAndSubCategoryAndValidTrue(student.getId(), "l1.depend_of")).hasSize(1);
        assertThat(mistakeRepository.findByStudentProfileIdAndSubCategoryAndValidTrue(student.getId(), "l1.depend_of")).hasSize(1);
    }

    @Test
    @DisplayName("Detecção de Fossilização: Três ocorrências em janela de 7 dias ativam status is_fossilized = true")
    void shouldTriggerFossilizationOnThreeMistakesInWindow() {
        String subCategory = "grammar.third_person_s";

        // Registra 3 desvios consecutivos
        for (int i = 0; i < 3; i++) {
            mistakeService.recordMistake(RecordMistakeRequest.builder()
                    .studentProfileId(student.getId())
                    .competenceId(competence.getId())
                    .errorCategory(ErrorCategory.VERB_TENSE)
                    .subCategory(subCategory)
                    .originalSegment("He go to school")
                    .suggestedSegment("He goes to school")
                    .contextSource("TUTOR_SESSION")
                    .sourceReferenceId("turn-" + i)
                    .build());
        }

        FossilizedPatternDto pattern = mistakeService.getPatternDto(student.getId(), subCategory);
        assertThat(pattern).isNotNull();
        assertThat(pattern.getOccurrenceCount()).isEqualTo(3);
        assertThat(pattern.getOpportunityCount()).isEqualTo(3);
        assertThat(pattern.getErrorRate()).isEqualTo(1.0f);
        // >= 3 ocorrências ativam fóssil
        assertThat(pattern.isFossilized()).isTrue();
        assertThat(pattern.isResolved()).isFalse();
    }

    @Test
    @DisplayName("Álgebra da Taxa de Erro: Oportunidades com SUCCESS e VALID_VARIATION reduzem a taxa de erro")
    void shouldReduceErrorRateOnSuccessfulOpportunities() {
        String subCategory = "preposition.listen_to";

        // 2 desvios
        for (int i = 0; i < 2; i++) {
            mistakeService.recordMistake(RecordMistakeRequest.builder()
                    .studentProfileId(student.getId())
                    .competenceId(competence.getId())
                    .errorCategory(ErrorCategory.PREPOSITION)
                    .subCategory(subCategory)
                    .originalSegment("I listen music")
                    .suggestedSegment("I listen to music")
                    .contextSource("TUTOR_SESSION")
                    .build());
        }

        // Taxa inicial: 2 erros / 2 oportunidades = 1.0 (100%)
        assertThat(mistakeService.getPatternDto(student.getId(), subCategory).getErrorRate()).isEqualTo(1.0f);

        // 1 uso com SUCCESS
        mistakeService.recordSuccessfulUsage(RecordOpportunityRequest.builder()
                .studentProfileId(student.getId())
                .competenceId(competence.getId())
                .subCategory(subCategory)
                .contextSource("EXERCISE")
                .outcome(OpportunityOutcome.SUCCESS)
                .build());

        // Taxa atualizada: 2 erros / 3 oportunidades válidas ≈ 0.6667
        assertThat(mistakeService.getPatternDto(student.getId(), subCategory).getErrorRate())
                .isCloseTo(0.6667f, org.assertj.core.data.Offset.offset(0.01f));

        // 1 uso com VALID_VARIATION (variação legítima reduz taxa de erro)
        mistakeService.recordSuccessfulUsage(RecordOpportunityRequest.builder()
                .studentProfileId(student.getId())
                .competenceId(competence.getId())
                .subCategory(subCategory)
                .contextSource("TUTOR_SESSION")
                .outcome(OpportunityOutcome.VALID_VARIATION)
                .build());

        // Taxa atualizada: 2 erros / 4 oportunidades válidas = 0.50 (50%)
        assertThat(mistakeService.getPatternDto(student.getId(), subCategory).getErrorRate()).isEqualTo(0.50f);
    }

    @Test
    @DisplayName("Superação Pedagógica: Cinco usos corretos consecutivos resolvem o padrão fóssil (resolved = true)")
    void shouldResolveFossilizedPatternAfterFiveConsecutiveSuccesses() {
        String subCategory = "l1.make_vs_do";

        // 3 desvios para fossilizar o padrão
        for (int i = 0; i < 3; i++) {
            mistakeService.recordMistake(RecordMistakeRequest.builder()
                    .studentProfileId(student.getId())
                    .competenceId(competence.getId())
                    .errorCategory(ErrorCategory.L1_TRANSFER)
                    .subCategory(subCategory)
                    .originalSegment("I made homework")
                    .suggestedSegment("I did homework")
                    .contextSource("TUTOR_SESSION")
                    .build());
        }

        assertThat(mistakeService.getPatternDto(student.getId(), subCategory).isFossilized()).isTrue();
        assertThat(mistakeService.getPatternDto(student.getId(), subCategory).isResolved()).isFalse();

        // 5 usos corretos consecutivos
        for (int i = 0; i < 5; i++) {
            mistakeService.recordSuccessfulUsage(RecordOpportunityRequest.builder()
                    .studentProfileId(student.getId())
                    .competenceId(competence.getId())
                    .subCategory(subCategory)
                    .contextSource("TUTOR_DRILL")
                    .outcome(OpportunityOutcome.SUCCESS)
                    .build());
        }

        FossilizedPatternDto resolvedPattern = mistakeService.getPatternDto(student.getId(), subCategory);
        assertThat(resolvedPattern.getConsecutiveCorrectUses()).isEqualTo(5);
        assertThat(resolvedPattern.isResolved()).isTrue();
        assertThat(resolvedPattern.getResolvedAt()).isNotNull();

        // Se o aluno cometer um novo erro posteriormente, o status de resolução é desarmado
        mistakeService.recordMistake(RecordMistakeRequest.builder()
                .studentProfileId(student.getId())
                .competenceId(competence.getId())
                .errorCategory(ErrorCategory.L1_TRANSFER)
                .subCategory(subCategory)
                .originalSegment("I made homework again")
                .suggestedSegment("I did homework again")
                .contextSource("TUTOR_SESSION")
                .build());

        FossilizedPatternDto reactivatedPattern = mistakeService.getPatternDto(student.getId(), subCategory);
        assertThat(reactivatedPattern.isResolved()).isFalse();
        assertThat(reactivatedPattern.getConsecutiveCorrectUses()).isEqualTo(0);
    }

    @Test
    @DisplayName("Invalidação Suave: Anular um falso positivo recalcula deterministicamente o padrão e remove status fóssil")
    void shouldSoftInvalidateMistakeAndRecalculatePattern() {
        String subCategory = "phonology.th_sound";

        // Registra 3 ocorrências (fóssil ativado)
        UUID mistakeToInvalidate = null;
        for (int i = 0; i < 3; i++) {
            mistakeService.recordMistake(RecordMistakeRequest.builder()
                    .studentProfileId(student.getId())
                    .competenceId(competence.getId())
                    .errorCategory(ErrorCategory.PHONOLOGY)
                    .subCategory(subCategory)
                    .originalSegment("sink")
                    .suggestedSegment("think")
                    .contextSource("VOICE_SESSION")
                    .build());
        }

        List<StudentMistakeOccurrence> mistakes = mistakeRepository
                .findByStudentProfileIdAndSubCategoryAndValidTrue(student.getId(), subCategory);
        assertThat(mistakes).hasSize(3);
        mistakeToInvalidate = mistakes.get(0).getId();

        assertThat(mistakeService.getPatternDto(student.getId(), subCategory).isFossilized()).isTrue();

        // Invalida suavemente 1 ocorrência (falso positivo reportado por áudio ruidoso)
        FossilizedPatternDto updatedPattern = mistakeService.invalidateMistake(
                mistakeToInvalidate, "Microphone noise caused false transcription", "TEACHER_REVIEW");

        // Sobram 2 desvios ativos (< 3 limiar) => fossilização é desativada
        assertThat(updatedPattern.getOccurrenceCount()).isEqualTo(2);
        assertThat(updatedPattern.isFossilized()).isFalse();

        // Ocorrência física foi marcada como inválida (sem DELETE)
        StudentMistakeOccurrence invalidated = mistakeRepository.findById(mistakeToInvalidate).orElseThrow();
        assertThat(invalidated.isValid()).isFalse();
        assertThat(invalidated.getInvalidatedBy()).isEqualTo("TEACHER_REVIEW");
    }

    @Test
    @DisplayName("Consulta de Fósseis Ativos: Deve listar apenas padrões fossilizados não resolvidos")
    void shouldReturnActiveFossilizedPatternsForStudent() {
        // Padrão 1: 3 erros (fóssil não resolvido)
        for (int i = 0; i < 3; i++) {
            mistakeService.recordMistake(RecordMistakeRequest.builder()
                    .studentProfileId(student.getId())
                    .competenceId(competence.getId())
                    .errorCategory(ErrorCategory.VERB_TENSE)
                    .subCategory("grammar.present_perfect_for_since")
                    .originalSegment("I live here since 2 years")
                    .suggestedSegment("I have lived here for 2 years")
                    .contextSource("TUTOR_SESSION")
                    .build());
        }

        // Padrão 2: 1 erro (não fóssil)
        mistakeService.recordMistake(RecordMistakeRequest.builder()
                .studentProfileId(student.getId())
                .competenceId(competence.getId())
                .errorCategory(ErrorCategory.LEXICAL)
                .subCategory("lexical.actually_vs_currently")
                .originalSegment("Actually I am working")
                .suggestedSegment("Currently I am working")
                .contextSource("TUTOR_SESSION")
                .build());

        List<FossilizedPatternDto> activePatterns = mistakeService.getActiveFossilizedPatterns(student.getId());

        assertThat(activePatterns).hasSize(1);
        assertThat(activePatterns.get(0).getSubCategory()).isEqualTo("grammar.present_perfect_for_since");
        assertThat(activePatterns.get(0).isFossilized()).isTrue();
    }
}
