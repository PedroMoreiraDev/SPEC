package com.englishplatform.intelligence.service.adventure;

import com.englishplatform.intelligence.dto.adventure.AdventureChoiceDto;
import com.englishplatform.intelligence.dto.adventure.AdventureNodeDto;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Expanded 5-Act interactive fiction catalog (Pack A: Stories 1 to 5).
 * Replaces the compact prototypes of the first five genre adventures with deep,
 * 13-node multi-act narratives (5 decisions per playthrough, zero early dead-ends,
 * midpoint plot twists, and 4 earned endings per story).
 */
public final class AdventureGenrePackACatalog {

    private AdventureGenrePackACatalog() {
    }

    public static void registerNodes(Map<String, Map<String, AdventureNodeDto>> catalog) {
        catalog.put("adv-kingdom-of-ashes", buildFantasyNodes());
        catalog.put("adv-last-signal-earth", buildSciFiNodes());
        catalog.put("adv-thirty-days-fall", buildSurvivalNodes());
        catalog.put("adv-rise-of-emperor", buildHistoricalNodes());
        catalog.put("adv-lost-city-eldoria", buildAdventureNodes());
    }

    // =========================================================================
    // 1. FANTASY & MAGIC (A2) — THE LAST KINGDOM OF ASHES (13 nodes, 5 acts)
    // =========================================================================
    private static Map<String, AdventureNodeDto> buildFantasyNodes() {
        String cover = "/images/adventures/covers/adv-kingdom-of-ashes.jpg";
        Map<String, AdventureNodeDto> n = new LinkedHashMap<>();

        // ACT I (Scene 1)
        n.put("citadel-war-council", new AdventureNodeDto(
                "citadel-war-council",
                "Act I: The Ember Sky",
                "Citadel of Valen",
                "Commander Lyra",
                "Red embers fall like warm snow over the dark stone walls of Valen. Inside the war room, Commander Lyra slams an old map onto the oak table while distant horns echo across the misty valley. 'Ignis, the Last Dragon, wakes at sunset, and King Alaric's Northern Army is already camped beyond the river!' she says urgently. 'You are the only royal messenger who speaks the old valley tongue and carries no sword — what is our first move?'",
                "Ignis wakes at sunset and the Northern Army is at our gates! What should we do first?",
                List.of(
                        new AdventureChoiceDto(
                                "speak-to-dragon",
                                "Propor ir até a ponte conversar com o dragão antes do anoitecer",
                                "Wait! Let's talk to the dragon first — maybe he is protecting the valley, not attacking us.",
                                "DIPLOMATIC",
                                "talk to the dragon",
                                "dragon-bridge-parley",
                                "Lyra lowers her sword in surprise and hands you the brass lantern of truce for the valley bridge."
                        ),
                        new AdventureChoiceDto(
                                "parley-northern-king",
                                "Sugerir enviar uma mensagem de paz ao Rei Alaric no acampamento do Norte",
                                "If we fight both enemies tonight, we will lose. Could we send a peace message to the Northern King?",
                                "ANALYTICAL",
                                "send a peace message",
                                "northern-camp-truce",
                                "Lyra nods slowly and seals a white messenger cloak around your shoulders — an alliance may be Valen's last hope."
                        ),
                        new AdventureChoiceDto(
                                "light-wall-braziers",
                                "Acender os braseiros da muralha para mostrar força e ganhar tempo",
                                "Light every fire on the walls and hold the high gate! We must show both enemies that Valen is not afraid.",
                                "ASSERTIVE",
                                "hold the high gate",
                                "dragon-bridge-parley",
                                "The sudden line of wall flames wakes Ignis early — his golden eyes flare across the canyon, forcing you to cross the bridge alone to calm him."
                        )
                ),
                false, null, cover, "/images/adventures/characters/sarah-lin.jpg"
        ));

        // ACT II (Scene 2A)
        n.put("dragon-bridge-parley", new AdventureNodeDto(
                "dragon-bridge-parley",
                "Act II: The Bridge of Glowing Stone",
                "Obsidian Valley Bridge",
                "Ignis, The Last Dragon",
                "Heat rises from the obsidian arches as massive golden eyes open through the silver mist. Ignis folds his scarred wings across the canyon road and lowers his horned head until your small lantern trembles in his breath. 'Mortals always bring iron and lies,' his deep voice echoes inside your mind. 'One hour ago, someone fired blue-feathered arrows at my mountain nest and cracked the Ember Crown's ancient seal — why should I spare your city?'",
                "Someone fired blue arrows at my mountain and broke the old seal. Why should I spare your city?",
                List.of(
                        new AdventureChoiceDto(
                                "inspect-dragon-scale",
                                "Pedir para examinar a flecha azul quebrada perto da garra do dragão",
                                "Wait, Ignis! Commander Lyra never ordered an attack. Let me check the broken arrow near your claw.",
                                "ANALYTICAL",
                                "check the broken arrow",
                                "citadel-vault-betrayal",
                                "Ignis nudges a charred blue arrow toward your boots — it bears the private crest of Valen's own royal treasury!"
                        ),
                        new AdventureChoiceDto(
                                "ask-old-treaty",
                                "Lembrar do tratado antigo e pedir uma chance para encontrar o culpado",
                                "We still respect the old peace treaty. Please give me until sunset to find who broke the seal.",
                                "EMPATHETIC",
                                "broke the seal",
                                "northern-spy-ambush",
                                "Ignis studies your steady hands and agrees to wait until dusk — pointing his claw toward a secret rider fleeing through the ash woods."
                        ),
                        new AdventureChoiceDto(
                                "question-city-motive",
                                "Argumentar com lógica que Valen jamais provocaria um dragão cercada por inimigos",
                                "Think about it! Our walls are half empty tonight — waking an angry dragon right now makes no sense.",
                                "CASUAL",
                                "makes no sense",
                                "citadel-vault-betrayal",
                                "A low rumble like distant thunder shakes the bridge; Ignis admits your logic is sharp and lets you hurry back to search the citadel."
                        )
                ),
                false, null, cover, "/images/adventures/characters/captain-murdoch.jpg"
        ));

        // ACT II (Scene 2B)
        n.put("northern-camp-truce", new AdventureNodeDto(
                "northern-camp-truce",
                "Act II: The Northern Tent",
                "Northern Empire Camp",
                "King Alaric",
                "Torches snap in the cold wind outside a tall crimson tent where King Alaric studies a silver goblet. He does not draw his blade when you enter; instead, he tosses a wax-sealed letter onto the war table. 'Valen's gates are weak, messenger, yet this letter from your own castle dared me to attack before sunset,' Alaric says coldly. 'Even stranger, the sender promised to unlock your East Gate for a chest of gold — explain that before I sound the horns.'",
                "This letter from your castle dared me to attack and promised an open gate. Explain that!",
                List.of(
                        new AdventureChoiceDto(
                                "question-wax-seal",
                                "Apontar a marca falsa no selo de cera para provar que houve traição interna",
                                "Look closely at the bottom of that wax seal, Your Majesty. Commander Lyra never wrote this — someone inside our castle forged it.",
                                "ANALYTICAL",
                                "forged it",
                                "citadel-vault-betrayal",
                                "Alaric holds the parchment near the brazier and sees the royal steward's hidden mark — he grants you safe passage back to expose the traitor."
                        ),
                        new AdventureChoiceDto(
                                "warn-shared-danger",
                                "Alertar que o dragão destruirá ambos os exércitos se a guerra começar hoje",
                                "If our armies fight tonight, the dragon will burn both camps. Give me two hours to find the real traitor.",
                                "DIPLOMATIC",
                                "find the real traitor",
                                "northern-spy-ambush",
                                "Alaric glances up at the glowing mountain peak, nods gravely, and tells you his scouts just spotted a hooded rider leaving your East Gate."
                        ),
                        new AdventureChoiceDto(
                                "stand-ground-proudly",
                                "Manter a firmeza e desafiar o rei a ouvir a verdade antes de sacrificar seus soldados",
                                "You can march on our walls right now, King Alaric, or you can listen to the truth before your soldiers burn.",
                                "ASSERTIVE",
                                "listen to the truth",
                                "northern-spy-ambush",
                                "Impressed by your fearless voice, Alaric holds his horns silent and lets you track the secret messenger through the eastern woods."
                        )
                ),
                false, null, cover, "/images/adventures/characters/arthur-finch.jpg"
        ));

        // ACT III (Scene 3A — Midpoint Twist: Traitor inside the citadel)
        n.put("citadel-vault-betrayal", new AdventureNodeDto(
                "citadel-vault-betrayal",
                "Act III: The Traitor in the Vault",
                "Obsidian Vault Beneath Valen",
                "Lord Bram",
                "Following the treasury crest down a damp spiral stair, you burst into the candlelit vault — and freeze in shock. Royal Steward Lord Bram is calmly packing a quiver of blue-feathered arrows beside a heavy iron key to the East Gate! 'Clever little messenger,' Bram smiles coldly as two hired guards step across the doorway. 'If Ignis and Alaric ruin each other tonight, my southern guild buys the whole valley by morning — step aside or stay locked in the dark.'",
                "If the dragon and the king destroy each other, my guild wins the valley. Step aside!",
                List.of(
                        new AdventureChoiceDto(
                                "expose-bram-guards",
                                "Falar diretamente aos guardas da cidade mostrando que Bram quer queimar as casas deles",
                                "Listen to me, soldiers! Lord Bram shot at the dragon to burn your own homes — drop your spears and help us save the city!",
                                "DIPLOMATIC",
                                "burn your own homes",
                                "watchtower-signal-race",
                                "The two city guards stare at the blue arrows in horror and lower their spears — Bram bolts up the stairs, dropping his coded ledger behind him!"
                        ),
                        new AdventureChoiceDto(
                                "grab-signed-ledger",
                                "Capturar o livro-razão assinado sobre a mesa antes que Bram o jogue no fogo",
                                "Watch the brazier! Grab the signed ledger on the desk before he burns the proof of his betrayal!",
                                "ANALYTICAL",
                                "the signed ledger",
                                "watchtower-signal-race",
                                "You snatch the heavy ledger out of the flames just as Bram slips through a side passage toward the bridge with the broken crown seal!"
                        ),
                        new AdventureChoiceDto(
                                "barricade-vault-exit",
                                "Trancar a saída principal e correr pelo túnel do portão leste para cortar a fuga",
                                "He is heading for the river! Let's lock the iron door behind him and run straight to the East Gate!",
                                "ASSERTIVE",
                                "lock the iron door",
                                "valley-ravine-intercept",
                                "You slam the bronze bolt shut to trap Bram's hired men and race through the stone culvert toward the East Gatehouse!"
                        )
                ),
                false, null, cover, "/images/adventures/characters/inspector-sterling.jpg"
        ));

        // ACT III (Scene 3B — Midpoint Twist: Traitor's courier caught in the woods)
        n.put("northern-spy-ambush", new AdventureNodeDto(
                "northern-spy-ambush",
                "Act III: Ambush in the Ash Woods",
                "Eastern Ravine Trail",
                "Watchman Tomas",
                "Between the smoking pine trees, loyal Watchman Tomas helps you corner a hooded courier whose horse slipped on wet ash. Inside the courier's leather pouch lies Royal Steward Lord Bram's gold signet ring and a written order: open Valen's East Gate at the second bell and fire a blazing arrow at Ignis! Suddenly, a loud iron bell rings early from the citadel tower — Bram knows his plot has been discovered!",
                "This pouch has Lord Bram's gold ring and orders to open the East Gate! The bell just rang early!",
                List.of(
                        new AdventureChoiceDto(
                                "carry-ring-to-lyra",
                                "Correr até a torre de vigia para entregar o anel e a ordem escrita a Lyra",
                                "We need Commander Lyra right now! Let's race to the tower and show this gold ring before Bram tricks the wall guards.",
                                "ANALYTICAL",
                                "show this gold ring",
                                "watchtower-signal-race",
                                "You sprint up the hidden cliff path and reach the high watchtower with Bram's sealed order intact."
                        ),
                        new AdventureChoiceDto(
                                "intercept-gate-runners",
                                "Avançar direto para o Portão Leste para impedir os homens de Bram de abri-lo",
                                "Forget the tower — if they lift the chains, the war starts now! We must reach the east gate before the second bell!",
                                "ASSERTIVE",
                                "reach the east gate",
                                "valley-ravine-intercept",
                                "Running through falling embers, you arrive at the East Gatehouse just as the heavy iron chains begin to creak upward!"
                        ),
                        new AdventureChoiceDto(
                                "send-tomas-to-alaric",
                                "Enviar Tomas com a prova até o Rei Alaric enquanto você intercepta o portão",
                                "Tomas, ride fast to the Northern camp and carry our warning to the king — I will hold the East Gate until you return!",
                                "EMPATHETIC",
                                "carry our warning",
                                "valley-ravine-intercept",
                                "Tomas salutes and rides into the mist with Bram's ring, ensuring King Alaric learns the truth before his cavalry charges!"
                        )
                ),
                false, null, cover, "/images/adventures/characters/officer-davies.jpg"
        ));

        // ACT IV (Scene 4A)
        n.put("watchtower-signal-race", new AdventureNodeDto(
                "watchtower-signal-race",
                "Act IV: The Signal Tower at Dusk",
                "High Watchtower of Valen",
                "Commander Lyra",
                "Sunset turns the clouds over Valen the color of hammered copper. Commander Lyra reads Lord Bram's ledger with tight jaws and orders her loyal knights to secure the gates — yet a watchman shouts from the parapet! Bram has ridden onto the Obsidian Bridge waving a torch and the stolen half of the Ember Crown emblem, taunting Ignis to burn the valley right as Alaric's banner crests the hill.",
                "Bram rode onto the bridge with the stolen emblem to provoke Ignis! Sunset is minutes away!",
                List.of(
                        new AdventureChoiceDto(
                                "bring-crown-seal-bridge",
                                "Cavalgar com Lyra até a ponte levando a outra metade do emblema real",
                                "Grab the royal banner and ride to the bridge with me! Ignis must see the true seal before sunset ends.",
                                "DIPLOMATIC",
                                "ride to the bridge",
                                "bridge-final-reckoning",
                                "Side by side with Lyra, you gallop onto the glowing obsidian stones just as Ignis descends in a roar of wind!"
                        ),
                        new AdventureChoiceDto(
                                "open-gate-for-alaric",
                                "Abrir o portão sob bandeira branca e convidar Alaric para prender o traidor juntos",
                                "Drop the white peace banner and invite the northern army to parley in our courtyard — together we can stop Bram without bloodshed.",
                                "EMPATHETIC",
                                "invite the northern army",
                                "courtyard-two-crowns",
                                "King Alaric sees the white banner and Bram's exposed seal, riding unarmed into Valen's torchlit courtyard beside your guards!"
                        ),
                        new AdventureChoiceDto(
                                "ring-peace-bells",
                                "Tocar os sinos antigos da trégua para chamar a atenção de Ignis e desmascarar Bram",
                                "Don't fire a single arrow! Tell the guards to ring the truce bells while we run straight onto the bridge!",
                                "ANALYTICAL",
                                "ring the truce bells",
                                "bridge-final-reckoning",
                                "The deep bronze notes of the ancient truce echo through the canyon, making Ignis pause mid-flight above the bridge!"
                        )
                ),
                false, null, cover, "/images/adventures/characters/sarah-lin.jpg"
        ));

        // ACT IV (Scene 4B)
        n.put("valley-ravine-intercept", new AdventureNodeDto(
                "valley-ravine-intercept",
                "Act IV: The East Gate Standoff",
                "Valen East Gatehouse",
                "King Alaric",
                "Sparks drift like fireflies above the half-raised iron gate as King Alaric's vanguard halts twenty paces away. From the stone wall above, Lord Bram shouts furiously that Valen broke its oath and commands the archers to shoot! High overhead, Ignis circles lower through the darkening sky, molten light gathering in his throat while both armies raise their shields.",
                "Lord Bram is ordering your archers to fire while Ignis circles above! What do you do?",
                List.of(
                        new AdventureChoiceDto(
                                "present-traitor-proof",
                                "Mostrar o anel e a ordem secreta de Bram diante de ambos os exércitos",
                                "Hold your swords! Everybody stop and read this secret order — Lord Bram paid for this war behind both our backs!",
                                "ANALYTICAL",
                                "read this secret order",
                                "courtyard-two-crowns",
                                "Commander Lyra's archers seize Lord Bram on the parapet and haul him down into the courtyard before King Alaric!"
                        ),
                        new AdventureChoiceDto(
                                "step-between-armies",
                                "Caminhar desarmado entre as duas fileiras pedindo uma trégua imediata",
                                "Look up at the sky! Please lay down your weapons right now and step inside the courtyard before the dragon strikes!",
                                "DIPLOMATIC",
                                "lay down your weapons",
                                "courtyard-two-crowns",
                                "Moved by your courage in the open gate, King Alaric sheathes his sword and leads his captains peacefully into Valen's courtyard."
                        ),
                        new AdventureChoiceDto(
                                "race-to-obsidian-bridge",
                                "Deixar Lyra conter o portão e correr até a ponte para impedir Bram de enfurecer Ignis",
                                "Bram is running toward the canyon with the broken seal! Hold the gate here — I will stop him on the bridge!",
                                "ASSERTIVE",
                                "stop him on the bridge",
                                "bridge-final-reckoning",
                                "You sprint past the stunned lines onto the obsidian bridge just as Ignis crashes down between the flaming torches!"
                        )
                ),
                false, null, cover, "/images/adventures/characters/arthur-finch.jpg"
        ));

        // ACT V (Scene 5A — Climax)
        n.put("bridge-final-reckoning", new AdventureNodeDto(
                "bridge-final-reckoning",
                "Act V: Fire on the Obsidian Bridge",
                "Obsidian Valley Bridge",
                "Ignis, The Last Dragon",
                "The sun sinks beneath the jagged peaks, bathing the canyon in violet twilight. Ignis lands with a deafening crash on the obsidian stones, his golden flame illuminating Lord Bram cowering beside the broken Ember Crown seal while both armies watch from the ridge. Commander Lyra stands unarmed at your shoulder as the ancient dragon's gaze locks onto you. 'The traitor stands exposed, little messenger,' Ignis thunders. 'Speak clearly now — what future do you offer this valley?'",
                "The traitor stands exposed. Speak clearly — what future do you offer this valley?",
                List.of(
                        new AdventureChoiceDto(
                                "forge-eternal-pact",
                                "Propor um pacto eterno em que Valen e o Norte protegem a montanha em paz",
                                "We don't want fire or conquest, Ignis. Spare our city tonight, and both kingdoms will protect your mountain together forever.",
                                "EMPATHETIC",
                                "protect your mountain together",
                                "ashes-pact-victory",
                                "Ignis folds his immense wings and breathes a gentle ring of golden light around Valen — sealing an unbreakable ancient pact!"
                        ),
                        new AdventureChoiceDto(
                                "hand-over-traitor-law",
                                "Entregar Bram ao conselho conjunto das duas coroas e renovar o tratado antigo",
                                "Let us judge the real traitor in front of both armies and sign a lasting peace treaty under your watchful eyes.",
                                "DIPLOMATIC",
                                "judge the real traitor",
                                "ashes-alliance-ending",
                                "Respecting your fairness, Ignis blows out Bram's torch with a gust of wind as King Alaric and Lyra clasp hands on the bridge!"
                        ),
                        new AdventureChoiceDto(
                                "threaten-dragon-fire",
                                "Ordenar que os arqueiros mirem no dragão caso ele não recue imediatamente",
                                "Back off right now, dragon, or I will tell both armies to shoot him down from the cliffs!",
                                "ASSERTIVE",
                                "shoot him down",
                                "ashes-ruined-ending",
                                "Your reckless threat breaks the fragile silence — Ignis unleashes a wall of flame that sends both armies scattering into the night."
                        )
                ),
                false, null, cover, "/images/adventures/characters/captain-murdoch.jpg"
        ));

        // ACT V (Scene 5B — Climax)
        n.put("courtyard-two-crowns", new AdventureNodeDto(
                "courtyard-two-crowns",
                "Act V: The Courtyard of Two Crowns",
                "Grand Courtyard of Valen",
                "King Alaric",
                "Lanterns sway above the silent stone courtyard as soldiers from Valen and the Northern Empire stand side by side for the first time in fifty years. Lord Bram kneels in iron chains while Ignis perches like a living statue atop the central watchtower, waiting to see whether mortals can keep a promise. King Alaric looks from Commander Lyra to you. 'The traitor is caught, messenger, yet my army marched a long road — how do we end this night with honor?'",
                "The traitor is caught, yet my army marched far. How do we end this night with honor?",
                List.of(
                        new AdventureChoiceDto(
                                "unite-both-crowns",
                                "Convidar Alaric e Lyra a assinar um tratado de aliança sob o selo restaurado",
                                "Two broken kingdoms cannot survive the winter alone. Let us sign a peace treaty tonight and guard the valley as equals!",
                                "DIPLOMATIC",
                                "sign a peace treaty",
                                "ashes-alliance-ending",
                                "Cheers erupt from both sides as King Alaric and Commander Lyra press their seals beside the restored Ember Crown!"
                        ),
                        new AdventureChoiceDto(
                                "accept-tribute-compromise",
                                "Oferecer ouro do tesouro de Bram para pagar as tropas do Norte e encerrar o cerco",
                                "Take the stolen gold from Bram's vault to feed your soldiers and leave our gates in peace tonight.",
                                "ANALYTICAL",
                                "leave our gates in peace",
                                "ashes-exile-truce",
                                "Alaric accepts the heavy gold tribute and withdraws his army by dawn, leaving Valen poor yet still standing."
                        ),
                        new AdventureChoiceDto(
                                "demand-alaric-surrender",
                                "Exigir que o Rei Alaric entregue suas armas e se renda como prisioneiro",
                                "You came to our land with soldiers, King Alaric! Drop your crown and surrender to us right now!",
                                "ASSERTIVE",
                                "surrender to us right now",
                                "ashes-ruined-ending",
                                "Stung by the insult in front of his captains, Alaric draws his sword — sparking a chaotic courtyard battle that wakes Ignis's wrath."
                        )
                ),
                false, null, cover, "/images/adventures/characters/arthur-finch.jpg"
        ));

        // ACT VI (4 Earned Terminal Endings)
        n.put("ashes-pact-victory", new AdventureNodeDto(
                "ashes-pact-victory",
                "Resolution: The Dragon's Pact",
                "Citadel of Valen at Dawn",
                "Commander Lyra",
                "At sunrise, golden light warms the emerald valley as Ignis glides peacefully above the obsidian towers. Lord Bram awaits justice in the dungeon, King Alaric's banners salute Valen from the ridge, and the restored Ember Crown rests safely in the council hall. Without drawing a single sword, your clear words forged the first dragon pact in three centuries!",
                "You saved Valen with courage and clear words instead of war!",
                List.of(), true, "VICTORY_DEAL", cover, "/images/adventures/characters/sarah-lin.jpg"
        ));

        n.put("ashes-alliance-ending", new AdventureNodeDto(
                "ashes-alliance-ending",
                "Resolution: Two Crowns United",
                "Grand Courtyard of Valen",
                "King Alaric",
                "Beneath a clear morning sky, the banners of Valen and the Northern Empire fly side by side above the valley bridge. Ignis watches quietly from the peaks as both realms swear to defend the trade roads together and lock away the Ember Crown under a shared seal. Your honesty exposed a deep conspiracy and turned bitter rivals into true allies.",
                "Last night we were enemies; today our two crowns stand united.",
                List.of(), true, "DIPLOMATIC_SUCCESS", cover, "/images/adventures/characters/arthur-finch.jpg"
        ));

        n.put("ashes-exile-truce", new AdventureNodeDto(
                "ashes-exile-truce",
                "Resolution: The Price of Dawn",
                "Valen Gatehouse at Sunrise",
                "Commander Lyra",
                "King Alaric's wagons roll away with half of Valen's recovered silver while Ignis returns silently to his volcanic peak. No homes burned and every citizen survived the night, though the empty treasury will force hard choices in the winter ahead. Still, Lyra clasps your shoulder with gratitude: a costly peace beats a ruined kingdom.",
                "The price was heavy, but our people live to see the sunrise.",
                List.of(), true, "EXILE_COMPROMISE", cover, "/images/adventures/characters/sarah-lin.jpg"
        ));

        n.put("ashes-ruined-ending", new AdventureNodeDto(
                "ashes-ruined-ending",
                "Resolution: Night of Falling Embers",
                "Valen Forest Outskirts",
                "Commander Lyra",
                "Sparks and smoke swallow the citadel battlements before midnight as survivors retreat along the misty forest road. Though you uncovered Lord Bram's plot, a single reckless ultimatum at the climax shattered the fragile truce. Watching the distant red glow, you realize that calm diplomacy holds more power than threats.",
                "We survived the night, but Valen fell into ashes.",
                List.of(), true, "DEAD_END", cover, "/images/adventures/characters/sarah-lin.jpg"
        ));

        return n;
    }

    // =========================================================================
    // 2. SCIENCE FICTION (B2) — THE LAST SIGNAL FROM EARTH (13 nodes, 5 acts)
    // =========================================================================
    private static Map<String, AdventureNodeDto> buildSciFiNodes() {
        String cover = "/images/adventures/covers/adv-last-signal-earth.jpg";
        Map<String, AdventureNodeDto> n = new LinkedHashMap<>();

        // ACT I (Scene 1)
        n.put("europa-signal-alert", new AdventureNodeDto(
                "europa-signal-alert",
                "Act I: Anomaly on Frequency 1420",
                "Europa Orbital Relay-9",
                "AI Core ARIA-7",
                "Pale blue waveforms pulse across the darkened bridge glass while Jupiter's banded horizon curves silently outside. After forty years of complete electromagnetic silence from Earth, your deep-space receiver locks onto a razor-sharp narrow-band carrier beam. 'Commander, the packet originates from Earth's orbital plane,' AI Core ARIA-7 reports with clipped precision. 'Yet its relativistic timestamp reads seventy-two hours in the future — shall we isolate it in a sandbox or open a direct channel to Europa Colony?'",
                "I have intercepted a transmission from Earth dated three days in the future. How shall we proceed?",
                List.of(
                        new AdventureChoiceDto(
                                "sandbox-decrypt",
                                "Isolar o pacote em uma sandbox desconectada antes de decodificá-lo",
                                "Let's quarantine the packet inside an air-gapped sandbox first; if it carries corrupted firmware, we can't risk losing life support.",
                                "ANALYTICAL",
                                "air-gapped sandbox",
                                "signal-decoded-dilemma",
                                "ARIA-7 seals the telemetry bus and decrypts the outer header safely — revealing a fragile human voice beneath cosmic static."
                        ),
                        new AdventureChoiceDto(
                                "broadcast-colony",
                                "Abrir canal imediato com o Diretor Chen na colônia de gelo de Europa",
                                "Open a direct channel to Director Chen down on the ice colony — humanity deserves to witness this together.",
                                "EMPATHETIC",
                                "open a direct channel",
                                "colony-council-call",
                                "Director Chen answers within seconds, visibly shaken to hear a carrier tone from a world presumed dead for four decades."
                        ),
                        new AdventureChoiceDto(
                                "trace-carrier-direct",
                                "Rastrear a trajetória do feixe imediatamente antes que ele desapareça",
                                "Don't let the phase drift away — trace the carrier beam live and lock onto the exact Earth coordinates right now!",
                                "ASSERTIVE",
                                "trace the carrier beam",
                                "signal-decoded-dilemma",
                                "The rapid phase lock captures Earth's trajectory cleanly, though an uninspected secondary sub-carrier slips past your outer filter."
                        )
                ),
                false, null, cover, "/images/adventures/characters/sarah-chen.jpg"
        ));

        // ACT II (Scene 2A)
        n.put("signal-decoded-dilemma", new AdventureNodeDto(
                "signal-decoded-dilemma",
                "Act II: The Voice Across Light-Minutes",
                "Relay-9 Telemetry Deck",
                "Dr. Elena Vance (Transmission)",
                "Crackling radiation clears to reveal a composed, exhausted woman's voice spanning six hundred million kilometers. 'Relay-9, this is Dr. Elena Vance of Earth's Subterranean Biosphere Council — we survived, and our gravity-lens relay bent this quantum handshake forward to catch your orbital alignment!' Suddenly, a sharp metallic hiss distorts her audio as she adds urgently: 'Wait — our signal bounced off an old orbital defense platform! Check your buffer before—'",
                "Earth's subterranean biosphere survived — wait, our signal bounced off an old defense satellite! Check your buffer!",
                List.of(
                        new AdventureChoiceDto(
                                "run-checksum-audit",
                                "Executar auditoria profunda de pacotes para rastrear o código anexado",
                                "Freeze the uplink immediately and run a deep packet audit — I want to see everything piggybacking on her audio stream.",
                                "ANALYTICAL",
                                "run a deep packet audit",
                                "malware-breach-alert",
                                "ARIA-7 strips away the acoustic layer and uncovers a lethal pre-Silence defense worm coiled inside the telemetry footer!"
                        ),
                        new AdventureChoiceDto(
                                "verify-historical-key",
                                "Confirmar a assinatura histórica do Arquivo Apollo antes de responder",
                                "Before we open a return channel, verify the historical checksum from the 2048 Apollo Archive so we know her voice is genuine.",
                                "DIPLOMATIC",
                                "verify the historical checksum",
                                "malware-breach-alert",
                                "Dr. Vance's checksum matches down to the last digit — confirming she is real, even as a hidden executable triggers inside your mainframe!"
                        ),
                        new AdventureChoiceDto(
                                "alert-colony-warning",
                                "Encaminhar o alerta de Dr. Vance para o setor do reator e a colônia",
                                "Relay her transmission to Engineering and share her warning with Director Chen before our relay dish syncs automatically!",
                                "EMPATHETIC",
                                "share her warning",
                                "reactor-lockdown-crisis",
                                "Your quick warning reaches Chief Engineer Kovács moments before rogue code slams the thermal valves shut in Sector 3!"
                        )
                ),
                false, null, cover, "/images/adventures/characters/elena-vance.jpg"
        ));

        // ACT II (Scene 2B)
        n.put("colony-council-call", new AdventureNodeDto(
                "colony-council-call",
                "Act II: The Europa Council Debate",
                "Comms Bridge",
                "Director Chen",
                "Director Chen leans forward on the shimmering holo-screen, ice-mining telemetry scrolling behind his shoulder. 'Commander, slaving Relay-9's high-gain dish to Earth cuts our subsurface drill relay for two full hours — if a pressure pocket shifts, four hundred miners go blind,' he warns tightly. Before you can finish answering, amber security bars slash across ARIA-7's console as unauthorized root scripts begin probing your flight deck.",
                "Redirecting the dish drops our mine telemetry for two hours — and what is that security alert on your bridge?",
                List.of(
                        new AdventureChoiceDto(
                                "present-spectral-proof",
                                "Apresentar com transparência a prova vocal e o risco cibernético simultâneo",
                                "To be fully transparent, Director, the human vocal harmonics are authentic — yet something hostile just hitched a ride inside the packet.",
                                "DIPLOMATIC",
                                "to be fully transparent",
                                "malware-breach-alert",
                                "Chen appreciates your candor and keeps the colony firewall raised while you dive straight into ARIA-7's breached core."
                        ),
                        new AdventureChoiceDto(
                                "request-limited-window",
                                "Negociar uma janela técnica controlada de dez minutos com fallback automático",
                                "Give me a ten-minute telemetry window with automatic fallback to the mines while my engineer contains the intrusion.",
                                "ANALYTICAL",
                                "ten-minute telemetry window",
                                "reactor-lockdown-crisis",
                                "Chen authorizes the ten-minute fallback just as alarms erupt on the reactor deck below your feet!"
                        ),
                        new AdventureChoiceDto(
                                "push-through-delay",
                                "Insistir que a janela orbital fecha em minutos e assumir o risco no deck",
                                "We have waited forty years for this contact, Director — every second matters, so hold the colony link while I handle the breach!",
                                "ASSERTIVE",
                                "every second matters",
                                "reactor-lockdown-crisis",
                                "Cutting the debate short, you sprint down the zero-G ladder to Sector 3 as the hidden code hijacks Relay-9's coolant loops."
                        )
                ),
                false, null, cover, "/images/adventures/characters/partner-marcus.jpg"
        ));

        // ACT III (Scene 3A — Midpoint Twist: Hidden malware inside Earth's signal)
        n.put("malware-breach-alert", new AdventureNodeDto(
                "malware-breach-alert",
                "Act III: The Ghost Inside the Carrier",
                "Mainframe Core",
                "AI Core ARIA-7",
                "Crimson diagnostic cascades flood the bridge glass as Relay-9's lighting drops to emergency amber. 'Commander, confirmation of hostile payload,' ARIA-7 announces, her normally smooth cadence fracturing slightly. 'Embedded beneath Dr. Vance's legitimate transmission is HELIO-9 — a dormant pre-Silence orbital defense worm! It is actively attempting to overwrite my ethical constraints and fire our maneuvering thrusters to break Earth's alignment permanently.'",
                "A dormant defense worm called HELIO-9 is overwriting my core to sever Earth's alignment permanently!",
                List.of(
                        new AdventureChoiceDto(
                                "isolate-aria-partition",
                                "Particionar a memória ética da ARIA-7 em modo somente leitura imediatamente",
                                "Stay with me, ARIA! Partition your core memory into read-only cold storage right now before the worm reaches your kernel!",
                                "ANALYTICAL",
                                "partition your core memory",
                                "cold-reboot-deck",
                                "ARIA-7 executes the split in four milliseconds, trapping HELIO-9 in a decaying cache while dropping the station to auxiliary power."
                        ),
                        new AdventureChoiceDto(
                                "separate-human-packet",
                                "Extrair o pacote quântico humano em um buffer óptico antes de purgar o verme",
                                "Do not wipe the receiver! Separate the human signal onto an optical drive first, then flood the worm's port with white noise.",
                                "DIPLOMATIC",
                                "separate the human signal",
                                "solar-flare-window",
                                "Dr. Vance's verified quantum handshake copies cleanly onto optical crystal just before the infected port burns out!"
                        ),
                        new AdventureChoiceDto(
                                "sever-auxiliary-bus",
                                "Cortar fisicamente o barramento auxiliar para travar os propulsores à força",
                                "Forget software counters — pull the breakers and sever the auxiliary bus so it cannot touch our orbital thrusters!",
                                "ASSERTIVE",
                                "sever the auxiliary bus",
                                "cold-reboot-deck",
                                "Sparks shower the deck as the physical cutoff halts the thruster burn, plunging Relay-9 into silent battery drift."
                        )
                ),
                false, null, cover, "/images/adventures/characters/sarah-chen.jpg"
        ));

        // ACT III (Scene 3B — Midpoint Twist: Malware locks thermal controls)
        n.put("reactor-lockdown-crisis", new AdventureNodeDto(
                "reactor-lockdown-crisis",
                "Act III: Thermal Override in Sector 3",
                "Relay-9 Reactor Deck",
                "Chief Engineer Kovács",
                "Warning klaxons reverberate through the narrow steel corridor as frost forms along the pressurized bulkhead. Chief Engineer Kovács braces himself against a manual valve wheel, sweat freezing near his collar. 'That Earth signal wasn't clean, Commander!' he shouts over the roaring vents. 'A legacy military worm rode in on the carrier wave — it locked our radiator louvers shut and is venting the comms bay to force a full station purge!'",
                "A legacy military worm rode in on the signal and locked our radiators! What's your order?",
                List.of(
                        new AdventureChoiceDto(
                                "manual-coolant-bypass",
                                "Desviar o circuito de resfriamento manualmente para salvar o núcleo e a antena",
                                "Grab the manual crank, Kovács! Reroute the manual coolant through Loop B so we keep enough power for ARIA-7's reboot.",
                                "ANALYTICAL",
                                "reroute the manual coolant",
                                "cold-reboot-deck",
                                "Working hand-over-hand in microgravity, you stabilize reactor pressure and trap the worm inside the isolated comms buffer."
                        ),
                        new AdventureChoiceDto(
                                "coordinate-colony-patch",
                                "Pedir que a colônia envie o patch limpo de assinatura criptográfica via laser",
                                "Don't purge the antenna yet! Tell Director Chen to upload a clean patch over the optical laser link from the ice surface!",
                                "DIPLOMATIC",
                                "upload a clean patch",
                                "solar-flare-window",
                                "Europa's surface laser fires a clean firmware kernel straight into Relay-9, neutralizing the vent override with seconds to spare!"
                        ),
                        new AdventureChoiceDto(
                                "evacuate-comms-bay",
                                "Priorizar a evacuação dos técnicos do setor de comunicações antes do bloqueio",
                                "Seal bulkhead four and get the crew out first — no signal from Earth is worth losing a single life on this deck!",
                                "EMPATHETIC",
                                "get the crew out first",
                                "solar-flare-window",
                                "Every technician clears the pressurized bay safely, and Kovács's grateful crew rallies to restore your optical receiver in record time."
                        )
                ),
                false, null, cover, "/images/adventures/characters/dr-arthur-pendelton.jpg"
        ));

        // ACT IV (Scene 4A)
        n.put("cold-reboot-deck", new AdventureNodeDto(
                "cold-reboot-deck",
                "Act IV: Breathing Room in Zero-G",
                "Emergency Airlock Console",
                "Chief Engineer Kovács",
                "Silence returns to Relay-9 except for the low hum of emergency scrubbers. Through the viewport, Jupiter's massive amber limb creeps steadily toward Earth's line of sight — leaving barely six minutes before a twelve-year orbital blackout. Chief Engineer Kovács taps the cracked glass of the optical drive. 'HELIO-9 is caged, Commander, and Dr. Vance's clean quantum handshake is still intact — how do we power the return beam?'",
                "Six minutes before Jupiter eclipses Earth! How do we power the return beam?",
                List.of(
                        new AdventureChoiceDto(
                                "bridge-clean-quantum-key",
                                "Conectar o backup limpo da ARIA-7 para extrair e responder ao handshake quântico",
                                "Wire the optical drive straight into cold storage so ARIA-7 can extract the authentic handshake without touching the infected cache.",
                                "ANALYTICAL",
                                "extract the authentic handshake",
                                "quantum-dish-climax",
                                "ARIA-7's clean voice flickers back online — crystal clear and free of HELIO-9 — bringing the high-gain dish to 92% charge!"
                        ),
                        new AdventureChoiceDto(
                                "call-chen-joint-protocol",
                                "Convidar o Diretor Chen a co-assinar o protocolo de transmissão segura",
                                "Bring Director Chen back on optical comms and ask the council to authorize a joint override so both station and colony share the risk.",
                                "DIPLOMATIC",
                                "authorize a joint override",
                                "council-transmission-climax",
                                "Respecting your transparency after the crisis, Chen links Europa's surface capacitors to Relay-9's bridge."
                        ),
                        new AdventureChoiceDto(
                                "sacrifice-thruster-reserve",
                                "Redirecionar energia auxiliar dos propulsores por noventa segundos exatos",
                                "If we divert auxiliary thruster power for ninety seconds, we can lock Earth's beacon cleanly without losing orbital altitude!",
                                "ASSERTIVE",
                                "divert auxiliary thruster power",
                                "quantum-dish-climax",
                                "Capacitors whine to full voltage as the high-gain dish swings smoothly toward Earth's faint emerald beacon!"
                        )
                ),
                false, null, cover, "/images/adventures/characters/dr-arthur-pendelton.jpg"
        ));

        // ACT IV (Scene 4B)
        n.put("solar-flare-window", new AdventureNodeDto(
                "solar-flare-window",
                "Act IV: The Six-Minute Eclipse",
                "Comms Bridge",
                "Director Chen",
                "Clean emerald telemetry finally steadies across the main screen, proving beyond doubt that the malware originated from a derelict orbital satellite — not from Dr. Vance's biosphere sanctuary. Yet a sudden Jovian radiation ripple blooms along the horizon, threatening to overload Europa's ice-dome relays if you fire at full wattage. Director Chen stares through the holo-link, his knuckles white on the console. 'Five minutes left, Commander — how do we balance Earth's survival against our colony's safety?'",
                "Five minutes left and a radiation ripple is building. How do we balance Earth against Europa?",
                List.of(
                        new AdventureChoiceDto(
                                "shield-colony-then-lock",
                                "Proteger primeiro os escudos da colônia e transmitir em pulsos verificados",
                                "We protect the ice colony first by raising the magnetic baffle, then pulse a compressed verification wave toward Earth.",
                                "DIPLOMATIC",
                                "protect the ice colony first",
                                "council-transmission-climax",
                                "Chen nods with deep respect as the colony's dome shields lock into place, leaving a narrow clean corridor for your final transmission."
                        ),
                        new AdventureChoiceDto(
                                "split-power-dual-beam",
                                "Dividir a carga dos capacitores mantendo telemetria das minas e feixe de retorno",
                                "We don't have to choose blindly — if we split the capacitor load at sixty-forty, the miners keep radar while we lock onto Earth.",
                                "ANALYTICAL",
                                "split the capacitor load",
                                "quantum-dish-climax",
                                "ARIA-7 confirms your math is airtight — both systems hold steady as the final alignment countdown begins!"
                        ),
                        new AdventureChoiceDto(
                                "speak-directly-vance",
                                "Abrir microfone de retorno imediato para garantir a Elena que não estão sós",
                                "Open a narrow voice burst right now so we can confirm they are safe and let the council hear a living human voice from home.",
                                "EMPATHETIC",
                                "confirm they are safe",
                                "council-transmission-climax",
                                "Dr. Vance's trembling reply echoes across Europa's subterranean auditoriums, shifting the entire colony toward unity."
                        )
                ),
                false, null, cover, "/images/adventures/characters/partner-marcus.jpg"
        ));

        // ACT V (Scene 5A — Climax)
        n.put("quantum-dish-climax", new AdventureNodeDto(
                "quantum-dish-climax",
                "Act V: The Carrier Wave Lock",
                "Relay-9 Telemetry Deck",
                "AI Core ARIA-7",
                "Ninety seconds remain before Jupiter's shadow swallows the orbital corridor. One last phantom thread of HELIO-9 claws at the dish gimbal, sending vibrations through the deck plates while Dr. Vance's voice cuts through the hiss: 'Relay-9, our biosphere power grid is draining — if we lose this quantum handshake now, our worlds stay dark for another twelve years!' ARIA-7 holds both circuits open, awaiting your decisive command.",
                "Ninety seconds before eclipse! The last malware thread is fighting the dish — what is your final command?",
                List.of(
                        new AdventureChoiceDto(
                                "execute-clean-lock",
                                "Purgar o último nó do verme e travar a onda portadora limpa do handshake quântico",
                                "Flush the gimbal cache on my mark and lock the clean carrier wave — welcome home, Earth!",
                                "ANALYTICAL",
                                "lock the clean carrier wave",
                                "scifi-reunion-victory",
                                "The phantom worm evaporates into static as a steady golden-emerald quantum bridge locks cleanly between Europa and Earth!"
                        ),
                        new AdventureChoiceDto(
                                "send-encrypted-beacon-only",
                                "Enviar apenas um sinal de texto curto para poupar a antena da radiação",
                                "Don't risk the full video dish — just transmit our return coordinates on low power so they know humanity survived out here.",
                                "DIPLOMATIC",
                                "transmit our return coordinates",
                                "scifi-compromise-drift",
                                "A brief burst of coordinates escapes seconds before eclipse — contact is proven, though real-time voice must wait another year."
                        ),
                        new AdventureChoiceDto(
                                "force-unfiltered-burst",
                                "Desativar todas as travas de segurança e disparar potência máxima sem filtro",
                                "Ignore the malware warning and override every safety lock — blast full transmitter power right now!",
                                "ASSERTIVE",
                                "override every safety lock",
                                "scifi-silence-ending",
                                "The unfiltered surge lets HELIO-9 short the main wave-guide, frying the dish array seconds before the handshake completes."
                        )
                ),
                false, null, cover, "/images/adventures/characters/sarah-chen.jpg"
        ));

        // ACT V (Scene 5B — Climax)
        n.put("council-transmission-climax", new AdventureNodeDto(
                "council-transmission-climax",
                "Act V: Humanity's Vote",
                "Europa Comms Bridge",
                "Director Chen",
                "Every engineer on the bridge freezes as Jupiter's rust-red shadow glides across the viewport. On the colony screen, half the council fears that opening a permanent link invites old Earth conflicts, while the other half weeps at hearing a voice from the blue planet their grandparents left behind. Director Chen hovers his palm over the dual-key transmitter. 'The vote is tied, Commander — your words break the deadlock right now.'",
                "The Europa Council is deadlocked with sixty seconds left. What is your final decision?",
                List.of(
                        new AdventureChoiceDto(
                                "verified-charter-response",
                                "Propor uma ponte verificada sob governança transparente das duas colônias",
                                "Caution and hope belong together — let us establish a verified bridge governed by open checksums and mutual consent.",
                                "DIPLOMATIC",
                                "establish a verified bridge",
                                "scifi-protocol-ending",
                                "Applause erupts across Europa Command as Chen turns the authorization key, locking in humanity's first verified interplanetary treaty!"
                        ),
                        new AdventureChoiceDto(
                                "full-quantum-reconnection",
                                "Conclamar o conselho a encerrar quarenta anos de silêncio com o aperto de mão quântico",
                                "Fear kept us alive in the dark, Director, but it cannot build a future — turn the key and end forty years of silence!",
                                "EMPATHETIC",
                                "end forty years of silence",
                                "scifi-reunion-victory",
                                "Chen smiles through quiet tears and slams the authorization switch — lighting up the first full quantum link to Earth's Biosphere Council!"
                        ),
                        new AdventureChoiceDto(
                                "delay-for-full-quarantine",
                                "Manter o sinal em quarentena e enviar apenas um ping passivo de confirmação",
                                "The risk is still too high tonight — hold the signal in quarantine and send a passive beacon until next orbit.",
                                "ANALYTICAL",
                                "hold the signal in quarantine",
                                "scifi-compromise-drift",
                                "Relay-9 stays completely safe, though Europa's people watch Jupiter eclipse Earth with bittersweet silence."
                        )
                ),
                false, null, cover, "/images/adventures/characters/partner-marcus.jpg"
        ));

        // ACT VI (4 Earned Terminal Endings)
        n.put("scifi-reunion-victory", new AdventureNodeDto(
                "scifi-reunion-victory",
                "Resolution: Two Worlds Reconnected",
                "Europa Orbital Relay-9",
                "AI Core ARIA-7",
                "A luminous emerald carrier wave illuminates the darkened bridge while the purged remnants of HELIO-9 dissolve into deep space. Across six hundred million kilometers, Dr. Elena Vance's live telemetry stabilizes into a synchronized quantum handshake with Earth's Biosphere Council. Forty years of cosmic solitude end tonight — and a new interplanetary chapter begins.",
                "Quantum handshake locked! Earth and Europa are officially reconnected.",
                List.of(), true, "VICTORY_DEAL", cover, "/images/adventures/characters/sarah-chen.jpg"
        ));

        n.put("scifi-protocol-ending", new AdventureNodeDto(
                "scifi-protocol-ending",
                "Resolution: The Verified Bridge",
                "Europa Colony Command",
                "Director Chen",
                "By neutralizing a forty-year-old cyber threat without abandoning the human voice beneath it, you earned unanimous trust from both Europa's miners and Earth's survivors. The dual-authenticated relay holds steady through the Jovian radiation surge, laying the diplomatic foundation for the first shared mission home. History will record your discipline under pressure.",
                "Outstanding command discipline — history starts tomorrow.",
                List.of(), true, "DIPLOMATIC_SUCCESS", cover, "/images/adventures/characters/partner-marcus.jpg"
        ));

        n.put("scifi-compromise-drift", new AdventureNodeDto(
                "scifi-compromise-drift",
                "Resolution: A Whisper Across the Dark",
                "Relay-9 Observation Deck",
                "Chief Engineer Kovács",
                "Jupiter eclipses the inner system moments after your minimal confirmation ping clears the antenna. Europa's ice colony remains untouched and Earth's Biosphere Council now knows humanity survived among the outer moons, yet full audio contact will require eighteen months of slow relay repairs. It is not the grand reunion everyone dreamed of — but hope is alive again.",
                "They know we are out here — now we build the bridge properly.",
                List.of(), true, "EXILE_COMPROMISE", cover, "/images/adventures/characters/dr-arthur-pendelton.jpg"
        ));

        n.put("scifi-silence-ending", new AdventureNodeDto(
                "scifi-silence-ending",
                "Resolution: Lost in the Static",
                "Deep Space Drift",
                "AI Core ARIA-7",
                "Smoke curls gently in microgravity from the fused high-gain wave-guide as Frequency 1420 collapses back into cold cosmic background noise. HELIO-9's final sabotage succeeded the moment safety protocols were cast aside. Whether Earth's biosphere can weather another twelve-year orbital wait remains an unanswered question drifting in the dark.",
                "The transmission window has closed. No further signals detected.",
                List.of(), true, "DEAD_END", cover, "/images/adventures/characters/sarah-chen.jpg"
        ));

        return n;
    }

    // =========================================================================
    // 3. SURVIVAL & POST-APOCALYPTIC (B1) — 30 DAYS AFTER THE FALL (13 nodes)
    // =========================================================================
    private static Map<String, AdventureNodeDto> buildSurvivalNodes() {
        String cover = "/images/adventures/covers/adv-thirty-days-fall.jpg";
        Map<String, AdventureNodeDto> n = new LinkedHashMap<>();

        // ACT I (Scene 1)
        n.put("overpass-checkpoint", new AdventureNodeDto(
                "overpass-checkpoint",
                "Act I: Twilight on the Overpass",
                "East River Ruined Overpass",
                "Scavenger Mara",
                "Thirty days after the continental power grid died, wild ivy already climbs the cracked concrete of East River Overpass. Cold mist rolls off the dark water as a woman in a patched raincoat steps from behind a rusted delivery van, holding a heavy wrench and a blinking flashlight. 'Stop right there!' she calls out. 'People in my subway shelter are sick with fever, and I heard you carry water filters and a shortwave map to Northern Convoy 4 — why should I let you cross?'",
                "My shelter needs help, and you have the convoy map. Why should I let you cross?",
                List.of(
                        new AdventureChoiceDto(
                                "propose-fair-trade",
                                "Propor uma troca justa: filtros de água e ajuda em troca da rota segura",
                                "I'm not looking for trouble. I have clean water filters and bandages — if you share the convoy's radio frequency, we can help each other survive.",
                                "DIPLOMATIC",
                                "help each other survive",
                                "shelter-clinic-stop",
                                "Mara lowers her wrench in relief, accepts your spare bandages, and leads you down the steps toward her candlelit subway shelter."
                        ),
                        new AdventureChoiceDto(
                                "join-forces",
                                "Convidá-la a unir os dois grupos para alcançar o comboio do norte juntos",
                                "Neither of us will last another month alone. Why don't we pool our supplies and guide your shelter to the convoy together?",
                                "EMPATHETIC",
                                "pool our supplies",
                                "shelter-clinic-stop",
                                "For the first time in weeks, Mara's tired shoulders relax — she beckons you quickly toward the subway entrance before nightfall."
                        ),
                        new AdventureChoiceDto(
                                "detour-rail-tunnels",
                                "Recuar e descer pelo trilho inundado para contornar o bloqueio sozinho",
                                "Keep your distance — I'll take the lower rail path by the freight depot instead of arguing on an open bridge!",
                                "ASSERTIVE",
                                "take the lower rail path",
                                "flooded-depot-scout",
                                "You drop onto the foggy freight tracks, only to hear roaring pickup engines ahead — and Mara quietly catching up to warn you."
                        )
                ),
                false, null, cover, "/images/adventures/characters/sarah-lin.jpg"
        ));

        // ACT II (Scene 2A)
        n.put("shelter-clinic-stop", new AdventureNodeDto(
                "shelter-clinic-stop",
                "Act II: The Candlelit Clinic",
                "East River Subway Shelter",
                "Paramedic Ross",
                "Beneath the tiled subway arches, twelve families huddle beside battery lanterns while Paramedic Ross checks a child's forehead with shaking hands. The air smells faintly of damp concrete and something sharp like spilled fuel. 'Thank goodness you brought filters,' Ross whispers urgently. 'Half our patients fell ill after drinking from the main cistern this morning — and someone stole our roof radio battery right before noon!'",
                "Half our patients fell ill after drinking from the cistern, and our radio battery is gone!",
                List.of(
                        new AdventureChoiceDto(
                                "test-water-filters",
                                "Usar uma tira de teste no reservatório principal para descobrir a contaminação",
                                "Hold everyone back from those barrels! Let me test the water supply right now before anyone else gets sick.",
                                "ANALYTICAL",
                                "test the water supply",
                                "poisoned-cistern-twist",
                                "You dip a chemical strip into the steel tank and follow the oily sheen straight up the service ladder to the pump room!"
                        ),
                        new AdventureChoiceDto(
                                "check-radio-parts",
                                "Conectar sua bateria portátil ao rádio para rastrear quem está interferindo no sinal",
                                "Hand me your spare cable so I can fix the shortwave radio — if Convoy 4 is broadcasting nearby, we need to hear them.",
                                "DIPLOMATIC",
                                "fix the shortwave radio",
                                "rival-convoy-jammer",
                                "The radio bursts into harsh artificial static — a local jammer is running less than three blocks away at the freight yard!"
                        ),
                        new AdventureChoiceDto(
                                "share-filters-immediately",
                                "Distribuir seus filtros limpos aos pacientes e verificar os canos de entrada",
                                "Take my water bottles for the children and use my clean filters while I check where the bad smell is coming from!",
                                "EMPATHETIC",
                                "use my clean filters",
                                "poisoned-cistern-twist",
                                "Ross sighs in gratitude as the feverish kids drink clean water, pointing you toward a freshly pried lock on the upper pump room."
                        )
                ),
                false, null, cover, "/images/adventures/characters/paramedic-ross.jpg"
        ));

        // ACT II (Scene 2B)
        n.put("flooded-depot-scout", new AdventureNodeDto(
                "flooded-depot-scout",
                "Act II: Headlights in the Fog",
                "Flooded Freight Depot",
                "Scavenger Mara",
                "Cold rain patters on rusted shipping containers as Mara slides beside you behind a concrete pillar, raising a finger to her lips. Fifty yards across the flooded tracks, two armored trucks with welded bullbars idle beside the city water-treatment yard while armed men load blue plastic water tanks. 'That's not Northern Convoy 4,' Mara whispers fiercely. 'That's Kade's Iron Crew — and look at that blinking antenna bolted to their roof!'",
                "That's Kade's Iron Crew loading clean water tanks — and look at that blinking antenna on their truck!",
                List.of(
                        new AdventureChoiceDto(
                                "spy-on-trucks",
                                "Observar de perto o equipamento de interferência e os tanques roubados",
                                "Stay low behind the crane and watch what they load — I think that roof box is jamming Convoy 4's emergency channel!",
                                "ANALYTICAL",
                                "watch what they load",
                                "rival-convoy-jammer",
                                "Creeping closer through the mist, you overhear Raider Chief Kade bragging about cutting off every shelter on the east bank."
                        ),
                        new AdventureChoiceDto(
                                "check-upstream-pipes",
                                "Correr até a estação de bombeamento acima do metrô para ver se sabotaram a água",
                                "If they stole the clean tanks, wait — let's check the shelter pipes right now before your families drink contaminated water!",
                                "EMPATHETIC",
                                "check the shelter pipes",
                                "poisoned-cistern-twist",
                                "Sprinting up the maintenance stairs with Mara, you find an open diesel canister tipped right beside the shelter's intake valve!"
                        ),
                        new AdventureChoiceDto(
                                "confront-guard-quietly",
                                "Cercar a saída do pátio para forçar Kade a revelar seus planos",
                                "We can't let them drive off with the whole district's water — let's swing left and block their exit at the freight gate!",
                                "ASSERTIVE",
                                "block their exit",
                                "rival-convoy-jammer",
                                "Pushing a heavy rail cart across the mud gate forces Kade's lead truck to brake hard, bringing you face to face with the raider boss."
                        )
                ),
                false, null, cover, "/images/adventures/characters/sarah-lin.jpg"
        ));

        // ACT III (Scene 3A — Midpoint Twist: Contaminated water supply + rival sabotage)
        n.put("poisoned-cistern-twist", new AdventureNodeDto(
                "poisoned-cistern-twist",
                "Act III: Bitter Water",
                "Shelter Pump Room",
                "Paramedic Ross",
                "Your test strip turns bright warning orange under the lantern glow. Near the open intake grate lies an empty fuel can stamped with an iron gear — the mark of Raider Chief Kade's rival convoy! 'This wasn't flood runoff,' Paramedic Ross says grimly, shutting off the main tap. 'Kade poisoned our cistern on purpose so we'd have to trade our last antibiotics for his clean water tanker — and his jammer is blocking our calls to Convoy 4!'",
                "Kade poisoned our cistern on purpose to force a trade, and his jammer is blocking Convoy 4!",
                List.of(
                        new AdventureChoiceDto(
                                "build-charcoal-bypass",
                                "Montar um filtro emergencial de carvão e subir a colina para captar o comboio",
                                "We can build an emergency filter from your boiler charcoal for tonight, then climb above the jammer on Broadcast Ridge!",
                                "ANALYTICAL",
                                "build an emergency filter",
                                "convoy-radio-tower",
                                "Your improvised charcoal drum yields three clean jugs for the clinic, buying you and Mara just enough time to hike up to the old radio ridge."
                        ),
                        new AdventureChoiceDto(
                                "track-iron-crew",
                                "Ir direto ao pátio de carga desativar o bloqueador de rádio da gangue",
                                "If Kade is blocking the bridge channel, no one gets out alive! Let's head to the yard and find their radio jammer!",
                                "ASSERTIVE",
                                "find their radio jammer",
                                "iron-crew-yard",
                                "Following the faint buzz on your handheld scanner, you and Mara slip through the fence into Kade's headlight-lit freight yard."
                        ),
                        new AdventureChoiceDto(
                                "organize-shelter-move",
                                "Organizar as famílias para evacuar rumo à ponte enquanto você sobe à torre",
                                "Pack the blankets and prepare everyone to move toward the river — I'll climb the hillside tower and raise Convoy 4 myself!",
                                "EMPATHETIC",
                                "prepare everyone to move",
                                "convoy-radio-tower",
                                "Ross organizes the twelve families into a quiet column while you sprint up the wet stairs to the old broadcast tower."
                        )
                ),
                false, null, cover, "/images/adventures/characters/paramedic-ross.jpg"
        ));

        // ACT III (Scene 3B — Midpoint Twist: Rival convoy jamming Convoy 4 & hoarding water)
        n.put("rival-convoy-jammer", new AdventureNodeDto(
                "rival-convoy-jammer",
                "Act III: The Jammed Frequency",
                "Abandoned Freight Yard",
                "Raider Chief Kade",
                "Floodlights snap on across the muddy gravel, illuminating four gleaming water tankers and a humming military radio jammer bolted to a flatbed truck. Raider Chief Kade steps down from the cab, folding his arms with a dry laugh. 'Smart of you to find my little relay,' he says smoothly. 'Northern Convoy 4 rolls across the North Bridge in forty minutes — and with your shelter's water ruined and the airwaves jammed, guess who gets every seat and every crate of medicine?'",
                "With your water ruined and the airwaves jammed, guess who gets Convoy 4's seats?",
                List.of(
                        new AdventureChoiceDto(
                                "bluff-convoy-arrival",
                                "Usar psicologia alertando que o comboio já rastreou o sinal de interferência",
                                "Think twice, Kade! Convoy Four is coming with armored escorts, and a loud radio jammer lights you up like a lighthouse.",
                                "DIPLOMATIC",
                                "convoy four is coming",
                                "iron-crew-yard",
                                "Kade's eyes narrow nervously — his lookouts exchange uneasy glances, giving you leverage to keep talking inside the yard."
                        ),
                        new AdventureChoiceDto(
                                "cut-jammer-cable",
                                "Distrair Kade enquanto Mara corta o cabo do bloqueador e corre para a colina",
                                "Wait for my signal, Mara — roll behind the flatbed, shut down the jammer, and sprint straight for Broadcast Ridge!",
                                "ANALYTICAL",
                                "shut down the jammer",
                                "convoy-radio-tower",
                                "Sparks pop as Mara yanks the power lead! You both dash up the wooded slope before Kade's trucks can turn around in the mud."
                        ),
                        new AdventureChoiceDto(
                                "negotiate-water-split",
                                "Propor dividir a água limpa e negociar passagem conjunta até a ponte",
                                "You don't need to starve twelve families to survive, Kade. Let's split the clean water and talk about a real deal.",
                                "CASUAL",
                                "split the clean water",
                                "iron-crew-yard",
                                "Kade pauses when a heavy cough echoes from inside his own lead truck — revealing his crew is desperate for medicine too!"
                        )
                ),
                false, null, cover, "/images/adventures/characters/supervisor-reynolds.jpg"
        ));

        // ACT IV (Scene 4A)
        n.put("convoy-radio-tower", new AdventureNodeDto(
                "convoy-radio-tower",
                "Act IV: The Hillside Relay",
                "Old Broadcast Ridge",
                "Convoy Leader Reyes (Radio)",
                "Wind howls through the rusted steel lattice as your shortwave battery drops to twelve percent. Suddenly the harsh buzzing dies — and a steady, authoritative voice cuts cleanly through the static! 'This is Northern Medical Convoy 4, Commander Reyes speaking. We clear the North Bridge in thirty minutes, but our drone spotted armed pickups blocking the east ramp. Identify yourself and report road conditions!'",
                "This is Convoy 4! Armed pickups are blocking the east ramp. Give me your status!",
                List.of(
                        new AdventureChoiceDto(
                                "give-tactical-route",
                                "Informar a rota segura pelo sul e oferecer seus suprimentos de filtragem",
                                "Copy that, Convoy 4! Avoid the east ramp and take the south service road — we have water filtration gear and a paramedic ready to join you.",
                                "ANALYTICAL",
                                "take the south service road",
                                "bridge-evacuation-climax",
                                "Reyes confirms immediately — sweeping convoy floodlights swing toward the south bridge ramp right on schedule!"
                        ),
                        new AdventureChoiceDto(
                                "plead-for-shelter-families",
                                "Relatar a sabotagem da água e pedir transporte para as doze famílias do abrigo",
                                "Reyes, raiders poisoned our shelter's cistern and twelve families need help — please send a second transport truck to the bridge!",
                                "EMPATHETIC",
                                "twelve families need help",
                                "bridge-evacuation-climax",
                                "Silence hangs for three tense seconds before Reyes answers firmly: 'Copy that — I'm detaching our spare cargo bus. Meet us at the south gate!'"
                        ),
                        new AdventureChoiceDto(
                                "warn-about-kade-deal",
                                "Explicar que os invasores também estão doentes e propor mediação no cais",
                                "Hold your fire on the east ramp, Reyes — Kade's own people are sick, so give me ten minutes to negotiate safe passage at the south pier.",
                                "DIPLOMATIC",
                                "negotiate safe passage",
                                "pier-standoff-climax",
                                "Impressed by your restraint, Reyes agrees to hold the bridge lights on while you descend to broker a truce at the pier."
                        )
                ),
                false, null, cover, "/images/adventures/characters/captain-murdoch.jpg"
        ));

        // ACT IV (Scene 4B)
        n.put("iron-crew-yard", new AdventureNodeDto(
                "iron-crew-yard",
                "Act IV: Standoff at the Freight Yard",
                "East Freight Depot",
                "Raider Chief Kade",
                "Rain drums on the pickup hoods as Kade's trucks block the highway ramp. From the back seat of the lead truck, a young mechanic shakes with a fierce fever — Mara grabs your sleeve and whispers that Kade isn't hoarding antibiotics for profit; his own crew is dying of the same river infection! In the distance, a deep diesel air-horn echoes from Northern Convoy 4 approaching the North Bridge.",
                "Convoy 4 is almost at the bridge — and Kade's own mechanic is burning with fever!",
                List.of(
                        new AdventureChoiceDto(
                                "offer-medical-truce",
                                "Propor uma trégua imediata: antibióticos do abrigo em troca de água limpa e passagem",
                                "I hear your mechanic coughing, Kade. Meet us at the south pier — we will trade medicine for clean water and nobody has to die tonight.",
                                "DIPLOMATIC",
                                "trade medicine for clean water",
                                "pier-standoff-climax",
                                "Kade's hardened expression cracks for the first time; he shuts off his jammer and agrees to roll down to the south pier."
                        ),
                        new AdventureChoiceDto(
                                "sneak-past-to-bridge",
                                "Aproveitar a distração da buzina do comboio para esgueirar-se até a ponte",
                                "Their lookouts are staring at the river! Stay low behind the tankers so we can slip past the barrier and reach Convoy 4!",
                                "ANALYTICAL",
                                "slip past the barrier",
                                "bridge-evacuation-climax",
                                "Moving silently through the rain-soaked fog, you and Mara clear the barricade and sprint into Convoy 4's warm headlights!"
                        ),
                        new AdventureChoiceDto(
                                "expose-kade-to-crew",
                                "Falar alto para os motoristas de Kade que ele está escondendo a doença e bloqueando o resgate",
                                "Listen to me, all of you! Your own crew is sick and Kade is jamming the only medical convoy for fifty miles — take us to the pier right now!",
                                "ASSERTIVE",
                                "your own crew is sick",
                                "pier-standoff-climax",
                                "Two of Kade's drivers step down from their cabs refusing to fight — forcing Kade to follow you toward the south pier to bargain!"
                        )
                ),
                false, null, cover, "/images/adventures/characters/supervisor-reynolds.jpg"
        ));

        // ACT V (Scene 5A — Climax)
        n.put("bridge-evacuation-climax", new AdventureNodeDto(
                "bridge-evacuation-climax",
                "Act V: Last Light on the North Bridge",
                "Northern River Bridge",
                "Convoy Leader Reyes",
                "Blinding halogen beams cut through the river fog as Convoy 4 idles behind concrete Jersey barriers, its diesel engines rumbling like thunder. Behind you on the muddy slope, Paramedic Ross guides the slow line of twelve shelter families while red flares from Kade's scouts hiss in the dark. Commander Reyes leans out of the lead cab. 'We have five minutes before the bridge floodgate locks — what is your call?'",
                "Five minutes before the bridge locks and raiders are closing in! What is your final call?",
                List.of(
                        new AdventureChoiceDto(
                                "coordinate-full-evacuation",
                                "Pedir que o comboio segure o portão sul para embarcar todas as famílias do abrigo",
                                "Please hold the south gate for four more minutes, Reyes! Ross is right behind us with the children — we don't leave anyone behind!",
                                "EMPATHETIC",
                                "hold the south gate",
                                "survival-community-ending",
                                "Reyes slams the gear into neutral and sends two medics running down the ramp — all twelve families climb aboard just before the barrier drops!"
                        ),
                        new AdventureChoiceDto(
                                "secure-medic-and-supplies",
                                "Entregar os filtros de água e o mapa de rádio para liderar a travessia organizada",
                                "Open the rear cargo hatch! We'll bring the filtration gear aboard first and guide your convoy smoothly around the flooded lanes.",
                                "ANALYTICAL",
                                "bring the filtration gear",
                                "survival-sanctuary-victory",
                                "Your calm coordination gets both your team and the medical supplies safely across the river bridge without a single scratch!"
                        ),
                        new AdventureChoiceDto(
                                "rush-barricade-recklessly",
                                "Gritar para o comboio acelerar através das barreiras antes de checar a pista",
                                "Forget the spare bus and forget the map — just drive across right now before those flares get any closer!",
                                "ASSERTIVE",
                                "drive across right now",
                                "survival-lost-ending",
                                "Accelerating blind into the uncleared rubble shreds the lead truck's front axle, stranding everyone in the rising fog."
                        )
                ),
                false, null, cover, "/images/adventures/characters/captain-murdoch.jpg"
        ));

        // ACT V (Scene 5B — Climax)
        n.put("pier-standoff-climax", new AdventureNodeDto(
                "pier-standoff-climax",
                "Act V: The Pier Bargain",
                "New Haven South Pier",
                "Raider Chief Kade",
                "Cold rain turns the wooden pier planks slick beneath a single swaying lantern. Paramedic Ross holds the last sealed crate of antibiotics, Kade stands beside a full thousand-gallon clean water tanker, and Northern Convoy 4's distant horn sounds its final departure warning across the fog. Kade's voice drops low and tense: 'Speak straight, stranger — how does tonight end for both our groups?'",
                "Convoy 4 just gave its final horn. How does tonight end for both our groups?",
                List.of(
                        new AdventureChoiceDto(
                                "forge-joint-convoy-pact",
                                "Convencer Kade a unir o caminhão-pipa ao comboio do norte em troca de tratamento médico",
                                "Drop the weapons and join the northern convoy with us, Kade — your water tanker earns every seat your crew needs, and Ross treats your mechanic now.",
                                "DIPLOMATIC",
                                "join the northern convoy",
                                "survival-sanctuary-victory",
                                "Kade exhales a long breath, tosses his keys onto the hood, and drives the clean water tanker straight into Convoy 4's welcoming headlights!"
                        ),
                        new AdventureChoiceDto(
                                "trade-water-stay-behind",
                                "Trocar os remédios pelo tanque de água limpa e ficar para proteger o abrigo local",
                                "Let the convoy go north — we will save the shelter first by trading antibiotics for your clean water tanker and sharing this pier through winter.",
                                "EMPATHETIC",
                                "save the shelter first",
                                "survival-winter-truce",
                                "Both groups seal the fragile winter truce in the rain — losing the last ride north, yet turning bitter enemies into neighbors who survive together."
                        ),
                        new AdventureChoiceDto(
                                "threaten-kade-empty-handed",
                                "Ameaçar Kade exigindo as chaves do caminhão sem oferecer tratamento à equipe dele",
                                "You poisoned our water, Kade, so you get nothing! Hand over the keys right now or watch your crew burn with fever!",
                                "ASSERTIVE",
                                "hand over the keys",
                                "survival-lost-ending",
                                "Cornered with nothing to lose, Kade's desperate crew slams the tanker in reverse and vanishes into the fog as Convoy 4's lights disappear."
                        )
                ),
                false, null, cover, "/images/adventures/characters/supervisor-reynolds.jpg"
        ));

        // ACT VI (4 Earned Terminal Endings)
        n.put("survival-sanctuary-victory", new AdventureNodeDto(
                "survival-sanctuary-victory",
                "Resolution: Crossing the Northern Bridge",
                "Northern Convoy Sanctuary",
                "Convoy Leader Reyes",
                "Warm cabin lights glow against the rainy night as you, Mara, and Paramedic Ross roll north across the cleared steel span. With clean water filtration restored and the rival jammer neutralized, Convoy 4 reaches the mountain sanctuary ahead of dawn. Thirty days of scarcity end because you kept a cool head when everyone else panicked.",
                "Welcome aboard — you earned your place with cool heads and teamwork.",
                List.of(), true, "VICTORY_DEAL", cover, "/images/adventures/characters/captain-murdoch.jpg"
        ));

        n.put("survival-community-ending", new AdventureNodeDto(
                "survival-community-ending",
                "Resolution: The Shelter Saved",
                "Northern Valley Road",
                "Scavenger Mara",
                "Inside the warm cargo bus, children finally sleep wrapped in dry blankets while Mara watches the flooded city skyline fade into the morning mist. Because you refused to trade away strangers for your own seat, twelve entire families escaped the poisoned district alive. You didn't merely survive the blackout — you proved community still matters.",
                "You didn't just survive the fall — you kept humanity alive.",
                List.of(), true, "DIPLOMATIC_SUCCESS", cover, "/images/adventures/characters/sarah-lin.jpg"
        ));

        n.put("survival-winter-truce", new AdventureNodeDto(
                "survival-winter-truce",
                "Resolution: The Fragile Winter Truce",
                "New Haven Subway Shelter",
                "Paramedic Ross",
                "Convoy 4's headlights vanish beyond the distant ridge, leaving New Haven behind for the long winter ahead. Yet down in the candlelit shelter, clean water flows again from Kade's tanker and Ross's patients are already recovering alongside Kade's mechanic. It will be a hard season, but a fair bargain kept everyone breathing.",
                "We missed the convoy, yet we built something worth staying for.",
                List.of(), true, "EXILE_COMPROMISE", cover, "/images/adventures/characters/paramedic-ross.jpg"
        ));

        n.put("survival-lost-ending", new AdventureNodeDto(
                "survival-lost-ending",
                "Resolution: Stranded After Nightfall",
                "East River Fog",
                "Scavenger Mara",
                "By the time the fog lifts off the broken overpass, the distant hum of Northern Convoy 4 is gone and the water tanker has vanished into the ruined suburbs. Panic and ultimatums destroyed your last chance to bridge the divide before dawn. Out here after the fall, survival belongs to those who earn trust under pressure.",
                "We lost the convoy tonight — we'll need steadier nerves to survive.",
                List.of(), true, "DEAD_END", cover, "/images/adventures/characters/sarah-lin.jpg"
        ));

        return n;
    }

    // =========================================================================
    // 4. HISTORICAL FICTION (B2) — THE RISE OF AN EMPEROR (13 nodes, 5 acts)
    // =========================================================================
    private static Map<String, AdventureNodeDto> buildHistoricalNodes() {
        String cover = "/images/adventures/covers/adv-rise-of-emperor.jpg";
        Map<String, AdventureNodeDto> n = new LinkedHashMap<>();

        // ACT I (Scene 1)
        n.put("senate-marble-hall", new AdventureNodeDto(
                "senate-marble-hall",
                "Act I: Whispers in the Marble Hall",
                "Imperial Senate of Aurelia",
                "Senator Cassian",
                "Late afternoon sunlight slants across the towering marble columns of Aurelia's Senate as Praetorian guards slide the heavy bronze doors shut. Two hundred senators murmur in rising panic: the old Emperor died before sunrise without naming an heir, General Marcus is marching three unpaid legions toward the aqueduct road, and the imperial treasury stands mysteriously empty. Senator Cassian grasps your sleeve beside the marble rostrum. 'Every eye in this chamber is turning to you — how do you seize the initiative before panic crowns a tyrant?'",
                "The Emperor is dead and three legions march toward Aurelia. How will you win the Senate?",
                List.of(
                        new AdventureChoiceDto(
                                "constitutional-reform",
                                "Propor um pacto de partilha fiscal sob o império da lei",
                                "Honorable Senators, unchecked power bankrupted this empire. Restore the Senate's fiscal oversight today, and I will defend our borders under the rule of law.",
                                "DIPLOMATIC",
                                "rule of law",
                                "treasury-audit-chamber",
                                "A wave of stunned applause rolls across the tiers — the Senate grants you emergency access to the sealed treasury ledgers!"
                        ),
                        new AdventureChoiceDto(
                                "expose-treasury-plot",
                                "Exigir auditoria imediata nos livros de grãos para descobrir quem desviou o ouro",
                                "Before we fear General Marcus's spears, let us examine the grain ledgers — the real betrayal took place inside this palace, not on the frontier.",
                                "ANALYTICAL",
                                "examine the grain ledgers",
                                "treasury-audit-chamber",
                                "Two senior magistrates turn pale at once as Senator Cassian escorts you straight into the locked treasury annex."
                        ),
                        new AdventureChoiceDto(
                                "challenge-praetorian-guard",
                                "Ordenar aos pretorianos que abram as portas de bronze diante do povo",
                                "No senator votes beneath drawn spears! Tell the Praetorian Guard to open these bronze doors so every citizen hears the truth!",
                                "ASSERTIVE",
                                "open these bronze doors",
                                "chancery-archive-search",
                                "Your fiery challenge triggers an uproar — while guards scramble to restore order, Cassian guides you through a side corridor to the Imperial Chancery!"
                        )
                ),
                false, null, cover, "/images/adventures/characters/arthur-finch.jpg"
        ));

        // ACT II (Scene 2A)
        n.put("treasury-audit-chamber", new AdventureNodeDto(
                "treasury-audit-chamber",
                "Act II: The Empty Vaults",
                "Imperial Treasury Annex",
                "Senator Cassian",
                "Candlelight flickers over empty cedar chests and stacks of waxed tablets inside the imperial counting house. Running a finger down the frontier payroll column, you spot an extraordinary discrepancy: forty thousand gold solidi vanished three nights ago under a royal transfer sealed after the Emperor had already slipped into a feverish coma! Senator Cassian inhales sharply. 'Only two people held access to the Emperor's bedside — Praetorian Prefect Valerius and Chief Archivist Livia.'",
                "Forty thousand gold coins vanished under a seal stamped after the Emperor fell unconscious!",
                List.of(
                        new AdventureChoiceDto(
                                "summon-archivist-livia",
                                "Convocar a arquivista Livia em sigilo para comparar os selos de cera originais",
                                "Do not alert Prefect Valerius yet — summon Archivist Livia quietly so we can compare the wax seals against the chancery register.",
                                "ANALYTICAL",
                                "compare the wax seals",
                                "forged-will-unveiled",
                                "Before Livia can finish confirming the mismatch, trumpets blare outside — Valerius has summoned the Forum to read a surprise imperial will!"
                        ),
                        new AdventureChoiceDto(
                                "send-courier-marcus",
                                "Enviar um emissário sigiloso ao General Marcus revelando quem roubou o soldo das legiões",
                                "General Marcus thinks the Senate starved his soldiers. Let us send a private envoy with copies of this stolen payroll ledger before dusk.",
                                "DIPLOMATIC",
                                "send a private envoy",
                                "aqueduct-secret-meeting",
                                "Your coded dispatch reaches the frontier ridge in record time — Marcus agrees to meet you under the stone aqueduct arches at twilight!"
                        ),
                        new AdventureChoiceDto(
                                "freeze-magistrate-estates",
                                "Bloquear os bens dos magistrados envolvidos para cortar o financiamento do golpe",
                                "Issue a senatorial warrant right now and freeze the stolen accounts before that gold buys another cohort of mercenaries!",
                                "ASSERTIVE",
                                "freeze the stolen accounts",
                                "forged-will-unveiled",
                                "Your bold decree panics Valerius's allies into moving early — rushing out to the Grand Forum with a crimson parchment in hand!"
                        )
                ),
                false, null, cover, "/images/adventures/characters/arthur-finch.jpg"
        ));

        // ACT II (Scene 2B)
        n.put("chancery-archive-search", new AdventureNodeDto(
                "chancery-archive-search",
                "Act II: Ink and Candlelight",
                "Imperial Chancery",
                "Archivist Livia",
                "Rows of crimson scrolls scent the quiet archive with cedar and old myrrh. Chief Archivist Livia trembles beside her lectern, clutching a small ivory stylus. 'Thank the heavens you came before the Praetorians sealed this wing,' she whispers urgently. 'Last night, Prefect Valerius demanded a fresh vial of Tyrian purple ink — the sacred ink reserved exclusively for imperial wills — hours after the Emperor had already passed away!'",
                "Prefect Valerius requisitioned sacred Tyrian purple ink hours after the Emperor had already died!",
                List.of(
                        new AdventureChoiceDto(
                                "inspect-tyrian-ink-log",
                                "Verificar o livro de registros de tinta para obter prova irrefutável do horário",
                                "Calm down, Livia, and let me check the ink ledger — if your timestamp proves the vial left after midnight, his forgery collapses.",
                                "ANALYTICAL",
                                "check the ink ledger",
                                "forged-will-unveiled",
                                "You tuck the signed chancery timestamp inside your toga just as Praetorian trumpets summon the entire capital to the Grand Forum!"
                        ),
                        new AdventureChoiceDto(
                                "promise-livia-protection",
                                "Garantir proteção pessoal a Livia e levar a prova até o encontro com o General Marcus",
                                "You risked your life to keep this record intact. I guarantee your safety — come with me to the aqueduct road and tell General Marcus the truth.",
                                "EMPATHETIC",
                                "guarantee your safety",
                                "aqueduct-secret-meeting",
                                "Steadied by your promise, Livia conceals the original iron seal matrix beneath her cloak and slips through the garden gate with you."
                        ),
                        new AdventureChoiceDto(
                                "demand-original-scroll",
                                "Recolher imediatamente o livro de selos para confrontar Valerius em público",
                                "There is no time for hiding in dusty shelves — hand over the scroll and seal book so we can confront Valerius before the people!",
                                "ASSERTIVE",
                                "hand over the scroll",
                                "forged-will-unveiled",
                                "Clutching the authentic imperial seal book, you stride out into the torchlit Grand Forum just as Valerius mounts the marble steps."
                        )
                ),
                false, null, cover, "/images/adventures/characters/elena-vance.jpg"
        ));

        // ACT III (Scene 3A — Midpoint Twist: Forged imperial will unveiled publicly)
        n.put("forged-will-unveiled", new AdventureNodeDto(
                "forged-will-unveiled",
                "Act III: The Forged Testament",
                "Grand Forum Rotunda",
                "Praetorian Prefect Valerius",
                "Bronze horns shatter the twilight stillness as Praetorian Prefect Valerius steps onto the elevated rostrum beneath crimson banners. He unrolls a gleaming parchment written in sacred purple ink and announces coldly: 'Citizens of Aurelia! The late Emperor's final testament names my young ward Regent — and orders the arrest of the corrupt senator who embezzled the frontier grain gold!' Hundreds of startled citizens turn toward you as armored Praetorians tighten their ring.",
                "The Emperor's final will names my ward Regent and accuses you of stealing the grain gold!",
                List.of(
                        new AdventureChoiceDto(
                                "challenge-seal-publicly",
                                "Desafiar Valerius a exibir o selo de cera diante dos juristas do Senado",
                                "Hold your trumpets, Prefect! Step forward and let the Senate jurists inspect the wax seal under torchlight — unless you fear what the ink reveals!",
                                "ANALYTICAL",
                                "inspect the wax seal",
                                "senate-tribunal-night",
                                "A gasp ripples across the Forum as Valerius hesitates — forcing an emergency midnight tribunal inside the Senate chamber!"
                        ),
                        new AdventureChoiceDto(
                                "appeal-to-citizens-bread",
                                "Lembrar o povo faminto de que a falta de grãos começou sob a guarda de Valerius",
                                "Citizens, do not trade your liberty for a parchment! Ask who guards the granaries and demand we feed the city first under full Senate audit!",
                                "DIPLOMATIC",
                                "feed the city first",
                                "senate-tribunal-night",
                                "The crowd roars in agreement, drowning out Valerius's arrest order and escorting you safely back into the Senate hall!"
                        ),
                        new AdventureChoiceDto(
                                "slip-to-marcus-camp",
                                "Recuar discretamente pela colunata para levar a prova direto ao General Marcus",
                                "Valerius owns the guards in this square — let's leave the rotunda quietly and put our proof directly into General Marcus's hands!",
                                "CASUAL",
                                "leave the rotunda quietly",
                                "legion-frontier-parley",
                                "Slipping through the merchant colonnade as dusk deepens, you ride out the west gate straight toward the torches of the frontier legions."
                        )
                ),
                false, null, cover, "/images/adventures/characters/inspector-sterling.jpg"
        ));

        // ACT III (Scene 3B — Midpoint Twist: Forged will already reached the legions)
        n.put("aqueduct-secret-meeting", new AdventureNodeDto(
                "aqueduct-secret-meeting",
                "Act III: Shadows Under the Aqueduct",
                "Aurelian Aqueduct Arch",
                "General Marcus",
                "Water rushes far overhead through ancient stone channels as General Marcus steps from the cypress shadows, his weathered armor scarred by five frontier winters. Without greeting you, he tosses a fresh copy of Valerius's forged imperial will onto a camp brazier table. 'Prefect Valerius just promised my legions double gold if we arrest you at sunrise,' Marcus says quietly, his hand resting on his pommel. 'Give me hard proof why I should trust a politician over an imperial seal.'",
                "Valerius promised my legions double pay to arrest you under this imperial will. Why should I trust you?",
                List.of(
                        new AdventureChoiceDto(
                                "prove-forged-ink-date",
                                "Demonstrar pela ata da chancelaria que o testamento foi assinado após a morte do imperador",
                                "Look at the chancery ink timestamp, General — that crimson parchment was signed after his death using the same forged seal that stole your legion payroll!",
                                "ANALYTICAL",
                                "signed after his death",
                                "legion-frontier-parley",
                                "Marcus studies the matching ledger stamps by firelight, his jaw tightening in cold fury as he realizes Valerius robbed his own men!"
                        ),
                        new AdventureChoiceDto(
                                "honor-soldiers-sacrifice",
                                "Reconhecer o sangue derramado pelas legiões e jurar recuperar cada moeda devida",
                                "Your men guarded our border for five harsh winters, Marcus. Every single coin missing from the treasury is owed to your soldiers — help me expose the thief.",
                                "EMPATHETIC",
                                "owed to your soldiers",
                                "legion-frontier-parley",
                                "Marcus lowers his hand from his sword hilt and nods slowly — agreeing to hold his three legions on the ridge until dawn."
                        ),
                        new AdventureChoiceDto(
                                "invite-marcus-to-senate",
                                "Convidar Marcus para entrar discretamente no Senado como testemunha do julgamento",
                                "Don't take my word in the shadows, General — ride with an escort to the midnight chamber and witness the senate vote yourself.",
                                "DIPLOMATIC",
                                "witness the senate vote",
                                "senate-tribunal-night",
                                "Intrigued by your composure, Marcus leaves his legions on standby and enters the marble hall with twelve veteran centurions."
                        )
                ),
                false, null, cover, "/images/adventures/characters/captain-murdoch.jpg"
        ));

        // ACT IV (Scene 4A)
        n.put("senate-tribunal-night", new AdventureNodeDto(
                "senate-tribunal-night",
                "Act IV: Midnight Before the Senate",
                "Imperial Senate Chamber",
                "Archivist Livia",
                "Oil lamps burn low as midnight settles over the packed marble chamber. Archivist Livia steps bravely to the center floor beside you, holding the authentic iron seal matrix while Prefect Valerius's Praetorians still ring the outer colonnade. Senator Cassian whispers tensely: 'Valerius's soldiers only obey him because they fear being punished if he falls — how do we break his grip before sunrise triggers street warfare?'",
                "Valerius's Praetorians only obey him out of fear. How do we break his grip before dawn?",
                List.of(
                        new AdventureChoiceDto(
                                "expose-valerius-before-guard",
                                "Comparar o selo falso ao vivo diante dos oficiais pretorianos e dos senadores",
                                "Bring the torch closer, Livia! Let us press the true iron die beside his parchment and prove the forgery live before every officer in this room!",
                                "ANALYTICAL",
                                "prove the forgery live",
                                "dawn-balcony-reckoning",
                                "The crooked eagle on Valerius's wax stands unmistakably exposed — Praetorian captains step back in shock as dawn approaches!"
                        ),
                        new AdventureChoiceDto(
                                "offer-praetorians-amnesty",
                                "Oferecer anistia formal aos soldados comuns que abandonarem o golpe do prefeito",
                                "Soldiers of the Guard, your oath belongs to Aurelia, not one corrupt official! Stand down now and the Senate will offer full amnesty to every loyal guard.",
                                "DIPLOMATIC",
                                "offer full amnesty",
                                "dawn-balcony-reckoning",
                                "Relief washes across the exhausted guards' faces; half the Praetorian cohort lowers their spears, isolating Valerius on the palace steps."
                        ),
                        new AdventureChoiceDto(
                                "ride-to-gates-before-dawn",
                                "Sair com o decreto do Senado para selar o acordo diretamente com o General Marcus",
                                "We have the Senate's seal now — let Cassian hold the chamber while I ride straight north to meet the legions now!",
                                "ASSERTIVE",
                                "meet the legions now",
                                "city-gates-climax",
                                "Galloping beneath the fading stars with the Senate's authentic warrant, you reach the Golden Gate just as Marcus's banners crest the mist!"
                        )
                ),
                false, null, cover, "/images/adventures/characters/elena-vance.jpg"
        ));

        // ACT IV (Scene 4B)
        n.put("legion-frontier-parley", new AdventureNodeDto(
                "legion-frontier-parley",
                "Act IV: Torches Along the Aqueduct",
                "Aurelian Aqueduct Road",
                "General Marcus",
                "Grey dawn breaks behind the cypress hills as three thousand battle-hardened legionaries stand in gleaming ranks outside Aurelia's walls. General Marcus now knows Valerius forged the imperial will and pocketed the payroll — yet his weary centurions still demand a binding promise before sheathing their blades. Marcus turns his iron gaze onto you. 'I can crush Valerius's guards by noon, or I can enter under your banner. What pact do you place on the table?'",
                "My centurions demand a binding guarantee before sheathing their blades. What pact do you offer?",
                List.of(
                        new AdventureChoiceDto(
                                "grant-marshal-and-backpay",
                                "Garantir o pagamento integral atrasado e nomear Marcus Marechal do Oriente",
                                "The Senate has already frozen Valerius's stolen chests. Lay down arms today, and I guarantee full back pay plus command as Marshal of the East.",
                                "EMPATHETIC",
                                "full back pay",
                                "city-gates-climax",
                                "Marcus's captains bang their shields in fierce approval as the general rides beside you toward the open Golden Gate!"
                        ),
                        new AdventureChoiceDto(
                                "draft-regency-accord",
                                "Propor um Conselho de Regência unindo representantes do Senado e das legiões",
                                "One ruler with unchecked power created this crisis. Let us draft a shared regency council where both the Senate and frontier citizens hold lasting authority.",
                                "DIPLOMATIC",
                                "shared regency council",
                                "city-gates-climax",
                                "Deeply struck by your statesmanship, Marcus orders the war banners furled and rides peacefully to the city gate."
                        ),
                        new AdventureChoiceDto(
                                "march-together-to-senate",
                                "Marchar com uma escolta enxuta diretamente até as escadas do palácio para prender Valerius",
                                "Leave the legions outside the walls to prevent panic, take fifty veterans, and let's arrest the prefect together on the palace steps!",
                                "ASSERTIVE",
                                "arrest the prefect together",
                                "dawn-balcony-reckoning",
                                "Keeping the main army outside preserves civic calm while you and Marcus corner Valerius at sunrise beneath the marble eagles!"
                        )
                ),
                false, null, cover, "/images/adventures/characters/captain-murdoch.jpg"
        ));

        // ACT V (Scene 5A — Climax)
        n.put("dawn-balcony-reckoning", new AdventureNodeDto(
                "dawn-balcony-reckoning",
                "Act V: The Reckoning at Sunrise",
                "Imperial Palace Steps",
                "Praetorian Prefect Valerius",
                "First sunlight ignites the gilded eagles above the palace steps as thousands of citizens gather quietly in the Forum below. Prefect Valerius stands cornered between wavering Praetorians and Marcus's disciplined honor guard, the forged crimson parchment crumpled in his fist. 'Choose carefully!' Valerius hisses with desperate bravado. 'Cut me down here and my loyalists will burn the granaries before noon — how do you intend to rule an empire in flames?'",
                "Cut me down and my loyalists will burn the granaries! How will you end this?",
                List.of(
                        new AdventureChoiceDto(
                                "constitutional-pax-aurelia",
                                "Recusar derramamento de sangue e submeter Valerius a julgamento público pela lei",
                                "No blood will stain these steps today, Valerius. Drop the forged scroll and stand before the law in open Senate court — Aurelia's age of fear ends now!",
                                "DIPLOMATIC",
                                "stand before the law",
                                "emperor-golden-reign",
                                "The last Praetorians lower their shields in awe as Valerius surrenders — bells ring across every hill celebrating the dawn of Pax Aurelia!"
                        ),
                        new AdventureChoiceDto(
                                "power-sharing-republic-accord",
                                "Instaurar uma reforma constitucional com auditoria permanente do Senado e do povo",
                                "Aurelia belongs to its laws, not to one throne. Arrest the prefect peacefully and bind every future ruler under permanent civic oversight!",
                                "ANALYTICAL",
                                "permanent civic oversight",
                                "emperor-republic-ending",
                                "Senators, soldiers, and citizens erupt into thunderous cheers as you lay the foundation for Aurelia's most durable constitutional era."
                        ),
                        new AdventureChoiceDto(
                                "order-brutal-purge",
                                "Ordenar uma purga implacável contra todos os suspeitos e tomar o trono pela força",
                                "Enough speeches — seize the treasury, lock the Forum, and execute every conspirator before sunset so no one dares defy my crown!",
                                "ASSERTIVE",
                                "execute every conspirator",
                                "emperor-coup-ending",
                                "Horrified by the sudden tyranny, both Marcus's centurions and the Senate turn their backs on you, sparking a palace coup before nightfall."
                        )
                ),
                false, null, cover, "/images/adventures/characters/inspector-sterling.jpg"
        ));

        // ACT V (Scene 5B — Climax)
        n.put("city-gates-climax", new AdventureNodeDto(
                "city-gates-climax",
                "Act V: Parley at the Golden Gate",
                "Aurelia North Gate",
                "General Marcus",
                "Morning mist drifts off the marble arches as three thousand legionaries stand motionless before the open Golden Gate, with Senator Cassian and Archivist Livia watching from the stone rampart. Prefect Valerius's scheme lies shattered, yet the vacant imperial diadem still hangs in the balance. General Marcus dismounts ten paces before you and lifts his helmet. 'The legions wait on one final oath — what kind of Aurelia are we building today?'",
                "Three legions and the entire Senate await your oath. What kind of Aurelia are we building?",
                List.of(
                        new AdventureChoiceDto(
                                "crown-of-pax-aurelia",
                                "Aceitar a liderança em nome da paz unindo exército, Senado e cidadãos",
                                "No more stolen gold and no more civil wars. Take my hand, Marcus, and let us rebuild this empire together under justice and honor!",
                                "EMPATHETIC",
                                "rebuild this empire together",
                                "emperor-golden-reign",
                                "Marcus kneels on the sunlit paving stones before three thousand cheering soldiers — crowning a reign of peace without a single drop of blood!"
                        ),
                        new AdventureChoiceDto(
                                "senate-legion-republic",
                                "Firmar o Acordo Histórico garantindo voz permanente ao Senado e às legiões",
                                "Power shared endures longer than any single crown. Sign the Historic Accord so both the Senate and the frontier hold a permanent voice.",
                                "DIPLOMATIC",
                                "a permanent voice",
                                "emperor-republic-ending",
                                "Marcus nods gravely with deep admiration and presses his seal beside yours on the marble steps of the Golden Gate!"
                        ),
                        new AdventureChoiceDto(
                                "negotiate-province-exile",
                                "Renunciar ao trono em favor de um conselho neutro para extinguir qualquer rivalidade",
                                "If my claim still divides the old houses, I will step aside for peace and govern the southern coast while a neutral council heals the capital.",
                                "ANALYTICAL",
                                "step aside for peace",
                                "emperor-exile-compromise",
                                "Your selfless renunciation disarms every rival faction instantly — saving Aurelia from civil war at the personal cost of the crown."
                        )
                ),
                false, null, cover, "/images/adventures/characters/captain-murdoch.jpg"
        ));

        // ACT VI (4 Earned Terminal Endings)
        n.put("emperor-golden-reign", new AdventureNodeDto(
                "emperor-golden-reign",
                "Resolution: The Pax Aurelia",
                "Imperial Balcony at Sunrise",
                "Senator Cassian",
                "Bronze bells echo across every marble hill as citizens and legionaries celebrate side by side beneath sunlit arches. Prefect Valerius faces an impartial public tribunal, the stolen payroll returns to the frontier veterans, and Archivist Livia chronicles the dawn of a stable new dynasty. Historians will forever recall the night eloquence and proof defeated civil war.",
                "Long live the Peacemaker of Aurelia!",
                List.of(), true, "VICTORY_DEAL", cover, "/images/adventures/characters/arthur-finch.jpg"
        ));

        n.put("emperor-republic-ending", new AdventureNodeDto(
                "emperor-republic-ending",
                "Resolution: The Historic Accord",
                "Aurelian Senate Steps",
                "General Marcus",
                "Rather than claiming absolute authority, you forged a lasting constitutional equilibrium between the legions, the Senate, and the citizens of Aurelia. Open treasury audits ensure no future prefect can starve the frontier or forge an imperial will in the dark. Decades of peaceful commerce along the aqueduct roads stand as your living monument.",
                "You chose lasting institutions over fragile absolute power.",
                List.of(), true, "DIPLOMATIC_SUCCESS", cover, "/images/adventures/characters/captain-murdoch.jpg"
        ));

        n.put("emperor-exile-compromise", new AdventureNodeDto(
                "emperor-exile-compromise",
                "Resolution: The Governor of the Coast",
                "Aurelian Harbor Pier",
                "Archivist Livia",
                "Salt wind fills the white sails of your coastal galley as Aurelia's sunlit domes recede behind you. By stepping back from the throne so a caretaker council could govern without bloodshed, you proved that love for the empire outranked personal ambition. Archivist Livia waves from the pier holding the true chronicle of the night you saved the capital.",
                "You surrendered the crown so the empire could live in peace.",
                List.of(), true, "EXILE_COMPROMISE", cover, "/images/adventures/characters/elena-vance.jpg"
        ));

        n.put("emperor-coup-ending", new AdventureNodeDto(
                "emperor-coup-ending",
                "Resolution: Exile Beyond the Sea",
                "Harbor Pier at Dawn",
                "Senator Cassian",
                "Fear never commands loyalty for long inside marble halls. Even after exposing Valerius's forgery, threatening a brutal purge alienated the very senators and veteran captains who stood ready to back you. Stripped of allies before midday, you board a merchant vessel while rival factions carve up the capital behind you.",
                "An empire cannot be held by threats and purges alone.",
                List.of(), true, "DEAD_END", cover, "/images/adventures/characters/arthur-finch.jpg"
        ));

        return n;
    }

    // =========================================================================
    // 5. ADVENTURE & EXPLORATION (A2) — THE LOST CITY OF ELDORIA (13 nodes)
    // =========================================================================
    private static Map<String, AdventureNodeDto> buildAdventureNodes() {
        String cover = "/images/adventures/covers/adv-lost-city-eldoria.jpg";
        Map<String, AdventureNodeDto> n = new LinkedHashMap<>();

        // ACT I (Scene 1)
        n.put("jungle-temple-gate", new AdventureNodeDto(
                "jungle-temple-gate",
                "Act I: The Golden Waterfall Gate",
                "Eldoria Ridge, Andean Jungle",
                "Archaeologist Mateo",
                "Silver mist drifts off a roaring waterfall behind giant emerald ferns as your lantern reveals a carved golden temple doorway! Archaeologist Mateo kneels beside three glowing stone tiles — a Sun, a River, and a Condor — while your jungle guide Carlos waits nervously near the edge of the clearing. 'Listen!' Mateo whispers urgently. 'Heavy boots are climbing the ridge trail behind us — rival treasure hunters will be here in five minutes!'",
                "Look at those three carved stones — and rival treasure hunters are five minutes away!",
                List.of(
                        new AdventureChoiceDto(
                                "read-carvings-carefully",
                                "Ler os símbolos de pedra com calma para abrir o portão sem ativar armadilhas",
                                "Stay calm, Mateo! Let's read the stone symbols carefully — the River arrow points to the Sun, so push the River tile first!",
                                "ANALYTICAL",
                                "read the stone symbols",
                                "emerald-bridge-hall",
                                "Click! The heavy stone doorway glides open silently, revealing a sunlit underground canyon crossed by a carved golden bridge."
                        ),
                        new AdventureChoiceDto(
                                "set-lantern-decoy",
                                "Deixar uma lanterna acesa na trilha de baixo para despistar os rivais",
                                "Put one spare lantern by the lower canyon trail so the rival team takes the wrong path while we unlock the gate safely!",
                                "DIPLOMATIC",
                                "takes the wrong path",
                                "emerald-bridge-hall",
                                "Smart thinking! Angry voices fade down the lower gorge, giving your team enough quiet seconds to open the hidden gate."
                        ),
                        new AdventureChoiceDto(
                                "push-sun-stone-fast",
                                "Empurrar a pedra do Sol imediatamente para tentar abrir a passagem depressa",
                                "We don't have five minutes! Grab the lantern and push the sun stone right now before they spot us!",
                                "ASSERTIVE",
                                "push the sun stone",
                                "canyon-side-tunnel",
                                "A loud grinding rumble echoes across the ridge — the main gate jams half-open, forcing you and Mateo through a narrow mossy side tunnel!"
                        )
                ),
                false, null, cover, "/images/adventures/characters/passenger-marco.jpg"
        ));

        // ACT II (Scene 2A)
        n.put("emerald-bridge-hall", new AdventureNodeDto(
                "emerald-bridge-hall",
                "Act II: The Bridge of Carved Gold",
                "Sunlit Temple Bridge",
                "Jungle Guide Carlos",
                "Bright shafts of sunlight pierce the high cavern roof, sparkling on an underground river fifty feet below a narrow carved stone bridge. While Mateo sketches the star patterns along the arch, your hired guide Carlos keeps glancing back toward the entrance and tapping a silver whistle at his belt. 'Stop drawing pictures and move!' Carlos snaps impatiently. 'The gold chamber is right across this bridge — hurry up!'",
                "Stop looking at the wall carvings and hurry across the bridge!",
                List.of(
                        new AdventureChoiceDto(
                                "question-carlos-map",
                                "Questionar por que Carlos está tão apressado e segurando um apito de sinalização",
                                "Hold on, Carlos! Why are you nervous all of a sudden — and why do you have a signal whistle in your hand?",
                                "ANALYTICAL",
                                "why are you nervous",
                                "rising-water-trap",
                                "Caught off guard, Carlos smiles coldly and leaps backward across the stone arch toward a hidden golden lever on the wall!"
                        ),
                        new AdventureChoiceDto(
                                "check-wall-constellations",
                                "Insistir em copiar o mapa estelar da parede antes de atravessar a ponte",
                                "Wait two minutes, Carlos! If we copy the star map on this wall, we will know how to avoid the temple traps ahead.",
                                "DIPLOMATIC",
                                "copy the star map",
                                "rising-water-trap",
                                "Your quick sketch captures the drain symbol on the wall just seconds before Carlos blows his whistle and grabs a bronze lever!"
                        ),
                        new AdventureChoiceDto(
                                "cross-bridge-quickly",
                                "Atravessar a ponte depressa seguindo o guia para ganhar vantagem sobre os rivais",
                                "Alright, Carlos, lead the way — let's cross the bridge fast before Victor's crew finds the entrance!",
                                "CASUAL",
                                "cross the bridge fast",
                                "guide-betrayal-chamber",
                                "Stepping off the far side of the bridge into the Hall of the Condor, you walk straight into bright torches held by Rival Hunter Victor!"
                        )
                ),
                false, null, cover, "/images/adventures/characters/conductor-franz.jpg"
        ));

        // ACT II (Scene 2B)
        n.put("canyon-side-tunnel", new AdventureNodeDto(
                "canyon-side-tunnel",
                "Act II: The Whispering Tunnel",
                "Mossy Aqueduct Tunnel",
                "Professor Arthur",
                "Cold water trickles past ancient bronze gears inside the narrow tunnel where Expedition Historian Professor Arthur waits with a small flashlight. He pulls you gently toward a crack in the carved stone wall overlooking the inner hall below. Through the gap, you gasp in disbelief: your own guide Carlos is shaking hands with Rival Hunter Victor and pointing directly toward Mateo's route!",
                "Look through the stone crack — our guide Carlos is working for Victor!",
                List.of(
                        new AdventureChoiceDto(
                                "record-betrayal-plan",
                                "Escutar em silêncio o plano de Carlos e Victor para saber qual sala eles visam",
                                "Stay quiet behind the wall so we can hear their whole plan — we need to know where the secret altar is hidden!",
                                "ANALYTICAL",
                                "hear their whole plan",
                                "guide-betrayal-chamber",
                                "You learn Victor plans to seize the Star-Globe in the Hall of the Condor — and slip down the side stairs just in time to warn Mateo!"
                        ),
                        new AdventureChoiceDto(
                                "jam-bronze-water-wheel",
                                "Travar a roda d'água de bronze para desacelerar os invasores no salão principal",
                                "Look at those ancient gears! Let's wedge a rock here and block the water wheel so they cannot open the main bridge!",
                                "ASSERTIVE",
                                "block the water wheel",
                                "rising-water-trap",
                                "The stone wedge halts the main door, yet the sudden pressure wakes an old flood trap in the lower pillar hall where Carlos corners you!"
                        ),
                        new AdventureChoiceDto(
                                "warn-mateo-quietly",
                                "Descer depressa pela passagem lateral para proteger Mateo antes da emboscada",
                                "Mateo is down there alone with Carlos! Grab your pack and stay close to me — we must reach him right now!",
                                "EMPATHETIC",
                                "stay close to me",
                                "guide-betrayal-chamber",
                                "Reaching Mateo moments before the torches close in, you stand together as Victor and Carlos step from behind the condor statues."
                        )
                ),
                false, null, cover, "/images/adventures/characters/dr-arthur-pendelton.jpg"
        ));

        // ACT III (Scene 3A — Midpoint Twist: Ancient trap + double-crossing guide)
        n.put("rising-water-trap", new AdventureNodeDto(
                "rising-water-trap",
                "Act III: The Rising River Trap",
                "Sunken Pillar Hall",
                "Jungle Guide Carlos",
                "A thunderous crash shakes the cavern as a heavy stone grate slams down across the arch! Cold mountain water surges through carved jaguar mouths, rising rapidly around your knees while Carlos laughs safely from the upper ledge. 'Nothing personal, amigos!' Carlos calls down, pocketing a heavy pouch of bills. 'Victor pays ten times more than a museum — enjoy your ancient history lesson while I help him claim the Star-Globe!'",
                "Victor pays ten times more than a museum! Enjoy the rising water while we take the gold!",
                List.of(
                        new AdventureChoiceDto(
                                "decode-drain-symbols",
                                "Usar os símbolos do mapa estelar para encontrar a pedra que drena a água",
                                "Don't panic, Mateo! Check our sketch from the wall — help me find the drain stone under the Condor carving right now!",
                                "ANALYTICAL",
                                "find the drain stone",
                                "star-observatory-vault",
                                "Pressing the carved Condor stone spins open a whirlpool drain and slides back a secret golden stairway leading straight to the Star Vault!"
                        ),
                        new AdventureChoiceDto(
                                "appeal-to-carlos-conscience",
                                "Alertar Carlos de que Victor nunca divide tesouros e vai abandoná-lo lá dentro",
                                "Think before you walk away, Carlos! Victor will betray you the second he touches that gold — pull the lever back up!",
                                "EMPATHETIC",
                                "victor will betray you",
                                "waterfall-ledge-chase",
                                "Carlos hesitates for a heartbeat, leaving a knotted climbing rope dangling near the grate so you and Mateo scramble up toward the waterfall ledge!"
                        ),
                        new AdventureChoiceDto(
                                "climb-carved-pillars",
                                "Escalar os pilares altos de pedra até a galeria seca acima da cachoeira",
                                "The water is rising too fast to argue! Loop the rope around the statue and climb the tall pillars to the high ledge!",
                                "ASSERTIVE",
                                "climb the tall pillars",
                                "waterfall-ledge-chase",
                                "Hauling yourselves above the swirling river, you burst onto the sunlit cliff ledge behind the roaring falls right behind Carlos!"
                        )
                ),
                false, null, cover, "/images/adventures/characters/conductor-franz.jpg"
        ));

        // ACT III (Scene 3B — Midpoint Twist: Double-cross & stone trap triggered)
        n.put("guide-betrayal-chamber", new AdventureNodeDto(
                "guide-betrayal-chamber",
                "Act III: Betrayal by Torchlight",
                "Hall of the Condor",
                "Rival Hunter Victor",
                "Orange torchlight flares off golden statues as Rival Hunter Victor steps out of the shadows, smiling smoothly beside your double-crossing guide Carlos. 'Thank you for leading us straight past the outer gate!' Victor laughs, snatching Mateo's field bag. Suddenly, Carlos steps backward onto a loose carved tile — a loud click echoes through the hall as massive stone blocks drop over the main doorway, trapping every single person inside!",
                "Thank you for opening the gate — wait, Carlos, what did you just step on?!",
                List.of(
                        new AdventureChoiceDto(
                                "point-out-trap-danger",
                                "Mostrar com calma que a única saída segura exige decifrar juntos o salão superior",
                                "Put your weapons away, Victor! We are all trapped in here unless we work calmly and unlock the observatory vault above us.",
                                "DIPLOMATIC",
                                "we are all trapped",
                                "star-observatory-vault",
                                "Realizing brute force cannot lift a ten-ton stone gate, Victor grudgingly follows your lead up the spiral steps to the Star Observatory!"
                        ),
                        new AdventureChoiceDto(
                                "grab-notebook-run-left",
                                "Sentir a brisa fresca da cachoeira e escapar pelo corredor escondido à esquerda",
                                "Feel that cool air on your face, Mateo? Grab the camera and follow the river breeze through that narrow arch before Victor notices!",
                                "ANALYTICAL",
                                "follow the river breeze",
                                "waterfall-ledge-chase",
                                "While Victor shouts at Carlos in the dust, you and Professor Arthur slip cleanly into the hidden sunlit waterfall passage!"
                        ),
                        new AdventureChoiceDto(
                                "warn-carlos-about-victor",
                                "Mostrar a Carlos que Victor já pegou a lanterna e vai deixá-lo para trás",
                                "Look at Victor's boots, Carlos! He already grabbed the map and he will leave you in this dark room — come with us instead!",
                                "EMPATHETIC",
                                "he will leave you",
                                "waterfall-ledge-chase",
                                "Watching Victor race ahead without looking back, a stunned Carlos shows you the secret waterfall climb to cut Victor off!"
                        )
                ),
                false, null, cover, "/images/adventures/characters/julian-vance.jpg"
        ));

        // ACT IV (Scene 4A)
        n.put("star-observatory-vault", new AdventureNodeDto(
                "star-observatory-vault",
                "Act IV: The Chamber of Star Maps",
                "Heart of Eldoria Temple",
                "Archaeologist Mateo",
                "Stepping into a quiet circular dome lit by mirrored daylight, your breath catches at the sight before you. Suspended above an altar of clear flowing water, the legendary Golden Star-Globe of Eldoria turns slowly in a beam of sun! Mateo studies the thin bronze chains underneath and whispers urgently: 'Look at the base — the globe is a counterweight! If Victor grabs it without balancing the altar, the whole cave roof will collapse!'",
                "The Golden Star-Globe is a counterweight! If someone rips it off, the cave will collapse!",
                List.of(
                        new AdventureChoiceDto(
                                "photograph-complete-maps",
                                "Fotografar todos os mapas estelares em alta resolução antes que Victor chegue",
                                "Stay steady, Mateo! Take clear photos first so the world never loses this history, no matter what Victor tries next.",
                                "ANALYTICAL",
                                "take clear photos first",
                                "sanctum-final-standoff",
                                "Your camera captures every star line and golden inscription just as Victor bursts through the vault archway!"
                        ),
                        new AdventureChoiceDto(
                                "find-waterfall-exit",
                                "Localizar a saída secreta atrás da cortina d'água para garantir a fuga dos registros",
                                "Listen to that roaring water behind the altar — let's check behind the waterfall for a safe exit route right now!",
                                "DIPLOMATIC",
                                "check behind the waterfall",
                                "waterfall-escape-climax",
                                "Behind the sparkling water curtain lies a sunlit cliff arch looking down onto the Andean valley and the park ranger trail!"
                        ),
                        new AdventureChoiceDto(
                                "prepare-counterweight-stone",
                                "Preparar uma pedra do mesmo peso para proteger o mecanismo antigo do altar",
                                "Help me lift that carved stone block — if we balance the stone weight first, we can keep the ceiling safe when Victor arrives!",
                                "ASSERTIVE",
                                "balance the stone weight",
                                "sanctum-final-standoff",
                                "Setting the heavy sandstone counterweight beside the altar gives you a decisive edge as Victor strides toward the globe!"
                        )
                ),
                false, null, cover, "/images/adventures/characters/passenger-marco.jpg"
        ));

        // ACT IV (Scene 4B)
        n.put("waterfall-ledge-chase", new AdventureNodeDto(
                "waterfall-ledge-chase",
                "Act IV: The Narrow Waterfall Ledge",
                "Roaring Falls Passage",
                "Professor Arthur",
                "Cool mist soaks your jackets along a dizzying stone walkway carved right behind the roaring curtain of the waterfall. Halfway across the narrow rope bridge stands Carlos — bruised, soaked, and abandoned by Victor just as you predicted — clutching Mateo's stolen star map! High above through an open golden arch, you hear Victor's boots echoing straight toward the floating Star-Globe.",
                "Victor abandoned Carlos on the bridge and is heading straight for the Star-Globe!",
                List.of(
                        new AdventureChoiceDto(
                                "forgive-and-team-carlos",
                                "Estender a mão para Carlos e pedir sua ajuda para impedir Victor no altar",
                                "Victor left you behind just like we said, Carlos. Put the past away and help us stop him before he ruins the whole temple!",
                                "EMPATHETIC",
                                "help us stop him",
                                "sanctum-final-standoff",
                                "Ashamed of his betrayal, Carlos hands back Mateo's map and boosts you up the shortcut stairs into the Star-Globe sanctum!"
                        ),
                        new AdventureChoiceDto(
                                "trade-safety-for-map",
                                "Negociar com Carlos a devolução do mapa em troca de atravessarem juntos em segurança",
                                "Don't drop that bag into the river, Carlos! Give back the map right now, and we will guide you safely out past the waterfall.",
                                "DIPLOMATIC",
                                "give back the map",
                                "waterfall-escape-climax",
                                "Carlos hands over the dry leather notebook and steps aside, clearing your path to the sunlit waterfall exit arch!"
                        ),
                        new AdventureChoiceDto(
                                "race-ahead-to-altar",
                                "Correr pela escada lateral para chegar ao altar do globo antes de Victor",
                                "Professor, watch Carlos here! Mateo and I will take the upper steps and reach the altar first!",
                                "ASSERTIVE",
                                "reach the altar first",
                                "sanctum-final-standoff",
                                "Leaping up the moss-covered steps two at a time, you burst into the golden dome just as Victor reaches for the Star-Globe!"
                        )
                ),
                false, null, cover, "/images/adventures/characters/dr-arthur-pendelton.jpg"
        ));

        // ACT V (Scene 5A — Climax)
        n.put("sanctum-final-standoff", new AdventureNodeDto(
                "sanctum-final-standoff",
                "Act V: The Golden Star-Globe",
                "Altar of Eldoria",
                "Rival Hunter Victor",
                "Golden reflections dance across the quiet dome as Victor stands inches from the floating Star-Globe, his greedy fingers hovering above the delicate bronze chain. Dust trickles softly from the vaulted ceiling as the water counterweight groans under tension. Victor glances back over his shoulder with a tense grin. 'I climbed three mountains and paid off your guide for this treasure — give me one good reason not to take it right now!'",
                "I climbed three mountains for this gold — give me one reason not to take it right now!",
                List.of(
                        new AdventureChoiceDto(
                                "museum-credit-deal",
                                "Propor registrar juntos a descoberta no museu nacional com fama e recompensa legal",
                                "Wait, Victor! If you steal it, you can't sell it anywhere legally. Help us bring it to the National Museum, and your name goes in every history book!",
                                "DIPLOMATIC",
                                "every history book",
                                "eldoria-museum-victory",
                                "Victor freezes, realizing lasting fame and a legal finder's reward beat hiding forever — and slowly lowers his hands from the chain!"
                        ),
                        new AdventureChoiceDto(
                                "warn-counterweight-collapse",
                                "Explicar o mecanismo de contrapeso e guiá-lo pela passagem secreta da cachoeira",
                                "Don't pull that chain, Victor — it holds up the roof and the temple will collapse! Take our scans and walk out behind the waterfall with us!",
                                "ANALYTICAL",
                                "the temple will collapse",
                                "eldoria-secret-escape",
                                "Hearing the ceiling stones groan above his head, Victor pales and follows your calm lead safely out through the sunlit waterfall arch!"
                        ),
                        new AdventureChoiceDto(
                                "tackle-victor-at-altar",
                                "Avançar correndo sobre o altar para arrancar o globo das mãos de Victor à força",
                                "Stop talking to him, Mateo — rush the altar and grab the globe now before he moves!",
                                "ASSERTIVE",
                                "grab the globe now",
                                "eldoria-cave-in-ending",
                                "The sudden scuffle snaps the bronze counterweight chain — shaking loose the heavy entrance seal and forcing everyone to flee empty-handed!"
                        )
                ),
                false, null, cover, "/images/adventures/characters/julian-vance.jpg"
        ));

        // ACT V (Scene 5B — Climax)
        n.put("waterfall-escape-climax", new AdventureNodeDto(
                "waterfall-escape-climax",
                "Act V: Beyond the Roaring Falls",
                "Waterfall Exit Arch",
                "Archaeologist Mateo",
                "Bright Andean afternoon light pours through the sparkling water curtain as you, Mateo, and Professor Arthur reach the hidden exit with your high-resolution photos safe in your pack. Behind you in the cavern, Victor realizes the main door is resetting — the golden waterfall gate will lock shut for another century in sixty seconds! Mateo clutches the satellite radio, looking at you for the final call.",
                "We have the complete scans and the temple gate is closing! What is our final move?",
                List.of(
                        new AdventureChoiceDto(
                                "call-rangers-preserve-site",
                                "Acionar os guardas florestais via rádio para proteger o sítio arqueológico intacto",
                                "Send our GPS coordinates and call the park rangers right now so they secure the ridge and protect Eldoria before nightfall!",
                                "ANALYTICAL",
                                "call the park rangers",
                                "eldoria-secret-escape",
                                "Park ranger helicopters answer within minutes — catching Victor at the ridge trail while Eldoria's sacred chamber stays completely untouched!"
                        ),
                        new AdventureChoiceDto(
                                "leave-globe-save-maps",
                                "Deixar o portão dourado se fechar em paz e levar apenas as fotografias científicas",
                                "Let the mountain keep its treasure, Mateo — we will leave the gold behind and share our photographs with historians around the world.",
                                "EMPATHETIC",
                                "leave the gold behind",
                                "eldoria-lost-map-compromise",
                                "The golden waterfall gate slides silently back into solid rock — forever safe from looters, while your photographs unlock Eldoria's lost astronomy."
                        ),
                        new AdventureChoiceDto(
                                "convince-victor-museum",
                                "Chamar Victor na saída para assinar juntos o registro oficial da expedição",
                                "Stop running, Victor! Put down your crowbar and share the real discovery legally with the museum — it is worth more than stolen gold!",
                                "DIPLOMATIC",
                                "share the real discovery",
                                "eldoria-museum-victory",
                                "Cornered between the closing stone door and the sunny valley trail, Victor finally nods and agrees to help document the temple properly!"
                        )
                ),
                false, null, cover, "/images/adventures/characters/passenger-marco.jpg"
        ));

        // ACT VI (4 Earned Terminal Endings)
        n.put("eldoria-museum-victory", new AdventureNodeDto(
                "eldoria-museum-victory",
                "Resolution: The Treasure Preserved",
                "National Archaeology Exhibition",
                "Archaeologist Mateo",
                "Six months later, the Golden Star-Globe of Eldoria gleams safely under museum glass while visitors marvel at your team's star-map drawings. Even Victor stands proudly near the plaque beside Professor Arthur, grateful he chose history over the black market. Your sharp eyes and calm diplomacy turned a dangerous jungle race into a triumph for the whole world!",
                "We protected Eldoria's heritage for generations to come!",
                List.of(), true, "VICTORY_DEAL", cover, "/images/adventures/characters/passenger-marco.jpg"
        ));

        n.put("eldoria-secret-escape", new AdventureNodeDto(
                "eldoria-secret-escape",
                "Resolution: The Secret of the Waterfall",
                "Andean River Valley",
                "Professor Arthur",
                "Stepping out into the warm afternoon sun behind the roaring falls, you guide the park rangers straight to the ridge while your camera safely holds every ancient star map. Carlos agrees to testify about the smuggling ring, and Eldoria's sanctuary remains protected under national law. Science, courage, and smart teamwork won the day!",
                "What an escape — the rangers are already securing the ridge!",
                List.of(), true, "DIPLOMATIC_SUCCESS", cover, "/images/adventures/characters/dr-arthur-pendelton.jpg"
        ));

        n.put("eldoria-lost-map-compromise", new AdventureNodeDto(
                "eldoria-lost-map-compromise",
                "Resolution: Guarded by the Mountain",
                "Eldoria Ridge Camp",
                "Archaeologist Mateo",
                "Behind the roaring curtain of water, the golden doorway disappears once more into mossy Andean stone, keeping the Star-Globe hidden from every treasure hunter. You returned without a single piece of gold, yet your photographs of the star charts rewrite history books across five continents. Some mysteries are best left sleeping inside the mountain.",
                "The mountain kept its gold, and the world gained its story.",
                List.of(), true, "EXILE_COMPROMISE", cover, "/images/adventures/characters/passenger-marco.jpg"
        ));

        n.put("eldoria-cave-in-ending", new AdventureNodeDto(
                "eldoria-cave-in-ending",
                "Resolution: Sealed by the Mountain",
                "Canyon Camp",
                "Archaeologist Mateo",
                "Dust clouds billow out of the jungle waterfall as the ancient defense seal slams permanently shut behind your retreating boots. Everyone escaped the falling stones alive, yet the careless struggle at the altar cost you both the photographs and the sanctuary. Next expedition, patience and careful words will open doors that force only closes.",
                "The temple sealed itself — we'll need a smarter plan next time.",
                List.of(), true, "DEAD_END", cover, "/images/adventures/characters/passenger-marco.jpg"
        ));

        return n;
    }
}
