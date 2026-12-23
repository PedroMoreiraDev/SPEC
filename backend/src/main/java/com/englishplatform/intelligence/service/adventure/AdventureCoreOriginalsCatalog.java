package com.englishplatform.intelligence.service.adventure;

import com.englishplatform.intelligence.dto.adventure.AdventureChoiceDto;
import com.englishplatform.intelligence.dto.adventure.AdventureNodeDto;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Expanded 5-Act interactive fiction catalog for the 6 canonical SPEC core original stories.
 * Each story features 13 interconnected nodes (9 playable scenes across 5 acts + 4 distinct
 * earned endings), guaranteeing 5 meaningful decisions per playthrough with zero premature dead-ends
 * and strict CEFR calibration (A1 -> B2).
 */
public final class AdventureCoreOriginalsCatalog {

    private static final Map<String, Integer> STORY_NODE_COUNTS;

    static {
        Map<String, Integer> counts = new LinkedHashMap<>();
        counts.put("adv-heathrow-01", 13);
        counts.put("adv-silicon-pitch", 13);
        counts.put("adv-dublin-morning", 13);
        counts.put("adv-missing-witness", 13);
        counts.put("adv-north-sea-survival", 13);
        counts.put("adv-alpine-connection", 13);
        STORY_NODE_COUNTS = Collections.unmodifiableMap(counts);
    }

    private AdventureCoreOriginalsCatalog() {
    }

    public static void registerNodes(Map<String, Map<String, AdventureNodeDto>> catalog) {
        catalog.put("adv-heathrow-01", buildHeathrowNodes());
        catalog.put("adv-silicon-pitch", buildSiliconPitchNodes());
        catalog.put("adv-dublin-morning", buildDublinMorningNodes());
        catalog.put("adv-missing-witness", buildMissingWitnessNodes());
        catalog.put("adv-north-sea-survival", buildNorthSeaSurvivalNodes());
        catalog.put("adv-alpine-connection", buildAlpineConnectionNodes());
    }

    public static int getNodeCount(String storyId) {
        if (storyId == null) {
            return 0;
        }
        return STORY_NODE_COUNTS.getOrDefault(storyId, 0);
    }

    // =========================================================================
    // 1. THE HEATHROW LOST PROTOTYPE (CEFR B1 — MYSTERY_INVESTIGATION)
    //    13 nodes | 5 decisions deep | 4 earned endings
    // =========================================================================
    private static Map<String, AdventureNodeDto> buildHeathrowNodes() {
        String deskImg = "/images/adventures/scenes/adv-heathrow-01/lost-property-desk.jpg";
        String cctvImg = "/images/adventures/scenes/adv-heathrow-01/cctv-room.jpg";
        String gateImg = "/images/adventures/scenes/adv-heathrow-01/gate-resolution-victory.jpg";
        String interrogationImg = "/images/adventures/scenes/adv-heathrow-01/security-interrogation.jpg";
        String coverImg = "/images/adventures/covers/adv-heathrow-01.jpg";

        String daviesAvatar = "/images/adventures/characters/officer-davies.jpg";
        String vanceAvatar = "/images/adventures/characters/inspector-vance.jpg";
        String reynoldsAvatar = "/images/adventures/characters/supervisor-reynolds.jpg";
        String marcoAvatar = "/images/adventures/characters/passenger-marco.jpg";

        Map<String, AdventureNodeDto> n = new LinkedHashMap<>();

        // ACT I — HOOK
        n.put("lost-property-desk", new AdventureNodeDto(
                "lost-property-desk",
                "Act I: Terminal 5 Lost Property Desk",
                "Heathrow T5 Information Counter",
                "Officer Davies",
                "Rain streaks the towering glass walls of Heathrow Terminal 5 as you rush to the British Airways Lost Property desk. Your charcoal leather briefcase—carrying an unpatented medical sensor prototype for tomorrow's Zurich demo—vanished from Carousel 4 minutes ago. Officer Davies glances up from his glowing terminal with a practiced eyebrow raised. 'Evening. How can I help you? We log dozens of misplaced bags every hour.'",
                "Evening. How can I help you? We log dozens of misplaced bags every hour.",
                List.of(
                        new AdventureChoiceDto(
                                "polite-inquiry",
                                "Abordagem diplomática formal com detalhes do voo",
                                "Could you please check if a charcoal leather briefcase was handed in from flight BA249?",
                                "DIPLOMATIC",
                                "could you please check",
                                "cctv-room",
                                "Officer Davies nods approvingly at your calm composure and escorts you into the surveillance dispatch office."
                        ),
                        new AdventureChoiceDto(
                                "demanding-urgent",
                                "Pressionar com urgência mencionando protótipos sigilosos",
                                "I need my briefcase immediately! It contains classified company prototypes!",
                                "ASSERTIVE",
                                "need my briefcase immediately",
                                "security-interrogation",
                                "Officer Davies stiffens immediately. Mentioning 'classified prototypes' triggers a mandatory airport security review."
                        )
                ),
                false, null, deskImg, daviesAvatar
        ));

        // ACT II — INVESTIGATION / RISING ACTION
        n.put("cctv-room", new AdventureNodeDto(
                "cctv-room",
                "Act II: Surveillance Dispatch Center",
                "Heathrow Internal Security Office",
                "Officer Davies",
                "Inside the dimly lit security office, banks of monitors replay Carousel 4 in sharp high definition. Davies pauses the frame and taps the glass. 'There—at 18:14. A passenger in a grey trench coat lifted your charcoal briefcase off the belt and hurried toward Concourse A. Our facial-gate scanner just pinged his boarding pass at Gate A14 for the Zurich transfer—boarding closes in twenty minutes!'",
                "A passenger in a grey trench coat lifted your briefcase and is heading toward Gate A14 for Zurich.",
                List.of(
                        new AdventureChoiceDto(
                                "collaborative-followup",
                                "Solicitar que o portão A14 intercepte o passageiro com discrição",
                                "Would you mind contacting Gate A14 staff so they can intercept the passenger before boarding?",
                                "DIPLOMATIC",
                                "would you mind contacting",
                                "gate-a14-intercept",
                                "Davies immediately radios Gate Supervisor Reynolds to hold the passenger discreetly while he walks you down."
                        ),
                        new AdventureChoiceDto(
                                "check-manifest-tag",
                                "Cruzar o código da etiqueta de bagagem no lounge executivo",
                                "Could we cross-check the baggage tag scan against the executive lounge entry logs just in case he stopped there?",
                                "ANALYTICAL",
                                "cross-check the baggage tag",
                                "executive-lounge-twist",
                                "Davies raises an impressed eyebrow—your hunch pays off when the lounge scanner lights up with the exact tag number!"
                        )
                ),
                false, null, cctvImg, daviesAvatar
        ));

        n.put("security-interrogation", new AdventureNodeDto(
                "security-interrogation",
                "Act II: Security Review Room",
                "Heathrow Police Operations Suite",
                "Inspector Vance",
                "Fluorescent lights hum overhead as Inspector Vance sets a steel clipboard on the table. 'Whenever someone shouts about classified prototypes in an international terminal, we stop everything and verify credentials.' Just then, his encrypted tablet chimes with a baggage-tag mismatch alert from Concourse A. Vance studies your face closely. 'Give me a clear, calm explanation—fast—or you stay in this room until your flight leaves.'",
                "Give me a calm explanation and verify your credentials, or I cannot clear you to leave.",
                List.of(
                        new AdventureChoiceDto(
                                "apologize-verify-credentials",
                                "Pedir desculpas pelo tom e apresentar credenciais com calma",
                                "I apologize for my tone earlier, Inspector. Here is my corporate ID and customs declaration—could you help me intercept the bag at Gate A14?",
                                "DIPLOMATIC",
                                "apologize for my tone",
                                "gate-a14-intercept",
                                "Vance inspects your customs paperwork, softens his expression, and escorts you briskly toward Gate A14."
                        ),
                        new AdventureChoiceDto(
                                "show-patent-serial",
                                "Comprovar o número de série do dispositivo para liberar busca no lounge",
                                "Let me verify the serial number against my London export manifest—that mismatch alert in Concourse A might be my case!",
                                "ANALYTICAL",
                                "verify the serial number",
                                "executive-lounge-twist",
                                "Vance matches the serial hash in seconds and leads you straight toward the Executive Lounge where the tag just pinged."
                        )
                ),
                false, null, interrogationImg, vanceAvatar
        ));

        // ACT III — MIDPOINT TWIST
        n.put("gate-a14-intercept", new AdventureNodeDto(
                "gate-a14-intercept",
                "Act III: The Swapped Tag Twist",
                "Heathrow Gate A14 Desk",
                "Gate Supervisor Reynolds",
                "Gate Supervisor Reynolds waves you behind the glass partition, where the man in the grey trench coat—an Italian surgeon named Marco Bellini—opens his charcoal briefcase without hesitation. Your heart sinks: inside are only medical journals, NOT your prototype! Yet the paper barcode tied to his handle is yours. Reynolds frowns at the torn luggage loop. 'Someone intentionally swapped your baggage tags at Carousel 4 so security would chase the wrong man!'",
                "Someone intentionally swapped your baggage tags at the carousel so security would chase the wrong man!",
                List.of(
                        new AdventureChoiceDto(
                                "ask-marco-witness",
                                "Perguntar gentilmente a Marco se alguém esbarrou nele na esteira",
                                "Excuse me, Dr. Bellini—did you notice anyone near the carousel who brushed against your suitcase or asked about Zurich?",
                                "EMPATHETIC",
                                "notice anyone near the carousel",
                                "vip-lounge-confrontation",
                                "Marco's eyes widen—he remembers a sharp-eyed man in a navy suit who bumped his trolley and headed for the VIP Wing!"
                        ),
                        new AdventureChoiceDto(
                                "alert-border-dispatch",
                                "Pedir o bloqueio temporário do corredor de embarque de Zurique",
                                "Since the real case is still airside, could we seal the boarding corridor for Zurich while security checks matching briefcases?",
                                "ANALYTICAL",
                                "seal the boarding corridor",
                                "customs-airbridge-standoff",
                                "Reynolds radios Airside Control immediately—they freeze the Zurich jetbridge doors for a three-minute inspection!"
                        )
                ),
                false, null, gateImg, reynoldsAvatar
        ));

        n.put("executive-lounge-twist", new AdventureNodeDto(
                "executive-lounge-twist",
                "Act III: The Galleries Lounge Reveal",
                "Terminal 5 Executive Lounge",
                "Dr. Marco Bellini",
                "Near the panoramic runway windows, you catch up with Dr. Marco Bellini sitting beside a charcoal leather briefcase. When he opens it to prove his innocence, you see only surgical textbooks—yet your exact BA249 tag is knotted to his handle! Marco pales as he checks his phone. 'Wait a minute... a rival corporate fixer bumped my bag at Carousel 4. He was wearing a navy suit and holding a Priority Zurich boarding pass!'",
                "A rival corporate fixer bumped my bag at the carousel—he has your real briefcase and is boarding Zurich!",
                List.of(
                        new AdventureChoiceDto(
                                "recruit-marco-ally",
                                "Pedir que Marco ajude a identificar o suspeito no acesso VIP",
                                "Dr. Bellini, would you be willing to walk with us to the VIP gate so you can help us identify him to security?",
                                "DIPLOMATIC",
                                "help us identify him",
                                "vip-lounge-confrontation",
                                "Marco grabs his coat without hesitation and leads you and airport security straight to the VIP priority entrance."
                        ),
                        new AdventureChoiceDto(
                                "file-customs-lock",
                                "Acionar a polícia aeroportuária para congelar o manifesto de embarque",
                                "We don't have a second to lose—can we freeze the departure manifest for Zurich until Border Force checks the jetbridge?",
                                "ANALYTICAL",
                                "freeze the departure manifest",
                                "customs-airbridge-standoff",
                                "Your decisive call triggers an airside hold on the Zurich flight, trapping the suspect on the boarding bridge!"
                        )
                ),
                false, null, coverImg, marcoAvatar
        ));

        // ACT IV — TURNING POINT / HIGH-STAKES NEGOTIATION
        n.put("vip-lounge-confrontation", new AdventureNodeDto(
                "vip-lounge-confrontation",
                "Act IV: Cornered at the Priority Gate",
                "Concourse A VIP Boarding Corridor",
                "Inspector Vance",
                "Marco points discreetly across the marble corridor: a composed man in a navy suit stands beside YOUR charcoal briefcase, tapping his watch as final boarding echoes over the speakers. When Inspector Vance steps forward, the man flashes a Swiss corporate legal letter. 'This briefcase belongs to my Geneva firm, Inspector. If you search it without a court warrant, my company will file a diplomatic complaint.' Boarding closes in four minutes.",
                "He claims the briefcase belongs to his Swiss firm and threatens a complaint if we open it without proof.",
                List.of(
                        new AdventureChoiceDto(
                                "invoke-biometric-proof",
                                "Propor prova irrefutável descrevendo o código interno antes da abertura",
                                "Inspector, before anyone opens the clasp, I can prove ownership legally—let me unlock it with my code and describe the engraved serial inside.",
                                "ANALYTICAL",
                                "unlock it with my code",
                                "jetbridge-final-showdown",
                                "The suspect's composure cracks instantly. Vance agrees to the blind verification test right at the airbridge threshold."
                        ),
                        new AdventureChoiceDto(
                                "propose-customs-seal",
                                "Solicitar inspeção testemunhada com o manifesto alfandegário",
                                "To protect everyone legally, could we inspect it in front of the gate supervisor and compare it against my London export receipt?",
                                "DIPLOMATIC",
                                "inspect it in front of",
                                "jetbridge-final-showdown",
                                "Your respect for procedure strips away the fixer's legal bluff—Vance orders an immediate witnessed inspection."
                        ),
                        new AdventureChoiceDto(
                                "grab-case-force",
                                "Tentar tomar a maleta à força antes que ele embarque",
                                "Stop listening to his lies and hand over my briefcase right now!",
                                "ASSERTIVE",
                                "hand over my briefcase",
                                "tarmac-perimeter-crisis",
                                "As you lunge forward, airport officers step between you to restore order—giving the fixer a gap toward the airbridge!"
                        )
                ),
                false, null, cctvImg, vanceAvatar
        ));

        n.put("customs-airbridge-standoff", new AdventureNodeDto(
                "customs-airbridge-standoff",
                "Act IV: Standoff on the Airbridge",
                "Heathrow Gate A14 Jetbridge",
                "Gate Supervisor Reynolds",
                "Cold jet fuel drafts sweep down the enclosed glass airbridge. The Zurich captain is demanding immediate pushback clearance while the navy-suited suspect stands calmly at the aircraft door with your charcoal briefcase at his heel. 'This passenger is delaying an international flight on a wild guess,' he says smoothly. Reynolds turns to you under intense pressure. 'Give me hard grounds to hold this door, or I must let him board!'",
                "The captain is calling for pushback. Give me hard grounds to hold this door right now!",
                List.of(
                        new AdventureChoiceDto(
                                "present-chain-custody",
                                "Apresentar o lacre numerado e o recibo de custódia alfandegária",
                                "Please check the tamper seal under the leather handle—its nine-digit code matches my signed UK customs form right here.",
                                "ANALYTICAL",
                                "check the tamper seal",
                                "jetbridge-final-showdown",
                                "Reynolds shines a pocket torch under the handle—the exact nine-digit seal matches! She orders the cabin door held."
                        ),
                        new AdventureChoiceDto(
                                "negotiate-zurich-telex",
                                "Propor retenção coordenada com a alfândega de Zurique se necessário",
                                "If the captain cannot wait another minute, could we coordinate with Zurich customs police to seal the briefcase upon landing?",
                                "DIPLOMATIC",
                                "coordinate with zurich customs",
                                "tarmac-perimeter-crisis",
                                "Reynolds appreciates your cool backup option, though the suspect edges closer to the cabin threshold as time runs out."
                        )
                ),
                false, null, gateImg, reynoldsAvatar
        ));

        // ACT V — CLIMAX SHOWDOWN
        n.put("jetbridge-final-showdown", new AdventureNodeDto(
                "jetbridge-final-showdown",
                "Act V: The Clasp Verification",
                "Heathrow Gate A14 Threshold",
                "Gate Supervisor Reynolds",
                "Every eye on the airbridge locks onto the charcoal briefcase as Inspector Vance tests your combination—click! The lid opens to reveal your intact titanium sensor prototype, matching every serial number on your manifest. Caught red-handed, the pale fixer whispers desperately: 'Let's call this a private mix-up and I'll walk away—don't ruin both our evenings.' Meanwhile, your own connecting flight to Zurich announces final boarding at Gate A18 in six minutes.",
                "The prototype is verified as yours. How would you like to close this case before your flight?",
                List.of(
                        new AdventureChoiceDto(
                                "secure-case-formal-statement",
                                "Registrar boletim oficial completo e aceitar escolta rápida ao embarque",
                                "This was deliberate theft, not a mix-up. I will file an official incident report with Inspector Vance so justice is served.",
                                "DIPLOMATIC",
                                "file an official incident report",
                                "gate-resolution-victory",
                                "Vance detains the industrial spy on the spot while Reynolds personally escorts you via staff shuttle straight onto Gate A18!"
                        ),
                        new AdventureChoiceDto(
                                "recover-case-fast-transfer",
                                "Assinar recibo rápido de custódia e enviar protocolo a Zurique",
                                "Let me sign a quick custody receipt now and email my full statement from Zurich so we don't delay either flight.",
                                "ANALYTICAL",
                                "sign a quick custody receipt",
                                "zurich-courier-compromise",
                                "Vance logs the chain of custody and alerts Swiss authorities while securing your prototype in a diplomatic transit seal."
                        ),
                        new AdventureChoiceDto(
                                "escalate-argument-airbridge",
                                "Exigir interrupção total do voo e interrogatório imediato ali mesmo",
                                "I don't care about the flight schedule—I want him arrested right now and I want every witness questioned here!",
                                "ASSERTIVE",
                                "want him arrested right now",
                                "diplomatic-escort-delay",
                                "Demanding an on-the-spot hearing triggers full police lockdown procedures on the bridge, holding you back past departure."
                        )
                ),
                false, null, gateImg, reynoldsAvatar
        ));

        n.put("tarmac-perimeter-crisis", new AdventureNodeDto(
                "tarmac-perimeter-crisis",
                "Act V: Final Boarding Countdown",
                "Terminal 5 Airside Barrier",
                "Inspector Vance",
                "Warning chimes ring across the departure gate as the red boarding light begins to flash. The navy-suited suspect steps toward the cabin entrance while two armed patrol officers hold the airbridge line because of the earlier commotion. Inspector Vance holds his radio steady. 'We have thirty seconds before the jetbridge retracts. Stay sharp and give me a lawful move!'",
                "We have thirty seconds before the jetbridge retracts. Give me a calm, lawful move!",
                List.of(
                        new AdventureChoiceDto(
                                "calm-zurich-customs-flag",
                                "Acionar o alerta internacional na etiqueta para apreensão em Zurique",
                                "Let the flight depart safely, Inspector, and flag the baggage tag with Zurich arrivals police so they seize the case at touchdown.",
                                "DIPLOMATIC",
                                "flag the baggage tag",
                                "zurich-courier-compromise",
                                "Vance nods with genuine respect and transmits a priority Interpol-customs intercept directly to Zurich Airport."
                        ),
                        new AdventureChoiceDto(
                                "accept-delayed-custody",
                                "Cooperar plenamente com a conferência formal para proteger o protótipo",
                                "I will cooperate with your investigation calmly right here—please confirm my serial number so your team can hold the case safely.",
                                "EMPATHETIC",
                                "cooperate with your investigation",
                                "diplomatic-escort-delay",
                                "Your sudden composure restores order; Vance halts the courier legally, though the paperwork costs you tonight's flight."
                        ),
                        new AdventureChoiceDto(
                                "sprint-past-barrier",
                                "Correr pela área restrita tentando alcançar a porta do avião",
                                "I am not losing my prototype—I am running past the gate to stop him myself!",
                                "CASUAL",
                                "running past the gate",
                                "security-checkpoint-hold",
                                "Crossing the red airside line triggers an instant terminal security alarm and brings patrol officers straight toward you."
                        )
                ),
                false, null, interrogationImg, vanceAvatar
        ));

        // ENDINGS (4 DISTINCT EARNED RESOLUTIONS)
        n.put("gate-resolution-victory", new AdventureNodeDto(
                "gate-resolution-victory",
                "Resolution: Gate A14 — Case Closed",
                "Heathrow Gate A18 Priority Boarding",
                "Gate Supervisor Reynolds",
                "Reynolds hands you back your charcoal briefcase with every seal and sensor prototype untouched, while Inspector Vance leads the industrial spy away in cuffs. Dr. Marco Bellini raises a coffee cup in salute as you step onto the Zurich flight right on time. Your composed, diplomatic English cracked a covert swap under relentless pressure!",
                "Here is your briefcase, completely untouched. Safe travels to Zurich!",
                List.of(), true, "VICTORY_DEAL", gateImg, reynoldsAvatar
        ));

        n.put("zurich-courier-compromise", new AdventureNodeDto(
                "zurich-courier-compromise",
                "Resolution: Zurich Customs Intercept",
                "Heathrow Priority Security Desk",
                "Officer Davies",
                "Your quick contingency thinking saved the mission! Swiss airport police met the flight on the tarmac in Zurich, verified your serial code, and sealed the briefcase untouched inside a diplomatic courier pouch. It arrives safely at your hotel before sunrise—a sharp, strategic diplomatic win.",
                "Smart contingency plan. Your briefcase is sealed and waiting safely in Zurich.",
                List.of(), true, "DIPLOMATIC_SUCCESS", coverImg, daviesAvatar
        ));

        n.put("diplomatic-escort-delay", new AdventureNodeDto(
                "diplomatic-escort-delay",
                "Resolution: Prototype Secured, Flight Missed",
                "Heathrow Terminal 5 Lounge",
                "Inspector Vance",
                "After a lengthy formal statement in the operations office, your prototype is safely back in your hands and the suspect faces criminal charges. However, the commotion cost you your evening flight, forcing an overnight rebooking. Next time, keeping cool in the final stretch lets you win both the case and the clock.",
                "Your prototype is safe, though we had to rebook you onto the morning flight.",
                List.of(), true, "EXILE_COMPROMISE", cctvImg, vanceAvatar
        ));

        n.put("security-checkpoint-hold", new AdventureNodeDto(
                "security-checkpoint-hold",
                "Resolution: Airside Security Breach",
                "Transit Security Holding Room",
                "Inspector Vance",
                "Sprinting across an international airside barrier left patrol officers no choice but to detain you for a full security clearance review. By the time your identity and corporate credentials were confirmed, the Zurich flight had long since lifted off into the storm. Diplomacy moves faster than panic inside an airport.",
                "You cannot cross a restricted airside barrier. Please wait here while we process the report.",
                List.of(), true, "DEAD_END", interrogationImg, vanceAvatar
        ));

        return n;
    }

    // =========================================================================
    // 2. THE SAND HILL ROAD PITCH (CEFR B2 — BUSINESS_NEGOTIATION)
    //    13 nodes | 5 decisions deep | 4 earned endings
    // =========================================================================
    private static Map<String, AdventureNodeDto> buildSiliconPitchNodes() {
        String boardroomImg = "/images/adventures/scenes/adv-silicon-pitch/partner-opening.jpg";
        String coverImg = "/images/adventures/covers/adv-silicon-pitch.jpg";
        String sarahAvatar = "/images/adventures/characters/sarah-chen.jpg";
        String marcusAvatar = "/images/adventures/characters/partner-marcus.jpg";

        Map<String, AdventureNodeDto> n = new LinkedHashMap<>();

        // ACT I — HOOK
        n.put("partner-opening", new AdventureNodeDto(
                "partner-opening",
                "Act I: The Boardroom Question",
                "Menlo Park Venture Capital Office",
                "Managing Partner Sarah Chen",
                "Sunlight cuts across the redwood trees outside Sand Hill Road's most selective venture firm. Managing Partner Sarah Chen taps her silver stylus against the mahogany table while her co-partner, Marcus Cole, scans your deck with narrowed eyes. 'Your AI workflow engine is slick,' Sarah says crisply, 'but enterprise retention is where promising startups quietly bleed out. What is your Net Revenue Retention, and how do you handle churn?'",
                "What is your Net Revenue Retention, and how do you handle customer churn?",
                List.of(
                        new AdventureChoiceDto(
                                "data-driven-defense",
                                "Defender retenção com métricas sólidas e expansão de contas",
                                "Our net revenue retention is currently 135%, which demonstrates that expansion from existing enterprise accounts easily outpaces churn.",
                                "ANALYTICAL",
                                "net revenue retention is",
                                "due-diligence-deepdive",
                                "Sarah and Marcus exchange a sharp nod—hard cohort metrics immediately earn technical credibility in the room."
                        ),
                        new AdventureChoiceDto(
                                "transparent-pivot",
                                "Reconhecer churn inicial em PMEs e mostrar virada enterprise",
                                "Early SMB churn taught us to focus on multi-year enterprise contracts, lifting our expansion rate well above industry benchmarks.",
                                "DIPLOMATIC",
                                "multi-year enterprise contracts",
                                "due-diligence-deepdive",
                                "Sarah appreciates your candor and strategic maturity—transparent founders stand out immediately on Sand Hill Road."
                        ),
                        new AdventureChoiceDto(
                                "vague-dismissal",
                                "Minimizar a preocupação sem apresentar dados concretos",
                                "Our users simply love the product, so churn has never really been an issue for us.",
                                "CASUAL",
                                "users simply love",
                                "skeptical-pushback-recovery",
                                "Marcus writes a blunt note on his tablet and leans forward—you have triggered an intense financial cross-examination."
                        )
                ),
                false, null, boardroomImg, sarahAvatar
        ));

        // ACT II — DEEP DIVE / RECOVERY
        n.put("due-diligence-deepdive", new AdventureNodeDto(
                "due-diligence-deepdive",
                "Act II: Unit Economics Under the Microscope",
                "Menlo Park Venture Capital Office",
                "Managing Partner Sarah Chen",
                "Sarah opens your financial appendix and highlights the cloud infrastructure line in bright amber. 'Strong retention numbers—I'll give you that. Here is my next concern: foundation-model inference costs can crush software margins as usage scales. How do we know your gross margins won't collapse once you sign fifty global enterprises?'",
                "How do we know your gross margins will hold up once enterprise usage scales?",
                List.of(
                        new AdventureChoiceDto(
                                "margin-architecture",
                                "Detalhar roteamento de modelos e cache semântico para proteger margens",
                                "Through intelligent model routing and semantic caching, we maintain 78% gross margins while locking in deep workflow switching costs.",
                                "ANALYTICAL",
                                "maintain 78% gross margins",
                                "competitor-leak-twist",
                                "Sarah underlines 78% approvingly—just as Marcus's tablet pings with a breaking industry alert."
                        ),
                        new AdventureChoiceDto(
                                "milestone-tranche",
                                "Mostrar disposição para metas transparentes de margem no 3º trimestre",
                                "We are so confident in our cost curve that we would welcome a milestone-linked tranche tied directly to hitting our Q3 margin targets.",
                                "DIPLOMATIC",
                                "milestone-linked tranche",
                                "enterprise-reference-call",
                                "Sarah smiles at your pragmatic governance mindset, then opens a private folder from a back-channel customer call."
                        )
                ),
                false, null, boardroomImg, sarahAvatar
        ));

        n.put("skeptical-pushback-recovery", new AdventureNodeDto(
                "skeptical-pushback-recovery",
                "Act II: Marcus Cole's Cross-Examination",
                "Menlo Park Venture Capital Office",
                "Partner Marcus Cole",
                "Marcus closes his printed slide deck with an audible thud. 'With respect, \"users love it\" is a pitch slogan, not an institutional answer. Last year we watched three AI startups burn through twenty million dollars because their pilots never renewed. Show me audited cohort retention across four quarters right now, or let's save each other forty minutes.'",
                "Show me real cohort retention across four quarters right now, or we wrap early.",
                List.of(
                        new AdventureChoiceDto(
                                "open-live-dashboard",
                                "Abrir o painel financeiro real e demonstrar retenção por safra",
                                "Fair challenge, Marcus. Let me walk you through our cohort data directly—our Q1 enterprise accounts expanded by 35% with zero logos lost.",
                                "ANALYTICAL",
                                "walk you through our cohort",
                                "enterprise-reference-call",
                                "Facing the challenge with raw numbers cools the tension instantly; Sarah leans back in to examine your live table."
                        ),
                        new AdventureChoiceDto(
                                "own-early-mistakes",
                                "Assumir a resposta vaga e apresentar a lição aprendida com rigor",
                                "You are right to push back, and I should be candid about our early churn: we lost four small teams before rebuilding around enterprise compliance.",
                                "EMPATHETIC",
                                "candid about our early churn",
                                "competitor-leak-twist",
                                "Your executive humility earns a second chance—just as breaking competitor news flashes across Marcus's screen."
                        )
                ),
                false, null, boardroomImg, marcusAvatar
        ));

        // ACT III — MIDPOINT TWIST
        n.put("competitor-leak-twist", new AdventureNodeDto(
                "competitor-leak-twist",
                "Act III: The Incumbent Ambush",
                "Menlo Park Venture Capital Office",
                "Partner Marcus Cole",
                "Marcus spins his tablet across the polished wood. A TechCrunch headline screams across the display: *ApexCloud Launches Free AI Workflow Assistant for All Enterprise Seats.* Marcus folds his fingers. 'A two-billion-dollar incumbent just bundled your flagship feature for free ten minutes ago. Why doesn't ApexCloud wipe out your sales pipeline by Friday?'",
                "ApexCloud just bundled your flagship feature for free. Why doesn't that kill your pipeline?",
                List.of(
                        new AdventureChoiceDto(
                                "expose-switching-moat",
                                "Demonstrar o fosso técnico em auditoria, conformidade e dados proprietários",
                                "Free generic plugins fail regulated audits. Our moat is deep compliance integration across legacy ERPs that ApexCloud cannot replicate without breaking its core model.",
                                "ANALYTICAL",
                                "deep compliance integration",
                                "board-seat-negotiation",
                                "Sarah exchanges a knowing smile with Marcus—you diagnosed the incumbent's blind spot like a seasoned category leader."
                        ),
                        new AdventureChoiceDto(
                                "propose-channel-alliance",
                                "Posicionar o anúncio como validação de mercado e oportunidade de parceria",
                                "ApexCloud just validated our category for every skeptical CIO. Because we complement their infrastructure cleanly, their free tier actually warms up our enterprise upgrades.",
                                "DIPLOMATIC",
                                "complement their infrastructure",
                                "client-audit-pressure",
                                "Marcus nods slowly—a clever strategic reframe, though he still wants concrete downside protection in the deal terms."
                        )
                ),
                false, null, coverImg, marcusAvatar
        ));

        n.put("enterprise-reference-call", new AdventureNodeDto(
                "enterprise-reference-call",
                "Act III: The Back-Channel Reference",
                "Menlo Park Venture Capital Office",
                "Managing Partner Sarah Chen",
                "Sarah lowers her voice and turns her notebook face up. 'I always run back-channel diligence before a partner meeting. This morning I spoke with the CTO of your flagship Fortune 500 pilot. She raved about your accuracy—but she warned that onboarding took six painful weeks and hinted that you and your co-founder clashed over the Q4 roadmap. How do you explain that?'",
                "Your flagship CTO praised the product, but flagged a six-week onboarding and founder friction. Explain.",
                List.of(
                        new AdventureChoiceDto(
                                "address-onboarding-plan",
                                "Apresentar a automação que reduziu o onboarding de 6 semanas para 9 dias",
                                "She is completely right about our first deployment. Since then, we automated our deployment pipeline and cut our last three enterprise rollouts down to nine days.",
                                "ANALYTICAL",
                                "automated our deployment pipeline",
                                "board-seat-negotiation",
                                "Sarah checks her timestamps and nods—your speed of operational execution turns a red flag into proof of maturity."
                        ),
                        new AdventureChoiceDto(
                                "clarify-founder-alignment",
                                "Explicar o debate saudável entre fundadores e convidar conversa direta",
                                "We had a healthy debate over mid-market speed versus security, and we are now 100% aligned on the enterprise roadmap. I'd love for you to meet my co-founder tomorrow.",
                                "EMPATHETIC",
                                "aligned on the enterprise roadmap",
                                "client-audit-pressure",
                                "Sarah appreciates your transparency, though Marcus pushes for tighter audit clauses before committing to a lead check."
                        )
                ),
                false, null, boardroomImg, sarahAvatar
        ));

        // ACT IV — TURNING POINT / TERM SHEET TACTICS
        n.put("board-seat-negotiation", new AdventureNodeDto(
                "board-seat-negotiation",
                "Act IV: Governance & Term Sheet Traps",
                "Private Partner Conference Room",
                "Managing Partner Sarah Chen",
                "The tone in the room shifts from skepticism to genuine conviction. Sarah sketches preliminary numbers on the whiteboard: a $6M Series A lead check. Then Marcus quietly adds two sharp clauses at the bottom: a 2x participating liquidation preference and investor veto rights over your next executive hires. Sarah watches carefully to see how you negotiate under pressure.",
                "We are ready to discuss a $6M lead check, provided you accept Marcus's protective clauses.",
                List.of(
                        new AdventureChoiceDto(
                                "counter-clean-terms",
                                "Recusar cláusulas predatórias com elegância e propor padrão 1x limpo",
                                "We would be thrilled to partner with you, Sarah, but we need a clean standard 1x non-participating preference so founder and investor incentives stay fully aligned.",
                                "DIPLOMATIC",
                                "standard 1x non-participating",
                                "term-sheet-climax",
                                "Sarah smiles outright—she was testing whether you read the fine print, and she immediately strikes Marcus's 2x clause."
                        ),
                        new AdventureChoiceDto(
                                "trade-board-observer",
                                "Oferecer assento de observador no conselho em troca de autonomia executiva",
                                "Rather than hiring vetoes that slow execution, we can offer a board observer seat alongside full quarterly KPI transparency.",
                                "ANALYTICAL",
                                "offer a board observer seat",
                                "term-sheet-climax",
                                "Marcus nods grudgingly at the sophisticated counteroffer, clearing the table for the final investment vote."
                        ),
                        new AdventureChoiceDto(
                                "issue-valuation-ultimatum",
                                "Pressionar com ultimato agressivo ameaçando sair da sala",
                                "We have three other funds lined up, so drop those terms and give us a $40M cap today or we walk out of this room.",
                                "ASSERTIVE",
                                "walk out of this room",
                                "final-salvage-huddle",
                                "The room goes ice-cold. Sarah closes her marker calmly and requests a five-minute private partner caucus."
                        )
                ),
                false, null, boardroomImg, sarahAvatar
        ));

        n.put("client-audit-pressure", new AdventureNodeDto(
                "client-audit-pressure",
                "Act IV: The Exclusivity Squeeze",
                "Private Partner Conference Room",
                "Partner Marcus Cole",
                "Marcus taps his pen rhythmically against your customer list. 'You handled the hard questions well, but given ApexCloud's move and the onboarding history, our investment committee needs downside protection. We will put an offer together only if you grant us forty-five days of exclusivity and accept a 20% haircut on your valuation cap.'",
                "Give us forty-five days of exclusivity and a lower cap so we can audit every contract.",
                List.of(
                        new AdventureChoiceDto(
                                "negotiate-21-day-window",
                                "Aceitar auditoria rigorosa mas limitar exclusividade a 21 dias",
                                "You are welcome to audit every single contract, Marcus, but forty-five days stalls our momentum. Let's agree on twenty-one days of exclusivity at a fair market cap.",
                                "DIPLOMATIC",
                                "twenty-one days of exclusivity",
                                "term-sheet-climax",
                                "Sarah steps in approvingly—your disciplined boundary shows you protect your company without being adversarial."
                        ),
                        new AdventureChoiceDto(
                                "propose-tranche-upside",
                                "Propor rodada ponte com ajuste automático ao atingir metas do 3º tri",
                                "If valuation risk is the main hurdle, let's structure a smaller entry check with an automatic step-up tied to Q3 milestones.",
                                "ANALYTICAL",
                                "step-up tied to q3 milestones",
                                "final-salvage-huddle",
                                "Marcus and Sarah step out for five minutes to review your structured bridge proposal."
                        )
                ),
                false, null, coverImg, marcusAvatar
        ));

        // ACT V — CLIMAX SHOWDOWN
        n.put("term-sheet-climax", new AdventureNodeDto(
                "term-sheet-climax",
                "Act V: The Final Partner Question",
                "Private Partner Lounge",
                "Managing Partner Sarah Chen",
                "Sarah slides a crisp, single-page summary sheet across the mahogany table—a $6M Series A lead offer with clean terms. Marcus leans forward for the final test before signing off. 'Every founder knows how to raise capital,' he says quietly. 'Few know how to deploy it with discipline. If we wire six million next month, what is your exact 90-day priority?'",
                "If we wire $6M next month, what is your exact 90-day capital allocation priority?",
                List.of(
                        new AdventureChoiceDto(
                                "balanced-growth-discipline",
                                "Priorizar engenharia enterprise e conversão com eficiência de capital",
                                "We will allocate capital toward enterprise security engineering and two senior account executives, keeping burn disciplined until ARR doubles.",
                                "ANALYTICAL",
                                "allocate capital toward enterprise",
                                "term-sheet-discussion",
                                "Sarah reaches for her fountain pen and smiles—you just delivered a textbook Series A executive close!"
                        ),
                        new AdventureChoiceDto(
                                "co-build-gtm-partnership",
                                "Alinhar expansão comercial usando a rede de clientes do fundo",
                                "Beyond core R&D, we want to leverage your portfolio network to close three anchor enterprise logos in the next ninety days.",
                                "DIPLOMATIC",
                                "leverage your portfolio network",
                                "strategic-bridge-offer",
                                "Sarah lights up at your collaborative mindset and immediately drafts a co-led strategic partnership with warm Fortune 500 introductions!"
                        ),
                        new AdventureChoiceDto(
                                "overpromise-hypergrowth",
                                "Prometer contratação acelerada e crescimento agressivo a qualquer custo",
                                "We plan to triple headcount next quarter and outspend ApexCloud on global marketing right away!",
                                "ASSERTIVE",
                                "triple headcount next quarter",
                                "founder-advisory-compromise",
                                "Both partners freeze at the reckless burn plan—they pull back the lead Series A and offer a smaller capped note instead."
                        )
                ),
                false, null, coverImg, sarahAvatar
        ));

        n.put("final-salvage-huddle", new AdventureNodeDto(
                "final-salvage-huddle",
                "Act V: Returning from the Caucus",
                "Menlo Park Venture Capital Office",
                "Partner Marcus Cole",
                "Five tense minutes later, Sarah and Marcus re-enter the boardroom. The warm smiles are gone, replaced by cool institutional focus. Marcus sets a slim folder down. 'We respect your technology, not the friction we hit earlier. Before we make a final call, tell us plainly what kind of partnership you actually want from this firm.'",
                "Before we make our final call, tell us plainly what kind of partnership you want here.",
                List.of(
                        new AdventureChoiceDto(
                                "pragmatic-bridge-close",
                                "Propor uma ponte estratégica vinculada a resultados claros",
                                "I want a high-trust partnership built on evidence. Let's start with a milestone bridge today and earn your full Series A lead in Q3.",
                                "DIPLOMATIC",
                                "start with a milestone bridge",
                                "strategic-bridge-offer",
                                "Sarah's shoulders relax—your maturity salvages the room and wins a tailored $2.5M strategic partnership!"
                        ),
                        new AdventureChoiceDto(
                                "accept-observership-note",
                                "Aceitar um cheque menor para provar execução no próximo trimestre",
                                "Fair enough—let us earn your conviction over the next two quarters with a smaller advisory note and monthly metric reviews.",
                                "EMPATHETIC",
                                "earn your conviction over",
                                "founder-advisory-compromise",
                                "Marcus nods respectfully and approves a $1M strategic note to extend your runway without surrendering control."
                        ),
                        new AdventureChoiceDto(
                                "burn-bridge-walkout",
                                "Encerrar a reunião com hostilidade acusando o fundo de perder tempo",
                                "Clearly you don't understand AI markets, so let's not waste any more time here.",
                                "ASSERTIVE",
                                "waste any more time",
                                "valuation-standoff",
                                "Sarah closes her leather folio cleanly and wishes you luck elsewhere—the door on Sand Hill Road shuts."
                        )
                ),
                false, null, boardroomImg, marcusAvatar
        ));

        // ENDINGS (4 DISTINCT EARNED RESOLUTIONS)
        n.put("term-sheet-discussion", new AdventureNodeDto(
                "term-sheet-discussion",
                "Resolution: Series A Term Sheet Lead",
                "Private Partner Lounge, Menlo Park",
                "Managing Partner Sarah Chen",
                "Sarah slides the countersigned term sheet across the table and shakes your hand firmly. 'You knew your numbers cold, defended your moat against ApexCloud, and negotiated clean terms without blinking. Welcome to the portfolio—we're leading your $6M Series A!' Masterclass B2 executive communication.",
                "Welcome to the portfolio—we are proud to lead your $6M Series A round!",
                List.of(), true, "VICTORY_DEAL", coverImg, sarahAvatar
        ));

        n.put("strategic-bridge-offer", new AdventureNodeDto(
                "strategic-bridge-offer",
                "Resolution: Strategic Bridge Partnership",
                "Private Partner Lounge, Menlo Park",
                "Managing Partner Sarah Chen",
                "'We love your pragmatism and composure under fire,' Sarah says warmly. 'Let's close a $2.5M strategic extension today, introduce you to five Fortune 500 CIOs this week, and lock in an automatic Series A step-up once Q3 hits.' A sharp, durable diplomatic win.",
                "Let's close a strategic partnership today with a clear path to Series A.",
                List.of(), true, "DIPLOMATIC_SUCCESS", coverImg, sarahAvatar
        ));

        n.put("founder-advisory-compromise", new AdventureNodeDto(
                "founder-advisory-compromise",
                "Resolution: Convertible Note Compromise",
                "Sand Hill Road Courtyard",
                "Partner Marcus Cole",
                "You walk out into the California sun with a $1M convertible advisory note rather than the full $6M Series A lead. It buys you nine months of runway and keeps the firm's door open—proving that disciplined capital planning matters as much as bold vision in Silicon Valley.",
                "You have the runway to prove the numbers—come back next quarter and show us.",
                List.of(), true, "EXILE_COMPROMISE", boardroomImg, marcusAvatar
        ));

        n.put("valuation-standoff", new AdventureNodeDto(
                "valuation-standoff",
                "Resolution: Valuation Standoff",
                "Boardroom Exit, Menlo Park",
                "Managing Partner Sarah Chen",
                "Sarah closes her leather folio with icy politeness. 'We back bold founders, never hostile ultimatums. Best of luck with those other funds—we will pass on this round.' In high-stakes B2 negotiation, leverage vanishes the moment composure breaks.",
                "We will pass on this round. Best of luck with your fundraise.",
                List.of(), true, "DEAD_END", coverImg, sarahAvatar
        ));

        return n;
    }

    // =========================================================================
    // 3. FIRST MORNING IN DUBLIN (CEFR A1 — EVERYDAY_SURVIVAL)
    //    13 nodes | 5 decisions deep | 4 earned endings
    // =========================================================================
    private static Map<String, AdventureNodeDto> buildDublinMorningNodes() {
        String busImg = "/images/adventures/scenes/adv-dublin-morning/bus-station.jpg";
        String cafeImg = "/images/adventures/scenes/adv-dublin-morning/breakfast-cafe.jpg";
        String coverImg = "/images/adventures/covers/adv-dublin-morning.jpg";
        String liamAvatar = "/images/adventures/characters/passenger-marco.jpg";
        String aoifeAvatar = "/images/adventures/characters/barista-aoife.jpg";

        Map<String, AdventureNodeDto> n = new LinkedHashMap<>();

        // ACT I — HOOK (A1)
        n.put("bus-plaza-arrival", new AdventureNodeDto(
                "bus-plaza-arrival",
                "Act I: Sunrise at Dublin Bus Plaza",
                "O'Connell Street, Dublin",
                "Station Helper Liam",
                "You step off the blue airport bus into cool, golden Dublin air! Red brick buildings glow in the morning sun, and seagulls fly over the river. A friendly station helper in a green vest smiles and waves at you. 'Good morning! Is this your first time in Dublin? Can I help you find a place?'",
                "Good morning! First time in Dublin? Can I help you find something?",
                List.of(
                        new AdventureChoiceDto(
                                "polite-directions",
                                "Pedir direções educadamente com 'Excuse me' e 'Is there...'",
                                "Good morning! Excuse me, is there a nice café near Ha'penny Bridge, and is it far to walk?",
                                "DIPLOMATIC",
                                "is there a nice",
                                "breakfast-cafe-counter",
                                "Liam smiles brightly at your clear English and points straight toward a warm brick café by the river!"
                        ),
                        new AdventureChoiceDto(
                                "ask-slowly",
                                "Pedir para falar devagar e perguntar sobre um café perto do hostel",
                                "Hi! I am from Brazil. Sorry, could you speak a bit more slowly? Where is a good breakfast café near here?",
                                "EMPATHETIC",
                                "speak a bit more slowly",
                                "breakfast-cafe-counter",
                                "Liam slows down warmly, walks with you to the corner, and shows you his favorite neighborhood bakery!"
                        ),
                        new AdventureChoiceDto(
                                "short-portugles",
                                "Responder de forma brusca traduzindo literalmente do português",
                                "Have coffee here? Tell me fast!",
                                "ASSERTIVE",
                                "have coffee here",
                                "rainy-street-detour",
                                "Liam looks confused by 'Have coffee here?' and points vaguely down the noisy main street just as dark clouds roll in."
                        )
                ),
                false, null, busImg, liamAvatar
        ));

        // ACT II — RISING ACTION (A1)
        n.put("breakfast-cafe-counter", new AdventureNodeDto(
                "breakfast-cafe-counter",
                "Act II: The Cozy Brick Café",
                "Temple Bar Morning Bakery",
                "Barista Aoife",
                "Warm coffee smell and fresh bread welcome you inside the brick café! Barista Aoife smiles from behind the shiny brass coffee machine. 'Good morning! Welcome in! What can I get for you today?' As you sit near the window, you spot a small green notebook left on the chair next to you.",
                "Good morning! Welcome in! What can I get for you today?",
                List.of(
                        new AdventureChoiceDto(
                                "polite-breakfast",
                                "Fazer o pedido com cortesia usando 'I'd like to have...'",
                                "Good morning! I'd like to have a cappuccino with oat milk and a warm croissant, please. Also, still water!",
                                "DIPLOMATIC",
                                "i'd like to have",
                                "temple-bar-notebook-twist",
                                "Aoife beams at your polite order—then gasps when she notices the green songbook on your chair!"
                        ),
                        new AdventureChoiceDto(
                                "check-allergy",
                                "Perguntar sobre ingredientes e alergia antes de pedir",
                                "Hi! Does the pastry have nuts? I'm allergic to peanuts. If it is safe, I'd like tea and toast, please!",
                                "ANALYTICAL",
                                "allergic to peanuts",
                                "temple-bar-notebook-twist",
                                "Aoife checks carefully, confirms it is completely nut-free, and notices the lost green notebook beside your cup!"
                        )
                ),
                false, null, cafeImg, aoifeAvatar
        ));

        n.put("rainy-street-detour", new AdventureNodeDto(
                "rainy-street-detour",
                "Act II: Sudden Irish Drizzle",
                "Red-Door Corner Street, Dublin",
                "Musician Liam",
                "Oh no—soft Irish rain starts to fall on your suitcase as you walk down the noisy road! You hurry under a dry green shop awning. A cheerful young man carrying a guitar case laughs kindly as he shakes his umbrella. 'Welcome to Ireland—four seasons in ten minutes! Are you looking for a warm café or your hostel?'",
                "Irish weather changes fast! Are you looking for a warm café or your hostel?",
                List.of(
                        new AdventureChoiceDto(
                                "polite-ask-cafe",
                                "Usar 'Excuse me, where is...' para encontrar abrigo e café",
                                "Excuse me, where is a warm café near here? I am cold and I need a hot drink, please!",
                                "DIPLOMATIC",
                                "excuse me, where is",
                                "bookstore-rain-shelter",
                                "He smiles at your friendly English and opens the red wooden door right behind you—a cozy riverside bookshop and tea bar!"
                        ),
                        new AdventureChoiceDto(
                                "ask-hostel-help",
                                "Pedir ajuda gentilmente para achar o caminho de Temple Bar",
                                "Hi! Can you help me, please? I want to walk to Temple Bar and Liffey Hostel.",
                                "EMPATHETIC",
                                "can you help me",
                                "temple-bar-notebook-twist",
                                "He gladly shows you the dry shortcut into Temple Bar—and drops a small postcard from his pocket as he runs off!"
                        )
                ),
                false, null, busImg, liamAvatar
        ));

        // ACT III — MIDPOINT TWIST (A1)
        n.put("temple-bar-notebook-twist", new AdventureNodeDto(
                "temple-bar-notebook-twist",
                "Act III: The Lost Green Songbook",
                "Temple Bar Cobblestone Lane",
                "Barista Aoife",
                "Surprise! Aoife looks at the green notebook and smiles wide. 'That belongs to my brother Liam—he plays guitar at Ha'penny Bridge at 11 o'clock! All his new songs are inside!' Just then, you check your phone: Liffey Hostel wants you to confirm your room before 12 o'clock, and soft rain is starting outside.",
                "That songbook belongs to my brother at Ha'penny Bridge! What do you want to do first?",
                List.of(
                        new AdventureChoiceDto(
                                "walk-to-bridge-first",
                                "Oferecer-se para devolver o caderno na ponte antes do show",
                                "Don't worry! I can walk to Ha'penny Bridge right now and return this notebook to him before his show.",
                                "EMPATHETIC",
                                "return this notebook",
                                "hapenny-bridge-musician",
                                "Aoife lends you a bright yellow umbrella and points straight down the cobblestone lane to the famous white bridge!"
                        ),
                        new AdventureChoiceDto(
                                "go-hostel-first",
                                "Explicar que precisa confirmar o hostel primeiro e depois levar",
                                "I need to check my bag at Liffey Hostel first, please. Is the hostel on the way to the bridge?",
                                "ANALYTICAL",
                                "check my bag",
                                "hostel-checkin-desk",
                                "Aoife draws a tiny map on a napkin—Liffey Hostel is just two minutes away along the river!"
                        )
                ),
                false, null, cafeImg, aoifeAvatar
        ));

        n.put("bookstore-rain-shelter", new AdventureNodeDto(
                "bookstore-rain-shelter",
                "Act III: The Riverside Bookshop",
                "Winding Stair Bookshop, Dublin",
                "Bookseller Marco",
                "Inside the warm wooden bookshop, you smell old paper and hot cinnamon tea. Wait—when you pull out your paper with your hostel address, the rain made the ink blurry! You can only read the word 'Liffey' and a little drawing of a white footbridge. The friendly bookseller sees you looking worried. 'Hi there! Is everything okay? Need help with a map?'",
                "Is everything okay? Do you need help finding an address on the map?",
                List.of(
                        new AdventureChoiceDto(
                                "ask-bookseller-map",
                                "Pedir gentilmente para mostrar o hostel no mapa",
                                "Yes, please! My paper got wet in the rain. Could you show me where Liffey Hostel is on this map?",
                                "DIPLOMATIC",
                                "could you show me",
                                "hostel-checkin-desk",
                                "He dries your paper with a napkin, circles Liffey Hostel in blue pen, and shows you the short riverside walk!"
                        ),
                        new AdventureChoiceDto(
                                "buy-umbrella-ask-music",
                                "Perguntar o preço de um guarda-chuva e seguir a música na ponte",
                                "Thank you! First, how much is that small green umbrella? I also hear nice guitar music outside!",
                                "CASUAL",
                                "how much is",
                                "hapenny-bridge-musician",
                                "'Only eight euros!' he laughs. You buy the umbrella and step out toward the cheerful guitar music on Ha'penny Bridge!"
                        )
                ),
                false, null, coverImg, liamAvatar
        ));

        // ACT IV — TURNING POINT (A1)
        n.put("hapenny-bridge-musician", new AdventureNodeDto(
                "hapenny-bridge-musician",
                "Act IV: Music on Ha'penny Bridge",
                "Ha'penny Bridge, River Liffey",
                "Musician Liam",
                "The rain stops and bright sunlight shines on the white arches of Ha'penny Bridge! You spot Liam tuning his acoustic guitar—he looks stressed because his songbook is missing. When you walk over smiling, he stops playing and laughs with huge relief. 'No way! You found me! Thank you so much—where are you staying in Dublin?'",
                "Thank you so much! Where are you staying in Dublin today?",
                List.of(
                        new AdventureChoiceDto(
                                "share-hostel-name",
                                "Dizer onde está hospedado com 'I am staying at...'",
                                "You are welcome! I am staying at Liffey Hostel for three nights. Is it close to here?",
                                "DIPLOMATIC",
                                "i am staying at",
                                "riverside-terrace-climax",
                                "Liam grins wide: 'It's right next to my sister Aoife's riverside terrace! Come on—let's drop your bag and grab a free scone!'"
                        ),
                        new AdventureChoiceDto(
                                "ask-simple-directions",
                                "Perguntar o caminho passo a passo para chegar ao hostel sozinho",
                                "I am happy to help! Excuse me, how do I get to Liffey Hostel from this bridge?",
                                "ANALYTICAL",
                                "how do i get to",
                                "evening-hostel-lobby",
                                "Liam gives you super clear A1 directions—'Turn left, walk two minutes, green door!'—and waves goodbye as his crowd gathers."
                        )
                ),
                false, null, busImg, liamAvatar
        ));

        n.put("hostel-checkin-desk", new AdventureNodeDto(
                "hostel-checkin-desk",
                "Act IV: Check-In at Liffey Hostel",
                "Liffey Riverside Hostel",
                "Receptionist Aoife",
                "You roll your suitcase into the bright, colorful lobby of Liffey Riverside Hostel just before noon! Plants hang from the ceiling, and travelers chat softly in English. The receptionist smiles behind the wooden desk. 'Hello and welcome to Dublin! Are you checking in with us today?'",
                "Hello and welcome to Dublin! Are you checking in with us today?",
                List.of(
                        new AdventureChoiceDto(
                                "confirm-reservation-politely",
                                "Confirmar reserva com 'reservation under' e perguntar do café",
                                "Yes, hello! I have a reservation under my name for three nights. Here is my passport. By the way, is breakfast included?",
                                "DIPLOMATIC",
                                "reservation under",
                                "riverside-terrace-climax",
                                "She finds your booking immediately, gives you an early sunny river-view bed, and invites you out to the welcome coffee terrace!"
                        ),
                        new AdventureChoiceDto(
                                "ask-bag-storage",
                                "Perguntar educadamente se pode guardar a mala enquanto espera",
                                "Hi! I have a reservation for three nights. Can I leave my bag here while my room is getting ready?",
                                "EMPATHETIC",
                                "can i leave my bag",
                                "evening-hostel-lobby",
                                "She happily locks your suitcase in the safe room and hands you a free Dublin city map!"
                        ),
                        new AdventureChoiceDto(
                                "complain-impatiently",
                                "Reclamar com impaciência pela demora do quarto",
                                "My room must be ready now! I am waiting too long!",
                                "ASSERTIVE",
                                "waiting too long",
                                "evening-hostel-lobby",
                                "She stays polite but follows strict hostel rules, asking you to wait quietly in the lobby until standard check-in."
                        )
                ),
                false, null, coverImg, aoifeAvatar
        ));

        // ACT V — CLIMAX / WARM RESOLUTION (A1)
        n.put("riverside-terrace-climax", new AdventureNodeDto(
                "riverside-terrace-climax",
                "Act V: Sunshine on the Liffey Terrace",
                "Ha'penny Bridge Terrace, Dublin",
                "Barista Aoife",
                "Blue sky opens wide over the River Liffey! You sit at a sunny outdoor table with hot coffee, warm Irish scones, and your suitcase safely checked in. Aoife and her brother Liam smile across the table. 'You spoke great English all morning! Would you like my secret list of free Dublin parks and museums for this afternoon?'",
                "You spoke great English all morning! Would you like my local list of Dublin spots?",
                List.of(
                        new AdventureChoiceDto(
                                "accept-local-guide",
                                "Aceitar o convite com entusiasmo natural em inglês",
                                "Yes, please! That sounds wonderful. Thank you both for being so kind on my first morning!",
                                "DIPLOMATIC",
                                "that sounds wonderful",
                                "dublin-local-guide-ending",
                                "Aoife writes down three hidden gems locals love, and Liam plays a cheerful Irish tune just for you!"
                        ),
                        new AdventureChoiceDto(
                                "ask-quiet-walk",
                                "Agradecer com carinho e planejar um passeio tranquilo pelo rio",
                                "Thank you so much! I want to take a quiet walk by the river first, and I will visit those museums tomorrow.",
                                "EMPATHETIC",
                                "thank you so much",
                                "dublin-cozy-checkin-ending",
                                "Aoife hugs you warmly and draws a peaceful riverside path on your map."
                        )
                ),
                false, null, cafeImg, aoifeAvatar
        ));

        n.put("evening-hostel-lobby", new AdventureNodeDto(
                "evening-hostel-lobby",
                "Act V: Making a Choice in the Lobby",
                "Liffey Hostel Common Room",
                "Receptionist Aoife",
                "Your room key is ready at last! You drop your suitcase upstairs and come back to the cozy common room. A friendly traveler from Spain smiles over a mug of tea and asks: 'Hey! Some of us are walking to Temple Bar for live music and dinner. Do you want to come with us?'",
                "Some of us are walking to Temple Bar for music and dinner. Do you want to join us?",
                List.of(
                        new AdventureChoiceDto(
                                "join-friendly-walk",
                                "Aceitar o convite e praticar inglês com novos amigos",
                                "Yes, I would love to! Would you like to walk past Ha'penny Bridge on the way?",
                                "EMPATHETIC",
                                "would you like to",
                                "dublin-cozy-checkin-ending",
                                "Everyone cheers and welcomes you into the group—your first evening in Dublin starts with laughter and new friends!"
                        ),
                        new AdventureChoiceDto(
                                "rest-alone-map",
                                "Agradecer educadamente e preferir um passeio calmo sozinho",
                                "Thank you for asking, maybe tomorrow! I need a short rest after my flight, then I will walk around the block.",
                                "ANALYTICAL",
                                "need a short rest",
                                "dublin-solo-stroll-compromise",
                                "Your new neighbor smiles warmly and leaves you a recommendation for a quiet fish-and-chips shop nearby."
                        ),
                        new AdventureChoiceDto(
                                "give-up-stay-room",
                                "Recusar secamente por insegurança com o inglês",
                                "No, I am too tired to talk in English today. Goodbye.",
                                "CASUAL",
                                "too tired to talk",
                                "dublin-rainy-detour",
                                "You head back to your room alone as evening drizzle taps against the window—missing the warmth of Dublin outside."
                        )
                ),
                false, null, coverImg, aoifeAvatar
        ));

        // ENDINGS (4 DISTINCT EARNED RESOLUTIONS)
        n.put("dublin-local-guide-ending", new AdventureNodeDto(
                "dublin-local-guide-ending",
                "Resolution: A Warm Irish Welcome",
                "Ha'penny Bridge Terrace, Dublin",
                "Barista Aoife",
                "You sit by the sunlit river sipping warm coffee while boats glide under Ha'penny Bridge. Thanks to your polite, natural A1 English chunks, you ordered breakfast with confidence, helped a local musician, and earned Aoife's handwritten guide to Dublin's hidden gems. What a magical first morning in Ireland!",
                "Enjoy your trip in Dublin! Come back for another coffee tomorrow!",
                List.of(), true, "VICTORY_DEAL", cafeImg, aoifeAvatar
        ));

        n.put("dublin-cozy-checkin-ending", new AdventureNodeDto(
                "dublin-cozy-checkin-ending",
                "Resolution: Smooth Check-In & New Friends",
                "Liffey Riverside Hostel",
                "Receptionist Aoife",
                "Your bags are safely unpacked, your breakfast is warm, and you feel proud speaking English abroad for the very first time. Simple, clear A1 phrases like 'Excuse me', 'I'd like to have', and 'reservation under' turned a brand-new city into a welcoming home!",
                "Welcome to Dublin! You handled your first morning like a pro.",
                List.of(), true, "DIPLOMATIC_SUCCESS", coverImg, aoifeAvatar
        ));

        n.put("dublin-solo-stroll-compromise", new AdventureNodeDto(
                "dublin-solo-stroll-compromise",
                "Resolution: A Quiet Solo Afternoon",
                "River Liffey Promenade",
                "Bookseller Marco",
                "After a short nap, you take a peaceful solo stroll past bookshops and brick cafés along the river. You were a little shy today, yet you still solved every travel step in English all by yourself—and tomorrow you'll be ready to chat even more!",
                "You made it safely through day one! Tomorrow will be even easier.",
                List.of(), true, "EXILE_COMPROMISE", busImg, liamAvatar
        ));

        n.put("dublin-rainy-detour", new AdventureNodeDto(
                "dublin-rainy-detour",
                "Resolution: A Rainy Detour Around the Block",
                "O'Connell Street Rain Shower",
                "Station Helper Liam",
                "A grey Irish shower kept you indoors after a bumpy start with rushed phrases. Don't worry—every traveler learns on day one! Next time, start with warm A1 chunks like 'Excuse me, is there a café near here?' and 'I'd like to have...'—friendly English opens every door in Dublin.",
                "Remember: polite, simple phrases open every door in Dublin!",
                List.of(), true, "DEAD_END", busImg, liamAvatar
        ));

        return n;
    }

    // =========================================================================
    // 4. THE MISSING WITNESS (CEFR B1 — MYSTERY)
    //    13 nodes | 5 decisions deep | 4 earned endings
    // =========================================================================
    private static Map<String, AdventureNodeDto> buildMissingWitnessNodes() {
        String interviewImg = "/images/adventures/scenes/adv-missing-witness/soho-interview.jpg";
        String clueImg = "/images/adventures/scenes/adv-missing-witness/soho-clue-discovery.jpg";
        String coverImg = "/images/adventures/covers/adv-missing-witness.jpg";
        String stationImg = "/images/adventures/covers/adv-alpine-connection.jpg";
        String expressImg = "/images/adventures/covers/adv-vienna-express.jpg";

        String sarahAvatar = "/images/adventures/characters/sarah-lin.jpg";
        String daviesAvatar = "/images/adventures/characters/officer-davies.jpg";
        String finchAvatar = "/images/adventures/characters/arthur-finch.jpg";
        String julianAvatar = "/images/adventures/characters/julian-vance.jpg";
        String sterlingAvatar = "/images/adventures/characters/inspector-sterling.jpg";

        Map<String, AdventureNodeDto> n = new LinkedHashMap<>();

        // ACT I — HOOK
        n.put("soho-interview", new AdventureNodeDto(
                "soho-interview",
                "Act I: The Soho Corridor",
                "Bloomsbury / Soho Corridor, London",
                "Sarah Lin",
                "Neon light from a wet Soho street flickers across the narrow apartment stairwell. Sarah Lin pulls her cardigan tight around her shoulders, glancing nervously at the open door of flat 4B. 'I saw Julian leaving the building around midnight,' she whispers. 'He seemed terribly nervous and was clutching a charcoal briefcase as if his life depended on it.'",
                "I saw him leaving the building around midnight. He seemed very nervous.",
                List.of(
                        new AdventureChoiceDto(
                                "inquire-nervousness",
                                "Perguntar com tato o que deixou Julian tão nervoso",
                                "Could you tell me why he was so nervous before he left?",
                                "DIPLOMATIC",
                                "why he was",
                                "soho-clue-discovery",
                                "Sarah lowers her voice: Julian received a chilling phone call warning that Vault 14 had been compromised."
                        ),
                        new AdventureChoiceDto(
                                "inquire-direction",
                                "Perguntar qual direção ele seguiu ao sair do prédio",
                                "Which direction did he take when he walked out onto the street?",
                                "ANALYTICAL",
                                "which direction",
                                "soho-clue-discovery",
                                "Sarah points toward St. Giles Circus and lets you and Officer Davies inspect Julian's apartment right away."
                        ),
                        new AdventureChoiceDto(
                                "offer-protection",
                                "Garantir sigilo e perguntar se Julian deixou algo com ela",
                                "You can trust me, Sarah. Did he leave a message or mention any contact before running?",
                                "EMPATHETIC",
                                "can trust me",
                                "soho-back-alley-witness",
                                "Touched by your calm assurance, Sarah presses a scratched Vault 14 keycard into your palm and whispers about a black sedan outside!"
                        )
                ),
                false, null, interviewImg, sarahAvatar
        ));

        // ACT II — INVESTIGATION
        n.put("soho-clue-discovery", new AdventureNodeDto(
                "soho-clue-discovery",
                "Act II: Following the Clues",
                "Julian's Apartment, Soho",
                "Officer Davies",
                "Rain drums against the sash window of Julian's ransacked flat. Papers lie scattered across the rug, yet the wall safe stands empty. Officer Davies holds up two evidence bags under his flashlight. 'Detective, we secured the room. We found a torn Nightjet train ticket stub and a matchbook from The Rusty Anchor pub down in Canary Wharf.'",
                "Detective, we found a torn ticket stub and a pub matchbook near the desk.",
                List.of(
                        new AdventureChoiceDto(
                                "inspect-ticket",
                                "Examinar o bilhete e cruzar o horário com o fósforo do pub",
                                "Could I inspect the ticket stub first? If the train leaves at 01:15, he might still be meeting his contact at Canary Wharf.",
                                "ANALYTICAL",
                                "inspect the ticket",
                                "docklands-informant",
                                "Sharp deduction! The matchbook has a handwritten time—00:30—sending you racing east to The Rusty Anchor."
                        ),
                        new AdventureChoiceDto(
                                "question-break-in",
                                "Verificar como os invasores entraram sem arrombar a fechadura",
                                "Wait a second, Davies—did anyone check whether the intruders forced the lock on the front door?",
                                "DIPLOMATIC",
                                "forced the lock",
                                "vault14-mole-twist",
                                "Davies examines the brass deadbolt and goes pale: zero scratch marks—whoever raided this flat used an official master pass!"
                        )
                ),
                false, null, clueImg, daviesAvatar
        ));

        n.put("soho-back-alley-witness", new AdventureNodeDto(
                "soho-back-alley-witness",
                "Act II: The Rainy Alley Keycard",
                "Back Alley Behind Flat 4B, Soho",
                "Officer Davies",
                "Beneath a buzzing streetlamp in the back lane, you show Officer Davies the scratched Vault 14 audit keycard Sarah entrusted to you. A sticky note on the reverse reads: *Finch — Rusty Anchor — 00:30*. Suddenly, twin headlights flare at the mouth of the alley—an unmarked black sedan idles there, watching the building!",
                "That black sedan is watching the stairwell. Should we move on the Canary Wharf lead or secure Sarah first?",
                List.of(
                        new AdventureChoiceDto(
                                "trace-keycard-wharf",
                                "Seguir discretamente pela saída lateral até o informante em Canary Wharf",
                                "Let's slip out the side passage and trace this keycard to Arthur Finch at Canary Wharf before that sedan follows us.",
                                "ANALYTICAL",
                                "trace this keycard",
                                "docklands-informant",
                                "You melt into the Soho fog unseen and reach the docklands pub minutes before midnight closes in."
                        ),
                        new AdventureChoiceDto(
                                "protect-sarah-first",
                                "Garantir escolta segura para Sarah e acionar o Inspetor-Chefe Sterling",
                                "Our priority is to keep Sarah safe—call Chief Inspector Sterling privately so she has an unmarked escort.",
                                "EMPATHETIC",
                                "keep sarah safe",
                                "vault14-mole-twist",
                                "Sterling arrives personally within minutes—and reveals a chilling secret about why that sedan knew Julian's address!"
                        )
                ),
                false, null, clueImg, daviesAvatar
        ));

        // ACT III — MIDPOINT TWIST
        n.put("docklands-informant", new AdventureNodeDto(
                "docklands-informant",
                "Act III: The Waterfront Informant",
                "The Rusty Anchor Pub, Canary Wharf",
                "Arthur Finch",
                "Fog rolls off the Thames as you step into the dim, oak-paneled pub. Arthur Finch sits alone in the back booth, turning a cold glass between his fingers. 'London is cold tonight, detective, and curious people catch pneumonia. Especially when someone inside the prosecutor's office just sold Julian's safe house to the corporate syndicate! What makes you think I should trust you?'",
                "Someone inside the prosecutor's office leaked Julian's safe house. Why should I trust you?",
                List.of(
                        new AdventureChoiceDto(
                                "present-credentials",
                                "Apresentar credenciais discretamente focando na segurança de Julian",
                                "I am investigating corporate fraud off the main radio, and I only want to ensure his safety before the syndicate reaches him.",
                                "DIPLOMATIC",
                                "ensure his safety",
                                "st-pancras-shadow-trap",
                                "Finch studies your eyes, lowers his voice, and whispers Julian's secret recognition phrase for King's Cross Platform 3!"
                        ),
                        new AdventureChoiceDto(
                                "leverage-vault14",
                                "Demonstrar conhecimento real sobre o Vault 14 e os registros suíços",
                                "I already know about Vault 14 and the Swiss audit logs. Help me reach Julian before the board's fixers close the net.",
                                "ANALYTICAL",
                                "swiss audit logs",
                                "st-pancras-shadow-trap",
                                "Realizing you hold genuine proof, Finch slides a folded decryption key across the mahogany table and gives you Platform 3."
                        ),
                        new AdventureChoiceDto(
                                "threaten-finch",
                                "Pressionar Finch com ameaça de prisão por obstrução",
                                "Stop playing games or I will have you arrested for obstructing a fraud investigation!",
                                "ASSERTIVE",
                                "arrested for obstructing",
                                "syndicate-fixer-ambush",
                                "Finch stands up coldly and disappears into the back kitchen—leaving you face-to-face with two syndicate fixers outside the door!"
                        )
                ),
                false, null, coverImg, finchAvatar
        ));

        n.put("vault14-mole-twist", new AdventureNodeDto(
                "vault14-mole-twist",
                "Act III: The Mole Inside the Inquiry",
                "Thames Embankment Private Briefing",
                "Chief Inspector Sterling",
                "Under the iron arches of Waterloo Bridge, Chief Inspector Sterling speaks in a clipped whisper. 'You were right about the deadbolt. An internal audit confirms a senior liaison leaked Julian's witness dossier to the corporate board an hour ago. That means police dispatch is compromised! Our only clean lead puts Julian boarding the 01:15 sleeper out of King's Cross.'",
                "Police dispatch is compromised, and Julian is boarding the 01:15 sleeper at King's Cross. How do we move?",
                List.of(
                        new AdventureChoiceDto(
                                "request-silent-escort",
                                "Operar em silêncio de rádio até interceptar Julian na plataforma",
                                "Let's keep this off the radio completely—just you, Davies, and me approaching Platform 3 quietly before the fixers spot us.",
                                "DIPLOMATIC",
                                "keep this off the radio",
                                "st-pancras-shadow-trap",
                                "Sterling agrees immediately and drives you silently through the rainy backstreets straight to King's Cross!"
                        ),
                        new AdventureChoiceDto(
                                "trace-burner-signal",
                                "Rastrear o sinal do celular descartável para antecipar os capangas",
                                "Can your tech team triangulate the phone that threatened Julian so we know where the syndicate's fixers are waiting?",
                                "ANALYTICAL",
                                "triangulate the phone",
                                "syndicate-fixer-ambush",
                                "The ping lights up right inside the King's Cross underpass—putting you on a direct collision course with the fixers!"
                        )
                ),
                false, null, coverImg, sterlingAvatar
        ));

        // ACT IV — TURNING POINT
        n.put("st-pancras-shadow-trap", new AdventureNodeDto(
                "st-pancras-shadow-trap",
                "Act IV: Shadows on the Concourse",
                "King's Cross Main Concourse, 01:04 AM",
                "Officer Davies",
                "The vast arched roof of King's Cross echoes with late-night announcements. Near the ticket gates, two cold-eyed men in dark overcoats scan every passenger boarding the 01:15 express. Across the hall, you spot Julian Vance disguised in a rail worker's high-visibility jacket, edging toward Platform 3. Davies grips your arm. 'If we rush in openly, those fixers will spot him too!'",
                "Two syndicate fixers are watching the gates. How do we reach Julian without alerting them?",
                List.of(
                        new AdventureChoiceDto(
                                "use-finch-safeword",
                                "Contornar pelo corredor de serviço e abordar Julian com calma",
                                "Take the staff corridor around the barriers so I can speak with him quietly on Platform 3 without drawing attention.",
                                "DIPLOMATIC",
                                "speak with him quietly",
                                "kings-cross-interception",
                                "Using Sterling's clearance pass, you slip behind the iron gates and step quietly beside Julian in the platform mist."
                        ),
                        new AdventureChoiceDto(
                                "divert-fixers-british-transport",
                                "Pedir à segurança ferroviária uma checagem de rotina nos suspeitos",
                                "Ask transport security to create a security check at Gate 2—that will keep the fixers occupied while I reach Platform 3.",
                                "ANALYTICAL",
                                "create a security check",
                                "kings-cross-interception",
                                "Transport officers smoothly request IDs from the two overcoats, clearing your path straight to Julian Vance!"
                        )
                ),
                false, null, stationImg, daviesAvatar
        ));

        n.put("syndicate-fixer-ambush", new AdventureNodeDto(
                "syndicate-fixer-ambush",
                "Act IV: Confrontation in the Underpass",
                "King's Cross Pedestrian Underpass",
                "Arthur Finch",
                "Footsteps echo off the tiled underpass walls as two corporate legal fixers step into your path—followed unexpectedly by Arthur Finch watching from the shadows! The lead fixer holds up a civil court paper. 'Stand aside, detective. We hold a corporate property injunction over Julian Vance's stolen company drive.' Overhead, the 01:15 departure bell chimes!",
                "The fixers are blocking the underpass with a fake civil injunction—and the train leaves in six minutes!",
                List.of(
                        new AdventureChoiceDto(
                                "bluff-scotland-yard-warrant",
                                "Invocar mandado criminal da Scotland Yard que supera liminar civil",
                                "A civil injunction means nothing against an active federal fraud warrant signed by Chief Inspector Sterling. Step aside or face obstruction charges.",
                                "ANALYTICAL",
                                "federal fraud warrant",
                                "kings-cross-interception",
                                "The fixers hesitate at Sterling's name—and Finch nods approvingly as you sprint past them up to Platform 3!"
                        ),
                        new AdventureChoiceDto(
                                "negotiate-press-leverage",
                                "Avisar que cópias verificadas já estão prontas para a imprensa financeira",
                                "If you delay me for one more second, the Vault 14 ledger is already sent to the press by morning. Let me pass peacefully.",
                                "DIPLOMATIC",
                                "already sent to the press",
                                "platform-three-standoff",
                                "Fear flickers across the fixer's face—they step back grudgingly, though they trail close behind you onto the platform!"
                        )
                ),
                false, null, coverImg, finchAvatar
        ));

        // ACT V — CLIMAX SHOWDOWN
        n.put("kings-cross-interception", new AdventureNodeDto(
                "kings-cross-interception",
                "Act V: Platform 3 Confession",
                "King's Cross Platform 3",
                "Julian Vance",
                "Steam curls around the midnight sleeper as Julian Vance turns sharply, his hand trembling around the charcoal briefcase. 'Are you the detective Sarah warned me about? I have the encrypted titanium drive with every offshore transfer—but if there is a mole inside the prosecutor's office, staying in London could cost me my life. Tell me straight: what happens if I trust you?'",
                "I have the encrypted drive, but there is a mole in the office. What happens if I trust you?",
                List.of(
                        new AdventureChoiceDto(
                                "offer-protection-deal",
                                "Garantir proteção direta da Scotland Yard sob selo de Sterling",
                                "Chief Inspector Sterling personally sealed your file off the grid. We have full witness protection ready right now—you will be safe.",
                                "DIPLOMATIC",
                                "witness protection",
                                "scotland-yard-triumph",
                                "Julian exhales in immense relief, unlocks the charcoal case, and places the titanium master drive firmly into your hands!"
                        ),
                        new AdventureChoiceDto(
                                "coordinate-public-audit",
                                "Propor depósito simultâneo na corte e na imprensa financeira",
                                "We won't hide it in one vault—let's release verified copies to Sterling's court unit and financial journalists simultaneously so nobody can silence you.",
                                "ANALYTICAL",
                                "release verified copies",
                                "whistleblower-press-leak",
                                "Julian nods sharply—making the evidence public immediately removes every reason for the syndicate to hunt him!"
                        ),
                        new AdventureChoiceDto(
                                "advise-exile",
                                "Priorizar a fuga segura de Julian no trem noturno para Viena",
                                "Your life comes first, Julian. You should board the train right now and testify safely from abroad once we clear the mole.",
                                "EMPATHETIC",
                                "board the train",
                                "vienna-exile-escape",
                                "With a grateful nod, Julian steps aboard Carriage 4 as the doors slide shut into the misty London night."
                        )
                ),
                false, null, stationImg, julianAvatar
        ));

        n.put("platform-three-standoff", new AdventureNodeDto(
                "platform-three-standoff",
                "Act V: Midnight Departure Standoff",
                "King's Cross Platform 3 — Carriage 4",
                "Julian Vance",
                "Whistles shriek as the Nightjet doors begin to close! Behind you, the two syndicate fixers rush through the ticket barrier while Officer Davies sprints to block them. Halfway up the train steps, Julian Vance grips the titanium drive and locks eyes with you. 'I have ten seconds before this train moves, detective—give me the call!'",
                "The fixers are right behind you and the train is moving—give me the call!",
                List.of(
                        new AdventureChoiceDto(
                                "signal-press-escort",
                                "Pedir a cópia criptografada enquanto cobre o embarque dele",
                                "Stay safe on board, Julian—just hand me the encrypted copy now and I will put the Vault 14 ledger on every front page by dawn!",
                                "DIPLOMATIC",
                                "hand me the encrypted copy",
                                "whistleblower-press-leak",
                                "Julian tosses you the micro-drive cleanly over the barrier as the train pulls away—out of the fixers' reach forever!"
                        ),
                        new AdventureChoiceDto(
                                "cover-his-escape",
                                "Instruí-lo a partir com segurança enquanto segura os capangas",
                                "Don't look back—get on the train and disappear to Vienna! I will hold these men off here.",
                                "EMPATHETIC",
                                "get on the train",
                                "vienna-exile-escape",
                                "Davies steps beside you to block the platform; the express accelerates smoothly into the dark with Julian safe aboard."
                        ),
                        new AdventureChoiceDto(
                                "try-physical-arrest",
                                "Exigir aos gritos que ele largue a maleta sob voz de prisão",
                                "Freeze, Julian! Drop the briefcase now or I will arrest you on this platform!",
                                "ASSERTIVE",
                                "drop the briefcase now",
                                "cold-trail-deadend",
                                "Terrified that you might be working with the mole, Julian bolts back through the connecting carriage and vanishes into the London night."
                        )
                ),
                false, null, expressImg, julianAvatar
        ));

        // ENDINGS (4 DISTINCT EARNED RESOLUTIONS)
        n.put("scotland-yard-triumph", new AdventureNodeDto(
                "scotland-yard-triumph",
                "Resolution: Justice Served at Dawn",
                "New Scotland Yard, Westminster",
                "Chief Inspector Sterling",
                "Morning light breaks over the Thames as Chief Inspector Sterling signs the final arrest warrants. The titanium drive exposed both the corporate syndicate and the compromised liaison inside the inquiry. Julian Vance is safe under sealed witness protection, and your calm investigative English delivered an airtight triumph.",
                "Brilliant work, detective. Julian Vance is safe and the indictments are confirmed.",
                List.of(), true, "VICTORY_DEAL", coverImg, sterlingAvatar
        ));

        n.put("whistleblower-press-leak", new AdventureNodeDto(
                "whistleblower-press-leak",
                "Resolution: Sunlight on Vault 14",
                "Fleet Street & Scotland Yard",
                "Chief Inspector Sterling",
                "By seven in the morning, verified Vault 14 audit records hit both the High Court registry and London's front pages simultaneously. Stripped of secrecy, the syndicate collapses overnight—and Julian Vance steps safely into public protection. A bold, strategic diplomatic victory!",
                "Putting the verified ledger in the daylight saved Julian and broke the syndicate.",
                List.of(), true, "DIPLOMATIC_SUCCESS", coverImg, sterlingAvatar
        ));

        n.put("vienna-exile-escape", new AdventureNodeDto(
                "vienna-exile-escape",
                "Resolution: The Shadow Departure",
                "King's Cross Platform 3",
                "Officer Davies",
                "The red tail lamps of the midnight express fade into the London mist. Without the drive tonight, the corporate trial faces months of delay—yet Julian Vance is alive, free, and beyond the syndicate's reach in Vienna. Sometimes saving the witness matters more than closing the file by dawn.",
                "The whistleblower lives to fight another day.",
                List.of(), true, "EXILE_COMPROMISE", expressImg, daviesAvatar
        ));

        n.put("cold-trail-deadend", new AdventureNodeDto(
                "cold-trail-deadend",
                "Resolution: The Trail Goes Cold",
                "Empty Platform 3, King's Cross",
                "Officer Davies",
                "Panic and aggression shattered Julian's fragile trust at the worst possible second. He vanished into the labyrinth of north London tunnels, and the fixers slipped away before backup arrived. In investigative English, building trust unlocks doors that intimidation slams shut.",
                "Platform 3 is empty. The trail has gone cold for tonight.",
                List.of(), true, "DEAD_END", coverImg, daviesAvatar
        ));

        return n;
    }

    // =========================================================================
    // 5. STRANDED ON THE NORTH SEA COAST (CEFR A2 — SURVIVAL)
    //    13 nodes | 5 decisions deep | 4 earned endings
    // =========================================================================
    private static Map<String, AdventureNodeDto> buildNorthSeaSurvivalNodes() {
        String shoreImg = "/images/adventures/scenes/adv-north-sea-survival/cold-shore-arrival.jpg";
        String lighthouseImg = "/images/adventures/scenes/adv-north-sea-survival/abandoned-lighthouse.jpg";
        String coverImg = "/images/adventures/covers/adv-north-sea-survival.jpg";
        String murdochAvatar = "/images/adventures/characters/captain-murdoch.jpg";
        String rossAvatar = "/images/adventures/characters/paramedic-ross.jpg";

        Map<String, AdventureNodeDto> n = new LinkedHashMap<>();

        // ACT I — HOOK (A2)
        n.put("cold-shore-arrival", new AdventureNodeDto(
                "cold-shore-arrival",
                "Act I: The Wreckage Shore",
                "Black Rock Cove, Scottish Coast",
                "Captain Murdoch",
                "Icy waves crash over the black rocks as your small boat slams onto the Scottish shore! Rain blows sideways in the dark wind. Captain Murdoch pulls his yellow hood tight and shouts over the storm: 'Our engine is completely flooded! Night is falling fast, and we will freeze out here on the wet sand. What do we do first?'",
                "Our engine is flooded and night is falling! What do we do first?",
                List.of(
                        new AdventureChoiceDto(
                                "climb-lighthouse",
                                "Subir o penhasco até o velho farol para buscar abrigo",
                                "Let's climb up to the lighthouse on the hill before the storm gets worse!",
                                "ASSERTIVE",
                                "climb up to the lighthouse",
                                "abandoned-lighthouse",
                                "You move fast up the rocky path and push open the heavy wooden door of the granite lighthouse."
                        ),
                        new AdventureChoiceDto(
                                "salvage-boat",
                                "Pegar sinalizadores e cobertores secos do barco antes de subir",
                                "Wait one minute—let's check the boat for flares and dry blankets before we climb up!",
                                "ANALYTICAL",
                                "check the boat for flares",
                                "abandoned-lighthouse",
                                "Smart call! You grab two red marine flares and a thick wool blanket before climbing safely to the tower."
                        ),
                        new AdventureChoiceDto(
                                "wait-by-hull",
                                "Ficar perto do barco esperando algum navio pesqueiro passar",
                                "Maybe we should stay near the boat and wait for a fishing vessel to see us.",
                                "CASUAL",
                                "wait for a fishing vessel",
                                "rising-tide-scramble",
                                "A freezing wave breaks right over the boat! The tide is rising too fast to stay on the beach."
                        )
                ),
                false, null, shoreImg, murdochAvatar
        ));

        // ACT II — SHELTER & FIRST CRISIS (A2)
        n.put("abandoned-lighthouse", new AdventureNodeDto(
                "abandoned-lighthouse",
                "Act II: Inside the Granite Tower",
                "Black Rock Lighthouse Base",
                "Captain Murdoch",
                "Thick stone walls block the howling North Sea wind! Inside the round room, you see an old iron fireplace with dry driftwood, a dusty shelf of tools, and a steep iron staircase leading up to the radio room. Captain Murdoch's teeth chatter loudly. 'My hands are freezing cold—should we make a fire first or check the radio upstairs?'",
                "My hands are freezing. Should we start a fire first or check the radio upstairs?",
                List.of(
                        new AdventureChoiceDto(
                                "start-fire",
                                "Acender o fogo primeiro para recuperar o calor do corpo",
                                "Let's start a fire with this dry wood first so we can warm up and think clearly.",
                                "DIPLOMATIC",
                                "start a fire",
                                "power-failure-twist",
                                "Warm orange flames fill the stone room, restoring your strength before you climb up to inspect the radio."
                        ),
                        new AdventureChoiceDto(
                                "inspect-radio",
                                "Subir logo para testar o transmissor de rádio antes que a bateria acabe",
                                "Wrap that wool blanket around your shoulders—let's check the radio upstairs right now before the battery dies!",
                                "ANALYTICAL",
                                "check the radio",
                                "storm-door-breach",
                                "You hurry up the stairs—just as a fierce gust rattles the rusted storm shutter below!"
                        )
                ),
                false, null, lighthouseImg, murdochAvatar
        ));

        n.put("rising-tide-scramble", new AdventureNodeDto(
                "rising-tide-scramble",
                "Act II: Scramble Up the Wet Cliff",
                "Slippery Cliff Path, Black Rock Cove",
                "Captain Murdoch",
                "Cold sea spray drenches your boots as you scramble away from the rising tide! Halfway up the steep granite steps toward the lighthouse, Captain Murdoch slips on wet seaweed and grabs his right ankle with a groan. 'Ugh—I twisted my ankle! Go ahead to the door if you must, I can barely walk!'",
                "I twisted my ankle on the wet rocks! I can barely walk!",
                List.of(
                        new AdventureChoiceDto(
                                "help-murdoch-inside",
                                "Apoiar o capitão no ombro para subirem juntos com segurança",
                                "I am not leaving you behind, Captain! Lean on my shoulder and we will walk slowly to the lighthouse.",
                                "EMPATHETIC",
                                "lean on my shoulder",
                                "power-failure-twist",
                                "Step by careful step, you bring Murdoch safely out of the wind and into the solid stone tower!"
                        ),
                        new AdventureChoiceDto(
                                "grab-dry-blankets",
                                "Ajudá-lo a entrar e procurar cobertores secos e primeiros socorros",
                                "Hold onto the rail! Once we get inside the door, I will find dry blankets and wrap your ankle right away.",
                                "ANALYTICAL",
                                "find dry blankets",
                                "storm-door-breach",
                                "You pull him inside the doorway and grab an old emergency kit just as the gale slams against the shutters!"
                        )
                ),
                false, null, shoreImg, murdochAvatar
        ));

        // ACT III — MIDPOINT TWIST (A2)
        n.put("power-failure-twist", new AdventureNodeDto(
                "power-failure-twist",
                "Act III: Only 8% Battery Left",
                "Lighthouse Upper Landing",
                "Captain Murdoch",
                "Bad news! Upstairs in the chilly control gallery, you wipe dust off the marine VHF radio—and spot a snapped copper antenna wire! Worse, the solar battery gauge blinks red at 8%. Murdoch shakes his head grimly. 'That tiny battery gives us one choice: fix the radio wire for a short call, or turn on the big lighthouse lamp to flash SOS at the sea!'",
                "The battery is at 8%. Should we fix the radio wire or turn on the big lamp?",
                List.of(
                        new AdventureChoiceDto(
                                "repair-cable-carefully",
                                "Emendar o fio solto da antena com calma para usar o rádio",
                                "Hold the flashlight steady for me—I can fix the loose wire with this copper clip so our radio works!",
                                "ANALYTICAL",
                                "fix the loose wire",
                                "radio-transmitter-tower",
                                "Spark! The antenna locks in, and green light glows across Emergency Channel 16!"
                        ),
                        new AdventureChoiceDto(
                                "test-lighthouse-lamp",
                                "Ligar a grande lente do farol para sinalizar em código SOS",
                                "If the radio fails, we waste the battery. Let's turn on the light and flash SOS across the dark water!",
                                "DIPLOMATIC",
                                "turn on the light",
                                "cliff-signal-dilemma",
                                "A bright white beam slices through the storm clouds—and far out past the reef, a ship's horn answers!"
                        )
                ),
                false, null, lighthouseImg, murdochAvatar
        ));

        n.put("storm-door-breach", new AdventureNodeDto(
                "storm-door-breach",
                "Act III: The Broken Storm Shutter",
                "Lighthouse Stairwell",
                "Captain Murdoch",
                "CRACK! A violent gust tears open the rusty lower storm shutter, blowing freezing rain across the floor and soaking your dry matches! At the same moment, you hear a deep foghorn out in the black sea—a rescue or fishing boat is passing near the cove right now!",
                "The shutter broke open, and a ship's horn just sounded offshore! What do we do?",
                List.of(
                        new AdventureChoiceDto(
                                "barricade-shutter-team",
                                "Fechar e travar a janela juntos para proteger o abrigo e o rádio",
                                "Help me close the storm shutter with this heavy wooden bar first, then we go straight to the radio!",
                                "DIPLOMATIC",
                                "help me close the",
                                "radio-transmitter-tower",
                                "Together you slam the timber bar into place, stopping the freezing wind and saving the radio gallery upstairs!"
                        ),
                        new AdventureChoiceDto(
                                "climb-gallery-signal",
                                "Correr imediatamente até o topo da torre para chamar o navio",
                                "That boat won't stay long—let's climb to the top right now and signal them before they pass!",
                                "ASSERTIVE",
                                "climb to the top",
                                "cliff-signal-dilemma",
                                "You sprint up the iron stairs into the wind-swept lantern deck just as distant deck lights appear through the rain!"
                        )
                ),
                false, null, lighthouseImg, murdochAvatar
        ));

        // ACT IV — TURNING POINT (A2)
        n.put("radio-transmitter-tower", new AdventureNodeDto(
                "radio-transmitter-tower",
                "Act IV: Contact on Channel 16",
                "Lantern Radio Gallery",
                "Captain Murdoch",
                "Static crackles loudly—then a calm Scottish voice breaks through on Emergency Channel 16! *'Coast Guard Aberdeen reading weak signal. Station in distress, give your exact location and tell us if anyone is hurt!'* The battery bar drops to 5%. Murdoch hands you the microphone: 'Speak slowly and clearly!'",
                "Coast Guard Aberdeen is listening! Give our exact location and condition clearly!",
                List.of(
                        new AdventureChoiceDto(
                                "give-clear-coordinates",
                                "Informar localização exata, número de pessoas e condições do vento",
                                "This is two sailors stranded at Black Rock Lighthouse, 58 North. Our boat flooded, we have shelter, and the wind is strong.",
                                "ANALYTICAL",
                                "black rock lighthouse",
                                "helicopter-beacon-climax",
                                "Coast Guard copies every word! Rescue Helicopter 193 lifts off from Aberdeen immediately!"
                        ),
                        new AdventureChoiceDto(
                                "report-injury-priority",
                                "Informar o local e priorizar o atendimento médico para o capitão",
                                "We are at Black Rock Lighthouse on the Scottish coast. Two people here—our captain has a hurt ankle and needs warm help!",
                                "EMPATHETIC",
                                "captain has a hurt",
                                "helicopter-beacon-climax",
                                "Aberdeen dispatches Rescue 193 with a flight paramedic aboard and asks you to prepare a clear landing signal!"
                        )
                ),
                false, null, coverImg, murdochAvatar
        ));

        n.put("cliff-signal-dilemma", new AdventureNodeDto(
                "cliff-signal-dilemma",
                "Act IV: Lights Across the Reef",
                "Lighthouse Balcony",
                "Captain Murdoch",
                "Cold rain stings your face on the high iron balcony. One mile offshore, you spot the bright orange hull lights of an RNLI coastal rescue boat fighting the tall waves—they haven't seen the cove yet! You hold two red marine flares and a pocket flashlight. Murdoch shouts over the wind: 'Don't waste both flares at once!'",
                "An RNLI rescue boat is a mile out! How should we signal them safely?",
                List.of(
                        new AdventureChoiceDto(
                                "fire-staged-flares",
                                "Disparar um sinalizador agora e guardar o segundo para guiar o pouso",
                                "Good thinking—I will fire one flare now so they see our tower, and save the second flare to show them the safe cove!",
                                "ANALYTICAL",
                                "fire one flare now",
                                "cove-landing-climax",
                                "A brilliant red star arcs above the cliff! The orange lifeboat sounds two sharp horns and turns straight toward Black Rock Cove!"
                        ),
                        new AdventureChoiceDto(
                                "flash-sos-pattern",
                                "Piscar o código SOS com a grande lanterna para acionar o resgate aéreo",
                                "Let's flash three short, three long, and three short beams—they will spot our SOS and call Coast Guard Rescue!",
                                "DIPLOMATIC",
                                "flash three short",
                                "helicopter-beacon-climax",
                                "The lifeboat crew reads your textbook SOS immediately and relays your exact lighthouse pin directly to Coast Guard Helicopter 193!"
                        )
                ),
                false, null, lighthouseImg, murdochAvatar
        ));

        // ACT V — CLIMAX SHOWDOWN (A2)
        n.put("helicopter-beacon-climax", new AdventureNodeDto(
                "helicopter-beacon-climax",
                "Act V: Rotors in the Storm",
                "Lighthouse Stone Helipad",
                "Flight Paramedic Ross",
                "THUMP-THUMP-THUMP! Twin helicopter blades shake the dark sky as a blinding searchlight sweeps across the granite tower! Flight Paramedic Ross calls sharply over the radio: *'Rescue 193 overhead! Heavy mist down there—confirm your official Mayday call and tell us if the stone pad is safe for our winch!'*",
                "Rescue 193 overhead! Confirm your Mayday call and tell us if the pad is clear!",
                List.of(
                        new AdventureChoiceDto(
                                "send-mayday",
                                "Confirmar protocolo Mayday padrão e liberar o pouso no platô limpo",
                                "Mayday, Mayday! This is Black Rock Lighthouse! The flat stone pad is completely clear—we are ready for extraction!",
                                "ASSERTIVE",
                                "mayday, mayday",
                                "rescue-evacuation-victory",
                                "Ross lowers the steel rescue harness smoothly onto the pad—ten minutes later, you and Murdoch are warm and airborne!"
                        ),
                        new AdventureChoiceDto(
                                "guide-lifeboat-instead",
                                "Avisar sobre a rajada forte e coordenar apoio do barco salva-vidas",
                                "The wind is too strong near the top rocks! Can your spotlight guide the RNLI lifeboat into the calm cove below?",
                                "DIPLOMATIC",
                                "wind is too strong",
                                "lifeboat-dawn-rescue",
                                "Ross praises your smart safety judgment—the chopper lights up the calm lee shore while the orange lifeboat pulls right in!"
                        )
                ),
                false, null, coverImg, rossAvatar
        ));

        n.put("cove-landing-climax", new AdventureNodeDto(
                "cove-landing-climax",
                "Act V: Dawn Over Black Rock Cove",
                "Black Rock Cove Jetty",
                "Captain Murdoch",
                "Pale grey dawn touches the foaming North Sea as the orange RNLI all-weather lifeboat approaches the jagged reef. They are waving a green lamp, waiting for your signal to find the calm channel beside the rocks. Captain Murdoch is shivering hard. How do you finish the rescue safely?",
                "The lifeboat is waiting for our signal to enter the cove! What is our last move?",
                List.of(
                        new AdventureChoiceDto(
                                "flare-and-sos",
                                "Disparar o último sinalizador vermelho para marcar o canal calmo",
                                "Hold steady, Captain—I am firing our red distress flares from the jetty side so the lifeboat sees the calm water!",
                                "ANALYTICAL",
                                "red distress flares",
                                "lifeboat-dawn-rescue",
                                "The bright crimson glow lights up the calm water behind the reef—the RNLI boat glides right up to the stone steps!"
                        ),
                        new AdventureChoiceDto(
                                "wait-inside-for-crew",
                                "Manter o capitão aquecido dentro do farol até a equipe subir",
                                "You are too cold to walk down the wet rocks. Let's stay warm inside the lighthouse and wave from the door until the crew climbs up.",
                                "DIPLOMATIC",
                                "stay warm inside",
                                "trawler-shelter-compromise",
                                "Keeping Murdoch dry and warm takes an extra twenty minutes, but two lifeboat medics climb up with stretchers and hot flasks!"
                        ),
                        new AdventureChoiceDto(
                                "rush-down-wet-cliff",
                                "Correr depressa pelas pedras molhadas até a água gelada",
                                "Come on, let's run down the rocks to the beach right now before they leave!",
                                "CASUAL",
                                "run down the rocks",
                                "hypothermia-warning",
                                "Running on icy seaweed in the half-light causes a hard slip into the freezing surf before the rescue team can throw a line!"
                        )
                ),
                false, null, shoreImg, murdochAvatar
        ));

        // ENDINGS (4 DISTINCT EARNED RESOLUTIONS)
        n.put("rescue-evacuation-victory", new AdventureNodeDto(
                "rescue-evacuation-victory",
                "Resolution: Helicopter Extraction",
                "Rescue 193 — Inbound to Aberdeen",
                "Flight Paramedic Ross",
                "Warm blankets wrap around your shoulders inside the bright helicopter cabin as the dark Scottish cliffs shrink below. Flight Paramedic Ross grins over the headset: 'Textbook teamwork down there! You found shelter, stayed warm, fixed the signal, and gave crystal-clear English coordinates. Welcome aboard—Aberdeen in twenty minutes!'",
                "Fantastic job! You are warm, safe, and heading home to Aberdeen!",
                List.of(), true, "VICTORY_DEAL", coverImg, rossAvatar
        ));

        n.put("lifeboat-dawn-rescue", new AdventureNodeDto(
                "lifeboat-dawn-rescue",
                "Resolution: RNLI Dawn Rescue",
                "RNLI All-Weather Lifeboat Deck",
                "Captain Murdoch",
                "Golden morning sun breaks through the clouds as the sturdy orange RNLI lifeboat pulls cleanly out of Black Rock Cove. Inside the heated cabin, mugs of steaming tea warm your hands while Captain Murdoch raises his cup to you. Your calm, clear A2 English brought you both safely through a fierce North Sea storm!",
                "The lifeboat spotted our signal! We made it through the night safely.",
                List.of(), true, "DIPLOMATIC_SUCCESS", shoreImg, murdochAvatar
        ));

        n.put("trawler-shelter-compromise", new AdventureNodeDto(
                "trawler-shelter-compromise",
                "Resolution: Safe Shelter Recovery",
                "Black Rock Lighthouse Path",
                "Captain Murdoch",
                "It took longer waiting for the rescue team to hike up the muddy cliff trail, and your clothes are still damp with sea salt—but refusing to risk the slippery rocks protected Captain Murdoch from serious injury. Safe, steady survival thinking won the morning.",
                "Slow and steady saved my ankle. Thank you for keeping a cool head!",
                List.of(), true, "EXILE_COMPROMISE", lighthouseImg, murdochAvatar
        ));

        n.put("hypothermia-warning", new AdventureNodeDto(
                "hypothermia-warning",
                "Resolution: Emergency Cold-Water Recovery",
                "Aberdeen Coast Guard Clinic",
                "Flight Paramedic Ross",
                "Slipping into the icy North Sea surf brought sudden hypothermia before the lifeboat crew hauled you aboard. You made it out alive thanks to the medics, yet rushing on slippery coastal rocks nearly undid all your smart survival work. In any storm, calm English and steady footing save lives.",
                "Next time, never rush down icy cliffs in a North Sea gale—wait for the rescue crew.",
                List.of(), true, "DEAD_END", shoreImg, rossAvatar
        ));

        return n;
    }

    // =========================================================================
    // 6. THE ALPINE MIDNIGHT CONNECTION (CEFR B1 — ADVENTURE)
    //    13 nodes | 5 decisions deep | 4 earned endings
    // =========================================================================
    private static Map<String, AdventureNodeDto> buildAlpineConnectionNodes() {
        String alpineImg = "/images/adventures/scenes/adv-alpine-connection/couchette-dispute.jpg";
        String viennaCouchetteImg = "/images/adventures/scenes/adv-vienna-express/couchette-dispute.jpg";
        String alpineCover = "/images/adventures/covers/adv-alpine-connection.jpg";
        String viennaCover = "/images/adventures/covers/adv-vienna-express.jpg";

        String weberAvatar = "/images/adventures/characters/herr-weber.jpg";
        String franzAvatar = "/images/adventures/characters/conductor-franz.jpg";
        String schmidtAvatar = "/images/adventures/characters/officer-schmidt.jpg";

        Map<String, AdventureNodeDto> n = new LinkedHashMap<>();

        // ACT I — HOOK
        n.put("couchette-dispute", new AdventureNodeDto(
                "couchette-dispute",
                "Act I: The Disputed Couchette",
                "Carriage 12, Nightjet Munich–Vienna",
                "Herr Weber",
                "Snowflakes drift past the darkened window as the Munich–Vienna Nightjet accelerates into the Bavarian night. You have barely placed your coat on Berth 42 when a silver-haired gentleman in a cashmere overcoat taps the sliding door with a crisp printed ticket. 'Excuse me! I believe there is an error. My Munich printout clearly assigns Berth 42 to me.'",
                "Excuse me! I believe there is an error regarding Berth 42.",
                List.of(
                        new AdventureChoiceDto(
                                "diplomatic-check",
                                "Propor comparar os bilhetes com calma e chamar o condutor",
                                "Good evening! Could we compare our reservation slips and ask the conductor for assistance?",
                                "DIPLOMATIC",
                                "compare our reservation slips",
                                "conductor-negotiation",
                                "Herr Weber's stiff posture relaxes immediately at your courtesy, and he rings for Conductor Franz."
                        ),
                        new AdventureChoiceDto(
                                "analytical-audit",
                                "Conferir códigos de reserva e horários para identificar duplicidade",
                                "That is unusual—let's check both booking reference numbers and timestamps. It looks like a central system duplicate.",
                                "ANALYTICAL",
                                "booking reference numbers",
                                "conductor-negotiation",
                                "Herr Weber nods with quiet respect at your precision and walks with you into the corridor to greet Conductor Franz."
                        ),
                        new AdventureChoiceDto(
                                "stubborn-refusal",
                                "Recusar sair do leito em tom ríspido e defensivo",
                                "I boarded first and I am not moving my luggage anywhere tonight!",
                                "ASSERTIVE",
                                "not moving my luggage",
                                "corridor-tension-mediation",
                                "Herr Weber frowns deeply and steps into the corridor to summon Conductor Franz for formal mediation."
                        )
                ),
                false, null, alpineImg, weberAvatar
        ));

        // ACT II — RISING ACTION
        n.put("conductor-negotiation", new AdventureNodeDto(
                "conductor-negotiation",
                "Act II: Conductor Negotiation",
                "Carriage 12 Corridor",
                "Conductor Franz",
                "Conductor Franz adjusts his brass-buttoned cap and scans both QR codes on his handheld device. 'Guten Abend. My sincere apologies—our Munich server duplicated Berth 42 during a software update. Unfortunately, every standard sleeper berth in Carriage 12 is completely occupied tonight.'",
                "The server duplicated Berth 42, and all standard berths in this carriage are occupied.",
                List.of(
                        new AdventureChoiceDto(
                                "request-upgrade",
                                "Solicitar cortesmente um upgrade de cortesia pelo erro do sistema",
                                "I completely understand these glitches happen. Would it be possible to arrange a complimentary upgrade given the booking error?",
                                "DIPLOMATIC",
                                "complimentary upgrade",
                                "dining-car-blackout-twist",
                                "Franz smiles warmly at your tact and reserves a quiet Deluxe Sleeper in Car 14—inviting both of you to enjoy coffee while he prepares it!"
                        ),
                        new AdventureChoiceDto(
                                "generous-offer",
                                "Ceder o leito a Herr Weber e propor uma alternativa executiva",
                                "Herr Weber can keep Berth 42 if you have a quiet first-class lounge seat where I can work until Vienna.",
                                "EMPATHETIC",
                                "quiet first-class lounge",
                                "dining-car-blackout-twist",
                                "Deeply moved by your generosity, Herr Weber insists on buying you espresso in the dining car while Franz upgrades your ticket!"
                        ),
                        new AdventureChoiceDto(
                                "demand-refund",
                                "Exigir reembolso imediato em tom áspero",
                                "This is completely unacceptable! I paid for a sleeper and I demand an immediate refund right now!",
                                "ASSERTIVE",
                                "completely unacceptable",
                                "snowstorm-delay-twist",
                                "Franz stiffens politely and follows strict rail regulations, moving you to a temporary seat near the bistro car just as the brakes hiss!"
                        )
                ),
                false, null, viennaCouchetteImg, franzAvatar
        ));

        n.put("corridor-tension-mediation", new AdventureNodeDto(
                "corridor-tension-mediation",
                "Act II: Corridor Mediation",
                "Carriage 12 Vestibule",
                "Conductor Franz",
                "The rhythmic clatter of the rails fills an icy silence in the vestibule. Conductor Franz examines both tickets carefully and looks up at you. 'Both passengers hold valid tickets because of a Munich booking glitch. Raising voices wakes sleeping families. If we handle this calmly, I can check whether a single cabin is still free in Carriage 14.'",
                "Both tickets are valid due to a booking glitch. Can we resolve this calmly?",
                List.of(
                        new AdventureChoiceDto(
                                "apologize-to-weber",
                                "Pedir desculpas a Herr Weber pela reação precipitada",
                                "Herr Weber, I apologize for reacting so sharply—it has been a long travel day. Let's let Franz find a fair room for both of us.",
                                "EMPATHETIC",
                                "apologize for reacting",
                                "dining-car-blackout-twist",
                                "Herr Weber's eyes soften immediately. 'Forgiven—let's share a warm coffee in the dining car while Franz checks Carriage 14!'"
                        ),
                        new AdventureChoiceDto(
                                "propose-split-audit",
                                "Mudar para um tom objetivo e pedir conferência da lista do vagão 14",
                                "Fair point, Conductor. Could you check the Car 14 list while we wait quietly here so nobody else is disturbed?",
                                "ANALYTICAL",
                                "check the car 14 list",
                                "snowstorm-delay-twist",
                                "Franz nods at your improved tone and walks forward—just as heavy snow slams the windows and the cabin lights flicker!"
                        )
                ),
                false, null, alpineImg, franzAvatar
        ));

        // ACT III — MIDPOINT TWIST
        n.put("dining-car-blackout-twist", new AdventureNodeDto(
                "dining-car-blackout-twist",
                "Act III: Midnight Halt & The Swapped Folder",
                "Alpine Dining Car, Near Rosenheim",
                "Herr Weber",
                "Over steaming Viennese melange in the timber-paneled dining car, the Nightjet suddenly brakes to a snowy halt! An Alpine squall has knocked out an overhead power line ahead. Worse, as Herr Weber opens his leather portfolio to check his morning schedule, he freezes: 'Good heavens—when we shifted our bags in Carriage 12, your passport sleeve slipped inside my symphony folder! And Austrian Border Control boards early at Salzburg in twenty minutes!'",
                "Our folders got mixed up in the carriage, and Austrian Border Control boards in twenty minutes!",
                List.of(
                        new AdventureChoiceDto(
                                "help-weber-translate",
                                "Trocar os documentos com calma e ajudar a traduzir os avisos aos turistas",
                                "What a lucky catch! Let's sort out our folders right now, and I can also help Franz explain the snow delay in English to worried passengers.",
                                "EMPATHETIC",
                                "sort out our folders",
                                "border-customs-check",
                                "You recover your passport sleeve cleanly and calm a group of anxious travelers—earning genuine admiration from both Weber and Franz!"
                        ),
                        new AdventureChoiceDto(
                                "coordinate-conductor-timing",
                                "Conferir os documentos e confirmar o horário da fronteira com Franz",
                                "Thank you for noticing so quickly! Let's swap our documents back and confirm our arrival time at Salzburg with Conductor Franz.",
                                "ANALYTICAL",
                                "confirm our arrival time",
                                "border-customs-check",
                                "With passport and duplicate-berth receipt neatly clipped together, you return ready as the train glides toward the Austrian border."
                        )
                ),
                false, null, viennaCouchetteImg, weberAvatar
        ));

        n.put("snowstorm-delay-twist", new AdventureNodeDto(
                "snowstorm-delay-twist",
                "Act III: Snowstorm Siding Blackout",
                "Nightjet Bistro Car, Bavarian Alps",
                "Conductor Franz",
                "Heavy Alpine snow lashes the glass as the train shudders to a halt on a mountain siding! Emergency amber lights flicker on. Confused international passengers crowd the narrow aisle, asking in English whether they will miss their Vienna flights. Conductor Franz looks overwhelmed as his radio crackles: Austrian Border Control will board early at Salzburg once the line clears!",
                "The storm stopped our train and passengers are panicking in English! Border Control boards next!",
                List.of(
                        new AdventureChoiceDto(
                                "calm-fellow-passengers",
                                "Ajudar Franz a traduzir as instruções de segurança para os passageiros",
                                "Conductor, if you tell me the rail update, I can help explain the delay clearly in English so everyone stays calm.",
                                "DIPLOMATIC",
                                "help explain the delay",
                                "border-customs-check",
                                "Your steady, clear English quiets the corridor in seconds! Grateful, Franz hands you a signed note explaining the Munich berth glitch for Border Control."
                        ),
                        new AdventureChoiceDto(
                                "focus-own-documents",
                                "Manter foco em conferir os próprios documentos antes da fronteira",
                                "I will step out of the aisle and verify my travel documents now so I am completely ready when we reach Salzburg.",
                                "ANALYTICAL",
                                "verify my travel documents",
                                "salzburg-transfer-crisis",
                                "You organize your passport cleanly, though without Franz's signed berth note, the duplicate ticket raises questions at Salzburg!"
                        )
                ),
                false, null, alpineCover, franzAvatar
        ));

        // ACT IV — TURNING POINT
        n.put("border-customs-check", new AdventureNodeDto(
                "border-customs-check",
                "Act IV: Alpine Border Crossing",
                "Salzburg Frontier Checkpoint",
                "Officer Schmidt",
                "Snow swirls beneath the platform lamps of Salzburg as Austrian Border Control steps aboard. Officer Schmidt compares your passport against the train's passenger manifest and frowns slightly. 'Guten Abend. Your name appears twice on the Carriage 12 sleeper list—once on Berth 42 and once in Carriage 14. Please explain the mismatch and state the primary purpose of your trip to Vienna.'",
                "Your berth number shows a mismatch on our manifest. Please state the purpose of your trip to Vienna.",
                List.of(
                        new AdventureChoiceDto(
                                "declare-purpose",
                                "Explicar o erro do sistema e declarar propósito de negócios com clareza",
                                "Good evening, Officer. A Munich server glitch duplicated Berth 42, so the conductor moved me. I am traveling to Vienna for business meetings, staying four nights.",
                                "DIPLOMATIC",
                                "traveling to vienna for business",
                                "vienna-dawn-approach",
                                "Officer Schmidt checks Franz's note, smiles approvingly at your clear explanation, and stamps your passport cleanly!"
                        ),
                        new AdventureChoiceDto(
                                "present-dossier",
                                "Apresentar convite de conferência, hotel e itinerário de volta",
                                "Here is my passport, the conductor's rebooking slip, my conference invitation, hotel confirmation, and return itinerary.",
                                "ANALYTICAL",
                                "return itinerary",
                                "vienna-dawn-approach",
                                "Officer Schmidt commends your thorough preparation and clears your Deluxe cabin in less than thirty seconds!"
                        ),
                        new AdventureChoiceDto(
                                "vague-border-answer",
                                "Responder de maneira vaga e informal sem detalhar hospedagem",
                                "Oh, I'm just wandering around Europe for a bit, not really sure where I'm staying yet.",
                                "CASUAL",
                                "wandering around europe",
                                "salzburg-transfer-crisis",
                                "Officer Schmidt raises a sharp eyebrow and asks you to step onto the snowy platform for secondary document verification."
                        )
                ),
                false, null, alpineCover, schmidtAvatar
        ));

        n.put("salzburg-transfer-crisis", new AdventureNodeDto(
                "salzburg-transfer-crisis",
                "Act IV: Secondary Inspection on the Platform",
                "Salzburg Border Platform",
                "Officer Schmidt",
                "Freezing Alpine air bites your cheeks outside the carriage while the Nightjet engine idles six minutes from departure. Officer Schmidt holds your passport beneath his inspection lamp. 'Without a clear lodging address or confirmation of the berth change, I cannot clear you onto this express. Do you have verifiable proof right now?' Through the frosty window, Herr Weber watches with concern.",
                "The train departs in six minutes. Do you have verifiable proof of your Vienna stay and ticket change?",
                List.of(
                        new AdventureChoiceDto(
                                "present-digital-proof",
                                "Mostrar a confirmação digital do hotel e pedir validação do condutor",
                                "Of course, Officer—here is the official email to confirm my hotel reservation in Vienna, and Conductor Franz can verify the seat change.",
                                "ANALYTICAL",
                                "confirm my hotel reservation",
                                "vienna-dawn-approach",
                                "Schmidt verifies the booking code immediately, Franz nods from the doorway, and you board with two minutes to spare!"
                        ),
                        new AdventureChoiceDto(
                                "ask-weber-vouch",
                                "Solicitar educadamente que Herr Weber confirme a duplicidade de Munique",
                                "Officer, the gentleman in Berth 42 can confirm the booking error from Munich while I pull up my hotel details.",
                                "DIPLOMATIC",
                                "confirm the booking error",
                                "final-carriage-resolution",
                                "Herr Weber steps briefly to the doorway to vouch for the duplicate ticket—buying you one last chance before the whistle blows!"
                        )
                ),
                false, null, alpineCover, schmidtAvatar
        ));

        // ACT V — CLIMAX SHOWDOWN
        n.put("vienna-dawn-approach", new AdventureNodeDto(
                "vienna-dawn-approach",
                "Act V: Sunrise Over the Danube",
                "Nightjet Deluxe Cabin — Approaching Vienna",
                "Conductor Franz",
                "Soft pink dawn illuminates the snowy hills outside Vienna as Conductor Franz knocks gently with a silver tray of hot coffee and fresh pastries. 'Guten Morgen! Only ten minutes to Wien Hauptbahnhof. Also, Herr Weber asked me to pass along his card—it turns out he is the Senior Director of the Vienna Cultural Forum where your conference opens today, and he invites you for breakfast in the First Class Lounge!'",
                "Herr Weber directs the Vienna Cultural Forum and invites you to the First Class Lounge!",
                List.of(
                        new AdventureChoiceDto(
                                "accept-formal-toast",
                                "Aceitar o convite com elegância celebrando a conexão profissional",
                                "What an extraordinary coincidence! Please tell Herr Weber it was a true pleasure traveling with you both, and I would be honored to join him.",
                                "DIPLOMATIC",
                                "pleasure traveling with you",
                                "vienna-hauptbahnhof-triumph",
                                "Franz beams as the Nightjet glides into Platform 7, where Herr Weber waits with a warm handshake and an open door to Vienna's leadership!"
                        ),
                        new AdventureChoiceDto(
                                "request-executive-lounge",
                                "Aceitar com foco executivo para alinhar a pauta da conferência",
                                "Thank you, Franz! I would love to join Herr Weber in the lounge so we can review our meeting agenda over coffee before the opening keynote.",
                                "ANALYTICAL",
                                "review our meeting agenda",
                                "vienna-vip-arrival",
                                "You step off the train refreshed and prepared—turning a midnight ticket glitch into a high-value executive briefing!"
                        )
                ),
                false, null, viennaCover, franzAvatar
        ));

        n.put("final-carriage-resolution", new AdventureNodeDto(
                "final-carriage-resolution",
                "Act V: Last Whistle at Salzburg",
                "Salzburg Border Platform",
                "Officer Schmidt",
                "The stationmaster raises the green departure baton as Officer Schmidt hands back your stamped passport. 'Your documents check out now—thank you for waiting.' Conductor Franz leans from the doorway: 'The sleeper cabins are locked for the final stretch, so I only have one seat left in the quiet lounge—or you may take the 07:10 regional express.'",
                "Your passport is cleared! How do you want to finish the journey to Vienna?",
                List.of(
                        new AdventureChoiceDto(
                                "thank-officers-gracefully",
                                "Agradecer com elegância aos oficiais e aceitar o vagão executivo",
                                "Thank you both—I truly appreciate your patience tonight. I will gladly take that quiet lounge seat to Vienna!",
                                "DIPLOMATIC",
                                "appreciate your patience",
                                "vienna-vip-arrival",
                                "Impressed by your gracious composure after a rough night, Franz upgrades your lounge coffee to a full First Class breakfast!"
                        ),
                        new AdventureChoiceDto(
                                "accept-morning-connection",
                                "Optar calmamente pelo expresso matinal para descansar com tranquilidade",
                                "Thank you for clearing everything carefully. I will grab a warm coffee here and take the next morning train to Vienna.",
                                "EMPATHETIC",
                                "take the next morning train",
                                "customs-secondary-delay",
                                "Officer Schmidt wishes you a pleasant morning in Salzburg; you arrive in Vienna two hours later, calm and fully cleared."
                        ),
                        new AdventureChoiceDto(
                                "argue-with-border-control",
                                "Reclamar com hostilidade do atraso na inspeção de fronteira",
                                "This entire inspection was a ridiculous waste of time and I am filing a complaint against both of you!",
                                "ASSERTIVE",
                                "ridiculous waste of time",
                                "rail-police-mediation",
                                "Losing your temper right at the border triggers a formal rail-police review and leaves you assigned to an upright standard coach seat."
                        )
                ),
                false, null, alpineImg, schmidtAvatar
        ));

        // ENDINGS (4 DISTINCT EARNED RESOLUTIONS)
        n.put("vienna-hauptbahnhof-triumph", new AdventureNodeDto(
                "vienna-hauptbahnhof-triumph",
                "Resolution: Ringstrasse Morning",
                "Wien Hauptbahnhof Platform 7",
                "Conductor Franz",
                "Sunlight streams through the sleek glass canopy of Vienna Central Station! Conductor Franz bows with a proud smile while Herr Weber welcomes you into Vienna's premier executive lounge—already introducing you to two keynote directors. From a tense midnight berth dispute to a snowbound border check, your diplomatic B1 English turned every obstacle into an alliance!",
                "Welcome to Vienna Central Station! Exemplary elegance all night.",
                List.of(), true, "VICTORY_DEAL", viennaCover, franzAvatar
        ));

        n.put("vienna-vip-arrival", new AdventureNodeDto(
                "vienna-vip-arrival",
                "Resolution: Express Executive Arrival",
                "Wien Hauptbahnhof First Class Lounge",
                "Conductor Franz",
                "Flawless composure from Munich through the snowy Salzburg frontier! You step onto Platform 7 right on schedule with a complimentary ÖBB First Class breakfast awaiting you and every document stamped cleanly. Organized, polite English transforms international rail travel into pure privilege.",
                "Flawless journey! Enjoy the First Class lounge in Vienna.",
                List.of(), true, "DIPLOMATIC_SUCCESS", viennaCover, franzAvatar
        ));

        n.put("customs-secondary-delay", new AdventureNodeDto(
                "customs-secondary-delay",
                "Resolution: Delayed Arrival After Inspection",
                "Salzburg Border Platform",
                "Officer Schmidt",
                "After verifying your hotel reservation calmly at Salzburg, you board the sunlit morning connection through the snowy Austrian valleys. You reach Vienna two hours behind schedule, yet completely stress-free—a solid reminder that clear, structured answers at border control save precious hours.",
                "Your documents are verified now. Have a safe morning train to Vienna.",
                List.of(), true, "EXILE_COMPROMISE", alpineCover, schmidtAvatar
        ));

        n.put("rail-police-mediation", new AdventureNodeDto(
                "rail-police-mediation",
                "Resolution: Uncomfortable Night in Coach",
                "Nightjet Standard Coach",
                "Conductor Franz",
                "Because hostility escalated right in front of border and rail officers, strict policy left you spending the remainder of the night in an upright standard coach seat after filing a formal report. You reach Vienna exhausted—proof that diplomacy opens every European door that anger slams shut.",
                "Please take seat 14B for the remainder of the journey.",
                List.of(), true, "DEAD_END", alpineImg, franzAvatar
        ));

        return n;
    }
}
