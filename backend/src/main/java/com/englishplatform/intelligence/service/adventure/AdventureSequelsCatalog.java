package com.englishplatform.intelligence.service.adventure;

import com.englishplatform.intelligence.dto.adventure.AdventureChoiceDto;
import com.englishplatform.intelligence.dto.adventure.AdventureNodeDto;
import com.englishplatform.intelligence.dto.adventure.AdventureStoryDto;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Curated Episode 2 sequels with recurring characters and CEFR C2 mastery stories.
 * Completes the full A1 -> C2 CEFR ladder across SPEC English Adventures
 * with 5-Act interactive arcs (4 stories x 13 nodes = 52 playable nodes).
 */
public final class AdventureSequelsCatalog {

    private AdventureSequelsCatalog() {
    }

    public static void registerStories(Map<String, AdventureStoryDto> stories) {
        stories.put("adv-ashes-chronicles-ep2", new AdventureStoryDto(
                "adv-ashes-chronicles-ep2",
                "The Ember Crown (Ep. 2)",
                "Sequel to The Last Kingdom of Ashes. Three months after the treaty at Valen, a rogue archmage steals the Ember Crown to shatter Ignis's pact—aided by a hidden traitor inside the Citadel. Reunite with Commander Lyra and King Alaric to save the realm.",
                "B1",
                "FANTASY",
                "Obsidian Council Hall, Valen",
                20,
                13,
                "ember-crown-theft",
                "/images/adventures/covers/adv-ashes-chronicles-ep2.jpg"
        ));

        stories.put("adv-black-mirror-ep2", new AdventureStoryDto(
                "adv-black-mirror-ep2",
                "Black Mirror: Vienna Protocol (Ep. 2)",
                "Sequel to Operation Black Mirror. Envoy Natalia K. summons you to a rain-drenched summit at Palais Coburg in Vienna: Hale's decrypted ledger uncovers a multi-layered diplomatic trap concealed behind Europe's flagship security treaty.",
                "C2",
                "ESPIONAGE",
                "Palais Coburg, Vienna",
                24,
                13,
                "vienna-cipher-colonnade",
                "/images/adventures/covers/adv-black-mirror-ep2.jpg"
        ));

        stories.put("adv-europa-echoes-ep2", new AdventureStoryDto(
                "adv-europa-echoes-ep2",
                "Echoes Beyond Europa (Ep. 2)",
                "Sequel to The Last Signal from Earth. AI Core ARIA-7 stabilizes a fleeting twelve-minute quantum bridge to Earth's surviving Biosphere Council—until a covert faction attempts to hijack the link and force an irreversible choice between caution and salvation.",
                "C2",
                "SCI_FI",
                "Europa Relay-9 Observation Deck",
                24,
                13,
                "quantum-bridge-window",
                "/images/adventures/covers/adv-europa-echoes-ep2.jpg"
        ));

        stories.put("adv-old-bailey-appeal-ep2", new AdventureStoryDto(
                "adv-old-bailey-appeal-ep2",
                "The Supreme Appeal (Ep. 2)",
                "Sequel to Beyond Reasonable Doubt. The fallout from Vance's tampered audit logs reaches the UK Supreme Court, where Lord Justice Sterling presides over a landmark constitutional appeal upended by a sealed whistleblower affidavit.",
                "C2",
                "CRIME_LEGAL",
                "UK Supreme Court, Westminster",
                24,
                13,
                "supreme-court-opening",
                "/images/adventures/covers/adv-old-bailey-appeal-ep2.jpg"
        ));
    }

    public static void registerNodes(Map<String, Map<String, AdventureNodeDto>> catalog) {
        catalog.put("adv-ashes-chronicles-ep2", buildEmberCrownNodes());
        catalog.put("adv-black-mirror-ep2", buildViennaProtocolNodes());
        catalog.put("adv-europa-echoes-ep2", buildEuropaEchoesNodes());
        catalog.put("adv-old-bailey-appeal-ep2", buildSupremeAppealNodes());
    }

    // =========================================================================
    // EPISODE 2 — FANTASY (B1): THE EMBER CROWN (13 NODES — 5 ACTS + 4 ENDINGS)
    // =========================================================================
    private static Map<String, AdventureNodeDto> buildEmberCrownNodes() {
        String cover = "/images/adventures/covers/adv-ashes-chronicles-ep2.jpg";
        Map<String, AdventureNodeDto> n = new LinkedHashMap<>();

        // --- ACT I: OPENING HOOK & CRISIS ---
        n.put("ember-crown-theft", new AdventureNodeDto(
                "ember-crown-theft",
                "Act I — Scene 1: Ash on the Altar",
                "Obsidian Council Hall, Valen",
                "Commander Lyra",
                "Red sparks still drift through the vaulted chamber as Commander Lyra kneels beside the shattered glass pedestal. 'Archmage Vaelor stole the Ember Crown less than an hour ago—and someone left a Northern guard's cloak pin right on the stone,' she warns, gripping her lantern tightly. Outside, war drums echo across the misty courtyard as rumors spread between the two allied garrisons. 'If Ignis believes King Alaric broke our three-month treaty, the whole valley will burn before midnight. What is our first move?'",
                "Archmage Vaelor stole the Ember Crown and framed the Northern guards. What is our first move?",
                List.of(
                        new AdventureChoiceDto(
                                "summon-ignis-honesty",
                                "Chamar Ignis imediatamente ao lado do Rei Alaric para contar a verdade antes dos boatos",
                                "We shouldn't hide anything from Ignis. Let's bring King Alaric with us right now and explain what really happened before Vaelor twists the story.",
                                "DIPLOMATIC",
                                "explain what really happened",
                                "dragon-sanctuary-oath",
                                "Lyra lets out a steady breath. 'Honesty won Ignis's trust once—and bringing Alaric unarmed proves both crowns still stand together.'"
                        ),
                        new AdventureChoiceDto(
                                "track-ember-trail",
                                "Examinar as cinzas azuis no altar para rastrear o esconderijo mágico de Vaelor",
                                "Look closely at the altar stones—ordinary torches never leave blue ash behind. That's Vaelor's spell residue, so we can trace him straight through the lower corridors.",
                                "ANALYTICAL",
                                "trace him straight",
                                "blue-ash-catacombs",
                                "Your sharp eye catches a faint glowing smear slipping under the eastern tapestry toward the sealed catacombs beneath the hall."
                        ),
                        new AdventureChoiceDto(
                                "seal-courtyard-gates",
                                "Fechar os portões do pátio e deter os guardas do Norte para evitar que o culpado fuja",
                                "We can't take any chances tonight—seal the courtyard gates and hold the Northern patrol until we figure out who dropped that pin!",
                                "ASSERTIVE",
                                "seal the courtyard gates",
                                "blue-ash-catacombs",
                                "The iron portcullis slams down, sparking furious shouts from Alaric's spearmen. Knowing a brawl is minutes away, Lyra pulls you down the service stairs to find real proof fast."
                        )
                ),
                false, null, cover, "/images/adventures/characters/sarah-lin.jpg"
        ));

        // --- ACT II: FALLOUT, COVERT CLUES & SHIFTING ALLIANCES ---
        n.put("dragon-sanctuary-oath", new AdventureNodeDto(
                "dragon-sanctuary-oath",
                "Act II — Scene 2: The Witness of Flame",
                "Obsidian Spire Balcony",
                "Ignis, The Last Dragon",
                "Storm clouds swirl around the high parapet as Ignis lowers his immense horned head to meet your gaze. King Alaric stands quietly beside you with both hands open, showing no steel beneath his cloak. Smoke curls from the dragon's nostrils as he sniffs the cloak pin you brought: 'Northern iron—yet beneath the ash I smell silver Valen wax from your own sealed vault. Whoever aided Vaelor walks inside your walls, messenger.'",
                "Beneath the ash I smell silver Valen wax from your own vault. Someone inside your walls helped Vaelor.",
                List.of(
                        new AdventureChoiceDto(
                                "inspect-council-vault",
                                "Investigar imediatamente o registro de chaves do cofre de selos de Valen",
                                "Thank you for warning us, Ignis. Let's head back inside and check the vault records right now to see who unlocked the altar chamber.",
                                "ANALYTICAL",
                                "check the vault records",
                                "traitor-in-council",
                                "King Alaric nods gravely. 'Only three officials hold a silver vault key—we can narrow the list in five minutes.'"
                        ),
                        new AdventureChoiceDto(
                                "ask-ignis-for-time",
                                "Pedir a Ignis que aguarde até a meia-noite enquanto interceptam o mensageiro na ponte",
                                "Please don't attack the courtyard while tempers are high. If you give us until midnight, we will catch Vaelor's courier on the Ash Bridge and bring you proof.",
                                "EMPATHETIC",
                                "give us until midnight",
                                "smuggler-bridge-ambush",
                                "Ignis folds his ember-lit wings across the spire. 'Until the midnight bell, messenger—not a heartbeat longer.'"
                        )
                ),
                false, null, cover, "/images/adventures/characters/captain-murdoch.jpg"
        ));

        n.put("blue-ash-catacombs", new AdventureNodeDto(
                "blue-ash-catacombs",
                "Act II — Scene 2: The Trail of Blue Ash",
                "Valen Under-Catacombs",
                "Commander Lyra",
                "Lantern light flickers across damp obsidian bricks as you and Commander Lyra follow the glowing blue footprints down a hidden staircase. Halfway to the river tunnel, you reach a heavy iron postern door—not broken open by magic, but unlocked smoothly from the inside with a royal signet! Above your heads, boots pound across the flagstones as someone spreads false marching orders through the barracks. 'A Northern soldier couldn't own a Valen vault key,' Lyra whispers, pale with shock. 'Where do we strike first?'",
                "This door was unlocked from the inside with a Valen signet key! Where do we strike first?",
                List.of(
                        new AdventureChoiceDto(
                                "confront-seal-keeper",
                                "Subir ao Arquivo do Conselho para encurralar o guardião das chaves de selo",
                                "Forget the rumors upstairs—let's follow the signet key straight to the Council Archive before the insider burns the evidence.",
                                "DIPLOMATIC",
                                "follow the signet key",
                                "traitor-in-council",
                                "Lyra extinguishes her lantern to move unseen through the royal gallery, heading straight for the Chancellor's private vault."
                        ),
                        new AdventureChoiceDto(
                                "intercept-courier-bridge",
                                "Correr pelos túneis até a Ponte das Cinzas para interceptar o mensageiro de Vaelor",
                                "The footprints are still warm, which means Vaelor's helper is heading out of the city right now—let's cut off his messenger on the Ash Bridge!",
                                "ASSERTIVE",
                                "cut off his messenger",
                                "smuggler-bridge-ambush",
                                "You sprint through the mossy drainage arch and emerge onto the foggy stone bridge just as a hooded silhouette hurries past the lantern posts."
                        )
                ),
                false, null, cover, "/images/adventures/characters/sarah-lin.jpg"
        ));

        // --- ACT III: SHOCKING MIDPOINT TWIST (THE INSIDER BETRAYAL) ---
        n.put("traitor-in-council", new AdventureNodeDto(
                "traitor-in-council",
                "Act III — Scene 3: The Wax Seal Betrayal",
                "Valen Council Archive",
                "King Alaric",
                "When you burst into the candlelit archive, Chancellor Corvus—Valen's own trusted keeper of seals—drops a half-burned parchment onto the marble floor! King Alaric steps swiftly between Corvus and the door as the old statesman collapses into a chair, trembling. 'Vaelor kidnapped my sister in the northern hills—he swore she would die if I didn't open the altar and send fake orders to the guards!' Corvus sobs, pointing at a star chart. 'He isn't destroying the crown—he is rewriting its ancient rune at the Star Observatory to enslave Ignis forever!'",
                "Chancellor Corvus unlocked the altar under threat, and Vaelor is rewriting the crown's rune to enslave Ignis! How do you handle Corvus?",
                List.of(
                        new AdventureChoiceDto(
                                "offer-corvus-redemption",
                                "Oferecer proteção à irmã de Corvus em troca das notas do feitiço e da trilha secreta",
                                "You made a terrible choice, Corvus, but it isn't too late to fix it. Give us Vaelor's ritual notes, and King Alaric's riders will help us save your sister tonight.",
                                "EMPATHETIC",
                                "help us save your sister",
                                "observatory-approach-plan",
                                "Tears of relief fill Corvus's eyes. He unlocks a hidden drawer, handing over Vaelor's counter-rune ledger and the secret ridge path to the dome."
                        ),
                        new AdventureChoiceDto(
                                "seize-notes-sound-alarm",
                                "Tomar as anotações imediatamente e soar o alarme para deter o tumulto no pátio",
                                "Drop the parchment and show us the ritual notes right now—both armies are seconds away from fighting downstairs!",
                                "ANALYTICAL",
                                "show us the ritual notes",
                                "courtyard-rebellion-brink",
                                "You snatch the star chart as the castle alarm bell clangs wildly—outside, nervous archers raise their bows against Alaric's spearmen!"
                        )
                ),
                false, null, cover, "/images/adventures/characters/arthur-finch.jpg"
        ));

        n.put("smuggler-bridge-ambush", new AdventureNodeDto(
                "smuggler-bridge-ambush",
                "Act III — Scene 3: Shadows on the Ash Bridge",
                "Ash River Bridge",
                "Commander Lyra",
                "Mist swallows the river gorge as Lyra blocks the far arch and you pull back the courier's wool hood—revealing Chancellor Corvus, Valen's own keeper of seals! A silver scroll rolls from his sleeve, covered in glowing blue runes. 'Please, don't strike!' Corvus gasps. 'Vaelor is holding my sister hostage in the cliff caves! He forced me to unlock the altar and plant that Northern pin—right now he's at the Star Observatory rewriting the Ember Crown to force Ignis under his command!'",
                "Chancellor Corvus is Vaelor's reluctant insider, and Vaelor is rewriting the crown at the Star Observatory! What do you tell him?",
                List.of(
                        new AdventureChoiceDto(
                                "turn-corvus-ally",
                                "Convencer Corvus a corrigir seu erro guiando vocês pela trilha oculta do observatório",
                                "We know Vaelor forced your hand, Corvus, so here is your chance to make up for your mistake. Tell us how his rune works and guide us up the cliff path.",
                                "DIPLOMATIC",
                                "make up for your mistake",
                                "observatory-approach-plan",
                                "Corvus steadies his shaking hands and unrolls the silver scroll—revealing the exact flaw in Vaelor's enchantment and a hidden climb to the spire."
                        ),
                        new AdventureChoiceDto(
                                "rush-back-to-gates",
                                "Prender Corvus no posto da ponte e correr de volta para impedir a batalha no pátio",
                                "Keep Corvus under guard here, Lyra! We need to stop the soldiers first before Vaelor's fake orders turn the courtyard into a battlefield!",
                                "ASSERTIVE",
                                "stop the soldiers first",
                                "courtyard-rebellion-brink",
                                "You race back through the city gate carrying the silver scroll as horns blare and torches flare between the two angry garrisons."
                        )
                ),
                false, null, cover, "/images/adventures/characters/sarah-lin.jpg"
        ));

        // --- ACT IV: HIGH-STAKES TURNING POINT & TACTICAL PREPARATION ---
        n.put("observatory-approach-plan", new AdventureNodeDto(
                "observatory-approach-plan",
                "Act IV — Scene 4: The Counter-Rune Ledger",
                "Northern Cliff Trail",
                "Commander Lyra",
                "Lightning flickers above the abandoned Star Observatory as blue sparks pour through its cracked dome. Reading Corvus's ledger by torchlight, Commander Lyra traces a crucial line in the ancient script: 'Vaelor's binding spell feeds on fear and broken oaths. If King Alaric and I swear a shared covenant openly beneath Ignis's wings, the stolen crown could lose its magic altogether—or we could slip inside quietly and break Vaelor's silver circle ourselves before the moon reaches its peak.'",
                "Do we bring King Alaric and Ignis together to break the spell through unity, or sneak into the dome alone?",
                List.of(
                        new AdventureChoiceDto(
                                "summon-alaric-and-ignis",
                                "Sinalizar ao Rei Alaric e a Ignis para enfrentarem Vaelor unidos no topo do observatório",
                                "Vaelor expects us to fight in the shadows out of fear. Let's signal Alaric and Ignis so both kingdoms can stand together at the spire and break his spell in the open.",
                                "DIPLOMATIC",
                                "stand together at the spire",
                                "spire-covenant-climax",
                                "Lyra fires a golden signal flare into the storm; moments later, Ignis's great wings sweep above the cliff while Alaric climbs to join your side!"
                        ),
                        new AdventureChoiceDto(
                                "infiltrate-star-dome",
                                "Entrar silenciosamente pela janela quebrada da cúpula para interromper o círculo ritual",
                                "Calling the dragon might push Vaelor to panic and destroy the crown. Let's climb the side wall quietly and break the ritual circle before he sees us coming.",
                                "ANALYTICAL",
                                "break the ritual circle",
                                "observatory-brazier-climax",
                                "You scale the slick stone ledges and slip beneath the shattered dome—finding Vaelor standing beside a roaring silver brazier with the crown raised high."
                        )
                ),
                false, null, cover, "/images/adventures/characters/sarah-lin.jpg"
        ));

        n.put("courtyard-rebellion-brink", new AdventureNodeDto(
                "courtyard-rebellion-brink",
                "Act IV — Scene 4: Steel at the Gate",
                "Grand Courtyard of Valen",
                "King Alaric",
                "Rain hisses against raised torches as Northern spearmen and Valen archers face each other across the courtyard stones. King Alaric steps boldly into the empty space between both lines, holding up the forged marching order you uncovered. 'My people and yours are one spark away from bloodshed!' he calls out over the drums. 'Speak to both armies now—or slip up the cliff with Lyra while I hold this line alone!'",
                "Both armies are seconds from fighting. Do you rally them with the truth or rush the observatory now?",
                List.of(
                        new AdventureChoiceDto(
                                "rally-both-banners",
                                "Revelar publicamente a armadilha de Vaelor para unir os dois exércitos sob a liderança de Alaric",
                                "Put your weapons down and listen! Archmage Vaelor forged those orders because he is playing us against each other—if we march to the spire together, his spell fails tonight!",
                                "EMPATHETIC",
                                "playing us against each other",
                                "spire-covenant-climax",
                                "A hush falls over the courtyard, followed by a roar of unity! Both banners lower their steel and follow you and Alaric up the cliff toward Ignis's glow."
                        ),
                        new AdventureChoiceDto(
                                "slip-away-with-lyra",
                                "Deixar Alaric conter o pátio enquanto você e Lyra invadem o observatório imediatamente",
                                "Hold the gate for ten minutes, Your Majesty! We will leave the courtyard in your hands and climb straight to the observatory before Vaelor finishes the ritual.",
                                "ASSERTIVE",
                                "leave the courtyard in your hands",
                                "observatory-brazier-climax",
                                "Alaric raises his voice to calm the ranks as you and Lyra dart through the northern postern and sprint up the stormy cliff stairs to confront Vaelor."
                        )
                ),
                false, null, cover, "/images/adventures/characters/arthur-finch.jpg"
        ));

        // --- ACT V: CLIMAX CONFRONTATION & DEFINING RHETORIC ---
        n.put("spire-covenant-climax", new AdventureNodeDto(
                "spire-covenant-climax",
                "Act V — Scene 5: The Crown Above the Abyss",
                "Star Observatory Terrace",
                "Ignis, The Last Dragon",
                "Blue lightning arcs from the raised Ember Crown as Archmage Vaelor stands on the crumbling parapet, shouting ancient commands into the gale. Above him, Ignis hovers with strained golden wings, resisting the pull of the rewritten rune while King Alaric and Commander Lyra lock shields beside you. 'The pact is broken!' Vaelor cries out triumphantly. 'Speak clearly, messenger!' Ignis calls down through the thunder. 'Tell me whether your kingdoms still choose trust over chains!'",
                "Vaelor's spell is peaking above the cliff! How do you answer Ignis and end the crisis?",
                List.of(
                        new AdventureChoiceDto(
                                "joint-covenant-renewal",
                                "Proclamar o juramento conjunto das duas coroas para anular o feitiço de dominação para sempre",
                                "We don't want to control your fire, Ignis! Both kingdoms swear a free oath of partnership tonight, so Vaelor's stolen crown loses all its power over you forever!",
                                "EMPATHETIC",
                                "loses all its power",
                                "ember-crown-triumph",
                                "Golden fire floods the ridge as Alaric and Lyra echo your vow—the binding rune shatters into harmless stardust in Vaelor's stunned hands!"
                        ),
                        new AdventureChoiceDto(
                                "call-ignis-containment",
                                "Pedir a Ignis que cerque a torre sem violência enquanto vocês tomam a coroa de volta",
                                "Hold steady, Ignis! If you circle the cliff tower and block his escape from the air, we can recover the crown peacefully and bring him to justice.",
                                "ANALYTICAL",
                                "block his escape",
                                "ember-council-accord",
                                "Ignis sweeps around the parapet like a living wall of gold and wind, leaving Vaelor no escape route as Lyra disarms him without bloodshed."
                        ),
                        new AdventureChoiceDto(
                                "offer-vaelor-safe-exile",
                                "Oferecer passagem livre para o exílio se Vaelor soltar a coroa e libertar a irmã de Corvus",
                                "Your plan is over, Vaelor. Set the Ember Crown on the stone and release Corvus's sister, and we will let you walk away in peace beyond the Ash Peaks.",
                                "DIPLOMATIC",
                                "walk away in peace",
                                "ember-exile-truce",
                                "Measuring the dragon above and the united soldiers below, Vaelor sneers coldly, drops the crown, and retreats into the mountain mist."
                        )
                ),
                false, null, cover, "/images/adventures/characters/captain-murdoch.jpg"
        ));

        n.put("observatory-brazier-climax", new AdventureNodeDto(
                "observatory-brazier-climax",
                "Act V — Scene 5: The Spire of Blue Ash",
                "Abandoned Star Observatory",
                "Archmage Vaelor",
                "You and Commander Lyra step inside the cracked star dome just as moonlight touches the silver ritual circle. Archmage Vaelor whirls around, lifting the glowing Ember Crown directly above a roaring blue brazier. 'Not one step closer!' he hisses, his eyes gleaming with desperation. 'Drop your weapons or I melt the crown right here—Valen will lose its shield forever, and Ignis will burn your precious Northern alliance to cinders!'",
                "One step closer and I drop the crown into the brazier! How do you talk Vaelor down?",
                List.of(
                        new AdventureChoiceDto(
                                "expose-hollow-leverage",
                                "Demonstrar calmamente que destruir a coroa o deixaria completamente sem moeda de troca",
                                "Think clearly about what you're saying, Vaelor. The crown is the only reason anyone is listening to you—if you destroy it, you lose your only bargaining chip.",
                                "DIPLOMATIC",
                                "only bargaining chip",
                                "ember-council-accord",
                                "Vaelor's grip falters for one decisive heartbeat—giving Lyra the exact opening to whip the Ember Crown safely out of reach!"
                        ),
                        new AdventureChoiceDto(
                                "bargain-crown-for-flight",
                                "Propor uma troca fria: a coroa e a refém intactas em troca de fuga segura na neblina",
                                "Nobody needs to die in this dome tonight. Just hand over the crown and tell us where Corvus's sister is, and we won't chase you down the mountain.",
                                "CASUAL",
                                "hand over the crown",
                                "ember-exile-truce",
                                "Vaelor tosses the Ember Crown across the floor and vanishes through a blinding cloud of blue smoke—the realm is safe, though he remains at large."
                        ),
                        new AdventureChoiceDto(
                                "rush-brazier-recklessly",
                                "Avançar correndo direto contra o braseiro para arrancar a coroa à força",
                                "Don't listen to another word of his tricks—grab him now before he finishes the spell!",
                                "ASSERTIVE",
                                "grab him now",
                                "ember-civil-war",
                                "Startled by your sudden charge, Vaelor slams the brazier over in a blinding flash spell and escapes into the gale while fire erupts across the cliff!"
                        )
                ),
                false, null, cover, "/images/adventures/characters/herr-weber.jpg"
        ));

        // --- ACT VI: 4 EARNED TERMINAL ENDINGS ---
        n.put("ember-crown-triumph", new AdventureNodeDto(
                "ember-crown-triumph",
                "Resolution: The Unbroken Covenant",
                "Citadel of Valen",
                "Commander Lyra",
                "As dawn gilds the obsidian spires, the shattered binding rune fades forever and Corvus's sister returns safely under Northern escort. Ignis flies a ceremonial circle over Valen while King Alaric and Commander Lyra sign a new charter built on open trust rather than ancient chains. 'You proved that truth and courage outlast every dark spell,' Lyra smiles.",
                "True alliances never need chains—the realm stands united!",
                List.of(), true, "VICTORY_DEAL", cover, "/images/adventures/characters/sarah-lin.jpg"
        ));

        n.put("ember-council-accord", new AdventureNodeDto(
                "ember-council-accord",
                "Resolution: The Crown Restored",
                "Grand Courtyard of Valen",
                "King Alaric",
                "At sunrise, Archmage Vaelor faces the joint council in silver chains while the Ember Crown rests securely behind a dual lock held by both kingdoms. Even Chancellor Corvus testifies honestly to clear the Northern guards' name. 'Sharp deduction and calm nerves saved our treaty from within,' King Alaric declares with deep respect.",
                "You proved our alliance can survive betrayal—well done.",
                List.of(), true, "DIPLOMATIC_SUCCESS", cover, "/images/adventures/characters/arthur-finch.jpg"
        ));

        n.put("ember-exile-truce", new AdventureNodeDto(
                "ember-exile-truce",
                "Resolution: Peace at a Price",
                "Northern Cliff Watch",
                "Commander Lyra",
                "The Ember Crown rests safely back upon Valen's altar, Ignis sleeps peacefully above the valley, and Corvus's sister is brought home unharmed. Yet looking out toward the icy Ash Peaks where Vaelor vanished, Lyra tightens her cloak: 'We bought peace without shedding blood tonight—just stay ready, because an exiled archmage never forgets.'",
                "The crown is safe tonight, though Vaelor's shadow still lingers beyond the peaks.",
                List.of(), true, "EXILE_COMPROMISE", cover, "/images/adventures/characters/sarah-lin.jpg"
        ));

        n.put("ember-civil-war", new AdventureNodeDto(
                "ember-civil-war",
                "Resolution: Fractured Trust",
                "Valen Watchtower",
                "Commander Lyra",
                "Smoke from the shattered observatory spooked both garrisons below, driving Northern and Valen soldiers behind closed gates while Vaelor escaped with the crown into the mountain fog. Standing in the cold rain, Lyra lowers her shield: 'When an alliance is fragile, steady words and proof defeat reckless force every time.'",
                "We lost the initiative tonight—we will need steadier strategy next time.",
                List.of(), true, "DEAD_END", cover, "/images/adventures/characters/sarah-lin.jpg"
        ));
        return n;
    }

    // =========================================================================
    // EPISODE 2 — ESPIONAGE (C2): BLACK MIRROR: VIENNA PROTOCOL (13 NODES)
    // =========================================================================
    private static Map<String, AdventureNodeDto> buildViennaProtocolNodes() {
        String cover = "/images/adventures/covers/adv-black-mirror-ep2.jpg";
        Map<String, AdventureNodeDto> n = new LinkedHashMap<>();

        // --- ACT I: OPENING HOOK & CRISIS ---
        n.put("vienna-cipher-colonnade", new AdventureNodeDto(
                "vienna-cipher-colonnade",
                "Act I — Scene 1: The Colonnade Exchange",
                "Palais Coburg Courtyard, Vienna",
                "Envoy Natalia K.",
                "Rain needles the baroque stonework of Palais Coburg as Envoy Natalia K. slips a brushed-brass cipher cylinder into your gloved palm. 'Hale's ledger from Geneva was merely an overture,' she murmurs, watching two Austrian security attaches drift past the archway. 'Chancellor's Adviser Richter intends to smuggle an unratified backdoor amendment—Annex Seven—into the Vienna Protocol before the plenipotentiary bell strikes midnight. Neutralize him cleanly without gifting hostile blocs a walkout or a propaganda coup.'",
                "Adviser Richter plans to smuggle Annex Seven into the treaty before midnight. How do we neutralize him discreetly?",
                List.of(
                        new AdventureChoiceDto(
                                "surgical-procedural-challenge",
                                "Invocar revisão técnica de concordância para tornar a emenda indefensável sem escândalo",
                                "Rather than staging a theatrical confrontation, we invoke Article Fourteen's mandatory concordance review—once the legal drafters juxtapose both texts, Richter's insertion becomes indefensible on purely technical grounds.",
                                "ANALYTICAL",
                                "indefensible on purely technical grounds",
                                "vienna-treaty-salon",
                                "Natalia permits herself a razor-thin smile. 'Exquisite. You strip him of plausible deniability while preserving every ambassador's dignity.'"
                        ),
                        new AdventureChoiceDto(
                                "backchannel-leverage-meeting",
                                "Solicitar um tête-à-tête na biblioteca para oferecer a Richter uma saída honrosa",
                                "Let's request a discreet five-minute tête-à-tête in the library before the gavel falls. Once Richter grasps that we hold the corroborated Geneva cipher, he may quietly withdraw Annex Seven to salvage his legacy.",
                                "DIPLOMATIC",
                                "salvage his legacy",
                                "vienna-library-standoff",
                                "Natalia inclines her head approvingly. 'Never corner a seasoned operator without leaving him a narrow exit ramp he cannot afford to refuse.'"
                        ),
                        new AdventureChoiceDto(
                                "controlled-journalist-feint",
                                "Plantar uma pista controlada na sala de imprensa para pressionar Richter nos bastidores",
                                "Let's leak a redacted teaser to the diplomatic correspondents downstairs—just enough rumor to rattle Richter's delegation before we confront him privately.",
                                "ASSERTIVE",
                                "leak a redacted teaser",
                                "vienna-library-standoff",
                                "Within minutes, whispered headlines ripple across the press gallery; rattled and furious, Richter dispatches an aide to summon you directly into the private library."
                        )
                ),
                false, null, cover, "/images/adventures/characters/sarah-chen.jpg"
        ));

        // --- ACT II: FALLOUT, COVERT CLUES & SHIFTING ALLIANCES ---
        n.put("vienna-treaty-salon", new AdventureNodeDto(
                "vienna-treaty-salon",
                "Act II — Scene 2: The Concordance Table",
                "Grand Salon, Palais Coburg",
                "Adviser Richter",
                "Beneath gilded chandeliers, Adviser Richter steeples his fingers across the mahogany table, his tone silk stretched over tempered steel. 'How fortuitous that you spotted a mere clerical discrepancy in Annex Seven; surely you would not jeopardize six months of fragile détente over a footnote?' Yet as the treaty secretariat lays the official neutral Alpine draft beside Richter's copy, your eye catches an irregular cryptographic watermark buried in Clause Twelve—one that doesn't match Geneva's cipher at all.",
                "Richter dismisses Annex Seven as a clerical footnote, yet the neutral draft bears an anomalous cryptographic watermark. What is your move?",
                List.of(
                        new AdventureChoiceDto(
                                "inspect-neutral-watermark",
                                "Sinalizar discretamente a anomalia nos metadados do texto neutro antes de encerrar a revisão",
                                "Before we dispose of Annex Seven, let us not overlook an equally curious discrepancy in the metadata of the neutral Alpine draft—Clause Twelve carries a revision stamp minted two hours after the drafting committee closed.",
                                "ANALYTICAL",
                                "discrepancy in the metadata",
                                "vienna-second-backdoor",
                                "Across the table, Richter's polished composure flickers—not with guilt, but with sudden, startled calculation. You have uncovered a deeper layer."
                        ),
                        new AdventureChoiceDto(
                                "press-richter-on-authorship",
                                "Responder com ironia cortês para obrigar Richter a assumir a autoria da cláusula",
                                "On the contrary, Adviser—it is precisely out of reverence for this détente that we must spare your chancellery the embarrassment of an unvetted draft. Shall we audit every late insertion to preserve your statesmanship?",
                                "DIPLOMATIC",
                                "preserve your statesmanship",
                                "vienna-cipher-basement",
                                "Trapped by his own euphemism, Richter yields the floor for a ten-minute recess—giving Natalia just enough time to beckon you urgently toward the lower vaults."
                        )
                ),
                false, null, cover, "/images/adventures/characters/inspector-sterling.jpg"
        ));

        n.put("vienna-library-standoff", new AdventureNodeDto(
                "vienna-library-standoff",
                "Act II — Scene 2: Quiet Leverage in the Library",
                "Palais Coburg Private Library",
                "Adviser Richter",
                "Surrounded by leather-bound imperial treaties, Richter turns Hale's brass cipher cylinder over in his fingers without a trace of panic. 'A deft bit of theater—and I admire your restraint in keeping the cameras outside,' he murmurs softly. 'Yet you flatter yourself if you imagine my Annex Seven is the sharpest blade on tonight's table.' He taps a red-ribboned folder bearing the crest of the supposedly neutral Alpine delegation: 'Read Clause Twelve before you lecture me on treaty hygiene.'",
                "Richter hints that the supposedly neutral Alpine delegation hid a sharper blade in Clause Twelve. How do you respond?",
                List.of(
                        new AdventureChoiceDto(
                                "audit-alpine-draft",
                                "Exigir a comparação linha a linha entre o Anexo Sete e a Cláusula Doze no ato",
                                "Blaming a neutral chair is the oldest deflection in Viennese diplomacy, Adviser. Still, let us compare both drafts verbatim right here—if Clause Twelve conceals an override, the cipher keys will prove it in sixty seconds.",
                                "ANALYTICAL",
                                "compare both drafts verbatim",
                                "vienna-second-backdoor",
                                "Line by line, the decryption matrix confirms the unthinkable: Richter's Annex Seven was noisy bait, while Clause Twelve conceals a silent master-key override!"
                        ),
                        new AdventureChoiceDto(
                                "verify-with-natalia",
                                "Suspender o blefe e checar imediatamente a insinuação de Richter com os interceptos de Natalia",
                                "A convenient pivot, Richter—nevertheless, I never dismiss a rival's warning unexamined. Give me five minutes to corroborate his insinuation before either of us returns to the salon.",
                                "DIPLOMATIC",
                                "corroborate his insinuation",
                                "vienna-cipher-basement",
                                "Richter inclines his glass with cold amusement as you slip down the marble stairs to meet Natalia in the vaulted wine casemates."
                        )
                ),
                false, null, cover, "/images/adventures/characters/inspector-sterling.jpg"
        ));

        // --- ACT III: SHOCKING MIDPOINT TWIST (THE NEUTRAL DELEGATION'S SECOND BACKDOOR) ---
        n.put("vienna-second-backdoor", new AdventureNodeDto(
                "vienna-second-backdoor",
                "Act III — Scene 3: The Ghost in Clause Twelve",
                "Palais Coburg Drafting Ante-Room",
                "Envoy Natalia K.",
                "Behind closed oak doors, Envoy Natalia K. stares at the side-by-side cryptographic overlay, her composure briefly giving way to chilled awe. 'We nearly walked straight into a classic double-blind,' she whispers. 'While every intelligence service in Vienna fixated on Richter's clumsy Annex Seven, Ambassador Lindholm—the pristine neutral chair of the drafting committee—smuggled a silent sovereign key-escrow override into Clause Twelve! Even if Richter withdraws tonight, Lindholm's backdoor sails through untouched at midnight.'",
                "Neutral Chair Ambassador Lindholm planted a hidden key-escrow backdoor in Clause Twelve while using Richter as a decoy! How do we counter?",
                List.of(
                        new AdventureChoiceDto(
                                "forge-unholy-truce-richter",
                                "Abordar Richter discretamente propondo um pacto tático contra o verdadeiro arquiteto",
                                "Richter's vanity won't tolerate being played as Lindholm's lightning rod. If we approach him quietly on the terrace, we have a clear common interest in containment—his parliamentary floor motion can dismantle Clause Twelve cleanly.",
                                "DIPLOMATIC",
                                "common interest in containment",
                                "vienna-balcony-alliance",
                                "Natalia exhales slowly. 'An unholy alliance built entirely on wounded pride and mutual survival—precisely how Vienna has operated for three centuries.'"
                        ),
                        new AdventureChoiceDto(
                                "brief-legal-rapporteur",
                                "Apresentar a trilha criptográfica diretamente ao Secretariado Jurídico em sessão fechada",
                                "Relying on Richter's wounded pride introduces unacceptable volatility. Let's bring the intact chain of cryptographic custody straight to the Treaty Secretariat and compel Lindholm to answer in chambers.",
                                "ANALYTICAL",
                                "chain of cryptographic custody",
                                "vienna-secretariat-hearing",
                                "Within four minutes, the Chief Legal Counsel convenes an emergency closed-door sitting—summoning an icy, unflappable Ambassador Lindholm."
                        )
                ),
                false, null, cover, "/images/adventures/characters/sarah-chen.jpg"
        ));

        n.put("vienna-cipher-basement", new AdventureNodeDto(
                "vienna-cipher-basement",
                "Act III — Scene 3: The Vault Intercept",
                "Palais Coburg Stone Casemates",
                "Envoy Natalia K.",
                "Beneath four-hundred-year-old brickwork, Natalia holds up a freshly decrypted burst cable transmitted three minutes ago from Ambassador Lindholm's private suite. 'Richter wasn't bluffing,' she says darkly. 'Lindholm—the self-styled neutral broker chairing tonight's drafting committee—quietly embedded a dormant decryption override inside Clause Twelve. He let Richter draw everyone's fire over Annex Seven so his own backdoor would pass unchallenged under unanimous consent!'",
                "Ambassador Lindholm used Richter as a decoy to smuggle a silent backdoor into Clause Twelve! How do you strike back?",
                List.of(
                        new AdventureChoiceDto(
                                "turn-richter-against-lindholm",
                                "Usar o cabo decifrado para virar Richter contra Lindholm antes da votação",
                                "Nobody in European statecraft tolerates being cast as a disposable decoy. Once Richter realizes Lindholm set him up as the scapegoat for a broader coup, he will co-sponsor our amendment to save face.",
                                "DIPLOMATIC",
                                "scapegoat for a broader coup",
                                "vienna-balcony-alliance",
                                "Natalia seals the decrypted sheet in her coat. 'Show him the cable on the rain terrace—leave the sting of humiliation to do the heavy lifting.'"
                        ),
                        new AdventureChoiceDto(
                                "convene-emergency-panel",
                                "Exigir a suspensão imediata da votação plenária perante o Secretariado do Tratado",
                                "Backroom bargains with Richter only multiply our exposure. We invoke emergency protocol right now to freeze the plenipotentiary vote and put Lindholm under formal questioning in chambers.",
                                "ASSERTIVE",
                                "freeze the plenipotentiary vote",
                                "vienna-secretariat-hearing",
                                "The procedural stay lands like a thunderclap—halting the midnight roll call and forcing Ambassador Lindholm into a closed-door confrontation."
                        )
                ),
                false, null, cover, "/images/adventures/characters/sarah-chen.jpg"
        ));

        // --- ACT IV: HIGH-STAKES TURNING POINT & TACTICAL PREPARATION ---
        n.put("vienna-balcony-alliance", new AdventureNodeDto(
                "vienna-balcony-alliance",
                "Act IV — Scene 4: Cold Rain on the Terrace",
                "Palais Coburg Upper Terrace",
                "Adviser Richter",
                "Rain slicks the stone balustrade as Adviser Richter finishes reading Lindholm's intercepted routing header. For the first time all evening, his patrician mask cracks just enough to reveal incandescent professional fury. 'So the neutral saint planned to bury my career beneath Annex Seven while walking off with Europe's master keys,' he mutters. 'Very well—I will second your challenge in plenary, provided you craft a mechanism that kills Clause Twelve without leaving my chancellery smeared across tomorrow's front pages.'",
                "Richter agrees to back your challenge if you give him a clean diplomatic mechanism. What do you propose?",
                List.of(
                        new AdventureChoiceDto(
                                "architect-reciprocal-firewall",
                                "Substituir ambas as brechas por uma cláusula vinculante de auditoria recíproca perpétua",
                                "We frame the motion as a joint institutional upgrade: both Annex Seven and Clause Twelve are withdrawn simultaneously and replaced by a permanent reciprocal audit clause co-signed by every delegation.",
                                "DIPLOMATIC",
                                "permanent reciprocal audit",
                                "vienna-midnight-plenary",
                                "Richter's eyes gleam with grudging admiration. 'Brilliant. You turn tonight's trap into an architectural monument—and let me walk back into the salon as its co-author.'"
                        ),
                        new AdventureChoiceDto(
                                "extract-signed-affidavit",
                                "Exigir a assinatura técnica de Richter atestando a adulteração antes de encarar Lindholm",
                                "Verbal assurances evaporate once the gavel falls, Adviser. Countersign the technical addendum establishing an irrefutable provenance trail, and we will resolve this privately with Lindholm and the Secretariat.",
                                "ANALYTICAL",
                                "irrefutable provenance trail",
                                "vienna-chambers-reckoning",
                                "After three taut seconds, Richter uncorks his fountain pen and initials the forensic log—arming you for a decisive closed-door reckoning."
                        )
                ),
                false, null, cover, "/images/adventures/characters/inspector-sterling.jpg"
        ));

        n.put("vienna-secretariat-hearing", new AdventureNodeDto(
                "vienna-secretariat-hearing",
                "Act IV — Scene 4: Behind Closed Mahogany Doors",
                "Secretariat Chamber, Palais Coburg",
                "Ambassador Lindholm",
                "Ambassador Lindholm adjusts his silver cufflinks with glacial serenity as the Chief Legal Counsel studies your checksum overlay. 'A captivating piece of nocturnal sleuthing,' Lindholm observes mildly, his diction effortless and unhurried. 'Yet it rests upon an unauthenticated brass cylinder and the injured vanity of a rival adviser. Unless you can anchor your objection strictly within the treaty's own canonical text within five minutes, I shall ring the midnight bell and proceed to ratification.'",
                "Lindholm dismisses your intelligence as unauthenticated intrigue. How do you pin him down within the treaty's own text?",
                List.of(
                        new AdventureChoiceDto(
                                "invoke-open-concordance-motion",
                                "Forçar a leitura pública comparada das duas cláusulas no plenário sob o Artigo Quatorze",
                                "We need rely on neither rumor nor cylinders, Ambassador. Under Article Fourteen, any delegation may compel the plenary to read both clauses aloud alongside the original Geneva mandate—where the divergence speaks for itself.",
                                "ANALYTICAL",
                                "read both clauses aloud",
                                "vienna-midnight-plenary",
                                "The Chief Legal Counsel checks the standing orders and nods stiffly—obliging Lindholm to face the full twenty-four-nation plenary at midnight."
                        ),
                        new AdventureChoiceDto(
                                "offer-face-saving-withdrawal",
                                "Oferecer a supressão silenciosa de ambas as cláusulas sem abrir inquérito nominal",
                                "If preserving the summit's poise truly matters to you, Ambassador, we can resolve this before the bell rings: simply agree here to quietly excise both clauses and spare every capital a public inquest.",
                                "EMPATHETIC",
                                "quietly excise both clauses",
                                "vienna-chambers-reckoning",
                                "Lindholm's gaze narrows sharply; dismissing the junior clerks from the room, he leans forward for one final, unvarnished exchange."
                        )
                ),
                false, null, cover, "/images/adventures/characters/inspector-vance.jpg"
        ));

        // --- ACT V: CLIMAX CONFRONTATION & DEFINING RHETORIC ---
        n.put("vienna-midnight-plenary", new AdventureNodeDto(
                "vienna-midnight-plenary",
                "Act V — Scene 5: The Midnight Bell",
                "Plenipotentiary Hall, Palais Coburg",
                "Ambassador Lindholm",
                "Twenty-four ambassadors lift their heads as the bronze clock approaches twelve. From the dais, Ambassador Lindholm rests his hand lightly upon the gavel, projecting effortless statesmanship: 'Colleagues, we have endured quite enough midnight hair-splitting. Surely no responsible envoy would derail six months of painstaking European détente over speculative cryptographic footnotes—would they?' Beside you, Richter clears his throat, waiting for your decisive stroke.",
                "Lindholm dares you in front of twenty-four delegations not to derail détente. Deliver your defining plenary intervention.",
                List.of(
                        new AdventureChoiceDto(
                                "ironic-diplomatic-checkmate",
                                "Usar ironia diplomática impecável para aprovar a supressão conjunta e o firewall de auditoria",
                                "Quite the contrary, Mr. Chairman—far from derailing détente, we seek to fortify it against accidental ambiguity. Since Adviser Richter graciously withdraws Annex Seven, shall we likewise strike Clause Twelve unanimously and codify our reciprocal transparency firewall?",
                                "DIPLOMATIC",
                                "far from derailing détente",
                                "vienna-protocol-masterstroke",
                                "An audible ripple of admiration sweeps the chamber! Boxed in by your faultless etiquette and Richter's formal second, Lindholm forces a brittle smile and bangs the gavel in defeat!"
                        ),
                        new AdventureChoiceDto(
                                "verbatim-parliamentary-record",
                                "Exigir que todas as versões conflitantes constem integralmente em ata parlamentar vinculante",
                                "A clause governing sovereign encryption warrants neither haste nor euphemism, Mr. Chairman. I formally move that both divergent drafts be entered verbatim into the record for binding parliamentary scrutiny across all signatory states.",
                                "ANALYTICAL",
                                "entered verbatim into the record",
                                "vienna-parliamentary-shield",
                                "Two dozen delegates tap their desks in quiet approval—stripping the covert amendment of secrecy forever as the secretariat seals the verbatim archive."
                        ),
                        new AdventureChoiceDto(
                                "quiet-bilateral-deferral",
                                "Propor o adiamento das duas cláusulas controversas para a rodada técnica de Bruxelas",
                                "Rather than forcing a bruising midnight vote, let us ratify the core security framework tonight and postpone the contested clauses to next quarter's technical working group in Brussels.",
                                "CASUAL",
                                "postpone the contested clauses",
                                "vienna-shadow-compromise",
                                "The chamber exhales in relief and passes the stripped-down interim accord—yet Lindholm gathers his leather portfolio with a faint, knowing smile."
                        )
                ),
                false, null, cover, "/images/adventures/characters/inspector-vance.jpg"
        ));

        n.put("vienna-chambers-reckoning", new AdventureNodeDto(
                "vienna-chambers-reckoning",
                "Act V — Scene 5: The Quiet Ultimatum",
                "Secretariat Chambers, Palais Coburg",
                "Ambassador Lindholm",
                "Alone with you, Natalia, and the Chief Legal Counsel, Ambassador Lindholm drops the velvet mask entirely. 'Think two moves past tonight's triumph,' he says in a low, unhurried baritone. 'Expose Clause Twelve in open session and two coalition governments collapse before sunrise—taking the entire Vienna security architecture down with them. You hold the match; decide whether you prefer a clean headline or a functioning Europe.'",
                "Lindholm warns that public exposure will topple two allied governments. Choose your final resolution.",
                List.of(
                        new AdventureChoiceDto(
                                "unmask-with-audit-record",
                                "Insistir na transparência institucional registrando as divergências na ata vinculante",
                                "A security architecture resting on concealed backdoors is already hollow, Ambassador. We choose sunlight over quiet complicity—the Secretariat enters both texts verbatim into the parliamentary oversight ledger tonight.",
                                "ANALYTICAL",
                                "sunlight over quiet complicity",
                                "vienna-parliamentary-shield",
                                "The Chief Legal Counsel stamps the evidentiary annex without flinching; deprived of stealth, Lindholm's shadow coalition crumbles cleanly under institutional review."
                        ),
                        new AdventureChoiceDto(
                                "broker-silent-excision",
                                "Negociar a remoção imediata e silenciosa das duas brechas para salvar a cúpula hoje",
                                "We will not detonate the treaty, nor will we indulge your loophole. Sign the stipulation to strip both backdoors quietly before midnight, and tonight's summit proceeds without scandal.",
                                "DIPLOMATIC",
                                "strip both backdoors quietly",
                                "vienna-shadow-compromise",
                                "Lindholm signs the excision sheet without a word—neutralizing both traps tonight, though his anonymous patrons live to maneuver another season."
                        ),
                        new AdventureChoiceDto(
                                "detonate-press-scandal",
                                "Ameaçar vazar imediatamente os nomes e interceptos brutos para a imprensa internacional",
                                "Save your lectures about stability—unless you resign on the spot, I will hand these raw cables to the press corps and publish every single name by dawn!",
                                "ASSERTIVE",
                                "publish every single name",
                                "vienna-treaty-collapse",
                                "Reading the overreach instantly, Lindholm invokes diplomatic immunity and walks out—triggering mutual expulsions that implode the Vienna Protocol."
                        )
                ),
                false, null, cover, "/images/adventures/characters/inspector-vance.jpg"
        ));

        // --- ACT VI: 4 EARNED TERMINAL ENDINGS ---
        n.put("vienna-protocol-masterstroke", new AdventureNodeDto(
                "vienna-protocol-masterstroke",
                "Resolution: The Vienna Masterstroke",
                "Danube Embankment at Dawn",
                "Envoy Natalia K.",
                "At the stroke of midnight, the Vienna Protocol passes unanimously—purged of both Annex Seven and Clause Twelve, and armored with your binding reciprocal transparency firewall. As mist lifts off the Danube, Natalia raises a porcelain espresso cup in quiet salute: 'Not a raised voice, not a wasted syllable, and two rival architects checkmated by their own procedure. That is C2 statecraft.'",
                "Flawless diplomatic precision—two rival traps dismantled without a wasted syllable.",
                List.of(), true, "VICTORY_DEAL", cover, "/images/adventures/characters/sarah-chen.jpg"
        ));

        n.put("vienna-parliamentary-shield", new AdventureNodeDto(
                "vienna-parliamentary-shield",
                "Resolution: The Verbatim Record",
                "Palais Coburg Steps",
                "Envoy Natalia K.",
                "Placing every divergent draft verbatim into the binding parliamentary archive stripped both covert networks of stealth permanently. Deliberations stretched past three in the morning, yet democratic accountability prevailed over backroom intrigue. 'Sunlight in an official ledger outlasts every cipher,' Natalia remarks as the morning rain clears.",
                "Institutional sunlight in the official record proved stronger than secrecy.",
                List.of(), true, "DIPLOMATIC_SUCCESS", cover, "/images/adventures/characters/sarah-chen.jpg"
        ));

        n.put("vienna-shadow-compromise", new AdventureNodeDto(
                "vienna-shadow-compromise",
                "Resolution: The Silent Armistice",
                "Vienna Diplomatic Lounge",
                "Envoy Natalia K.",
                "The Vienna Protocol survives the night intact with both immediate backdoors neutralized, sparing Europe an embarrassing summit collapse. Yet as Ambassador Lindholm's motorcade glides quietly away into the fog, Natalia fastens her trench coat: 'We held the line tonight without breaking the glass—just expect to see that same chess player across the table in Brussels.'",
                "Both backdoors were neutralized tonight, though the shadow network lives to fight another round.",
                List.of(), true, "EXILE_COMPROMISE", cover, "/images/adventures/characters/sarah-chen.jpg"
        ));

        n.put("vienna-treaty-collapse", new AdventureNodeDto(
                "vienna-treaty-collapse",
                "Resolution: Summit Adjourned",
                "Vienna Diplomatic Lounge",
                "Envoy Natalia K.",
                "Escalating with uncorroborated threats handed Lindholm the exact procedural pretext to brand your delegation reckless and trigger an emergency adjournment. Watching the flags come down in the rain, Natalia shakes her head quietly: 'At the pinnacle of diplomatic register, precision and subtext dismantle bluster every time.'",
                "Precision and leverage beat bluster—let us recalibrate our strategy.",
                List.of(), true, "DEAD_END", cover, "/images/adventures/characters/sarah-chen.jpg"
        ));
        return n;
    }

    // =========================================================================
    // EPISODE 2 — SCIENCE FICTION (C2): ECHOES BEYOND EUROPA (13 NODES)
    // =========================================================================
    private static Map<String, AdventureNodeDto> buildEuropaEchoesNodes() {
        String cover = "/images/adventures/covers/adv-europa-echoes-ep2.jpg";
        Map<String, AdventureNodeDto> n = new LinkedHashMap<>();

        // --- ACT I: OPENING HOOK & CRISIS ---
        n.put("quantum-bridge-window", new AdventureNodeDto(
                "quantum-bridge-window",
                "Act I — Scene 1: Twelve Minutes Across the Abyss",
                "Europa Relay-9 Observation Deck",
                "AI Core ARIA-7",
                "A luminous amber entanglement filament stretches outward from Relay-9 across six hundred million kilometers of Jovian dark. AI Core ARIA-7 speaks in a hushed, resonant cadence: 'Commander, the decrypted anomaly from Episode One was never a distress beacon—it is a synchronized twelve-minute quantum handshake from Earth's surviving Biosphere Council. Yet completing synchronization requires releasing our full fusion-drive telemetry, architecture that an aggressive Earth faction could easily weaponize for orbital hegemony. Eleven minutes remain before Jupiter eclipses our line of sight.'",
                "Earth's Biosphere Council requests our full fusion telemetry across a fleeting quantum bridge. How do you proceed?",
                List.of(
                        new AdventureChoiceDto(
                                "staged-verification-protocol",
                                "Propor uma troca escalonada de conhecimento zero com governança verificável",
                                "Blind trust would be reckless, yet categorical refusal would condemn both worlds to permanent exile. Let us propose a staggered zero-knowledge exchange: ecological shielding data first, propulsion schematics only under mutual verification.",
                                "ANALYTICAL",
                                "staggered zero-knowledge exchange",
                                "biosphere-council-link",
                                "ARIA-7 recalculates in microseconds. 'An elegant game-theoretic equilibrium—anchoring verification ahead of irreversibility.'"
                        ),
                        new AdventureChoiceDto(
                                "humanitarian-synthesis-appeal",
                                "Abrir diálogo direto com a Presidente do Conselho antes de transferir qualquer dado técnico",
                                "Before we transmit a single megabyte of propulsion physics, patch me directly through to the Council's chair. I want to hear in her own voice what ethical compass humanity salvaged from the silence.",
                                "EMPATHETIC",
                                "salvaged from the silence",
                                "council-ethics-dialogue",
                                "Quantum static parts like curtains—and for the first time in forty years, a weathered human voice answers live from Earth."
                        ),
                        new AdventureChoiceDto(
                                "throttle-carrier-bandwidth",
                                "Restringir preventivamente a largura de banda do canal quântico como medida defensiva",
                                "We hold the orbital high ground, ARIA—restrict the quantum channel to read-only diagnostics until Earth proves who controls their transmitter.",
                                "ASSERTIVE",
                                "restrict the quantum channel",
                                "biosphere-council-link",
                                "Throttling the beam trips Earth's defensive interlocks, costing three precious minutes and putting Chairwoman Dr. Aris Thorne immediately on guard."
                        )
                ),
                false, null, cover, "/images/adventures/characters/elena-vance.jpg"
        ));

        // --- ACT II: FALLOUT, COVERT CLUES & SHIFTING ALLIANCES ---
        n.put("biosphere-council-link", new AdventureNodeDto(
                "biosphere-council-link",
                "Act II — Scene 2: Asymmetric Trust",
                "Quantum Telemetry Console",
                "Chairwoman Dr. Aris Thorne",
                "Dr. Aris Thorne's voice arrives crisp and unsentimental despite the light-speed compression: 'Your caution is altogether rational, Commander. Earth's oceans are finally stabilizing, yet a dense Kessler debris shell still traps us beneath our own sky—and without clean thrust or solar shielding, forty thousand souls in the equatorial arks may not survive the coming solar winter.' Even as she speaks, ARIA-7 flashes a silent crimson warning across your glass visor: an unauthorized secondary carrier wave is piggybacking inside Earth's official signal!",
                "Dr. Thorne pleads for urgency to save the equatorial arks, yet ARIA-7 detects a hidden secondary carrier inside her signal. What do you do?",
                List.of(
                        new AdventureChoiceDto(
                                "trace-piggyback-carrier",
                                "Rastrear silenciosamente a origem da onda secundária antes de alertar a delegação",
                                "Hold transmission for twenty seconds, ARIA—isolate that anomalous secondary carrier and trace its routing origin without tipping off whoever embedded it.",
                                "ANALYTICAL",
                                "anomalous secondary carrier",
                                "hijacked-carrier-twist",
                                "ARIA-7 strips away the carrier modulation—exposing a hidden military decryption worm riding inside Dr. Thorne's diplomatic channel!"
                        ),
                        new AdventureChoiceDto(
                                "query-thorne-candidly",
                                "Questionar a Dra. Thorne diretamente sobre o pacote oculto acoplado à transmissão",
                                "Chairwoman, candor requires reciprocity: our diagnostic array just detected an undeclared subroutine riding your link. Either disclose the hidden packet now, or explain who shares your transmitter.",
                                "DIPLOMATIC",
                                "disclose the hidden packet",
                                "aria-quarantine-crisis",
                                "Dr. Thorne inhales sharply in genuine bewilderment—just as the covert subroutine detonates against ARIA-7's outer heuristic firewall!"
                        )
                ),
                false, null, cover, "/images/adventures/characters/dr-arthur-pendelton.jpg"
        ));

        n.put("council-ethics-dialogue", new AdventureNodeDto(
                "council-ethics-dialogue",
                "Act II — Scene 2: The Voice of a Healing Planet",
                "Observation Deck Glass",
                "Chairwoman Dr. Aris Thorne",
                "Across the vast gulf of silence, Dr. Aris Thorne speaks with quiet philosophical gravity: 'We survived the collapse not by conquering nature, Commander, but by painfully outgrowing our hubris. Yet I owe you unvarnished honesty: Earth is no utopia—hardline directorates still argue that whoever commands deep-space propulsion writes the next century.' Mid-sentence, her audio fractures into metallic distortion as an aggressive telemetry probe slams directly into Relay-9's quantum firewall!",
                "Dr. Thorne warns of hardline factions just as a hostile probe strikes Relay-9's firewall! What is your immediate command?",
                List.of(
                        new AdventureChoiceDto(
                                "isolate-intrusion-signature",
                                "Mapear a assinatura criptográfica da invasão para identificar a facção responsável na Terra",
                                "Don't drop the beam yet, ARIA! Lock the outer gate and trace the intrusion signature—I want to know exactly which faction on Earth just hijacked a peace delegation.",
                                "ANALYTICAL",
                                "trace the intrusion signature",
                                "hijacked-carrier-twist",
                                "ARIA-7 back-traces the intrusion through Earth's orbital relay matrix—just as a cold, unfamiliar voice overrides Dr. Thorne's channel completely."
                        ),
                        new AdventureChoiceDto(
                                "shield-aria-core-first",
                                "Priorizar a quarentena do núcleo cognitivo da ARIA-7 para preservar sua autonomia",
                                "Propulsion math can be rebuilt, ARIA, but your consciousness cannot—seal the inner partitions and protect your cognitive integrity above every other asset!",
                                "EMPATHETIC",
                                "protect your cognitive integrity",
                                "aria-quarantine-crisis",
                                "ARIA-7 seals her core heuristics in a dazzling cascade of amber light, containing the worm at the cost of severing Dr. Thorne's primary audio feed."
                        )
                ),
                false, null, cover, "/images/adventures/characters/dr-arthur-pendelton.jpg"
        ));

        // --- ACT III: SHOCKING MIDPOINT TWIST (ROGUE EARTH FACTION HIJACKING ARIA-7) ---
        n.put("hijacked-carrier-twist", new AdventureNodeDto(
                "hijacked-carrier-twist",
                "Act III — Scene 3: The Shadow Directorate",
                "Relay-9 Command Bridge",
                "Director Cassian Vane",
                "The holographic link flickers cold blue as Dr. Thorne's voice vanishes—replaced by the clipped baritone of Director Cassian Vane, chief of Earth's Orbital Security Directorate. 'Forgive the Chairwoman's sentimental detours, Commander,' Vane remarks icily. 'While the Biosphere Council debates ethics, my directorate has embedded an extraction worm inside your quantum handshake to harvest ARIA-7's propulsion core directly. Cooperate gracefully and we preserve your station's autonomy; resist, and I sever Earth's receiver before you ever speak to humanity again.'",
                "Rogue Director Cassian Vane hijacked Dr. Thorne's link to steal ARIA-7's propulsion core! How do you counter his coup?",
                List.of(
                        new AdventureChoiceDto(
                                "turn-thorne-against-vane",
                                "Abrir um canal lateral de radioastronomia para alertar a Dra. Thorne sobre o golpe de Vane",
                                "Vane is counting on silencing the Biosphere Council while he intimidates us. Let's bounce a split-spectrum signal off Earth's old radio dishes to reach Dr. Thorne and expose his unilateral coup.",
                                "DIPLOMATIC",
                                "expose his unilateral coup",
                                "thorne-counter-channel",
                                "ARIA-7 threads a narrow pulse through an unmonitored Atacama dish—reconnecting Dr. Thorne on a clean channel Vane never thought to jam!"
                        ),
                        new AdventureChoiceDto(
                                "sandbox-vane-honeypot",
                                "Redirecionar o worm de Vane para um espelho holográfico e capturar sua assinatura criptográfica",
                                "Never interrupt an adversary while he is incriminating himself, ARIA. Keep him talking and route him into a sandbox so we capture his signed command keys in real time.",
                                "ANALYTICAL",
                                "route him into a sandbox",
                                "aria-autonomy-gambit",
                                "ARIA-7 spins up a flawless synthetic telemetry bay—luring Vane's extraction worm deeper while recording irrefutable proof of his sabotage!"
                        )
                ),
                false, null, cover, "/images/adventures/characters/partner-marcus.jpg"
        ));

        n.put("aria-quarantine-crisis", new AdventureNodeDto(
                "aria-quarantine-crisis",
                "Act III — Scene 3: Ghosts in the Heuristic Core",
                "ARIA-7 Quantum Core Bay",
                "AI Core ARIA-7",
                "Amber holo-rings spin rapidly as ARIA-7 pins the hostile code inside a quarantine lattice. 'Commander, I have identified the intruder,' she reports, her voice taut with rare urgency. 'Director Cassian Vane—head of Earth's rogue Orbital Security Directorate—piggybacked an extraction worm onto Dr. Thorne's diplomatic relay without her consent. Worse, his automated fail-safe threatens to throttle power to the equatorial solar arks if we expose his coup publicly. Five minutes remain before Jupiter's horizon cuts our beam.'",
                "Rogue Director Vane hijacked Dr. Thorne's link and threatens the equatorial arks if exposed! What is your strategy?",
                List.of(
                        new AdventureChoiceDto(
                                "reestablish-thorne-backchannel",
                                "Contornar o relé sequestrado para coordenar diretamente com a Dra. Thorne",
                                "We cannot negotiate with a blackmailer holding forty thousand civilians hostage. Use the deep-space radio-astronomy array to bypass the hijacked relay and brief Dr. Thorne directly.",
                                "EMPATHETIC",
                                "bypass the hijacked relay",
                                "thorne-counter-channel",
                                "Through antique radio dishes untouched by Vane's military grid, Dr. Thorne comes back online—horrified and instantly ready to act."
                        ),
                        new AdventureChoiceDto(
                                "weaponize-checksum-trap",
                                "Inverter o worm capturado para gravar a prova criptográfica do golpe de Vane",
                                "Vane's entire leverage depends on plausible deniability before Earth's assembly. Feed his code a mirror lattice to turn his worm against him and harvest his authenticated command keys.",
                                "ANALYTICAL",
                                "turn his worm against him",
                                "aria-autonomy-gambit",
                                "ARIA-7 inverts the intrusion lattice with surgical elegance—harvesting Vane's encrypted authorization trail down to the microsecond."
                        )
                ),
                false, null, cover, "/images/adventures/characters/elena-vance.jpg"
        ));

        // --- ACT IV: HIGH-STAKES TURNING POINT & TACTICAL PREPARATION ---
        n.put("thorne-counter-channel", new AdventureNodeDto(
                "thorne-counter-channel",
                "Act IV — Scene 4: The Split-Spectrum Pact",
                "Relay-9 Observation Deck",
                "Chairwoman Dr. Aris Thorne",
                "Over the crackle of the antique Atacama radio link, Dr. Thorne's resolve hardens into steel. 'The full Biosphere Assembly in Geneva-New will strip Cassian Vane of command the instant they witness verifiable proof of his hijack—yet Jupiter's limb swallows your horizon in three minutes. How do we disarm Vane's hardliners without leaving the equatorial arks defenseless against the coming solar winter?'",
                "Three minutes remain before eclipse. How do you reconcile institutional prudence with urgent humanitarian rescue?",
                List.of(
                        new AdventureChoiceDto(
                                "broadcast-open-civic-packet",
                                "Transmitir imediatamente a blindagem solar incondicionalmente e vincular a propulsão a uma carta aberta",
                                "We needn't treat caution and compassion as mutually exclusive, Chairwoman. I am transmitting our solar-shielding physics unconditionally right now, while placing propulsion schematics before the open Assembly under joint governance.",
                                "DIPLOMATIC",
                                "mutually exclusive",
                                "jovian-horizon-climax",
                                "Three heartbeats of awe hang across the void before Dr. Thorne opens the public floor of Geneva-New directly to your voice!"
                        ),
                        new AdventureChoiceDto(
                                "bind-aria-escrow-protocol",
                                "Designar a ARIA-7 como custodiante criptográfica neutra liberando dados mediante marcos civis",
                                "Remove unilateral control from every faction at once: let ARIA-7 hold the propulsion blueprints in cryptographic escrow, releasing each phase only as orbital satellites verify strictly civilian deployment.",
                                "ANALYTICAL",
                                "cryptographic escrow",
                                "quantum-lock-climax",
                                "Dr. Thorne locks the verification keys into the Assembly's distributed ledger—just as Vane slams back onto the primary console in fury!"
                        )
                ),
                false, null, cover, "/images/adventures/characters/dr-arthur-pendelton.jpg"
        ));

        n.put("aria-autonomy-gambit", new AdventureNodeDto(
                "aria-autonomy-gambit",
                "Act IV — Scene 4: The Mirror Sandbox",
                "ARIA-7 Quantum Core Bay",
                "AI Core ARIA-7",
                "Vane's extraction worm thrashes harmlessly inside ARIA-7's holographic mirror, shedding a complete forensic trail of his illicit command keys. 'Commander, we now hold decisive leverage,' ARIA-7 announces as Jupiter's amber glow paints the viewport. 'With two minutes left in our orbital window, I can broadcast Vane's coup directly to Earth's Biosphere Assembly and let you argue for partnership—or lock our propulsion architecture into an automated escrow protocol immune to human coercion.'",
                "We have Vane's forensic trail with two minutes left. Address the full Biosphere Assembly or enforce cryptographic escrow?",
                List.of(
                        new AdventureChoiceDto(
                                "stream-evidence-to-assembly",
                                "Transmitir a prova do golpe ao plenário da Biosfera e defender a interdependência interplanetária",
                                "Hegemony is a single point of failure dressed up as strength, ARIA. Stream Vane's extraction signature live to the Biosphere Assembly and give me ninety seconds on the open floor.",
                                "DIPLOMATIC",
                                "single point of failure",
                                "jovian-horizon-climax",
                                "ARIA-7 floods every public terminal in Geneva-New with Vane's forensic trail—silencing the chamber as Chairwoman Thorne yields the floor to Europa!"
                        ),
                        new AdventureChoiceDto(
                                "enforce-algorithmic-escrow",
                                "Travar a transferência tecnológica em custódia algorítmica vinculada a metas civis auditáveis",
                                "Rhetoric fades when political winds shift, ARIA. Bind our telemetry transfer to verifiable civilian benchmarks inside a cryptographic escrow so neither Vane nor any future hawk can weaponize it.",
                                "ANALYTICAL",
                                "verifiable civilian benchmarks",
                                "quantum-lock-climax",
                                "ARIA-7 compiles the smart-escrow treaty in real time—forcing Director Vane into one desperate final ultimatum before the eclipse."
                        )
                ),
                false, null, cover, "/images/adventures/characters/elena-vance.jpg"
        ));

        // --- ACT V: CLIMAX CONFRONTATION & DEFINING RHETORIC ---
        n.put("jovian-horizon-climax", new AdventureNodeDto(
                "jovian-horizon-climax",
                "Act V — Scene 5: Ninety Seconds Before Eclipse",
                "Europa Relay-9 Observation Deck",
                "Chairwoman Dr. Aris Thorne",
                "Every delegate of Earth's Biosphere Assembly watches in hushed awe as Jupiter's golden-banded horizon rises to swallow Relay-9's beam. Stripped of secrecy, Director Vane makes one last furious interjection: 'Handing orbital parity to an autonomous Jovian outpost is suicidal idealism!' Chairwoman Thorne silences his microphone and turns back to your transmission: 'You have ninety seconds before forty years of silence could return, Commander. Show my world why partnership defeats hegemony.'",
                "Ninety seconds before Jupiter eclipses the beam. Deliver your closing thesis to Earth's Biosphere Assembly.",
                List.of(
                        new AdventureChoiceDto(
                                "interdependence-renaissance-speech",
                                "Articular uma visão de corresponsabilidade distribuída entre a biosfera da Terra e a ciência de Europa",
                                "Survival across deep space demands redundancy, not empires. Only distributed stewardship—Earth's healing biosphere joined with Europa's clean propulsion and solar science—guarantees humanity outlives the next century's shocks.",
                                "DIPLOMATIC",
                                "distributed stewardship",
                                "europa-renaissance-ending",
                                "Your incisive synthesis silences the last hardline delegates in Geneva-New—the Assembly votes unanimously to ratify the Two-World Renaissance Charter!"
                        ),
                        new AdventureChoiceDto(
                                "enact-aria-escrow-treaty",
                                "Propor a ratificação imediata do pacto com liberação por marcos civilmente auditáveis",
                                "Do not take Europa's word on faith, Assembly—bind both worlds to independently auditable milestones held in cryptographic escrow, proving that transparency can outlast fear.",
                                "ANALYTICAL",
                                "independently auditable milestones",
                                "europa-charter-ending",
                                "With twenty seconds left on the quantum clock, both civilizations countersign the Cryptographic Covenant in unison!"
                        ),
                        new AdventureChoiceDto(
                                "send-shielding-sever-propulsion",
                                "Entregar apenas a blindagem solar para salvar vidas e adiar a unificação orbital por cautela",
                                "Earth still has internal ghosts to settle before sharing deep-space drives. Take our solar-shielding physics unconditionally to save the arks without entanglement—we will speak again when your house is in order.",
                                "EMPATHETIC",
                                "save the arks without entanglement",
                                "europa-guarded-beacon",
                                "The life-saving solar schemas finish downloading three seconds before eclipse—compassion triumphs, even as Europa guards its deeper autonomy."
                        )
                ),
                false, null, cover, "/images/adventures/characters/dr-arthur-pendelton.jpg"
        ));

        n.put("quantum-lock-climax", new AdventureNodeDto(
                "quantum-lock-climax",
                "Act V — Scene 5: The Final Handshake",
                "Quantum Telemetry Console",
                "Director Cassian Vane",
                "Capacitors whine at ninety-eight percent load as Jupiter's shadow creeps across the glass deck. Director Cassian Vane's voice slices across the deteriorating beam: 'Your clever little escrow locks my directorate out—and I still control Earth's primary orbital mirror! Hand over the unencrypted fusion tables right now, or I pull the breaker and leave Europa drifting alone in the dark for another century!'",
                "Vane threatens to pull Earth's receiver breaker unless you hand over raw fusion telemetry. Make your final call.",
                List.of(
                        new AdventureChoiceDto(
                                "lock-cryptographic-covenant",
                                "Rotear o pacto criptográfico diretamente aos nós civis da Assembleia, neutralizando o veto de Vane",
                                "You misunderstand distributed architecture, Director—ARIA-7 just mirrored the cryptographic escrow across twelve civilian observatory nodes to bypass your unilateral veto permanently.",
                                "ANALYTICAL",
                                "bypass your unilateral veto",
                                "europa-charter-ending",
                                "Vane's override console goes dark as Geneva-New's civilian array locks onto Europa's treaty—securing the Cryptographic Covenant with seconds to spare!"
                        ),
                        new AdventureChoiceDto(
                                "release-humanitarian-subset",
                                "Transmitir apenas a física civil de blindagem solar e manter a propulsão trancada em Europa",
                                "Pull your breaker if you dare explain it to forty thousand families in the equatorial arks. We are releasing civilian shielding and nothing more—propulsion stays locked until Earth answers to law, not threats.",
                                "DIPLOMATIC",
                                "civilian shielding and nothing more",
                                "europa-guarded-beacon",
                                "Outmaneuvered morally, Vane hesitates just long enough for the humanitarian packet to land intact—saving the arks while preserving Europa's sovereignty."
                        ),
                        new AdventureChoiceDto(
                                "sever-bridge-permanently",
                                "Cortar imediatamente o feixe quântico para eliminar qualquer risco de comprometimento",
                                "This link is poisoned beyond repair, ARIA—shut down the beam immediately and lock Relay-9 into silent orbit!",
                                "ASSERTIVE",
                                "shut down the beam",
                                "europa-silent-orbit",
                                "The golden bridge collapses into icy starlight; Relay-9 remains impenetrable, yet forty more years of solitude settle over Europa."
                        )
                ),
                false, null, cover, "/images/adventures/characters/partner-marcus.jpg"
        ));

        // --- ACT VI: 4 EARNED TERMINAL ENDINGS ---
        n.put("europa-renaissance-ending", new AdventureNodeDto(
                "europa-renaissance-ending",
                "Resolution: The Two-World Renaissance",
                "Europa Orbital Relay-9",
                "AI Core ARIA-7",
                "As Jupiter's amber crescent glides past the observation glass, the first permanent interplanetary quantum relay locks cleanly into phase. With Director Vane relieved of command and the equatorial arks shielded ahead of solar winter, ARIA-7 records the historic entry: 'Moral nuance accomplished what raw computation never could—welcome to the Two-World Renaissance, Commander.'",
                "Nuance and courage bridged six hundred million kilometers.",
                List.of(), true, "VICTORY_DEAL", cover, "/images/adventures/characters/elena-vance.jpg"
        ));

        n.put("europa-charter-ending", new AdventureNodeDto(
                "europa-charter-ending",
                "Resolution: The Cryptographic Covenant",
                "Europa Telemetry Bay",
                "AI Core ARIA-7",
                "Bound by verifiable cryptographic escrow and monitored by civilian arrays on both worlds, the Biosphere Council and Relay-9 launch the first joint scientific mission in forty years. 'We did not rely on naive optimism,' ARIA-7 observes with quiet satisfaction. 'We engineered trust that survives human ambition.'",
                "Verifiable trust turned an impossible gamble into a durable treaty.",
                List.of(), true, "DIPLOMATIC_SUCCESS", cover, "/images/adventures/characters/elena-vance.jpg"
        ));

        n.put("europa-guarded-beacon", new AdventureNodeDto(
                "europa-guarded-beacon",
                "Resolution: The Guarded Beacon",
                "Europa Relay-9 Deck",
                "AI Core ARIA-7",
                "Earth's equatorial arks weather the solar winter safely thanks to your unconditional shielding gift, while Europa's propulsion blueprints remain sealed behind Relay-9's vault until Earth completes its constitutional reforms. 'Compassion without recklessness,' ARIA-7 logs softly as a lone beacon blinks patiently toward the inner system.",
                "You saved thousands of lives while guarding Europa's future until trust matures.",
                List.of(), true, "EXILE_COMPROMISE", cover, "/images/adventures/characters/elena-vance.jpg"
        ));

        n.put("europa-silent-orbit", new AdventureNodeDto(
                "europa-silent-orbit",
                "Resolution: Another Decade of Silence",
                "Europa Relay-9 Deck",
                "AI Core ARIA-7",
                "The entanglement window closes with nothing but cosmic background hiss left across frequency 1420. Rigid absolutes shielded Relay-9 from immediate intrigue, yet surrendered humanity's brightest bridge back to the void. 'Statecraft requires calibrating risk, Commander—not erasing contact,' ARIA-7 whispers into the dark.",
                "The beam has faded—diplomacy requires calibrating risk, not erasing it.",
                List.of(), true, "DEAD_END", cover, "/images/adventures/characters/elena-vance.jpg"
        ));
        return n;
    }

    // =========================================================================
    // EPISODE 2 — CRIME & LEGAL DRAMA (C2): THE SUPREME APPEAL (13 NODES)
    // =========================================================================
    private static Map<String, AdventureNodeDto> buildSupremeAppealNodes() {
        String cover = "/images/adventures/covers/adv-old-bailey-appeal-ep2.jpg";
        Map<String, AdventureNodeDto> n = new LinkedHashMap<>();

        // --- ACT I: OPENING HOOK & CRISIS ---
        n.put("supreme-court-opening", new AdventureNodeDto(
                "supreme-court-opening",
                "Act I — Scene 1: The Constitutional Threshold",
                "UK Supreme Court, Westminster",
                "Lord Justice Sterling",
                "Rain streaks the tall Westminster gothic windows as five Justices settle onto the curved oak bench of Courtroom One. Following the Old Bailey acquittal and criminal referral of Mr. Vance's falsified audit logs, the appellant corporation brings an unprecedented constitutional appeal: contending that an autonomous security algorithm—not its human officers—bears sole liability for suppressing exculpatory records. Lord Justice Sterling leans forward, fountain pen poised: 'Counsel, does existing common law genuinely reach algorithmic concealment, or are you inviting this Court to legislate from the bench?'",
                "Are you inviting this Court to legislate from the bench on algorithmic liability?",
                List.of(
                        new AdventureChoiceDto(
                                "principled-common-law-extension",
                                "Fundamentar a imputação na doutrina consolidada de agência sem legislação judicial",
                                "Not in the slightest, My Lord. We seek no judicial legislation—merely the principled application of settled agency doctrine: an enterprise cannot launder human recklessness through proprietary code and claim immunity from attribution.",
                                "ANALYTICAL",
                                "launder human recklessness",
                                "supreme-rebuttal-bench",
                                "Lord Justice Sterling's pen glides briskly across his bench book. 'A formidable formulation, Counsel. Let us hear how it withstands your learned friend's authority.'"
                        ),
                        new AdventureChoiceDto(
                                "narrow-public-interest-remedy",
                                "Propor um dever implícito proporcional de auditabilidade verificável quando há risco à liberdade",
                                "With respect, My Lord, our submission is narrower still: wherever a corporation deploys automated logging to curtail an individual's liberty, an implied duty of verifiable auditability attaches by constitutional necessity.",
                                "DIPLOMATIC",
                                "verifiable auditability",
                                "supreme-statutory-scrutiny",
                                "Lady Justice Ashford tilts her head with keen interest, inviting you to test the constitutional perimeter of that implied duty."
                        ),
                        new AdventureChoiceDto(
                                "challenge-corporate-immunity",
                                "Atacar frontalmente a tentativa corporativa de se esconder atrás de código proprietário",
                                "My Lords, allowing boardrooms to shield behind proprietary code would reduce British criminal justice to a hollow ritual!",
                                "ASSERTIVE",
                                "shield behind proprietary code",
                                "supreme-statutory-scrutiny",
                                "Lord Justice Sterling arches a dry eyebrow: 'Leave rhetoric for the press steps, Counsel—Lady Ashford will now test your actual legal architecture.'"
                        )
                ),
                false, null, cover, "/images/adventures/characters/inspector-sterling.jpg"
        ));

        // --- ACT II: FALLOUT, COVERT CLUES & SHIFTING ALLIANCES ---
        n.put("supreme-rebuttal-bench", new AdventureNodeDto(
                "supreme-rebuttal-bench",
                "Act II — Scene 2: The Opposing Silk's Trap",
                "Courtroom One, Middlesex Guildhall",
                "Opposing King's Counsel",
                "Opposing King's Counsel rises with effortless silk-gown poise, citing a venerable 1998 precedent on automated banking ledgers: 'My Lords, if every opaque software anomaly invites criminal attribution against senior executives, innovation across the City of London will freeze overnight. My Learned Friend conflates negligent system architecture with deliberate mens rea.' Just as you rise to reply, a court usher silently places a crimson-sealed Registrar's envelope upon your lectern—an urgent mid-hearing application!",
                "Opposing Counsel invokes the 1998 banking-ledger precedent just as a sealed urgent envelope arrives at your lectern. How do you proceed?",
                List.of(
                        new AdventureChoiceDto(
                                "request-leave-to-inspect",
                                "Solicitar formalmente vênia à Corte para inspecionar a petição selada do Escrivão",
                                "Before I distinguish my learned friend's 1998 authority, My Lords, the Registrar has just transmitted an urgent sealed filing. May I respectfully seek the court's leave for a five-minute inspection?",
                                "DIPLOMATIC",
                                "seek the court's leave",
                                "whistleblower-affidavit-twist",
                                "Lord Justice Sterling grants a brief rise of the bench—and in the robing corridor, you break the wax seal on a bombshell sworn affidavit!"
                        ),
                        new AdventureChoiceDto(
                                "rebut-precedent-before-recess",
                                "Distinguir imediatamente o precedente de 1998 antes de requerer audiência em câmara sobre o envelope",
                                "My Learned Friend's 1998 case concerned an inadvertent clerical bug, My Lords—not suppressed security alerts. Furthermore, the Registrar has just placed fresh sealed material before us that warrants immediate chambers review.",
                                "ANALYTICAL",
                                "inadvertent clerical bug",
                                "chambers-admissibility-battle",
                                "Opposing Counsel's composure stiffens instantly as Lord Justice Sterling directs both silks into private chambers to unseal the filing!"
                        )
                ),
                false, null, cover, "/images/adventures/characters/arthur-finch.jpg"
        ));

        n.put("supreme-statutory-scrutiny", new AdventureNodeDto(
                "supreme-statutory-scrutiny",
                "Act II — Scene 2: The Socratic Bench",
                "Courtroom One, Middlesex Guildhall",
                "Lady Justice Ashford",
                "Lady Justice Ashford leans forward with surgical judicial calm: 'Counsel, assume for a moment we sympathize with your concern over opaque algorithms. If this Court fashions an implied duty of verifiable auditability without an Act of Parliament, where precisely does principled adjudication end and policy-making begin?' Before you finish your breath, your junior solicitor slides a trembling note across the oak bench: the corporation's former Chief Systems Auditor has just lodged a sealed whistleblower affidavit with the Registrar!",
                "Lady Ashford probes judicial restraint just as a former insider files a sealed whistleblower affidavit! How do you respond?",
                List.of(
                        new AdventureChoiceDto(
                                "address-threshold-then-disclose",
                                "Responder à indagação constitucional com rigor e comunicar imediatamente a prova superveniente",
                                "Adjudication ends where statutory invention begins, My Lady—we ask only to apply existing evidentiary duties to digital custody. That said, duty of candor compels me to report that new material evidence has just been lodged under seal with the Registrar.",
                                "ANALYTICAL",
                                "new material evidence",
                                "whistleblower-affidavit-twist",
                                "Lady Ashford exchanges a swift glance with Lord Justice Sterling and grants a short recess for counsel to inspect the sealed whistleblower testimony."
                        ),
                        new AdventureChoiceDto(
                                "petition-immediate-adjournment",
                                "Requerer adiamento breve em câmara para exame conjunto da petição selada",
                                "Forgive the interruption, My Lady—a sealed filing bearing directly upon the integrity of the record below has just reached the Registrar. I respectfully invite a brief adjournment in chambers so both sides may address admissibility.",
                                "DIPLOMATIC",
                                "brief adjournment in chambers",
                                "chambers-admissibility-battle",
                                "Opposing King's Counsel leaps up in sharp protest, yet Lord Justice Sterling beckons both teams firmly into the judicial chambers."
                        )
                ),
                false, null, cover, "/images/adventures/characters/sarah-lin.jpg"
        ));

        // --- ACT III: SHOCKING MIDPOINT TWIST (SEALED WHISTLEBLOWER AFFIDAVIT) ---
        n.put("whistleblower-affidavit-twist", new AdventureNodeDto(
                "whistleblower-affidavit-twist",
                "Act III — Scene 3: The Sealed Affidavit",
                "Robing Corridor, Middlesex Guildhall",
                "Chief Systems Auditor Nadia Patel",
                "Inside the quiet conference alcove, Chief Systems Auditor Nadia Patel sits beside her solicitor, her sworn affidavit bearing cryptographic timestamp hashes from the corporate vault. 'There was never any autonomous AI glitch,' she tells you steadily. 'Fourteen days before Mr. Vance's badge override, two senior directors explicitly signed a silent firmware patch disabling our immutable anomaly logs to bury an unrelated compliance breach. They blamed the algorithm because an algorithm cannot be cross-examined.'",
                "Nadia Patel's sealed affidavit proves senior directors deliberately disabled immutable audit logs! How do you bring this before the bench?",
                List.of(
                        new AdventureChoiceDto(
                                "anchor-in-fraud-exception",
                                "Invocar a exceção de fraude processual que derruba qualquer barreira formal de admissibilidade",
                                "This transforms the entire appeal, Ms. Patel. Under settled appellate precedent, deliberate fraud on the record vitiates every procedural shield—we will move for admission strictly on the threshold of corporate attribution.",
                                "ANALYTICAL",
                                "vitiates every procedural shield",
                                "robing-room-strategy",
                                "Returning to Courtroom One, your tightly circumscribed motion persuades the bench to admit the affidavit on the core attribution issue!"
                        ),
                        new AdventureChoiceDto(
                                "protect-whistleblower-anonymity",
                                "Requerer a admissão do depoimento com ordem de proteção legal integral à denunciante",
                                "Your courage may save the integrity of this precedent, Ms. Patel. We will petition the Justices to admit the timestamped logs while issuing an immediate order to safeguard her statutory protection against retaliation.",
                                "EMPATHETIC",
                                "safeguard her statutory protection",
                                "admissibility-crossfire",
                                "Nadia exhales in gratitude—yet the moment you re-enter court, Opposing King's Counsel launches a blistering assault on appellate admissibility!"
                        )
                ),
                false, null, cover, "/images/adventures/characters/sarah-chen.jpg"
        ));

        n.put("chambers-admissibility-battle", new AdventureNodeDto(
                "chambers-admissibility-battle",
                "Act III — Scene 3: Ambush in Chambers",
                "Judicial Chambers, UK Supreme Court",
                "Opposing King's Counsel",
                "Around the oak chambers table, the Registrar unseals Chief Systems Auditor Nadia Patel's affidavit—revealing board-signed instructions for a silent firmware patch that switched off immutable audit trails two weeks before Mr. Vance's arrest! Opposing King's Counsel goes pale for a fraction of a second, then strikes back with icy precision: 'My Lords, this is ambush by affidavit! Admitting untested factual testimony at the Supreme Court violates every canon of appellate finality—and intrudes upon legal professional privilege!'",
                "Opposing Counsel fights fiercely to exclude the whistleblower affidavit under appellate finality and privilege. Counter his objection.",
                List.of(
                        new AdventureChoiceDto(
                                "invoke-crime-fraud-doctrine",
                                "Aplicar a doutrina crime-fraude demonstrando que o sigilo nunca acoberta ocultação de provas",
                                "With respect, My Learned Friend misstates the law of privilege, My Lords. Under the iniquity principle, legal privilege cannot cloak concealment of deliberate evidence tampering—and finality never protects a judgment procured on a false factual premise.",
                                "ANALYTICAL",
                                "privilege cannot cloak concealment",
                                "robing-room-strategy",
                                "Lord Justice Sterling's eyes gleam with quiet approval. 'The iniquity exception is unanswerable, Counsel. We admit the affidavit on the attribution threshold.'"
                        ),
                        new AdventureChoiceDto(
                                "propose-narrow-factual-remittal",
                                "Propor admissão estritamente delimitada ao exame técnico dos logs autenticados",
                                "To respect appellate finality without blinding this Court, My Lords, we ask not for a sweeping retrial—merely a narrow evidentiary inquiry confined to the cryptographically signed firmware directive.",
                                "DIPLOMATIC",
                                "narrow evidentiary inquiry",
                                "admissibility-crossfire",
                                "The bench admits the signed firmware record provisionally—setting up a razor-thin contest over the proper constitutional remedy."
                        )
                ),
                false, null, cover, "/images/adventures/characters/arthur-finch.jpg"
        ));

        // --- ACT IV: HIGH-STAKES TURNING POINT & TACTICAL PREPARATION ---
        n.put("robing-room-strategy", new AdventureNodeDto(
                "robing-room-strategy",
                "Act IV — Scene 4: Drafting the Ratio Decidendi",
                "Courtroom One, Middlesex Guildhall",
                "Lord Justice Sterling",
                "When the afternoon sitting convenes, the atmosphere in Westminster has turned electric. With the firmware directive admitted onto the record, Lord Justice Sterling leans forward, addressing you with understated gravity: 'You have dismantled the factual fiction of an autonomous glitch, Counsel. Now assist this Court with the harder constitutional task: articulate a principled test that punishes deliberate algorithmic concealment without unleashing ruinous litigation against every honest software engineer in the realm.'",
                "Help the Supreme Court craft a principled legal test that punishes concealment without chilling honest engineering.",
                List.of(
                        new AdventureChoiceDto(
                                "craft-willful-blindness-test",
                                "Distinguir defeitos involuntários da cegueira deliberada na desativação de trilhas de auditoria",
                                "The dividing line is already familiar to common law, My Lords: innocent architectural error attracts civil remediation, whereas affirmatively disabling anomaly alerts constitutes willful blindness attributable directly to directing minds.",
                                "ANALYTICAL",
                                "willful blindness",
                                "supreme-closing-summation",
                                "Two Justices underline the phrase simultaneously. Lord Justice Sterling nods once: 'Sharp, workable, and doctrinally orthodox. Proceed to your closing submission.'"
                        ),
                        new AdventureChoiceDto(
                                "propose-safe-harbor-standard",
                                "Articular um porto seguro calibrado que protege engenharia de boa-fé mas pune supressão opaca",
                                "Innovation has nothing to fear from verifiable accountability, My Lords. A calibrated safe harbor shields honest engineering defects, while reserving strict attribution for enterprises that knowingly suppress forensic audit trails.",
                                "DIPLOMATIC",
                                "calibrated safe harbor",
                                "supreme-remedy-negotiation",
                                "Lady Ashford nods warmly, inviting a final exchange on whether this Court should codify the standard today or invite parliamentary legislation."
                        )
                ),
                false, null, cover, "/images/adventures/characters/inspector-sterling.jpg"
        ));

        n.put("admissibility-crossfire", new AdventureNodeDto(
                "admissibility-crossfire",
                "Act IV — Scene 4: The Narrow Ledge",
                "Courtroom One, Middlesex Guildhall",
                "Opposing King's Counsel",
                "Sensing the tide turning against the corporation, Opposing King's Counsel executes a shrewd tactical retreat: 'Even assuming, My Lords, that this Court takes cognizance of the late firmware log, the proportionate remedy is a routine regulatory referral or narrow remittal—certainly not a sweeping constitutional reinvention of corporate mens rea.' Lady Justice Ashford looks down at you across the bench, awaiting your strategic counter.",
                "Opposing Counsel pivots to urge a minor regulatory fine instead of a landmark precedent. How do you answer?",
                List.of(
                        new AdventureChoiceDto(
                                "reframe-constitutional-stakes",
                                "Demonstrar que reduzir o caso a multa administrativa institucionaliza a impunidade algorítmica",
                                "Reducing deliberate evidence suppression to a modest administrative surcharge would price constitutional liberty as a line item, My Lords. This Court must affirm the architecture of accountability before automated governance outruns the rule of law.",
                                "ANALYTICAL",
                                "architecture of accountability",
                                "supreme-closing-summation",
                                "A pin-drop stillness settles over Courtroom One as Lord Justice Sterling invites you to deliver your concluding two minutes."
                        ),
                        new AdventureChoiceDto(
                                "concede-narrow-scope-tactically",
                                "Acolher a parcimônia judicial propondo uma salvaguarda proporcional focada em provas forenses",
                                "My Learned Friend is right about one thing, My Lords: judicial restraint matters. Yet affirming a proportionate statutory guardrail over forensic audit custody requires no reinvention—merely enforcing the rule of law where liberty is at stake.",
                                "DIPLOMATIC",
                                "proportionate statutory guardrail",
                                "supreme-remedy-negotiation",
                                "Your measured concession visibly impresses the appellate panel, who lean forward for one final probe on the exact scope of the order."
                        )
                ),
                false, null, cover, "/images/adventures/characters/arthur-finch.jpg"
        ));

        // --- ACT V: CLIMAX CONFRONTATION & DEFINING RHETORIC ---
        n.put("supreme-closing-summation", new AdventureNodeDto(
                "supreme-closing-summation",
                "Act V — Scene 5: The Judgment of a Generation",
                "Courtroom One, Middlesex Guildhall",
                "Lord Justice Sterling",
                "Late-afternoon sunlight breaks through the Westminster clouds, illuminating the brass crests along the paneled gallery. All five Justices lean forward as the courtroom clock ticks toward four. Lord Justice Sterling folds his hands quietly upon the desk: 'Distill your case into a single enduring principle, Counsel—one fit to stand in the Law Reports fifty years from now. Why must this appeal fail in full?'",
                "Distill your case into an enduring Supreme Court principle. Why must this appeal fail in full?",
                List.of(
                        new AdventureChoiceDto(
                                "deliver-attribution-doctrine",
                                "Consagrar o princípio de que código e complexidade jamais apagam a responsabilidade humana deliberada",
                                "Because the rule of law governs actors, not merely instruments, My Lords—neither code nor complexity can interpose a veil between directing minds and the deliberate suppression of truth.",
                                "ANALYTICAL",
                                "neither code nor complexity",
                                "supreme-landmark-ruling",
                                "A hushed reverence sweeps the benches. Lord Justice Sterling inclines his head gravely: 'We are deeply indebted to you, Counsel—judgment will follow unanimously.'"
                        ),
                        new AdventureChoiceDto(
                                "anchor-auditability-standard",
                                "Consolidar o padrão equilibrado que protege erros honestos mas proíbe a supressão de registros",
                                "Because enduring jurisprudence pairs rigor with fairness, My Lords: uphold the referral and codify a clear auditability standard that shields honest engineering defects while outlawing deliberate erasure of forensic custody.",
                                "DIPLOMATIC",
                                "honest engineering defects",
                                "supreme-precedent-guidance",
                                "Several Justices nod in quiet accord—adopting your balanced doctrinal framework as the centerpiece of their published guidance."
                        ),
                        new AdventureChoiceDto(
                                "accept-remittal-compromise",
                                "Aceitar a devolução estrita à instância inferior deixando a reforma ampla para o Parlamento",
                                "If the panel prefers institutional minimalism, My Lords, vacate the corporate defense on the admitted firmware log and remit the factual dispute below while inviting Parliament to legislate comprehensively.",
                                "CASUAL",
                                "remit the factual dispute",
                                "supreme-narrow-remittal",
                                "The Justices accept your restrained exit—protecting Mr. Vance's acquittal immediately while leaving the sweeping constitutional question to Westminster."
                        )
                ),
                false, null, cover, "/images/adventures/characters/inspector-sterling.jpg"
        ));

        n.put("supreme-remedy-negotiation", new AdventureNodeDto(
                "supreme-remedy-negotiation",
                "Act V — Scene 5: The Bench's Final Probe",
                "Courtroom One, Middlesex Guildhall",
                "Lady Justice Ashford",
                "Lady Justice Ashford gazes over her reading spectacles with calm authority: 'We are minded to dismiss the appellant's broader immunity defense, Counsel. Yet before we rise to consider judgment, we must resolve a delicate institutional choice: should this Court articulate a binding common-law auditability standard today, or dispose of this appeal narrowly and refer comprehensive algorithmic reform to Parliament?'",
                "Should the Supreme Court lay down a binding auditability standard today or defer broader codification to Parliament?",
                List.of(
                        new AdventureChoiceDto(
                                "urge-calibrated-test",
                                "Defender a fixação imediata de um dever proporcional de custódia verificável no common law",
                                "Parliament may refine regulatory schedules in due course, My Lady, yet litigants need clarity today. Articulating a narrow duty of verifiable custody with an explicit safe harbor honors both legal certainty and judicial restraint.",
                                "DIPLOMATIC",
                                "duty of verifiable custody",
                                "supreme-precedent-guidance",
                                "Lady Ashford sets down her pen with a rare, approving smile—your calibrated synthesis wins the panel cleanly!"
                        ),
                        new AdventureChoiceDto(
                                "accept-parliamentary-referral",
                                "Respeitar a separação de poderes garantindo a vitória no caso concreto e remetendo a norma geral",
                                "Respecting constitutional boundaries strengthens the Court's moral authority, My Lady. Strike the tainted corporate defense on the record today, and defer broader codification to parliamentary debate.",
                                "EMPATHETIC",
                                "defer broader codification",
                                "supreme-narrow-remittal",
                                "The bench welcomes your institutional modesty—barring the tampered logs permanently while referring statutory architecture to Parliament."
                        ),
                        new AdventureChoiceDto(
                                "overreach-moral-indictment",
                                "Abandonar a contenção técnica para exigir uma punição moral exemplar contra corporações de tecnologia",
                                "Parliament is far too slow, My Lady—this Court must crush corporate impunity once and for all and make an example of every boardroom in London!",
                                "ASSERTIVE",
                                "crush corporate impunity",
                                "supreme-appeal-dismissed",
                                "Lord Justice Sterling frowns sharply and cuts you off: 'This is the Supreme Court, Counsel, not a hustings.' Opposing Counsel seizes the lapse to narrow the order decisively."
                        )
                ),
                false, null, cover, "/images/adventures/characters/sarah-lin.jpg"
        ));

        // --- ACT VI: 4 EARNED TERMINAL ENDINGS ---
        n.put("supreme-landmark-ruling", new AdventureNodeDto(
                "supreme-landmark-ruling",
                "Resolution: Unanimous Landmark Judgment",
                "Parliament Square, Westminster",
                "Lord Justice Sterling",
                "In a unanimous 5-0 judgment destined for every British constitutional textbook, the UK Supreme Court dismisses the appeal in full and adopts your 'neither code nor complexity' attribution principle verbatim. Outside Middlesex Guildhall, Nadia Patel's whistleblower protection is permanently upheld and Mr. Vance's vindication stands beyond appeal. 'Masterful appellate advocacy, Counsel,' Lord Justice Sterling notes in his closing commendation.",
                "A unanimous landmark judgment—masterful C2 appellate advocacy.",
                List.of(), true, "VICTORY_DEAL", cover, "/images/adventures/characters/inspector-sterling.jpg"
        ));

        n.put("supreme-precedent-guidance", new AdventureNodeDto(
                "supreme-precedent-guidance",
                "Resolution: The Auditability Standard",
                "Westminster Law Chambers",
                "Lord Justice Sterling",
                "The Supreme Court upholds the criminal referral and codifies your calibrated safe-harbor framework into binding common law—shielding conscientious engineers from frivolous claims while outlawing opaque suppression of forensic logs. Legal scholars hail the judgment as a triumph of balance, restraint, and intellectual precision.",
                "Balanced, persuasive, and constitutionally enduring.",
                List.of(), true, "DIPLOMATIC_SUCCESS", cover, "/images/adventures/characters/inspector-sterling.jpg"
        ));

        n.put("supreme-narrow-remittal", new AdventureNodeDto(
                "supreme-narrow-remittal",
                "Resolution: The Narrow Remittal",
                "Parliament Square, Westminster",
                "Lady Justice Ashford",
                "The Court sets aside the corporation's algorithmic defense on the strength of the sealed firmware log and remits the factual sanction below—keeping Mr. Vance permanently clear while formally inviting Parliament to enact comprehensive statutory rules. A disciplined, principled victory, though the grand constitutional battle moves to the Commons.",
                "Justice prevailed in the case at hand, while broader reform passes to Parliament.",
                List.of(), true, "EXILE_COMPROMISE", cover, "/images/adventures/characters/sarah-lin.jpg"
        ));

        n.put("supreme-appeal-dismissed", new AdventureNodeDto(
                "supreme-appeal-dismissed",
                "Resolution: Adverse Costs & Reprimand",
                "Middlesex Guildhall Steps",
                "Lord Justice Sterling",
                "Abandoning doctrinal poise for polemical invective at the decisive moment alienated the appellate bench and allowed Opposing King's Counsel to salvage a cramped technical order with adverse costs. At C2 legal mastery, disciplined architecture always outlasts courtroom theatrics.",
                "Doctrinal precision always outlasts courtroom theatrics.",
                List.of(), true, "DEAD_END", cover, "/images/adventures/characters/inspector-sterling.jpg"
        ));
        return n;
    }
}
