package com.englishplatform.intelligence.service;

import com.englishplatform.intelligence.domain.ActivityType;
import com.englishplatform.intelligence.domain.CurriculumCompetence;
import com.englishplatform.intelligence.domain.InteractionChannel;
import com.englishplatform.intelligence.domain.SkillCategory;
import com.englishplatform.intelligence.dto.DirectAssociationChallengeDto;
import com.englishplatform.intelligence.dto.DirectAssociationResultDto;
import com.englishplatform.intelligence.dto.DirectAssociationSubmissionDto;
import com.englishplatform.intelligence.dto.RecordEvidenceRequest;
import com.englishplatform.intelligence.repository.CurriculumCompetenceRepository;
import com.englishplatform.student.domain.CefrLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class DirectAssociationService {

    private final SkillsMasteryService skillsMasteryService;
    private final CurriculumCompetenceRepository competenceRepository;

    private final Map<UUID, DirectAssociationChallengeDto> challengeCatalog = initCatalog();

    public List<DirectAssociationChallengeDto> listChallenges(CefrLevel level) {
        return challengeCatalog.values().stream()
                .filter(c -> level == null || c.getTargetCefr() == level)
                .toList();
    }

    public DirectAssociationChallengeDto getChallenge(UUID id) {
        DirectAssociationChallengeDto challenge = challengeCatalog.get(id);
        if (challenge == null) {
            return challengeCatalog.values().iterator().next();
        }
        return challenge;
    }

    public DirectAssociationResultDto evaluateChallenge(UUID studentProfileId, DirectAssociationSubmissionDto submission) {
        DirectAssociationChallengeDto challenge = getChallenge(submission.getChallengeId());
        List<DirectAssociationChallengeDto.ChallengeItemDto> items = challenge.getItems();

        int correctCount = 0;
        long totalReactionTime = 0;
        int totalScorePoints = 0;

        Map<Integer, DirectAssociationSubmissionDto.ItemResponseDto> responseMap = new HashMap<>();
        if (submission.getResponses() != null) {
            for (DirectAssociationSubmissionDto.ItemResponseDto resp : submission.getResponses()) {
                responseMap.put(resp.getItemIndex(), resp);
            }
        }

        for (DirectAssociationChallengeDto.ChallengeItemDto item : items) {
            DirectAssociationSubmissionDto.ItemResponseDto resp = responseMap.get(item.getItemIndex());
            if (resp != null) {
                totalReactionTime += Math.max(0, resp.getReactionTimeMs());
                boolean isCorrect = (resp.getSelectedOptionIndex() == item.getCorrectOptionIndex());
                if (isCorrect) {
                    correctCount++;
                    if (resp.getReactionTimeMs() < 2200) {
                        totalScorePoints += 100;
                    } else if (resp.getReactionTimeMs() <= 4000) {
                        totalScorePoints += 80;
                    } else {
                        totalScorePoints += 60;
                    }
                }
            }
        }

        int totalItems = items.size();
        long avgReactionTime = totalItems > 0 ? (totalReactionTime / totalItems) : 0;
        int automatizationScore = totalItems > 0 ? Math.min(100, totalScorePoints / totalItems) : 0;

        String level;
        String diagnosis;
        if (automatizationScore >= 80) {
            level = "REFLEXIVE";
            diagnosis = "Associação direta de alta velocidade! Seu cérebro conectou o conceito visual ao termo em inglês sem tradução mental intermediária.";
        } else if (automatizationScore >= 60) {
            level = "CONTROLLED";
            diagnosis = "Boa precisão conceitual com tempo de reação estável. Continue praticando para reduzir a latência de recuperação para menos de 2 segundos.";
        } else {
            level = "TRANSLATION_INHIBITED";
            diagnosis = "Latência elevada detectada. Provável ativação do filtro de tradução em português antes da resposta. Repita este desafio para automatizar o reflexo direto.";
        }

        // Persistência determinística no LIE
        if (studentProfileId != null && totalItems > 0) {
            try {
                ensureAssociationCompetenceExists();
                float scoreNormalized = automatizationScore / 100.0f;
                skillsMasteryService.recordEvidence(RecordEvidenceRequest.builder()
                        .studentProfileId(studentProfileId)
                        .competenceId("vocabulary.direct_association")
                        .interactionChannel(InteractionChannel.TEXT_INPUT)
                        .activityType(ActivityType.MULTIPLE_CHOICE)
                        .score(scoreNormalized)
                        .contextSource("DIRECT_ASSOCIATION")
                        .sourceReferenceId(challenge.getId().toString())
                        .build());
            } catch (Exception ex) {
                log.warn("Erro ao registrar evidência de associação direta: {}", ex.getMessage());
            }
        }

        return DirectAssociationResultDto.builder()
                .totalItems(totalItems)
                .correctAnswers(correctCount)
                .averageReactionTimeMs(avgReactionTime)
                .automatizationScore(automatizationScore)
                .automatizationLevel(level)
                .pedagogicalDiagnosis(diagnosis)
                .build();
    }

    private void ensureAssociationCompetenceExists() {
        if (!competenceRepository.existsById("vocabulary.direct_association")) {
            competenceRepository.save(CurriculumCompetence.builder()
                    .id("vocabulary.direct_association")
                    .skillCategory(SkillCategory.VOCABULARY)
                    .title("Direct Concept-to-L2 Association")
                    .targetCefr(CefrLevel.A2)
                    .sortOrder(2)
                    .build());
        }
    }

    private Map<UUID, DirectAssociationChallengeDto> initCatalog() {
        Map<UUID, DirectAssociationChallengeDto> map = new LinkedHashMap<>();

        UUID id1 = UUID.fromString("44444444-4444-4444-4444-444444444444");
        map.put(id1, DirectAssociationChallengeDto.builder()
                .id(id1)
                .title("Urban Navigation & Transit Reflexes")
                .targetCefr(CefrLevel.A2)
                .thematicCategory("Everyday Commute")
                .items(List.of(
                        item(0, "train_tracks", "The designated metal track area at a station where passengers wait to board the train.", List.of("Platform", "Runway", "Crosswalk", "Highway"), 0, "Platform", 5),
                        item(1, "pedestrian_crossing", "Marked white lines on the asphalt where cars must stop for people on foot to cross.", List.of("Roundabout", "Pedestrian Crossing", "Overpass", "Dead End"), 1, "Pedestrian Crossing", 5),
                        item(2, "departure_board", "An electronic display screen showing scheduled arrival times and flight/train status.", List.of("Departure Board", "Speed Limit Sign", "Billboard", "Price Tag"), 0, "Departure Board", 5),
                        item(3, "takeaway_cup", "A beverage prepared in a disposable cup designed to be consumed while walking or traveling.", List.of("Dine-in meal", "Coffee to go", "Leftover container", "Buffet tray"), 1, "Coffee to go", 5)
                ))
                .build());

        // Drill 2 (A1): Dining, Drinks & Café Reflexes
        UUID id2 = UUID.fromString("44444444-4444-4444-4444-444444444402");
        map.put(id2, DirectAssociationChallengeDto.builder()
                .id(id2)
                .title("Café & Restaurant Survival Reflexes")
                .targetCefr(CefrLevel.A1)
                .thematicCategory("Food & Dining")
                .items(List.of(
                        item(0, "takeaway_cup", "Plain bottled or tap drinking water with zero bubbles or carbonation.", List.of("Still water", "Gas water", "Sparkling juice", "Hot water"), 0, "Still water", 5),
                        item(1, "receipt_bill", "The paper document you ask the server for at the end of a meal so you can pay.", List.of("The account", "The check / bill", "The menu", "The recipe"), 1, "The check / bill", 5),
                        item(2, "side_dish", "Requesting salad dressing or sauce in a separate small bowl instead of poured on top.", List.of("On the floor", "On the side", "On the house", "In the middle"), 1, "On the side", 5),
                        item(3, "polite_order", "The natural polite way to order food at a counter instead of saying 'Give me'.", List.of("I demand", "I'd like to have", "Bring now", "Put for me"), 1, "I'd like to have", 5)
                ))
                .build());

        // Drill 3 (A1): Shopping & Clothing Reflexes
        UUID id3 = UUID.fromString("44444444-4444-4444-4444-444444444403");
        map.put(id3, DirectAssociationChallengeDto.builder()
                .id(id3)
                .title("Shopping, Sizes & Store Reflexes")
                .targetCefr(CefrLevel.A1)
                .thematicCategory("Retail & Shopping")
                .items(List.of(
                        item(0, "fitting_room", "The small private booths inside a clothing store where you test if clothes fit.", List.of("Fitting rooms", "Waiting rooms", "Proof booths", "Living rooms"), 0, "Fitting rooms", 5),
                        item(1, "try_on", "Putting on a jacket in a store to see if the size and color look good on you.", List.of("Prove it", "Try it on", "Experiment it", "Carry it"), 1, "Try it on", 5),
                        item(2, "browsing", "What you politely tell a store assistant when you don't need help right now.", List.of("Leave me alone", "I'm just looking, thanks", "No buying today", "I see only"), 1, "I'm just looking, thanks", 5),
                        item(3, "receipt", "The printed slip showing what you paid, needed if you want to return an item.", List.of("Recipe", "Prescription", "Receipt", "Ticket stub"), 2, "Receipt", 5)
                ))
                .build());

        // Drill 4 (A2): Health & Pharmacy Reflexes
        UUID id4 = UUID.fromString("44444444-4444-4444-4444-444444444404");
        map.put(id4, DirectAssociationChallengeDto.builder()
                .id(id4)
                .title("Pharmacy & Symptoms Reflexes")
                .targetCefr(CefrLevel.A2)
                .thematicCategory("Health & Care")
                .items(List.of(
                        item(0, "pharmacy", "Medicine you can buy directly at a pharmacy without needing a doctor's note.", List.of("Under the table", "Over the counter", "Behind the glass", "Prescription only"), 1, "Over the counter", 5),
                        item(1, "sore_throat", "Pain or scratchy irritation inside your throat when swallowing.", List.of("A sore throat", "A loud neck", "A broken voice", "A heavy chin"), 0, "A sore throat", 5),
                        item(2, "non_drowsy", "A label on allergy or cold pills meaning they will NOT make you feel sleepy.", List.of("Sleep-free", "Non-drowsy", "Wide-open", "Awake pills"), 1, "Non-drowsy", 5),
                        item(3, "take_medicine", "The exact verb native speakers use for swallowing tablets or syrup.", List.of("Drink pills", "Eat medicine", "Take medicine", "Do tablets"), 2, "Take medicine", 5)
                ))
                .build());

        // Drill 5 (A2): Make vs Do Instant Collocations
        UUID id5 = UUID.fromString("44444444-4444-4444-4444-444444444405");
        map.put(id5, DirectAssociationChallengeDto.builder()
                .id(id5)
                .title("Make vs Do — Instant Collocation Reflex")
                .targetCefr(CefrLevel.A2)
                .thematicCategory("Collocations")
                .items(List.of(
                        item(0, "laundry", "Washing, drying, and folding your clothes at home or at a laundromat.", List.of("Make the laundry", "Do the laundry", "Build the laundry", "Create laundry"), 1, "Do the laundry", 5),
                        item(1, "decision", "Choosing one option carefully after thinking through all alternatives.", List.of("Do a decision", "Take a choose", "Make a decision", "Perform a choice"), 2, "Make a decision", 5),
                        item(2, "favor", "Helping a friend or colleague kindly when they ask for assistance.", List.of("Make me a favor", "Do me a favor", "Give me a work", "Build a favor"), 1, "Do me a favor", 5),
                        item(3, "reservation", "Booking a hotel room or restaurant table ahead of your arrival.", List.of("Do a reservation", "Make a reservation", "Cook a booking", "Run a table"), 1, "Make a reservation", 5)
                ))
                .build());

        // Drill 6 (B1): Airport & Travel Crisis Reflexes
        UUID id6 = UUID.fromString("44444444-4444-4444-4444-444444444406");
        map.put(id6, DirectAssociationChallengeDto.builder()
                .id(id6)
                .title("Airport Disruptions & Rebooking Reflexes")
                .targetCefr(CefrLevel.B1)
                .thematicCategory("Global Travel")
                .items(List.of(
                        item(0, "rebook", "Assigning a passenger to a new flight after their original flight was cancelled.", List.of("Rebook", "Rebuy", "Refly", "Return ticket"), 0, "Rebook", 5),
                        item(1, "checked_luggage", "Large suitcases handed over at the check-in counter to travel in the aircraft cargo hold.", List.of("Carry-on bag", "Checked luggage", "Hand purse", "Seat pocket"), 1, "Checked luggage", 5),
                        item(2, "meal_voucher", "A complimentary airline coupon used to buy food at the terminal during a long delay.", List.of("Boarding pass", "Meal voucher", "Customs slip", "Baggage tag"), 1, "Meal voucher", 5),
                        item(3, "layover", "A scheduled waiting period at an intermediate airport between two connecting flights.", List.of("Layover", "Overnight fee", "Runway stop", "Takeoff delay"), 0, "Layover", 5)
                ))
                .build());

        // Drill 7 (B1): Brazilian False Friends Detox
        UUID id7 = UUID.fromString("44444444-4444-4444-4444-444444444407");
        map.put(id7, DirectAssociationChallengeDto.builder()
                .id(id7)
                .title("False Friends Detox (PT-BR → EN)")
                .targetCefr(CefrLevel.B1)
                .thematicCategory("L1 Transfer Detox")
                .items(List.of(
                        item(0, "false_friend", "The true English adverb meaning 'at the present time / nowadays' (NOT 'actually').", List.of("Actually", "Currently", "Really", "Eventually"), 1, "Currently", 5),
                        item(1, "false_friend", "Having a plan or goal to do something next year (NOT 'pretend', which means to fake!).", List.of("Pretend to", "Intend to", "Attend to", "Extend to"), 1, "Intend to", 5),
                        item(2, "false_friend", "Uncles, aunts, cousins, and grandparents — extended family beyond your mother and father.", List.of("Parents", "Partners", "Relatives", "Fathers"), 2, "Relatives", 5),
                        item(3, "false_friend", "Being physically or virtually present at a conference, class, or meeting.", List.of("Assist a meeting", "Attend a meeting", "Answer a meeting", "Support a meeting"), 1, "Attend a meeting", 5)
                ))
                .build());

        // Drill 8 (B1): Housing & Living Abroad Reflexes
        UUID id8 = UUID.fromString("44444444-4444-4444-4444-444444444408");
        map.put(id8, DirectAssociationChallengeDto.builder()
                .id(id8)
                .title("Apartment Rental & Maintenance Reflexes")
                .targetCefr(CefrLevel.B1)
                .thematicCategory("Living Abroad")
                .items(List.of(
                        item(0, "lease", "The legal written rental contract signed between a tenant and a landlord.", List.of("Lease", "Receipt", "Invoice", "Brochure"), 0, "Lease", 5),
                        item(1, "utilities", "Monthly essential household services like electricity, water, heating, and gas.", List.of("Furniture", "Utilities", "Deposits", "Appliances"), 1, "Utilities", 5),
                        item(2, "leak", "Water dripping continuously from a cracked pipe under the kitchen sink.", List.of("A lake", "A leak", "A lock", "A lack"), 1, "A leak", 5),
                        item(3, "security_deposit", "Refundable upfront money held by a landlord to cover potential apartment damages.", List.of("Tip jar", "Security deposit", "Brokerage fine", "Service fee"), 1, "Security deposit", 5)
                ))
                .build());

        // Drill 9 (B2): Tech Operations & Engineering Standup
        UUID id9 = UUID.fromString("66666666-6666-6666-6666-666666666666");
        map.put(id9, DirectAssociationChallengeDto.builder()
                .id(id9)
                .title("Tech Operations & Engineering Standup")
                .targetCefr(CefrLevel.B2)
                .thematicCategory("Global Workplace")
                .items(List.of(
                        item(0, "pull_request", "A mechanism in version control where a developer proposes code changes for peer review prior to merging.", List.of("Pull Request", "Bug Report", "Wireframe", "Database Migration"), 0, "Pull Request", 5),
                        item(1, "blocker", "An unresolved obstacle or external dependency that halts progress on a deliverable.", List.of("Sprint Velocity", "Roadmap Milestone", "Blocker", "Unit Test"), 2, "Blocker", 5),
                        item(2, "incident", "An unplanned event causing degradation or outage of production services requiring urgent mitigation.", List.of("Tech Debt", "Production Incident", "Refactoring", "Standup Meeting"), 1, "Production Incident", 5),
                        item(3, "backlog", "A prioritized queue of features, bugs, and tasks awaiting estimation and delivery.", List.of("Product Backlog", "Sprint Retrospective", "Deployment Pipeline", "Docker Image"), 0, "Product Backlog", 5)
                ))
                .build());

        // Drill 10 (B2): Executive Negotiation & Cross-Cultural Subtext
        UUID id10 = UUID.fromString("44444444-4444-4444-4444-444444444410");
        map.put(id10, DirectAssociationChallengeDto.builder()
                .id(id10)
                .title("Executive Negotiation & Diplomatic Subtext")
                .targetCefr(CefrLevel.B2)
                .thematicCategory("Leadership & Negotiation")
                .items(List.of(
                        item(0, "trade_off", "A balanced compromise where gaining speed requires accepting reduced scope or higher cost.", List.of("Trade-off", "Lay-off", "Break-up", "Turn-on"), 0, "Trade-off", 5),
                        item(1, "phased_rollout", "Releasing core features first on deadline and delivering secondary modules in Phase Two.", List.of("Full cancel", "Phased rollout", "Silent launch", "Hard stop"), 1, "Phased rollout", 5),
                        item(2, "take_offline", "Politely pausing a detailed tangent during a group meeting to resolve it 1-on-1 afterwards.", List.of("Kill the chat", "Take it offline", "Drop the call", "Close the office"), 1, "Take it offline", 5),
                        item(3, "british_subtext", "What a British director usually means when saying 'I have a few minor reservations about this timeline'.", List.of("Zero concerns at all", "A serious objection requiring discussion", "They want to launch tomorrow", "They already signed it"), 1, "A serious objection requiring discussion", 5)
                ))
                .build());

        return map;
    }

    private DirectAssociationChallengeDto.ChallengeItemDto item(
            int index,
            String visualCue,
            String conceptClue,
            List<String> options,
            int correctIndex,
            String targetChunk,
            int timeLimitSeconds
    ) {
        return DirectAssociationChallengeDto.ChallengeItemDto.builder()
                .itemIndex(index)
                .visualCue(visualCue)
                .conceptClue(conceptClue)
                .options(options)
                .correctOptionIndex(correctIndex)
                .targetChunk(targetChunk)
                .timeLimitSeconds(timeLimitSeconds)
                .build();
    }
}
