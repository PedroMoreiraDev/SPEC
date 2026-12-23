package com.englishplatform.intelligence.service;

import com.englishplatform.intelligence.domain.ActivityType;
import com.englishplatform.intelligence.domain.CurriculumCompetence;
import com.englishplatform.intelligence.domain.InteractionChannel;
import com.englishplatform.intelligence.domain.SkillCategory;
import com.englishplatform.intelligence.dto.RecordEvidenceRequest;
import com.englishplatform.intelligence.dto.assessment.*;
import com.englishplatform.intelligence.repository.CurriculumCompetenceRepository;
import com.englishplatform.student.domain.CefrLevel;
import com.englishplatform.student.domain.StudentProfile;
import com.englishplatform.student.repository.StudentProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class MilestoneAssessmentService {

    private final StudentProfileRepository studentProfileRepository;
    private final SkillsMasteryService skillsMasteryService;
    private final CurriculumCompetenceRepository competenceRepository;

    private final Map<String, MilestoneAssessmentDto> assessmentCatalog = initAssessments();
    private final Map<String, CertificateDto> issuedCertificates = new ConcurrentHashMap<>();

    public List<MilestoneAssessmentDto> listAssessments() {
        return new ArrayList<>(assessmentCatalog.values());
    }

    public MilestoneAssessmentDto getAssessment(String id) {
        MilestoneAssessmentDto assessment = assessmentCatalog.get(id);
        if (assessment == null) {
            return assessmentCatalog.values().iterator().next();
        }
        return assessment;
    }

    @Transactional
    public CertificateDto submitAssessment(
            UUID studentProfileId,
            String studentName,
            AssessmentSubmissionRequest request
    ) {
        MilestoneAssessmentDto assessment = getAssessment(request.assessmentId());
        Map<String, Integer> userAnswers = request.answers() != null ? request.answers() : Collections.emptyMap();

        int totalQuestions = assessment.questions().size();
        int correctCount = 0;

        Map<String, Integer> sectionTotals = new HashMap<>();
        Map<String, Integer> sectionCorrects = new HashMap<>();

        for (AssessmentQuestionDto q : assessment.questions()) {
            String section = q.sectionType();
            sectionTotals.put(section, sectionTotals.getOrDefault(section, 0) + 1);

            Integer selected = userAnswers.get(q.questionId());
            if (selected != null && selected == q.correctOptionIndex()) {
                correctCount++;
                sectionCorrects.put(section, sectionCorrects.getOrDefault(section, 0) + 1);
            }
        }

        int overallScore = totalQuestions > 0 ? (int) Math.round(((double) correctCount / totalQuestions) * 100) : 0;

        Map<String, Integer> sectionScores = new LinkedHashMap<>();
        boolean passedAllSections = true;

        for (String section : sectionTotals.keySet()) {
            int total = sectionTotals.get(section);
            int correct = sectionCorrects.getOrDefault(section, 0);
            int score = (int) Math.round(((double) correct / total) * 100);
            sectionScores.put(section, score);
            if (score < 50) {
                passedAllSections = false;
            }
        }

        boolean passed = (overallScore >= assessment.passingScorePercentage()) && passedAllSections;

        String certId = UUID.randomUUID().toString();
        String verificationCode = "SPEC-" + assessment.targetCefr() + "-" + certId.substring(0, 8).toUpperCase();

        String displayName = studentName != null && !studentName.isBlank() ? studentName : "SPEC Scholar Student";

        String verdict;
        if (passed) {
            verdict = "Candidato Aprovado! Demonstrou proficiência comprovada no nível CEFR " + assessment.targetCefr() +
                    " com " + overallScore + "% de rendimento e consistência em todas as 4 competências avaliadas.";
        } else {
            verdict = "Candidato não atingiu o limiar de certificação (" + assessment.passingScorePercentage() +
                    "%). Recomenda-se reforço nas áreas com desempenho abaixo de 50%.";
        }

        // Se aprovado, promover o nível do estudante se for maior que o atual
        if (passed && studentProfileId != null) {
            studentProfileRepository.findById(studentProfileId).ifPresent(profile -> {
                try {
                    CefrLevel newLevel = CefrLevel.valueOf(assessment.targetCefr());
                    if (newLevel.ordinal() > profile.getCurrentCefrLevel().ordinal()) {
                        profile.setCurrentCefrLevel(newLevel);
                        studentProfileRepository.save(profile);
                        log.info("Estudante {} promovido oficialmente para o nível CEFR {}", studentProfileId, newLevel);
                    }
                } catch (Exception e) {
                    log.warn("Erro ao atualizar nível CEFR do estudante: {}", e.getMessage());
                }
            });

            // Registro de Evidência Auditada no LIE
            try {
                ensureMilestoneCompetenceExists();
                skillsMasteryService.recordEvidence(RecordEvidenceRequest.builder()
                        .studentProfileId(studentProfileId)
                        .competenceId("curriculum.milestone_assessment")
                        .interactionChannel(InteractionChannel.TEXT_INPUT)
                        .activityType(ActivityType.MULTIPLE_CHOICE)
                        .score((float) (overallScore / 100.0))
                        .contextSource("MILESTONE_EXAM")
                        .sourceReferenceId(verificationCode)
                        .build());
            } catch (Exception ex) {
                log.warn("Erro ao registrar evidência de milestone no LIE: {}", ex.getMessage());
            }
        }

        CertificateDto certificate = new CertificateDto(
                certId,
                verificationCode,
                displayName,
                assessment.targetCefr(),
                assessment.title(),
                Instant.now(),
                overallScore,
                passed,
                sectionScores,
                verdict
        );

        if (passed) {
            issuedCertificates.put(verificationCode, certificate);
        }

        return certificate;
    }

    public CertificateDto getCertificateByCode(String verificationCode) {
        return issuedCertificates.get(verificationCode);
    }

    private void ensureMilestoneCompetenceExists() {
        if (!competenceRepository.existsById("curriculum.milestone_assessment")) {
            competenceRepository.save(CurriculumCompetence.builder()
                    .id("curriculum.milestone_assessment")
                    .skillCategory(SkillCategory.GRAMMAR)
                    .targetCefr(CefrLevel.B2)
                    .title("Milestone CEFR Sublevel Comprehensive Examination")
                    .description("Formal multi-skill assessment validating certified progression through CEFR sublevels.")
                    .build());
        }
    }

    private static Map<String, MilestoneAssessmentDto> initAssessments() {
        Map<String, MilestoneAssessmentDto> map = new LinkedHashMap<>();

        // 1. Exame A1 Milestone (Breakthrough)
        List<AssessmentQuestionDto> a1Questions = List.of(
                new AssessmentQuestionDto(
                        "q-a1-list-1",
                        "LISTENING",
                        "According to the airport announcement, where does the city shuttle leave from and at what time?",
                        "Good afternoon passengers. The downtown shuttle bus leaves from Gate Twelve at four fifteen. Please have your ticket ready.",
                        List.of(
                                "From Gate 4 at 12:15",
                                "From Gate 12 at 4:15",
                                "From Gate 2 at 5:15",
                                "From the train station at 4:50"
                        ),
                        1,
                        "listening.detail"
                ),
                new AssessmentQuestionDto(
                        "q-a1-read-1",
                        "READING",
                        "Café Notice: 'Open Monday to Saturday, 7:30 AM – 6:00 PM. Oat and almond milk available. Closed Sundays.' When is the café closed?",
                        null,
                        List.of(
                                "On Monday mornings",
                                "On Saturdays after noon",
                                "On Sundays",
                                "Every afternoon at 3:00 PM"
                        ),
                        2,
                        "reading.comprehension"
                ),
                new AssessmentQuestionDto(
                        "q-a1-gram-1",
                        "GRAMMAR",
                        "Choose the grammatically correct way to ask if a subway station exists nearby and comment on the neighborhood:",
                        null,
                        List.of(
                                "Have a subway station near here? Is very nice!",
                                "Is there a subway station near here? It's very nice!",
                                "There are a subway station near here? Very nice is!",
                                "Does have a subway station here? It very nice!"
                        ),
                        1,
                        "grammar.existence_and_subject"
                ),
                new AssessmentQuestionDto(
                        "q-a1-prag-1",
                        "PRAGMATICS",
                        "Someone speaks too fast in English and you didn't understand the address. Which response is the most polite and effective?",
                        null,
                        List.of(
                                "What?! Speak slow!",
                                "Sorry, I didn't catch that. Could you speak a bit more slowly, please?",
                                "No, I don't want to talk.",
                                "Repeat everything right now."
                        ),
                        1,
                        "speaking.clarification"
                )
        );

        map.put("exam-a1-milestone", new MilestoneAssessmentDto(
                "exam-a1-milestone",
                "A1",
                "A1 Breakthrough Official Milestone Examination",
                "Foundational certification verifying survival communication, directions, dining, shopping, and polite clarification.",
                15,
                70,
                a1Questions.size(),
                a1Questions
        ));

        // 2. Exame A2 Milestone (Waystage)
        List<AssessmentQuestionDto> a2Questions = List.of(
                new AssessmentQuestionDto(
                        "q-a2-list-1",
                        "LISTENING",
                        "Where does the train conductor tell the tourist to change trains?",
                        "The direct train to Munich is delayed. Take the regional line to Salzburg and change at Platform 4 for the Munich express.",
                        List.of(
                                "At Platform 4 in Salzburg",
                                "At Zurich Central Station",
                                "Stay inside the bus",
                                "At the airport terminal"
                        ),
                        0,
                        "listening.detail"
                ),
                new AssessmentQuestionDto(
                        "q-a2-read-1",
                        "READING",
                        "Hotel Notice: 'Breakfast is served on the first floor from 7:00 to 10:30 AM. Late checkout until 2:00 PM is available upon request at reception.' What must a guest do to stay until 2:00 PM?",
                        null,
                        List.of(
                                "Pay double the room rate automatically",
                                "Request late checkout at reception",
                                "Skip breakfast on the first floor",
                                "Leave their luggage at the train station"
                        ),
                        1,
                        "reading.comprehension"
                ),
                new AssessmentQuestionDto(
                        "q-a2-gram-1",
                        "GRAMMAR",
                        "Select the sentence with the correct past simple irregular form and natural collocation:",
                        null,
                        List.of(
                                "She buyed a new ticket yesterday and did plans for Sunday.",
                                "She bought a new ticket yesterday and made plans for Sunday.",
                                "She buys a new ticket yesterday and made laundry.",
                                "She was buy a new ticket yesterday and was with fever."
                        ),
                        1,
                        "grammar.past_simple"
                ),
                new AssessmentQuestionDto(
                        "q-a2-prag-1",
                        "PRAGMATICS",
                        "At a meetup, a stranger asks: 'Mind if I join this table?' You want them to sit down. What is the natural reply?",
                        null,
                        List.of(
                                "Yes, I mind! Sit here.",
                                "Not at all, please go ahead!",
                                "Tell me your job and salary.",
                                "Good night, nice to see."
                        ),
                        1,
                        "speaking.pragmatics"
                )
        );

        map.put("exam-a2-milestone", new MilestoneAssessmentDto(
                "exam-a2-milestone",
                "A2",
                "A2 Waystage Official Milestone Examination",
                "Certification of essential descriptive abilities, travel interactions, symptoms, and routine daily conversations.",
                20,
                70,
                a2Questions.size(),
                a2Questions
        ));

        // 3. Exame B1 Milestone (Threshold)
        List<AssessmentQuestionDto> b1Questions = List.of(
                new AssessmentQuestionDto(
                        "q-b1-list-1",
                        "LISTENING",
                        "Based on the flight announcement, what must passengers with connections in London do?",
                        "Attention passengers on flight BA249. Due to terminal maintenance, connecting passengers must proceed directly to transfer desk B for biometric boarding pass validation.",
                        List.of(
                                "Collect their checked baggage immediately",
                                "Proceed directly to transfer desk B",
                                "Wait inside the aircraft for 20 minutes",
                                "Cancel their connecting tickets"
                        ),
                        1,
                        "listening.inference"
                ),
                new AssessmentQuestionDto(
                        "q-b1-read-1",
                        "READING",
                        "According to the corporate memo, what is the primary purpose of the new flexible schedule policy?",
                        null,
                        List.of(
                                "To reduce overall employee salaries",
                                "To optimize office energy consumption",
                                "To enhance work-life balance while maintaining collaboration hours",
                                "To eliminate remote working completely"
                        ),
                        2,
                        "reading.comprehension"
                ),
                new AssessmentQuestionDto(
                        "q-b1-gram-1",
                        "GRAMMAR",
                        "Choose the grammatically correct sentence expressing an action started in the past and continuing until now:",
                        null,
                        List.of(
                                "I am working at this consultancy since three years.",
                                "I have been working at this consultancy for three years.",
                                "I worked at this consultancy since three years ago.",
                                "I was working at this consultancy for three years."
                        ),
                        1,
                        "grammar.present_perfect_continuous"
                ),
                new AssessmentQuestionDto(
                        "q-b1-prag-1",
                        "PRAGMATICS",
                        "In an executive email to an external vendor, which formulation is the most professionally diplomatic?",
                        null,
                        List.of(
                                "Give me the discount or we leave.",
                                "We would appreciate it if you could review the pricing structure in light of our ongoing contract.",
                                "You must change your prices right now.",
                                "Hey, why is this so expensive? Fix it please."
                        ),
                        1,
                        "speaking.pragmatics"
                )
        );

        map.put("exam-b1-milestone", new MilestoneAssessmentDto(
                "exam-b1-milestone",
                "B1",
                "B1 Threshold Official Milestone Examination",
                "Formal examination validating operational autonomy in everyday professional and social contexts.",
                25,
                70,
                b1Questions.size(),
                b1Questions
        ));

        // 4. Exame B2 Milestone (Vantage)
        List<AssessmentQuestionDto> b2Questions = List.of(
                new AssessmentQuestionDto(
                        "q-b2-list-1",
                        "LISTENING",
                        "During the quarterly board meeting, what does the Chief Financial Officer emphasize regarding cash reserves?",
                        "While our top-line revenue expanded by 18%, our burn rate in international expansion requires disciplined mitigation. Consequently, we must preserve at least six months of operational runway before committing to new capital expenditures.",
                        List.of(
                                "They will immediately double spending on advertising",
                                "They must preserve at least six months of operational runway",
                                "They plan to close all European branches next week",
                                "They have run out of money completely"
                        ),
                        1,
                        "listening.inference"
                ),
                new AssessmentQuestionDto(
                        "q-b2-read-1",
                        "READING",
                        "What is the author's stance on the widespread adoption of automated algorithmic screening in corporate hiring?",
                        null,
                        List.of(
                                "It should completely replace human recruiters immediately.",
                                "It offers operational velocity but risks perpetuating historical demographic biases without rigorous oversight.",
                                "It has zero practical utility in modern enterprises.",
                                "It is illegal in all jurisdictions."
                        ),
                        1,
                        "reading.critical_analysis"
                ),
                new AssessmentQuestionDto(
                        "q-b2-gram-1",
                        "GRAMMAR",
                        "Select the option containing an inverted conditional for formal register:",
                        null,
                        List.of(
                                "If you need any further information, please contact us.",
                                "Should you require any further information, please do not hesitate to contact us.",
                                "When you need more information, contact us immediately.",
                                "Provided you had needed information, contact us."
                        ),
                        1,
                        "grammar.inversion"
                ),
                new AssessmentQuestionDto(
                        "q-b2-prag-1",
                        "PRAGMATICS",
                        "Which discourse marker best establishes a nuanced concession before an opposing argument in an analytical essay?",
                        null,
                        List.of(
                                "And so",
                                "Nevertheless",
                                "Because of",
                                "Like I said"
                        ),
                        1,
                        "discourse.markers"
                )
        );

        map.put("exam-b2-milestone", new MilestoneAssessmentDto(
                "exam-b2-milestone",
                "B2",
                "B2 Vantage Official Milestone Examination",
                "Comprehensive certification of independent communicative competency and executive discourse fluency.",
                30,
                70,
                b2Questions.size(),
                b2Questions
        ));

        return map;
    }
}
