package com.englishplatform.intelligence.service.adventure;

import com.englishplatform.intelligence.dto.adventure.AdventureChoiceDto;
import com.englishplatform.intelligence.dto.adventure.AdventureNodeDto;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Expanded 5-Act interactive fiction catalog (Pack B: Genres 6–10).
 * Replaces the compact 5-node arcs in {@link AdventureGenreCatalog} with cohesive,
 * character-driven 13-node stories (5 meaningful decisions per playthrough, 4 earned endings)
 * while preserving exact story IDs, opening node IDs, CEFR calibration, and Episode 2 continuity.
 */
public final class AdventureGenrePackBCatalog {

    private AdventureGenrePackBCatalog() {
    }

    public static void registerNodes(Map<String, Map<String, AdventureNodeDto>> catalog) {
        catalog.put("adv-operation-black-mirror", buildEspionageNodes());
        catalog.put("adv-house-that-remembers", buildHorrorNodes());
        catalog.put("adv-letters-never-sent", buildRomanceNodes());
        catalog.put("adv-terrible-week-london", buildComedyNodes());
        catalog.put("adv-beyond-reasonable-doubt", buildCrimeLegalNodes());
    }

    // =========================================================================
    // 6. ESPIONAGE & POLITICAL THRILLER (C1) — OPERATION BLACK MIRROR
    // =========================================================================
    private static Map<String, AdventureNodeDto> buildEspionageNodes() {
        String cover = "/images/adventures/covers/adv-operation-black-mirror.jpg";
        String natalia = "/images/adventures/characters/sarah-chen.jpg";
        String hale = "/images/adventures/characters/inspector-sterling.jpg";
        String meyer = "/images/adventures/characters/arthur-finch.jpg";
        String vesper = "/images/adventures/characters/elena-vance.jpg";
        Map<String, AdventureNodeDto> n = new LinkedHashMap<>();

        // ACT I (Scene 1)
        n.put("geneva-embassy-gala", new AdventureNodeDto(
                "geneva-embassy-gala",
                "Act I: The Cipher Under the Rain",
                "Geneva Diplomatic Reception",
                "Envoy Natalia K.",
                "Rain beads down the tall embassy windows overlooking Lake Geneva while string music masks whispered statecraft across the marble floor. Envoy Natalia K. glides past your shoulder without breaking stride, slipping a cold brass micro-cipher into your coat pocket. 'Do not turn around,' she murmurs into her champagne flute. 'Deputy Director Hale is selling our sovereign cybersecurity treaty to a shadow syndicate at midnight—how do you intend to verify my claim before he boards the diplomatic jet?'",
                "Deputy Director Hale is selling the treaty at midnight. How do you intend to verify my claim?",
                List.of(
                        new AdventureChoiceDto(
                                "canary-trap-dossier",
                                "Plantar uma cláusula-isca (canary trap) no dossiê final de Hale no arquivo",
                                "I won't move against a senior official without airtight proof. Let's slip a uniquely watermarked clause into Hale's final briefing packet — if the syndicate repeats it tonight, we have him cold.",
                                "ANALYTICAL",
                                "airtight proof",
                                "geneva-archive-vault",
                                "Natalia's eyes narrow in quiet admiration. 'Textbook counter-intelligence. Meet me outside the diplomatic registry in five minutes.'"
                        ),
                        new AdventureChoiceDto(
                                "diplomatic-subtext-test",
                                "Testar Hale sutilmente na varanda mencionando uma auditoria imprevista",
                                "I'll engage Hale casually on the balcony and mention an unscheduled audit of Clause Nine — his micro-expressions will reveal more than any rumour ever could.",
                                "DIPLOMATIC",
                                "unscheduled audit",
                                "geneva-terrace-intercept",
                                "You drift smoothly toward the glass doors; at the mention of Clause Nine, Hale's fingers stiffen around his glass for half a heartbeat."
                        ),
                        new AdventureChoiceDto(
                                "confront-hale-openly",
                                "Chamar Hale de lado com firmeza e alertar que o vazamento foi detectado",
                                "Deputy Director, step onto the terrace with me immediately — we have reason to believe someone has compromised the briefing ahead of midnight.",
                                "ASSERTIVE",
                                "compromised the briefing",
                                "geneva-terrace-intercept",
                                "Hale masks his alarm behind a glacial smile and follows you outside, silently tapping his watch to alert an unseen handler below."
                        )
                ),
                false, null, cover, natalia
        ));

        // ACT II-A
        n.put("geneva-archive-vault", new AdventureNodeDto(
                "geneva-archive-vault",
                "Act II: The Watermarked Clause",
                "Embassy Diplomatic Registry",
                "Envoy Natalia K.",
                "Beneath the sterile hum of the basement vault, you and Natalia replace Annex Four of Hale's leather binder with a forged encryption threshold no legitimate drafter would ever quote. As Natalia scans the access log, her composure cracks for the first time tonight. 'Wait—Hale's credentials never unlocked this vault,' she whispers sharply. 'The file was mirrored ten minutes ago from a Swiss Foreign Ministry guest terminal upstairs.'",
                "Hale's credentials never unlocked this vault — the file was mirrored from a Swiss guest terminal upstairs.",
                List.of(
                        new AdventureChoiceDto(
                                "trace-guest-terminal",
                                "Rastrear a assinatura digital do terminal até o mensageiro na cidade",
                                "Then Hale isn't acting alone. Let's trace the digital footprint of that guest session right now and intercept the courier before the syndicate decodes the real draft.",
                                "ANALYTICAL",
                                "digital footprint",
                                "geneva-cipher-reveal",
                                "The routing log pings a private watchmaker's arcade near Rue du Rhône — giving you a fifteen-minute head start on the midnight handoff."
                        ),
                        new AdventureChoiceDto(
                                "recruit-swiss-attache",
                                "Buscar o adido suíço Lukas Meyer em sigilo para conter a brecha",
                                "If a Swiss guest terminal was breached, we need local jurisdiction without sparking a panic. Let's approach Attaché Meyer and request mutual discretion immediately.",
                                "DIPLOMATIC",
                                "mutual discretion",
                                "geneva-attache-parley",
                                "Natalia seals the vault door behind you. 'Risky—if Meyer is clean, he gives us Swiss federal leverage; if not, we walk straight into the lion's den.'"
                        )
                ),
                false, null, cover, natalia
        ));

        // ACT II-B
        n.put("geneva-terrace-intercept", new AdventureNodeDto(
                "geneva-terrace-intercept",
                "Act II: Smoke on the Balcony",
                "Embassy Lakeside Terrace",
                "Deputy Director Hale",
                "Cold lake mist drifts over the stone balustrade as Deputy Director Hale gazes down at a black diplomatic sedan idling by the iron gates. 'Careful what shadows you chase in Geneva,' he says with silky detachment, adjusting his silver cufflinks. 'An amateur leak could derail eighteen months of delicate negotiations—and oddly enough, your friend Natalia has been meeting unauthorized contacts since Vienna.' Below, a woman in a charcoal trench coat slips into the waiting sedan.",
                "An amateur leak could derail eighteen months of negotiations — careful what shadows you chase.",
                List.of(
                        new AdventureChoiceDto(
                                "feint-shared-concern",
                                "Fingir preocupação institucional e buscar apoio nos bastidores com o adido suíço",
                                "Precisely why I came to you quietly, Director. If an external actor is compromising our channels, preserving plausible deniability requires looping in Swiss security discreetly.",
                                "DIPLOMATIC",
                                "plausible deniability",
                                "geneva-attache-parley",
                                "Hale's eyes flicker with grudging respect, buying you precious minutes to reach Swiss Attaché Lukas Meyer before the sedan clears the avenue."
                        ),
                        new AdventureChoiceDto(
                                "tail-embassy-sedan",
                                "Sair pelos fundos para seguir o sedã e identificar a mensageira",
                                "Spare me the counter-accusations, Hale. I'll leave you to your champagne while I shadow the courier who just stepped into your embassy sedan.",
                                "ANALYTICAL",
                                "shadow the courier",
                                "geneva-cipher-reveal",
                                "You slip down the wet stone steps and catch a waiting cab just as the black sedan turns toward the dimly lit arcades of Rue du Rhône."
                        ),
                        new AdventureChoiceDto(
                                "press-hale-leverage",
                                "Pressionar Hale sobre a cláusula vazada e rastrear o ponto de entrega",
                                "Then let's settle this before midnight strikes — whoever is waiting in that sedan is carrying the second half of the cipher, and I intend to meet them first.",
                                "ASSERTIVE",
                                "before midnight strikes",
                                "geneva-cipher-reveal",
                                "Hale's polished mask slips for an instant; he reaches for his encrypted phone, confirming the courier is headed straight to the exchange point."
                        )
                ),
                false, null, cover, hale
        ));

        // ACT III-A
        n.put("geneva-cipher-reveal", new AdventureNodeDto(
                "geneva-cipher-reveal",
                "Act III: The Second Half of the Key",
                "Rue du Rhône Watchmaker's Arcade",
                "Syndicate Courier 'Vesper'",
                "Rain drums on the glass arcade roof as you corner the trench-coated courier beside a shuttered horology shop. When you hold up Natalia's brass micro-cipher, Vesper lowers her umbrella and laughs softly—revealing the true twist of Operation Black Mirror. 'You still think Hale is a greedy traitor?' she murmurs. 'My employers in Vienna own him over a buried 2019 intelligence disaster; his encrypted ledger names the entire European ring—including the people who sent your envoy here.'",
                "Hale isn't selling the treaty for money — his encrypted ledger names the entire European ring.",
                List.of(
                        new AdventureChoiceDto(
                                "flip-vesper-immunity",
                                "Oferecer imunidade negociada a Vesper em troca da chave completa e da confirmação",
                                "If your Vienna handlers are already cleaning house, a courier is the first asset they'll burn. Hand over your half of the key now in exchange for negotiated immunity and safe passage.",
                                "DIPLOMATIC",
                                "negotiated immunity",
                                "geneva-consulate-briefing",
                                "Vesper weighs the odds for three tense seconds, then slides the matching cipher sleeve across the marble counter—unlocking Hale's full ledger."
                        ),
                        new AdventureChoiceDto(
                                "clone-cipher-silently",
                                "Usar o leitor ótico para clonar o registro cifrado e deixar a armadilha disparar",
                                "Don't waste my time with syndicate mind games. Put the drive on the ledge — I'll clone the ledger right here so your handlers still swallow our canary clause at midnight.",
                                "ANALYTICAL",
                                "clone the ledger",
                                "geneva-safe-house",
                                "With the second key mirrored in seconds, your receiver pings live: the syndicate has just transmitted the watermarked canary clause verbatim!"
                        )
                ),
                false, null, cover, vesper
        ));

        // ACT III-B
        n.put("geneva-attache-parley", new AdventureNodeDto(
                "geneva-attache-parley",
                "Act III: The Swiss Backchannel",
                "Swiss Foreign Ministry Study",
                "Swiss Attaché Lukas Meyer",
                "Inside a cedar-paneled study away from the ballroom microphones, Attaché Lukas Meyer unlocks a red diplomatic folder and lays three flight manifests across the desk. The revelation upends everything you assumed: the guest terminal breach traces to an old Vienna shadow file held over Hale's head for five years. 'Hale is both culprit and hostage,' Meyer explains grimly. 'If you arrest him sloppily, the true architect in Vienna simply erases the ledger before sunrise.'",
                "Hale is both culprit and hostage — arrest him sloppily and the architect in Vienna erases the ledger.",
                List.of(
                        new AdventureChoiceDto(
                                "authorize-joint-wiretap",
                                "Autorizar interceptação conjunta com a polícia federal suíça para capturar o livro-razão",
                                "Then we don't spook the network prematurely. Issue a joint intercept warrant on Hale's diplomatic channel so we capture the decrypted ledger the instant he transmits.",
                                "ANALYTICAL",
                                "joint intercept warrant",
                                "geneva-safe-house",
                                "Meyer signs the emergency authorization immediately; minutes later, the intercept console lights up with Hale's live midnight coordinates."
                        ),
                        new AdventureChoiceDto(
                                "warn-natalia-trap",
                                "Avisar Natalia imediatamente sobre a conexão com Viena para proteger sua cobertura",
                                "Before we trigger any warrant, I need to bring Natalia into the room and protect our source — if Vienna's network is watching this summit, she's walking into crossfire.",
                                "EMPATHETIC",
                                "protect our source",
                                "geneva-consulate-briefing",
                                "Meyer nods gravely and opens the private stairwell to the secure briefing room, where Natalia is waiting with grim news of her own."
                        )
                ),
                false, null, cover, meyer
        ));

        // ACT IV-A
        n.put("geneva-consulate-briefing", new AdventureNodeDto(
                "geneva-consulate-briefing",
                "Act IV: Trust Between Spies",
                "Embassy Secure Briefing Room",
                "Envoy Natalia K.",
                "Behind soundproofed mahogany walls, Natalia finally drops her diplomatic armor. 'Vesper wasn't lying about Vienna,' she admits quietly, setting the combined cipher cylinder between you. 'The same syndicate architect ruined my brother's career in 2019—that is why I risked everything to bring you into this operation. We have twenty minutes before midnight: do we corner Hale privately at the lakeside pier, or spring a surgical trap inside the treaty chamber itself?'",
                "Twenty minutes before midnight — do we corner Hale at the lakeside pier or inside the treaty chamber?",
                List.of(
                        new AdventureChoiceDto(
                                "coordinate-pier-trap",
                                "Fechar o cerco no píer do lago para arrancar o livro-razão sem escândalo público",
                                "Keep the ambassadors out of the blast radius. We'll cut off his exit at Quai du Mont-Blanc and force Hale to hand over the full ledger before his flight crew even starts the engines.",
                                "ANALYTICAL",
                                "cut off his exit",
                                "geneva-lakeside-pier",
                                "Natalia checks the encrypted watch on her wrist and smiles fiercely. 'Clean, quiet, and surgical. Let's move.'"
                        ),
                        new AdventureChoiceDto(
                                "stage-plenary-checkmate",
                                "Usar a câmara do tratado como palco de xeque-mate diplomático controlado",
                                "Cornering a desperate man in a dark alley invites violence. Let's confront him inside the treaty chamber under public diplomatic cover where he cannot make a move without exposing himself.",
                                "DIPLOMATIC",
                                "public diplomatic cover",
                                "geneva-treaty-chamber",
                                "Natalia gathers the authentic and watermarked annexes into one slim portfolio. 'Then let's end this under the chandeliers.'"
                        )
                ),
                false, null, cover, natalia
        ));

        // ACT IV-B
        n.put("geneva-safe-house", new AdventureNodeDto(
                "geneva-safe-house",
                "Act IV: The Decrypted Ledger",
                "Geneva Lakeside Safe House",
                "Envoy Natalia K.",
                "Amber text cascades across the decryption screen as Hale's canary trap triggers across two encrypted relays at once. Natalia leans over your shoulder, breathless: 'We have him! The ledger links Hale directly to a covert broker operating out of Palais Coburg in Vienna—and Hale just left the ballroom heading for the waterfront.' Meanwhile, the final treaty text is due to be locked in the plenary chamber in fifteen minutes.",
                "The canary clause triggered — Hale's ledger points straight to Vienna, and he's heading for the waterfront!",
                List.of(
                        new AdventureChoiceDto(
                                "intercept-hale-pier",
                                "Interceptar Hale diretamente no píer antes que ele apague a chave mestra",
                                "Lock the decrypted backup on our server and come with me — I'm going to confront him directly on the pier before he wipes the master cipher drive.",
                                "ASSERTIVE",
                                "confront him directly",
                                "geneva-lakeside-pier",
                                "You sprint into the silver rain toward Quai du Mont-Blanc, arriving seconds before Hale's embassy sedan pulls up to the water's edge."
                        ),
                        new AdventureChoiceDto(
                                "lock-treaty-chamber",
                                "Retornar à câmara do tratado para selar o texto autêntico e encurralar Hale diante da mesa",
                                "A dead or fleeing spy doesn't save the treaty. Let's return to the plenary hall, seal the final draft, and dismantle Hale's leverage on official ground.",
                                "DIPLOMATIC",
                                "seal the final draft",
                                "geneva-treaty-chamber",
                                "Natalia locks the verified drive inside her coat; within five minutes, you step into the treaty chamber just as Hale reaches for the ceremonial pen."
                        )
                ),
                false, null, cover, natalia
        ));

        // ACT V-A (Climax A)
        n.put("geneva-lakeside-pier", new AdventureNodeDto(
                "geneva-lakeside-pier",
                "Act V: Midnight at Quai du Mont-Blanc",
                "Quai du Mont-Blanc, Geneva",
                "Deputy Director Hale",
                "Streetlights shimmer across wet cobblestones as your intercept cuts off the embassy sedan beside the dark lake. Cornered with nowhere left to run, Hale adjusts his trench coat with chilling poise. 'Impressive footwork—you even caught the Vienna thread,' he concedes softly. 'Yet if you turn this pier into a public arrest, the summit collapses before dawn and my handlers vanish into thin air. Name your terms.'",
                "If you make this arrest public, the summit collapses before dawn. Name your terms.",
                List.of(
                        new AdventureChoiceDto(
                                "silent-extraction-treaty",
                                "Exigir a entrega do livro-razão cifrado e sua renúncia imediata em silêncio",
                                "The summit won't collapse, Hale — because you're resigning for medical reasons tonight after surrendering the encrypted ledger and cooperating against Vienna.",
                                "DIPLOMATIC",
                                "surrendering the encrypted ledger",
                                "espionage-shadow-victory",
                                "Realizing every exit is sealed, Hale exhales slowly and places the cipher drive into your palm without a single witness noticing."
                        ),
                        new AdventureChoiceDto(
                                "full-tribunal-disclosure",
                                "Recusar acordos secretos e entregar todas as provas ao tribunal independente",
                                "Backroom bargains are precisely how shadow syndicates survive. Every decrypted page is already queued for the independent oversight tribunal — step away from the car.",
                                "ANALYTICAL",
                                "independent oversight tribunal",
                                "espionage-tribunal-ending",
                                "Blue lights silently close off both ends of the quay as Swiss federal investigators secure Hale and seal the evidence chain."
                        ),
                        new AdventureChoiceDto(
                                "cut-quiet-exile-deal",
                                "Recuperar apenas a emenda do tratado e permitir que Hale desapareça sem processo",
                                "Give me the treaty addendum right now and you can disappear without a trace before morning — I won't burn the whole diplomatic corps to chase Vienna.",
                                "EMPATHETIC",
                                "disappear without a trace",
                                "espionage-exile-compromise",
                                "Hale hands over the treaty file with a ghost of a smile and vanishes into the Alpine mist, taking half the Vienna ledger with him."
                        ),
                        new AdventureChoiceDto(
                                "draw-weapon-rashly",
                                "Partir para a ameaça direta exigindo a maleta no grito diante da rua",
                                "Enough games, Hale! Drop the briefcase now before I shout your treason across the entire waterfront!",
                                "ASSERTIVE",
                                "drop the briefcase now",
                                "espionage-blown-cover",
                                "Your loud threat spooks Hale's driver into flooring the accelerator — the sedan swerves into the fog, taking the master drive and leaving you empty-handed."
                        )
                ),
                false, null, cover, hale
        ));

        // ACT V-B (Climax B)
        n.put("geneva-treaty-chamber", new AdventureNodeDto(
                "geneva-treaty-chamber",
                "Act V: Checkmate Under the Chandeliers",
                "Treaty Signing Chamber, Geneva",
                "Deputy Director Hale",
                "Minutes before midnight, ambassadors settle around the horseshoe table while Hale prepares to initial Annex Four. You glide beside his chair and place the watermarked canary page directly over his briefing folio. Hale's gaze freezes on the hidden phrase, his whisper sharp as broken glass: 'Expose me in front of twelve delegations, and three allied capitals walk out tonight. How smoothly do you intend to play this last move?'",
                "Expose me in front of twelve delegations and three capitals walk out tonight. What is your final move?",
                List.of(
                        new AdventureChoiceDto(
                                "quiet-resignation-ultimatum",
                                "Impor renúncia silenciosa imediata e entrega da chave sob proteção diplomática",
                                "I don't need a spectacle, Hale. Initial the authentic draft, hand Natalia the cipher drive under the table, and tender a quiet resignation tonight — or I read the canary intercept aloud.",
                                "DIPLOMATIC",
                                "quiet resignation tonight",
                                "espionage-shadow-victory",
                                "Checkmated in plain sight, Hale signs the genuine text with a steady hand and slips the encrypted drive into Natalia's folio."
                        ),
                        new AdventureChoiceDto(
                                "invoke-swiss-oversight",
                                "Acionar formalmente o protocolo de auditoria suíço colocando a fraude em ata",
                                "Accountability matters more than polished appearances. I am asking the Swiss chair to pause ratification and place it on the record for formal tribunal inquiry.",
                                "ANALYTICAL",
                                "place it on the record",
                                "espionage-tribunal-ending",
                                "A stunned silence sweeps the hall as Attaché Meyer confirms the forensic logs, securing both the treaty and an international indictment."
                        ),
                        new AdventureChoiceDto(
                                "defer-vote-buy-time",
                                "Pedir adiamento técnico da votação para ganhar tempo sem confrontar Hale",
                                "Let's not force a showdown tonight — I'll ask the chair to postpone the final vote until tomorrow so everyone can cool off.",
                                "CASUAL",
                                "postpone the final vote",
                                "espionage-exile-compromise",
                                "The delay saves the treaty from immediate sabotage, yet Hale uses the overnight recess to vanish across the border before dawn."
                        ),
                        new AdventureChoiceDto(
                                "accuse-delegations-wildly",
                                "Acusar publicamente várias delegações sem apresentar a prova documental",
                                "Stop the signing right now! Half this delegation is compromised from within and Deputy Director Hale is leading a syndicate coup!",
                                "ASSERTIVE",
                                "compromised from within",
                                "espionage-blown-cover",
                                "Without laying the evidentiary proof first, your outburst sparks an immediate diplomatic walkout—handing Hale the exact chaos he needed to escape."
                        )
                ),
                false, null, cover, hale
        ));

        // ACT VI (4 Terminal Endings)
        n.put("espionage-shadow-victory", new AdventureNodeDto(
                "espionage-shadow-victory",
                "Resolution: Ghosts of Geneva",
                "Lake Geneva Dawn",
                "Envoy Natalia K.",
                "At 8:00 AM, twelve ambassadors ratify the cybersecurity treaty unanimously while Deputy Director Hale quietly boards an escorted flight home. Beside the sunlit quay, Envoy Natalia K. taps the decrypted Geneva ledger tucked safely in her coat. 'Not a single headline, and the treaty holds—yet Hale's ciphers point straight to Palais Coburg in Vienna. Rest well; our real work has only just begun.'",
                "Textbook execution — not a single headline, and Hale's ledger already points us toward Vienna.",
                List.of(), true, "VICTORY_DEAL", cover, natalia
        ));

        n.put("espionage-tribunal-ending", new AdventureNodeDto(
                "espionage-tribunal-ending",
                "Resolution: The Geneva Indictment",
                "International Tribunal Steps",
                "Envoy Natalia K.",
                "Your refusal to hide behind backroom deals triggered coordinated dawn raids across four European capitals. Though the summit stretched an extra week under fierce scrutiny, the cybersecurity treaty emerged fortified by binding oversight rules—and Hale's testimony laid bare the shadow network's trail to Vienna. Integrity and forensic discipline carried the night.",
                "You chose institutional accountability over convenience — well played.",
                List.of(), true, "DIPLOMATIC_SUCCESS", cover, natalia
        ));

        n.put("espionage-exile-compromise", new AdventureNodeDto(
                "espionage-exile-compromise",
                "Resolution: An Uneasy Truce",
                "Geneva Train Concourse",
                "Envoy Natalia K.",
                "The cybersecurity treaty survives intact, sparing the embassy an explosive scandal before dawn. Yet Hale's silent escape across the border leaves the Vienna syndicate intact and forewarned—meaning the next diplomatic summit will be far more treacherous. Sometimes survival buys time without settling the score.",
                "The treaty held, though letting Hale slip away means we will meet his masters again.",
                List.of(), true, "EXILE_COMPROMISE", cover, natalia
        ));

        n.put("espionage-blown-cover", new AdventureNodeDto(
                "espionage-blown-cover",
                "Resolution: Cover Compromised",
                "Geneva Airport Gate",
                "Envoy Natalia K.",
                "Escalating before locking down procedural leverage handed Deputy Director Hale the exact pretext he needed to discredit your warning. By sunrise, the summit is suspended indefinitely and the encrypted ledger has vanished into Europe's gray markets. In high-stakes espionage, composure and verifiable proof always outlast volume.",
                "Never show your hand before securing airtight leverage.",
                List.of(), true, "DEAD_END", cover, hale
        ));
        return n;
    }

    // =========================================================================
    // 7. HORROR & PSYCHOLOGICAL THRILLER (B1) — THE HOUSE THAT REMEMBERS
    // =========================================================================
    private static Map<String, AdventureNodeDto> buildHorrorNodes() {
        String cover = "/images/adventures/covers/adv-house-that-remembers.jpg";
        String hollis = "/images/adventures/characters/arthur-finch.jpg";
        String eleanor = "/images/adventures/characters/elena-vance.jpg";
        String pendelton = "/images/adventures/characters/dr-arthur-pendelton.jpg";
        String davies = "/images/adventures/characters/officer-davies.jpg";
        Map<String, AdventureNodeDto> n = new LinkedHashMap<>();

        // ACT I (Scene 1)
        n.put("manor-foyer-tape", new AdventureNodeDto(
                "manor-foyer-tape",
                "Act I: The 1984 Cassette",
                "Blackwood Manor Foyer",
                "Caretaker Mr. Hollis",
                "Silver Highland fog presses against the tall Victorian windows of Blackwood Manor, and the old grandfather clock ticks painfully slow. On the dusty oak table sits a battered cassette recorder holding a tape dated 1984—with YOUR full name written neatly across the label in blue ink. Before you can press play, elderly caretaker Mr. Hollis steps from the shadows gripping a flickering lantern. 'Please, do not play Side B,' he whispers, 'and whatever knocks upstairs, stay away from the locked attic door.'",
                "Do not play Side B, and whatever you hear upstairs, stay away from the locked attic door.",
                List.of(
                        new AdventureChoiceDto(
                                "question-hollis-calmly",
                                "Conversar com calma com o Sr. Hollis para entender por que ele está apavorado",
                                "You look genuinely shaken, Mr. Hollis. Please tell me honestly — why is my name written on a cassette tape from 1984?",
                                "EMPATHETIC",
                                "tell me honestly",
                                "manor-parlor-side-a",
                                "Hollis lets out a shaky breath and leads you into the parlor, setting an antique brass key beside the cassette player."
                        ),
                        new AdventureChoiceDto(
                                "play-side-a-together",
                                "Propor ouvir o Lado A juntos buscando uma explicação racional",
                                "Let's stay calm and listen to Side A together — there must be a logical explanation for why my late aunt left this tape for me.",
                                "ANALYTICAL",
                                "logical explanation",
                                "manor-parlor-side-a",
                                "Hollis nods reluctantly and follows you to the fireplace as the cassette wheels begin to turn with a dry, haunting hiss."
                        ),
                        new AdventureChoiceDto(
                                "climb-stairs-immediately",
                                "Ignorar o aviso e subir a escadaria imediatamente em direção ao sótão",
                                "I am not afraid of ghosts or old stories, Mr. Hollis — I'm going upstairs right now to see what is behind that door!",
                                "ASSERTIVE",
                                "not afraid of ghosts",
                                "manor-dark-corridor",
                                "Halfway up the grand staircase, every chandelier bulb blinks twice and dies—leaving you in freezing darkness as slow footsteps echo behind the wall."
                        )
                ),
                false, null, cover, hollis
        ));

        // ACT II-A
        n.put("manor-parlor-side-a", new AdventureNodeDto(
                "manor-parlor-side-a",
                "Act II: Voices on Side A",
                "Blackwood Manor Parlor",
                "Aunt Eleanor (1984 Tape)",
                "Rain crackles through the tiny speaker before your late Aunt Eleanor's warm, steady voice fills the cold parlor. 'If you are listening to this, I am already gone—and the house still remembers what happened in the winter of 1984,' she says. 'My locked diaries are hidden in the attic cedar chest, and the spare brass key hangs beside the cellar generator.' Suddenly, a heavy metallic clunk echoes from beneath the floorboards and every light in the manor cuts out!",
                "My locked diaries are in the attic, and the spare key hangs beside the cellar generator.",
                List.of(
                        new AdventureChoiceDto(
                                "descend-to-cellar",
                                "Descer primeiro ao porão para verificar o gerador e pegar a chave reserva",
                                "Someone—or something—just tripped the power. Let's go down to check the generator and grab that spare key before we head upstairs.",
                                "ANALYTICAL",
                                "check the generator",
                                "cellar-flickering-generator",
                                "You follow the cold stone steps downward as a faint smell of diesel oil rises through the dark cellar archway."
                        ),
                        new AdventureChoiceDto(
                                "search-attic-by-candle",
                                "Acender velas e subir direto ao sótão para encontrar os diários trancados",
                                "We already have Hollis's lantern and key. Let's go upstairs now and find the diary before whatever cut the power gets there first.",
                                "ASSERTIVE",
                                "find the diary",
                                "attic-locked-diaries",
                                "Candle shadows stretch like fingers across the wallpaper as you climb toward the creaking attic door."
                        )
                ),
                false, null, cover, eleanor
        ));

        // ACT II-B
        n.put("manor-dark-corridor", new AdventureNodeDto(
                "manor-dark-corridor",
                "Act II: Whispers Behind the Wallpaper",
                "Upper Gallery Corridor",
                "Caretaker Mr. Hollis",
                "A freezing draft sweeps down the dark upstairs gallery, carrying a faint whispering voice that seems to come straight out of the wooden walls! Your pulse races until Mr. Hollis hurries up the stairs with a battery flashlight, his face pale beneath the beam. 'The cellar generator just shut off—and look at the brass keyhole on the attic door,' he gasps. 'There are fresh scratches on it from tonight!'",
                "The cellar generator just shut off, and there are fresh scratches on the attic keyhole!",
                List.of(
                        new AdventureChoiceDto(
                                "restore-cellar-power",
                                "Descer ao porão para religar o gerador e ver quem cortou a energia",
                                "Hold on—ghosts don't leave fresh scratches on brass locks. Let's fix the power first and see who tampered with the cellar generator.",
                                "ANALYTICAL",
                                "fix the power first",
                                "cellar-flickering-generator",
                                "Your calm logic steadies Hollis's nerves; together you hurry down the narrow stone steps into the humming dark below."
                        ),
                        new AdventureChoiceDto(
                                "unlock-attic-with-hollis",
                                "Abrir a porta do sótão junto com o Sr. Hollis antes que alguém suma com as provas",
                                "Stay right beside me with that flashlight, Mr. Hollis — if someone tried to break into the attic tonight, whatever my aunt hid there is still inside!",
                                "EMPATHETIC",
                                "stay right beside me",
                                "attic-locked-diaries",
                                "Hollis hands you his heavy key ring; with a rusted groan, the attic door swings open into the freezing rafters."
                        )
                ),
                false, null, cover, hollis
        ));

        // ACT III-A
        n.put("cellar-flickering-generator", new AdventureNodeDto(
                "cellar-flickering-generator",
                "Act III: The Flickering Generator",
                "Blackwood Stone Cellar",
                "Caretaker Mr. Hollis",
                "You pull the heavy lever and the old diesel generator coughs back to life, bathing the damp stone cellar in shaky yellow light. Then your eyes freeze on the concrete floor beside the fuse box: fresh muddy bootprints—and a modern black audio cable spliced into an old cassette deck wired straight into the manor's heating vents! The 'haunting' voices echoing through Blackwood Manor aren't ghosts at all; someone inside this house is playing recordings to scare you out!",
                "Fresh muddy bootprints and an audio cable wired into the vents — someone is staging the haunting!",
                List.of(
                        new AdventureChoiceDto(
                                "follow-hidden-wiring",
                                "Seguir o cabo escondido até a ala leste para flagrar o responsável",
                                "Look at this cable running up toward the east wing. Let's follow the cable quietly and see who is hiding behind the walls of this house.",
                                "ANALYTICAL",
                                "follow the cable",
                                "east-wing-study-twist",
                                "Tracing the black wire behind a loose tapestry leads you to a narrow hidden stair—and the warm glow of a desk lamp."
                        ),
                        new AdventureChoiceDto(
                                "flip-side-b-now",
                                "Virar a fita de 1984 agora mesmo e ouvir o Lado B que o Sr. Hollis temia",
                                "Now we know the ghosts are fake—which means my aunt's warning was about a real person! Let's listen to Side B right now and find out who!",
                                "ASSERTIVE",
                                "listen to side b",
                                "tape-side-b-revelation",
                                "Hollis swallows hard and switches off the vent cable as you flip the 1984 cassette and press play."
                        )
                ),
                false, null, cover, hollis
        ));

        // ACT III-B
        n.put("attic-locked-diaries", new AdventureNodeDto(
                "attic-locked-diaries",
                "Act III: The Locked Attic Diaries",
                "Blackwood Manor Attic",
                "Aunt Eleanor (1984 Tape)",
                "Beneath dusty white sheets stands a cedar trunk packed with Aunt Eleanor's leather diaries from 1984 to last autumn. Your hands shake as you read the final entry, written just weeks before her death: 'He told the whole village I was losing my mind after the 1984 fire. That is the real reason I invited you here—not to sort old furniture, but to hear Side B and save our estate before he destroys the original will!' Out in the corridor, heavy footsteps stop right outside the attic door.",
                "I invited you here to hear Side B and save our estate before he destroys the original will!",
                List.of(
                        new AdventureChoiceDto(
                                "play-side-b-whisper",
                                "Ouvir o Lado B em volume bem baixo para saber o nome do culpado",
                                "Keep the volume low, Mr. Hollis — we need to hear the whole truth on Side B before we open that door.",
                                "ANALYTICAL",
                                "hear the whole truth",
                                "tape-side-b-revelation",
                                "You press your ear close to the little speaker as Eleanor's urgent final recording reveals a name you never expected."
                        ),
                        new AdventureChoiceDto(
                                "slip-through-east-door",
                                "Escapar pela pequena porta de serviço ligada à ala leste",
                                "Someone is listening right outside in the hall. Let's take the servant stairs into the east wing and see who broke into the house.",
                                "DIPLOMATIC",
                                "take the servant stairs",
                                "east-wing-study-twist",
                                "You slip silently through the low wooden panel behind the bookshelves, emerging into a warm, candlelit study that should have been empty for forty years."
                        )
                ),
                false, null, cover, eleanor
        ));

        // ACT IV-A
        n.put("tape-side-b-revelation", new AdventureNodeDto(
                "tape-side-b-revelation",
                "Act IV: The Truth on Side B",
                "Upper Landing Alcove",
                "Aunt Eleanor (1984 Tape)",
                "On Side B, Aunt Eleanor's voice is older, tired, and heartbreakingly clear—recorded years later over the old 1984 cassette so nobody would ever check it. 'My dear, our family solicitor Dr. Pendelton forged the 1984 estate deed and used the old heating pipes to frighten away every witness,' she whispers. 'He only let you come tonight because the bank requires your signature on a release form before dawn—the true will is hidden behind my attic portrait!'",
                "Dr. Pendelton forged the 1984 deed — the true will is hidden behind my attic portrait!",
                List.of(
                        new AdventureChoiceDto(
                                "ambush-pendelton-with-proof",
                                "Pegar o testamento original atrás do retrato e desmascarar Pendelton no ato",
                                "So that's why Pendelton looked so eager for me to stay alone tonight! Let's grab the real will behind the portrait and catch him red-handed.",
                                "ANALYTICAL",
                                "catch him red-handed",
                                "manor-portrait-climax",
                                "You hurry back to the gilt portrait just as the brass latch clicks—Dr. Pendelton steps inside carrying a heavy fireplace poker."
                        ),
                        new AdventureChoiceDto(
                                "signal-constable-davies",
                                "Acionar a polícia do vilarejo e levar a fita e o diário até o portão",
                                "We have Eleanor's tape and diaries—we don't need to fight him alone in the dark. Let's call the village police and meet Constable Davies in the courtyard!",
                                "DIPLOMATIC",
                                "call the village police",
                                "manor-courtyard-standoff",
                                "Hollis dials the village station on the emergency landline while you race down the back staircase toward the misty iron gates."
                        )
                ),
                false, null, cover, eleanor
        ));

        // ACT IV-B
        n.put("east-wing-study-twist", new AdventureNodeDto(
                "east-wing-study-twist",
                "Act IV: The Uninvited Guest",
                "Sealed East Wing Study",
                "Estate Solicitor Dr. Pendelton",
                "Inside the supposedly abandoned east wing, a fresh teacup steams beside a pile of legal papers dated 1984—and a cassette microphone linked to the hallway vents. Before you can step back, your late aunt's suave solicitor, Dr. Pendelton, steps cleanly out of the shadows with a cold, polite smile. 'Ah. Eleanor always hoped you would be cleverer than the rest,' he murmurs, lifting a heavy iron poker. 'Sign the estate release quietly, and you can walk off these moors before the fog hides everything.'",
                "Sign the estate release quietly, and you can walk off these moors before dawn.",
                List.of(
                        new AdventureChoiceDto(
                                "stall-pendelton-calmly",
                                "Ganhar tempo confrontando Pendelton sobre o testamento atrás do retrato",
                                "You staged every whisper in this house, didn't you, Doctor? Before I sign anything, explain the forged will from 1984—and why you're so afraid of Eleanor's portrait.",
                                "DIPLOMATIC",
                                "explain the forged will",
                                "manor-portrait-climax",
                                "Your unexpected question makes Pendelton hesitate just long enough for Hollis to slip behind him and lead you toward the portrait gallery!"
                        ),
                        new AdventureChoiceDto(
                                "bolt-to-front-courtyard",
                                "Aproveitar a abertura, pegar a fita e correr para o pátio gritando por ajuda",
                                "Get out of my way, Pendelton! The whole village is going to hear what you did to my aunt!",
                                "ASSERTIVE",
                                "out of my way",
                                "manor-courtyard-standoff",
                                "You knock a wooden chair into his path and sprint down the grand staircase into the swirling Highland fog just as blue car lights crest the hill!"
                        )
                ),
                false, null, cover, pendelton
        ));

        // ACT V-A (Climax A)
        n.put("manor-portrait-climax", new AdventureNodeDto(
                "manor-portrait-climax",
                "Act V: Behind the Portrait Frame",
                "Blackwood Portrait Gallery",
                "Estate Solicitor Dr. Pendelton",
                "Amber candlelight flickers across Aunt Eleanor's painted eyes as you pull the sealed 1984 original will from behind the gilded frame. Dr. Pendelton's polite mask cracks completely—he lunges toward the wall switchboard to plunge the gallery into pitch blackness and burn the envelope. From the balcony below, Mr. Hollis shouts that Constable Davies's patrol car has just reached the front gates!",
                "Give me that envelope! Nobody in this village will ever believe a ghost story!",
                List.of(
                        new AdventureChoiceDto(
                                "broadcast-side-b-intercom",
                                "Conectar o Lado B no sistema de tubos da casa para que todos ouçam a confissão",
                                "You forgot you wired your own cassette deck into the vents, Pendelton! Hollis, connect Side B and play it through the house right now!",
                                "ANALYTICAL",
                                "play it through the house",
                                "horror-mystery-solved",
                                "Eleanor's clear, unmistakable voice booms through every vent just as Constable Davies bursts through the front doors—freezing Pendelton in his tracks!"
                        ),
                        new AdventureChoiceDto(
                                "flood-hallway-with-lights",
                                "Ligar todos os disjuntores do corredor e anunciar que a polícia já entrou",
                                "Hollis, throw the main breaker and turn on every light in this hallway! Constable Davies is already coming up the stairs!",
                                "DIPLOMATIC",
                                "turn on every light",
                                "horror-dawn-relief",
                                "Blinding electric light floods the gallery; caught holding the forged deed in plain sight, Pendelton drops the iron poker and surrenders!"
                        ),
                        new AdventureChoiceDto(
                                "barter-for-safe-exit",
                                "Negociar para sair ileso levando apenas o testamento sem denunciar Pendelton",
                                "Put the poker down and let us walk out of here with the original will — if you run right now, I won't stop you.",
                                "CASUAL",
                                "let us walk out",
                                "horror-exile-compromise",
                                "Pendelton weighs the approaching sirens, grabs his forged ledger, and slips out the east garden door into the Highland mist."
                        ),
                        new AdventureChoiceDto(
                                "fight-pendelton-in-dark",
                                "Avançar no escuro para arrancar o ferro das mãos de Pendelton sozinho",
                                "Drop that right now, Pendelton — I'll handle you myself without waiting for the police!",
                                "ASSERTIVE",
                                "drop that right now",
                                "horror-trapped-ending",
                                "Pendelton slams the breaker shut; in the sudden blackness, he shoves you back into the attic and bolts the heavy oak door from outside!"
                        )
                ),
                false, null, cover, pendelton
        ));

        // ACT V-B (Climax B)
        n.put("manor-courtyard-standoff", new AdventureNodeDto(
                "manor-courtyard-standoff",
                "Act V: Fog on the Moor",
                "Blackwood Manor Courtyard",
                "Constable Davies",
                "Blue patrol lights slice through the freezing mist as you burst out of the manor clutching the 1984 cassette and Eleanor's diary. Seconds later, Dr. Pendelton strides calmly onto the gravel drive, speaking smoothly to Constable Davies: 'Thank goodness you arrived, officer! This poor visitor had a terrible panic attack in the storm and broke into my private office.' Constable Davies turns his flashlight squarely toward you: 'Hold on—both of you stop and tell me what is really going on here!'",
                "Both of you stop right there — tell me clearly what is really going on in this house!",
                List.of(
                        new AdventureChoiceDto(
                                "present-tape-and-diary",
                                "Entregar a fita e o diário com calma ao policial para que ele ouça o Lado B",
                                "Constable, please listen to this tape and read my aunt's diary — Dr. Pendelton wired speakers into the cellar vents to hide a forged 1984 will!",
                                "ANALYTICAL",
                                "listen to this tape",
                                "horror-mystery-solved",
                                "Constable Davies presses play on Side B right under the patrol headlights; as Eleanor's voice describes the cellar wiring, Pendelton's face turns ash-white!"
                        ),
                        new AdventureChoiceDto(
                                "corroborate-with-hollis",
                                "Pedir que o Sr. Hollis confirme a história e mostre a ligação clandestina no porão",
                                "Don't just take my word for it, officer — ask Mr. Hollis and check the cellar generator right now. You'll find fresh bootprints and the hidden microphone!",
                                "EMPATHETIC",
                                "take my word for it",
                                "horror-dawn-relief",
                                "Stepping bravely into the light, Mr. Hollis confirms every detail and leads the constable straight to the cellar evidence."
                        ),
                        new AdventureChoiceDto(
                                "hand-over-keys-leave",
                                "Evitar confusão à noite e pedir apenas para ir embora em segurança",
                                "Look, officer, let's keep this quiet tonight — I just want to take my aunt's cassette, leave the manor keys, and drive back to the hotel safely.",
                                "DIPLOMATIC",
                                "keep this quiet tonight",
                                "horror-exile-compromise",
                                "Constable Davies escorts you safely off the estate, yet by morning Dr. Pendelton has vanished—leaving the legal battle unresolved."
                        ),
                        new AdventureChoiceDto(
                                "shout-wildly-at-constable",
                                "Gritar nervosamente acusando Pendelton de ser um fantasma sem mostrar provas",
                                "Arrest him right now! He is the ghost in the walls and the whole house is trying to trap me!",
                                "ASSERTIVE",
                                "he is the ghost",
                                "horror-trapped-ending",
                                "Sounding frantic in the dark storm plays straight into Pendelton's lie—giving him the distraction he needs to slip back inside and destroy the original will!"
                        )
                ),
                false, null, cover, davies
        ));

        // ACT VI (4 Terminal Endings)
        n.put("horror-mystery-solved", new AdventureNodeDto(
                "horror-mystery-solved",
                "Resolution: Shadows Unmasked",
                "Blackwood Manor Gates at Dawn",
                "Caretaker Mr. Hollis",
                "As golden morning light melts the Highland fog, Constable Davies escorts a silent Dr. Pendelton to the patrol car while Aunt Eleanor's true 1984 will is sealed safely as evidence. Blackwood Manor was never haunted by spirits—it was holding onto a forgotten truth until someone brave and clear-headed finally listened to Side B. Mr. Hollis smiles warmly for the first time all night.",
                "Thank heavens you kept a cool head — your aunt's house is finally at peace.",
                List.of(), true, "VICTORY_DEAL", cover, hollis
        ));

        n.put("horror-dawn-relief", new AdventureNodeDto(
                "horror-dawn-relief",
                "Resolution: Sunlight in the Attic",
                "Blackwood Courtyard",
                "Caretaker Mr. Hollis",
                "Switching on the lights and trusting solid proof shattered forty years of manufactured fear in a single night. With the cellar speakers disconnected and the forged papers exposed, the tall Victorian rooms suddenly feel bright and welcoming again. You tuck the 1984 cassette safely into your coat pocket as birds sing over the hills.",
                "Fear always fades the moment you switch on the lights!",
                List.of(), true, "DIPLOMATIC_SUCCESS", cover, hollis
        ));

        n.put("horror-exile-compromise", new AdventureNodeDto(
                "horror-exile-compromise",
                "Resolution: Escape from the Fog",
                "Highland Road at Sunrise",
                "Caretaker Mr. Hollis",
                "You made it safely off the misty grounds with Aunt Eleanor's 1984 cassette intact, yet Dr. Pendelton slipped away into the moors before the authorities could seal the east wing. The manor's secret is finally out in the open, though proving the estate's history in court will take months of hard work.",
                "You escaped unharmed, though Pendelton left plenty of unfinished business behind.",
                List.of(), true, "EXILE_COMPROMISE", cover, hollis
        ));

        n.put("horror-trapped-ending", new AdventureNodeDto(
                "horror-trapped-ending",
                "Resolution: Until Morning Light",
                "Locked Attic Room",
                "Caretaker Mr. Hollis",
                "You spend a freezing, sleepless night listening to wind rattle the rafters until Mr. Hollis pries the rusted attic bolt open at sunrise. Downstairs, the east wing fireplace holds only fresh gray ash—and Dr. Pendelton is already miles away. Next time, let calm evidence guide you through the dark.",
                "Calm thinking beats panic — let's try again and keep the evidence safe!",
                List.of(), true, "DEAD_END", cover, hollis
        ));
        return n;
    }

    // =========================================================================
    // 8. ROMANCE & DRAMA (A2) — LETTERS WE NEVER SENT
    // =========================================================================
    private static Map<String, AdventureNodeDto> buildRomanceNodes() {
        String cover = "/images/adventures/covers/adv-letters-never-sent.jpg";
        String clara = "/images/adventures/characters/barista-aoife.jpg";
        String henri = "/images/adventures/characters/conductor-franz.jpg";
        String conductor = "/images/adventures/characters/supervisor-reynolds.jpg";
        Map<String, AdventureNodeDto> n = new LinkedHashMap<>();

        // ACT I (Scene 1)
        n.put("rainy-bookshop-reunion", new AdventureNodeDto(
                "rainy-bookshop-reunion",
                "Act I: Rain on the Bookshop Glass",
                "Rue des Écoles Bookshop, Paris",
                "Clara",
                "Soft evening rain taps against the warm glass window of a tiny Paris bookshop. You open a second-hand novel—and five handwritten letters tied with blue ribbon fall onto the wooden table. Every envelope has the same name on it, and none of them have stamps. Suddenly, a familiar voice stops right behind your chair: 'Wait... is that really you? After five whole years?'",
                "Wait... is that really you? After five whole years?",
                List.of(
                        new AdventureChoiceDto(
                                "warm-honest-greeting",
                                "Sorrir com carinho e convidá-la para sentar e tomar um chá",
                                "Clara! I can't believe it's you. It is so good to see you again — would you like to sit down and have a warm cup of tea?",
                                "EMPATHETIC",
                                "so good to see you",
                                "bookshop-old-letters",
                                "Clara's surprised face softens into a bright smile. She takes off her wet coat and sits right across from you."
                        ),
                        new AdventureChoiceDto(
                                "show-ribbon-letters",
                                "Mostrar as cartas amarradas com fita azul que caíram do livro",
                                "Clara, look what just fell out of this old novel — I think these are the letters we never sent before I moved to Lisbon.",
                                "DIPLOMATIC",
                                "letters we never sent",
                                "bookshop-old-letters",
                                "Clara laughs softly through shiny eyes. 'Only Paris rain could bring back our old book on the exact same night.'"
                        ),
                        new AdventureChoiceDto(
                                "nervous-shy-freeze",
                                "Admitir com timidez que ficou surpreso e sem palavras com o reencontro",
                                "Oh... hi, Clara! Sorry, I was not expecting this at all — I don't even know what to say after five years.",
                                "CASUAL",
                                "was not expecting this",
                                "bookshop-henri-memory",
                                "Clara nods gently, feeling shy too—just as kind old bookshop owner Monsieur Henri walks over with two steaming cups of tea."
                        )
                ),
                false, null, cover, clara
        ));

        // ACT II-A
        n.put("bookshop-old-letters", new AdventureNodeDto(
                "bookshop-old-letters",
                "Act II: The Blue Ribbon",
                "Bookshop Window Table",
                "Clara",
                "Golden lamp light shines on the five old envelopes between you. Clara touches the blue ribbon gently, looking both happy and a little sad. 'I kept wondering why you never wrote to me after you left Paris,' she says quietly. 'Wait—how did your letters end up inside my favorite book? Should we ask Monsieur Henri, or walk outside while the rain is light?'",
                "How did these letters end up inside my favorite book?",
                List.of(
                        new AdventureChoiceDto(
                                "walk-along-seine",
                                "Convidá-la para caminhar devagar à beira do Rio Sena conversando",
                                "I donated my old books before leaving, and I forgot the letters were inside! Would you like to walk by the river and talk for a while?",
                                "EMPATHETIC",
                                "walk by the river",
                                "seine-evening-walk",
                                "Clara smiles and opens her yellow umbrella. 'Yes—let's walk down to the Seine, just like we used to.'"
                        ),
                        new AdventureChoiceDto(
                                "ask-henri-about-book",
                                "Perguntar ao dono da livraria como aquele livro chegou ali",
                                "That is a strange coincidence! Let's ask Monsieur Henri how this book stayed on his shelf for five years.",
                                "ANALYTICAL",
                                "how this book stayed",
                                "bookshop-henri-memory",
                                "Monsieur Henri hears his name, adjusts his glasses, and walks over with a warm, knowing smile."
                        )
                ),
                false, null, cover, clara
        ));

        // ACT II-B
        n.put("bookshop-henri-memory", new AdventureNodeDto(
                "bookshop-henri-memory",
                "Act II: The Bookshop Keeper's Secret",
                "Rue des Écoles Counter",
                "Monsieur Henri",
                "Old Monsieur Henri pours hot tea into two white cups and taps the cover of the novel. 'Ah! I remember this book very well,' he says kindly. 'Five years ago, a young woman ran in here soaked by the rain and put a yellow postcard inside the back page—for a friend who left for Lisbon.' Clara blushes deeply and looks down at the table. 'You kept it on the front shelf all this time, Henri?'",
                "Five years ago, a young woman left a yellow postcard inside the back page of this very book.",
                List.of(
                        new AdventureChoiceDto(
                                "read-yellow-postcard",
                                "Abrir o fim do livro e dizer emocionado que nunca viu aquele cartão-postal",
                                "Wait—a postcard? Clara, I never saw your postcard! Let's sit at the little café next door and read it together.",
                                "EMPATHETIC",
                                "never saw your postcard",
                                "cafe-two-cups-truth",
                                "You pull a faded yellow postcard from the back cover; Clara's eyes widen as she realizes five years of silence were a mistake."
                        ),
                        new AdventureChoiceDto(
                                "step-outside-for-air",
                                "Sugerir sair para caminhar sob a chuva leve e conversar com calma",
                                "Thank you, Monsieur Henri! Clara, my heart is beating so fast — let's get some fresh air by the river and talk honestly.",
                                "CASUAL",
                                "get some fresh air",
                                "seine-evening-walk",
                                "You thank Henri warmly and step out onto the shining wet street together under one umbrella."
                        )
                ),
                false, null, cover, henri
        ));

        // ACT III-A
        n.put("seine-evening-walk", new AdventureNodeDto(
                "seine-evening-walk",
                "Act III: Lamps Along the Seine",
                "Quai des Grands Augustins, Seine",
                "Clara",
                "You share one umbrella along the quiet stone bank of the Seine while warm yellow lights dance on the dark river. Near the old stone bridge, Clara stops and finally tells you what happened five years ago. 'I didn't forget you at Gare de Lyon,' she says softly. 'My metro stopped in the tunnel for twenty minutes! When I ran onto platform six, your train was already leaving—and I thought you didn't want to wait for me.'",
                "My metro stopped for twenty minutes — when I reached platform six, your train was already gone.",
                List.of(
                        new AdventureChoiceDto(
                                "confess-your-own-fear",
                                "Confessar com sinceridade que você também achou que ela havia desistido",
                                "Oh, Clara... I stood by the train door until the very last minute! I thought you forgot me, so I was too scared to send my letters.",
                                "EMPATHETIC",
                                "thought you forgot me",
                                "cafe-two-cups-truth",
                                "Clara lets out a soft laugh mixed with relief. 'Five whole years because of one broken metro! Come on—let's get warm at that corner café.'"
                        ),
                        new AdventureChoiceDto(
                                "ask-about-her-life",
                                "Perguntar com carinho como foi a vida dela nesses cinco anos",
                                "I am so glad we finally know the truth! Now tell me about your life — what have you been doing in Paris all this time?",
                                "DIPLOMATIC",
                                "tell me about your life",
                                "seine-bridge-crossroads",
                                "Clara smiles proudly, then grows quiet as she checks the small watch on her wrist—there is big news she hasn't shared yet."
                        )
                ),
                false, null, cover, clara
        ));

        // ACT III-B
        n.put("cafe-two-cups-truth", new AdventureNodeDto(
                "cafe-two-cups-truth",
                "Act III: The Unspoken Misunderstanding",
                "Saint-Germain Corner Café",
                "Clara",
                "Inside a cozy Paris café, steam rises from two cups of hot chocolate. You open your oldest unsent letter next to Clara's faded yellow postcard—both written on the exact same rainy Tuesday five years ago! For a moment, all the old hurt melts away. Then Clara touches her train ticket nervously and whispers: 'There is something I have to tell you. I won an art job in Rome, and my night train leaves at half past nine tonight.'",
                "I won an art fellowship in Rome, and my night train leaves at half past nine tonight.",
                List.of(
                        new AdventureChoiceDto(
                                "listen-with-full-heart",
                                "Ouvir com carinho sobre o sonho dela em Roma sem pressioná-la",
                                "Tonight at nine-thirty? Wait—don't look sad! Please tell me about Rome and your art fellowship first. I want to hear everything.",
                                "EMPATHETIC",
                                "tell me about rome",
                                "cafe-honest-confession",
                                "Clara's face lights up with gratitude as she describes her paintings—while the golden café clock ticks closer to eight-thirty."
                        ),
                        new AdventureChoiceDto(
                                "offer-walk-to-station",
                                "Oferecer-se para acompanhá-la pela ponte até a estação de trem",
                                "Then we must not let you miss your train! Let me walk you to the station so we can use every minute we have left.",
                                "DIPLOMATIC",
                                "walk you to the station",
                                "seine-bridge-crossroads",
                                "You pay for the hot chocolate and step back into the quiet Paris evening, heading toward the river bridge together."
                        )
                ),
                false, null, cover, clara
        ));

        // ACT IV-A
        n.put("cafe-honest-confession", new AdventureNodeDto(
                "cafe-honest-confession",
                "Act IV: One Hour Before Nine-Thirty",
                "Candlelit Café Window",
                "Clara",
                "A small candle flickers on the wooden table as the church bells chime eight-thirty outside. Clara folds her yellow postcard carefully and looks straight across at you. 'This art fellowship in Rome is my biggest dream, and I worked so hard for it,' she says honestly. 'I waited five years to see you again, and now we only have one hour left. Please—tell me what is really in your heart.'",
                "We only have one hour left before my train to Rome. What is really in your heart?",
                List.of(
                        new AdventureChoiceDto(
                                "speak-courageously-love",
                                "Falar com o coração aberto que não quer perdê-la outra vez",
                                "I am not asking you to give up Rome, Clara — I just do not want to lose you a second time. Let's walk to the station and figure this out together!",
                                "EMPATHETIC",
                                "do not want to lose",
                                "gare-de-lyon-platform",
                                "Clara reaches across the table and squeezes your hand tightly. 'Then let's run to Gare de Lyon—together this time!'"
                        ),
                        new AdventureChoiceDto(
                                "celebrate-her-art-dream",
                                "Dizer o quanto tem orgulho do sonho dela e acompanhá-la até o relógio da estação",
                                "I am so proud of your dream, Clara! Five years ago I stayed silent, so tonight I want to stand by you and cheer for your new life in Rome.",
                                "DIPLOMATIC",
                                "proud of your dream",
                                "gare-de-lyon-clocktower",
                                "Warm tears shine in Clara's eyes as she picks up her suitcase. 'You have no idea how much those words mean to me.'"
                        )
                ),
                false, null, cover, clara
        ));

        // ACT IV-B
        n.put("seine-bridge-crossroads", new AdventureNodeDto(
                "seine-bridge-crossroads",
                "Act IV: The Rain Stops at Pont des Arts",
                "Pont des Arts, Paris",
                "Clara",
                "The Paris rain finally stops, leaving golden streetlights mirrored across the calm Seine. Clara checks her watch under the bridge lamp—only forty minutes until the Rome Express leaves Gare de Lyon. 'Five years ago, we lost each other because we were both too afraid to speak,' she says softly, holding your five ribbon-tied letters. 'Please don't leave anything unsaid tonight.'",
                "Five years ago we were both too afraid to speak. Don't leave anything unsaid tonight.",
                List.of(
                        new AdventureChoiceDto(
                                "run-together-to-station",
                                "Pegar a mala dela e ir junto até a plataforma seis para encerrar o passado",
                                "I won't stay quiet again! Give me your heavy bag — I'll come to the station with you so platform six gets a happy memory tonight.",
                                "ASSERTIVE",
                                "come to the station",
                                "gare-de-lyon-platform",
                                "Clara laughs brightly and takes your arm as you hurry down the boulevard toward the glowing glass arches of Gare de Lyon."
                        ),
                        new AdventureChoiceDto(
                                "give-her-final-letter",
                                "Entregar a última carta fechada para ela ler antes de embarcar",
                                "There is one more thing I wrote five years ago — please read this last letter when we reach the station clock.",
                                "EMPATHETIC",
                                "read this last letter",
                                "gare-de-lyon-clocktower",
                                "Clara holds the envelope gently against her coat as the warm lights of the great train station rise ahead."
                        )
                ),
                false, null, cover, clara
        ));

        // ACT V-A (Climax A)
        n.put("gare-de-lyon-platform", new AdventureNodeDto(
                "gare-de-lyon-platform",
                "Act V: Platform Six, Five Years Later",
                "Gare de Lyon, Platform 6",
                "Clara",
                "The green sleeper train to Rome hums gently beneath the huge glass roof of Gare de Lyon—on the very same platform where you parted five years ago. The station conductor blows a bright five-minute whistle. Clara pauses on the metal train step, holding your ribbon-tied letters close to her heart. 'Last call!' she smiles softly through misty eyes. 'Is this goodbye again, or our real beginning?'",
                "Last call for Rome! Is this goodbye again, or our real beginning?",
                List.of(
                        new AdventureChoiceDto(
                                "promise-rome-new-chapter",
                                "Prometer visitá-la em Roma na próxima semana para recomeçar a história",
                                "It is definitely our real beginning! Go chase your art dream in Rome — I am going to visit you next week, and this time I won't miss the train!",
                                "EMPATHETIC",
                                "visit you next week",
                                "romance-new-chapter-victory",
                                "Clara throws her arms around you in a joyful hug as the whistle blows. 'Next Friday in Rome — I will meet you right at the platform!'"
                        ),
                        new AdventureChoiceDto(
                                "honest-loving-blessing",
                                "Apoiar a nova fase dela com amizade sincera e carinho verdadeiro",
                                "Go shine in Rome, Clara! No matter where life takes us, I will always be here for you — send me your gallery address on day one.",
                                "DIPLOMATIC",
                                "always be here for you",
                                "romance-bittersweet-peace",
                                "Clara smiles with deep peace and hugs you tightly before stepping aboard, waving from the window as the train glides away."
                        ),
                        new AdventureChoiceDto(
                                "ask-her-to-write-someday",
                                "Despedir-se com gentileza dizendo que talvez possam escrever um dia",
                                "I'm really happy we cleared up the past, Clara. Have a safe trip, and maybe write me someday when you settle in.",
                                "CASUAL",
                                "maybe write me someday",
                                "romance-exile-compromise",
                                "Clara nods softly with a bittersweet smile and steps onto the sleeper car—closer than before, yet still worlds apart."
                        ),
                        new AdventureChoiceDto(
                                "stay-silent-step-back",
                                "Dar um passo para trás com medo e dizer que é melhor seguir em frente",
                                "Five years is a long time, Clara. Maybe it is better if we move on and leave those letters in the past.",
                                "ASSERTIVE",
                                "better if we move on",
                                "romance-missed-train-ending",
                                "Hurt flashes across Clara's eyes; she steps quietly behind the closing train doors while the yellow postcard remains in your hand."
                        )
                ),
                false, null, cover, clara
        ));

        // ACT V-B (Climax B)
        n.put("gare-de-lyon-clocktower", new AdventureNodeDto(
                "gare-de-lyon-clocktower",
                "Act V: Under the Golden Station Clock",
                "Gare de Lyon Main Concourse",
                "Station Conductor",
                "Beneath the giant golden station clock, the conductor calls out the final boarding announcement for the Rome Express: 'Last call for Rome—doors closing in two minutes!' Clara finishes reading your final letter, tears shining on her cheeks as she looks up at you. 'You really waited for me five years ago,' she whispers. 'Tell me before the doors close—what happens to us next?'",
                "Last call for the Rome Express! Doors closing in two minutes!",
                List.of(
                        new AdventureChoiceDto(
                                "buy-ticket-to-rome",
                                "Propor começar um novo capítulo juntos encontrando-a em Roma no próximo fim de semana",
                                "What happens next is up to us! Get on that train, Clara — I'm booking a ticket for next weekend so we can start a new chapter in Rome!",
                                "EMPATHETIC",
                                "start a new chapter",
                                "romance-new-chapter-victory",
                                "Clara beams with pure joy, kisses your cheek, and waves the blue ribbon from the doorway as the conductor smiles warmly!"
                        ),
                        new AdventureChoiceDto(
                                "promise-opening-night",
                                "Prometer estar na primeira fila da exposição dela em Roma como amigo fiel",
                                "Go paint something amazing in Rome, Clara! I promise I will be at your first show next spring—no more unsent letters between us.",
                                "DIPLOMATIC",
                                "at your first show",
                                "romance-bittersweet-peace",
                                "Clara laughs warmly through happy tears and squeezes your hand before hurrying through the gate with a light heart."
                        ),
                        new AdventureChoiceDto(
                                "keep-distance-politely",
                                "Desejar boa sorte em Roma mantendo uma despedida educada e distante",
                                "I'm glad you read the letter, Clara. Good luck in Rome — I hope your art fellowship goes really well.",
                                "CASUAL",
                                "good luck in rome",
                                "romance-exile-compromise",
                                "Clara offers a gentle, wistful hug and walks toward platform six; the misunderstanding is healed, even if your paths still separate."
                        ),
                        new AdventureChoiceDto(
                                "walk-away-too-proud",
                                "Dizer que já é tarde demais para vocês dois e virar as costas",
                                "It was nice seeing you, Clara, but it is too late for us now — you should go before you miss your train.",
                                "ASSERTIVE",
                                "too late for us now",
                                "romance-missed-train-ending",
                                "The station bell rings sharply as Clara walks quietly toward the train without looking back, leaving the concourse suddenly cold."
                        )
                ),
                false, null, cover, conductor
        ));

        // ACT VI (4 Terminal Endings)
        n.put("romance-new-chapter-victory", new AdventureNodeDto(
                "romance-new-chapter-victory",
                "Resolution: A New Chapter in the Rain",
                "Gare de Lyon, Paris",
                "Clara",
                "As the Rome Express pulls smoothly out of the golden station, your phone buzzes with a photo of Clara smiling beside your five blue-ribbon letters—and a message: 'Platform 4 in Rome next Friday, don't be late!' Walking back under the warm Parisian streetlamps, you feel lighter than you have in five years. Sometimes all it takes is the courage to say what you really feel!",
                "I am so glad we didn't leave this letter unsent — see you next Friday in Rome!",
                List.of(), true, "VICTORY_DEAL", cover, clara
        ));

        n.put("romance-bittersweet-peace", new AdventureNodeDto(
                "romance-bittersweet-peace",
                "Resolution: Peace with the Past",
                "Rue des Écoles Bookshop",
                "Clara",
                "Five years of painful silence finally end in honesty, warmth, and genuine pride for each other's dreams. You already have the date of Clara's spring art exhibition in Rome saved on your calendar, and Monsieur Henri smiles as you pass his glowing bookshop window. Even when paths take different turns, true kindness leaves no regrets behind.",
                "Thank you for tonight — save a spot for me at your gallery opening in Rome!",
                List.of(), true, "DIPLOMATIC_SUCCESS", cover, clara
        ));

        n.put("romance-exile-compromise", new AdventureNodeDto(
                "romance-exile-compromise",
                "Resolution: Two Cities, One Memory",
                "Seine River Bank at Night",
                "Clara",
                "You walk home slowly along the quiet Seine, holding Clara's yellow postcard safely inside your coat pocket. Knowing she really did run to platform six five years ago brings gentle relief, even though neither of you dared to promise more than a distant message someday. Paris still glows beautifully in the rain, carrying a sweet, unfinished memory.",
                "At least we finally know the truth — goodbye for now, Paris.",
                List.of(), true, "EXILE_COMPROMISE", cover, clara
        ));

        n.put("romance-missed-train-ending", new AdventureNodeDto(
                "romance-missed-train-ending",
                "Resolution: Words Left Unspoken",
                "Empty Café Table",
                "Clara",
                "You tuck the ribbon-tied letters back into your coat pocket as the green lights of the Rome Express disappear into the dark tunnel. Fear kept you safe from getting hurt, yet left the most important question of your life unanswered. Some second chances only knock once on a rainy night.",
                "Some conversations only knock once — next time, speak from the heart.",
                List.of(), true, "DEAD_END", cover, clara
        ));
        return n;
    }

    // =========================================================================
    // 9. COMEDY & SLICE OF LIFE (A1) — MY TERRIBLE FIRST WEEK IN LONDON
    // =========================================================================
    private static Map<String, AdventureNodeDto> buildComedyNodes() {
        String cover = "/images/adventures/covers/adv-terrible-week-london.jpg";
        String oliver = "/images/adventures/characters/passenger-marco.jpg";
        String gemma = "/images/adventures/characters/barista-aoife.jpg";
        String barnaby = "/images/adventures/characters/paramedic-ross.jpg";
        String stan = "/images/adventures/characters/conductor-franz.jpg";
        Map<String, AdventureNodeDto> n = new LinkedHashMap<>();

        // ACT I (Scene 1)
        n.put("london-umbrella-disaster", new AdventureNodeDto(
                "london-umbrella-disaster",
                "Act I: The Inside-Out Umbrella",
                "Camden High Street, London",
                "New Boss Oliver",
                "SPLASH! A big London wind flips your cheap umbrella completely inside-out! Right at the same second, a red bus hits a huge puddle, and half your iced coffee flies onto a man's clean beige coat. He looks at his wet coat, looks at your broken umbrella, and says: 'Blimey! Wait... are you our new intern starting at nine o'clock?'",
                "Blimey! Aren't you our new intern starting at nine o'clock?",
                List.of(
                        new AdventureChoiceDto(
                                "funny-polite-apology",
                                "Pedir desculpas com bom humor e oferecer lenços e um café novo",
                                "Oh no, I am so sorry! It is my first day in London and the rain already won! Please take these tissues — can I buy you a new coffee?",
                                "EMPATHETIC",
                                "i am so sorry",
                                "london-wrong-bus-ride",
                                "Oliver laughs out loud! 'No worries, mate — my coat is waterproof! Quick, grab the number 24 bus to Soho and meet me there!'"
                        ),
                        new AdventureChoiceDto(
                                "ask-about-blimey",
                                "Rir da situação e perguntar educadamente o que significa 'Blimey'",
                                "Sorry about your coat! Nice to meet you — by the way, what does blimey mean? I just arrived from Brazil!",
                                "CASUAL",
                                "what does blimey mean",
                                "london-wrong-bus-ride",
                                "Oliver grins! 'It means Oh my goodness! Welcome to London — jump on the number 24 bus and I will see you at the office!'"
                        ),
                        new AdventureChoiceDto(
                                "blame-wind-panic",
                                "Entrar em pânico e culpar o vento forte de Londres",
                                "Oh dear! The wind did it and the bus was so fast! Look at my broken umbrella!",
                                "ASSERTIVE",
                                "the wind did it",
                                "london-wet-coffee-panic",
                                "Oliver blinks in surprise, then chuckles awkwardly. 'Classic Monday! Come on, hop on a red bus before we are both late!'"
                        )
                ),
                false, null, cover, oliver
        ));

        // ACT II-A
        n.put("london-wrong-bus-ride", new AdventureNodeDto(
                "london-wrong-bus-ride",
                "Act II: The Wrong Red Bus",
                "Upper Deck of Bus 274",
                "Bus Driver Stan",
                "You run to the bus stop, jump onto a bright red bus, and sit happily at the front upstairs. You feel very proud—until you look out the window twenty minutes later and see giraffes! This is London Zoo, NOT Soho! Friendly bus driver Stan smiles at you in his mirror: 'Lost, mate? This is the 274, not the 24!'",
                "Lost, mate? This is the 274 to the Zoo, not the 24 to Soho!",
                List.of(
                        new AdventureChoiceDto(
                                "ask-stan-politely",
                                "Perguntar educadamente ao motorista como chegar rápido em Soho",
                                "Oh no! Excuse me, Stan — how do I get to Soho from here? I am already late for my new job!",
                                "DIPLOMATIC",
                                "how do i get",
                                "soho-office-tea-round",
                                "Stan winks! 'No worries! Get off at Camden Town Tube station right here—three stops on the Northern Line and you are in Soho!'"
                        ),
                        new AdventureChoiceDto(
                                "call-oliver-honestly",
                                "Rir do erro e mandar uma mensagem sincera para o chefe Oliver",
                                "Ha ha, I took the wrong bus and met the giraffes! Let me call Oliver right now and bring two hot coffees to say sorry!",
                                "CASUAL",
                                "took the wrong bus",
                                "soho-boss-meeting",
                                "Stan laughs so hard he honks the horn softly! You hop off near a café, grab two hot coffees, and race straight to Soho."
                        )
                ),
                false, null, cover, stan
        ));

        // ACT II-B
        n.put("london-wet-coffee-panic", new AdventureNodeDto(
                "london-wet-coffee-panic",
                "Act II: Wet Shoes on Bus 274",
                "Camden Bus Stop",
                "Bus Driver Stan",
                "Oh no—in your big panic, you jumped on the WRONG red bus! Now your shoes are wet, your umbrella looks like a tired spider, and the bus stops right in front of London Zoo. Driver Stan leans out his little window with a friendly grin: 'Rough first day, mate? Do you want to get off near the Tube station?'",
                "Rough first day, mate? Do you want to get off near the Tube station?",
                List.of(
                        new AdventureChoiceDto(
                                "buy-peace-offering-coffee",
                                "Agradecer, passar na padaria e comprar café quente para o chefe",
                                "Yes, please! I want to buy some coffee and muffins for my new boss so I can start my morning again!",
                                "DIPLOMATIC",
                                "buy some coffee",
                                "soho-boss-meeting",
                                "Stan gives you a big thumbs-up! 'Smart move, mate! Muffins fix everything in London!'"
                        ),
                        new AdventureChoiceDto(
                                "thank-driver-run-tube",
                                "Agradecer muito ao motorista e correr direto para o metrô",
                                "Thank you so much, Stan! Which way is the Tube station? I need to run to Soho right now!",
                                "EMPATHETIC",
                                "thank you so much",
                                "soho-office-tea-round",
                                "Stan points down the street: 'Right past the green shop! Cheers, mate—good luck on day one!'"
                        )
                ),
                false, null, cover, stan
        ));

        // ACT III-A
        n.put("soho-office-tea-round", new AdventureNodeDto(
                "soho-office-tea-round",
                "Act III: The Sacred Office Tea Round",
                "Soho Office Kitchen",
                "Colleague Gemma",
                "You finally arrive at the warm, cozy Soho office—only ten minutes late! Your cheerful desk mate Gemma hands you a big blue mug and laughs at your inside-out umbrella. 'Welcome to the team! Quick British survival test: it is eleven o'clock and everyone is sleepy. Fancy making a cuppa for the office? Just remember: milk goes in LAST!'",
                "Fancy making a cuppa for the team? Remember, milk goes in last!",
                List.of(
                        new AdventureChoiceDto(
                                "make-proper-british-tea",
                                "Aceitar a missão com entusiasmo e perguntar como cada um toma o chá",
                                "Yes, I would love to make tea for everyone! How do you take yours, Gemma — milk and one sugar?",
                                "DIPLOMATIC",
                                "how do you take",
                                "camden-flatmate-chaos",
                                "Gemma cheers loudly! Making a proper British tea round instantly makes you the office star—and now it is time to meet your new Camden flatmate!"
                        ),
                        new AdventureChoiceDto(
                                "admit-coffee-lover-funny",
                                "Confessar rindo que gosta de café e pedir que ela ensine a fazer o chá",
                                "To be honest, I only drink coffee in Brazil, so please show me how British tea works! I don't want another drink disaster!",
                                "CASUAL",
                                "please show me how",
                                "camden-kitchen-surprise",
                                "Everyone in the kitchen laughs warmly and teaches you the sacred tea rules before you head home to Camden!"
                        )
                ),
                false, null, cover, gemma
        ));

        // ACT III-B
        n.put("soho-boss-meeting", new AdventureNodeDto(
                "soho-boss-meeting",
                "Act III: The Coffee Peace Offering",
                "Soho Office Reception",
                "New Boss Oliver",
                "You walk into the bright Soho office holding two hot coffees, two blueberry muffins, and one very broken umbrella. Oliver takes a happy bite of his muffin and laughs out loud! 'Brilliant! You survived Bus 274 AND brought muffins—all is forgiven! Come meet Gemma and the team. By the way, how is your new flat in Camden?'",
                "Brilliant! You survived Bus 274 and brought muffins — how is your new flat in Camden?",
                List.of(
                        new AdventureChoiceDto(
                                "joke-about-london-weather",
                                "Brincar com o clima de Londres e dizer que ainda vai conhecer o colega de quarto",
                                "Nice to meet you properly, Oliver! London rain is crazy, and tonight I finally meet my new flatmate in Camden!",
                                "CASUAL",
                                "nice to meet you",
                                "camden-flatmate-chaos",
                                "Oliver grins: 'Good luck in Camden! Meet us at the corner pub on Friday night for the office quiz!'"
                        ),
                        new AdventureChoiceDto(
                                "promise-great-work-today",
                                "Agradecer o acolhimento e prometer dar o seu melhor no trabalho",
                                "Thank you for being so kind! I promise I will do my very best today—and no more spilled drinks!",
                                "EMPATHETIC",
                                "do my very best",
                                "camden-kitchen-surprise",
                                "Gemma waves from her desk: 'You are going to love it here! Wait until you see our Friday pub quiz!'"
                        )
                ),
                false, null, cover, oliver
        ));

        // ACT IV-A
        n.put("camden-flatmate-chaos", new AdventureNodeDto(
                "camden-flatmate-chaos",
                "Act IV: The Eccentric Camden Flatmate",
                "Camden Flat Hallway",
                "Flatmate Barnaby",
                "At six o'clock, you unlock your new Camden flat—and meet your flatmate Barnaby! He wears a bright yellow raincoat INSIDE the living room and holds a wooden spoon. 'Hello, new flatmate! Cheers!' he says happily. 'Quick house rules: the shower only has hot water on Mondays, and the toaster plays music! Are you going to your office Pub Quiz on Friday?'",
                "Hello, new flatmate! Are you going to your office Pub Quiz on Friday?",
                List.of(
                        new AdventureChoiceDto(
                                "invite-barnaby-to-pub",
                                "Rir da excentricidade dele e convidá-lo para ir junto ao pub quiz",
                                "You are so funny, Barnaby! My office team needs extra players — why don't you come with us to the pub quiz?",
                                "EMPATHETIC",
                                "come with us",
                                "soho-pub-quiz-tiebreaker",
                                "Barnaby cheers and puts on two funny hats! 'Brilliant! I know every weird fact about London buses!'"
                        ),
                        new AdventureChoiceDto(
                                "ask-about-the-shower",
                                "Perguntar curioso por que o chuveiro só esquenta às segundas",
                                "Nice to meet you, Barnaby! Wait — why is the shower only hot on Mondays? And why are you wearing a raincoat inside?",
                                "ANALYTICAL",
                                "why is the shower",
                                "soho-pub-quiz-chaos",
                                "Barnaby laughs: 'Because the kitchen tap sprays water sometimes! Don't worry, let's go to the pub and dry off!'"
                        )
                ),
                false, null, cover, barnaby
        ));

        // ACT IV-B
        n.put("camden-kitchen-surprise", new AdventureNodeDto(
                "camden-kitchen-surprise",
                "Act IV: The Musical Toaster",
                "Camden Tiny Kitchen",
                "Flatmate Barnaby",
                "Back at your tiny Camden flat, your eccentric flatmate Barnaby shows you the kitchen with huge pride. The kettle whistles like an old train, the toaster plays a happy pop song, and Barnaby wears one red sock and one green sock. 'Cheers, mate! Your boss Oliver just texted—their Friday Pub Quiz starts in thirty minutes! Are you ready?'",
                "Cheers, mate! Your boss Oliver texted — the Pub Quiz starts in thirty minutes! Ready?",
                List.of(
                        new AdventureChoiceDto(
                                "say-yes-excitedly",
                                "Topar na hora animado para a primeira noite no pub britânico",
                                "That sounds like fun! Let's grab my jacket and go meet Oliver and Gemma at the pub!",
                                "CASUAL",
                                "sounds like fun",
                                "soho-pub-quiz-tiebreaker",
                                "Barnaby grabs a big spare umbrella for you! 'Come on, mate—let's go win the golden quiz trophy!'"
                        ),
                        new AdventureChoiceDto(
                                "worry-about-english-quiz",
                                "Ficar um pouco tímido porque seu inglês ainda é novo, mas ir mesmo assim",
                                "I want to go, Barnaby, but my English is new — what if I don't understand the pub quiz questions?",
                                "EMPATHETIC",
                                "my english is new",
                                "soho-pub-quiz-chaos",
                                "Barnaby smiles warmly: 'No worries! Pub quizzes are about laughs and chips, not perfect English!'"
                        )
                ),
                false, null, cover, barnaby
        ));

        // ACT V-A (Climax A)
        n.put("soho-pub-quiz-tiebreaker", new AdventureNodeDto(
                "soho-pub-quiz-tiebreaker",
                "Act V: The Great Pub Quiz Tiebreaker",
                "The Red Lion Pub, Soho",
                "Colleague Gemma",
                "The cozy Soho pub is warm, loud, and full of happy people eating fish and chips. After four crazy rounds, your team—you, Oliver, Gemma, and Barnaby—is tied for FIRST place! The quiz host reads the final tiebreaker question: 'Which country has won the FIFA World Cup five times?' Everyone at your table stares straight at you while Gemma holds up the pen!",
                "This is the final tiebreaker question about Brazil — what is our answer?",
                List.of(
                        new AdventureChoiceDto(
                                "give-winning-answer-proudly",
                                "Responder com orgulho e confiança para garantir a vitória do time",
                                "Ha ha, I know this one! The answer is Brazil — five World Cups! Write it down right now!",
                                "ASSERTIVE",
                                "i know this one",
                                "comedy-team-favorite-victory",
                                "DING DING DING! The whole table jumps up cheering as Oliver shouts 'BRILLIANT!'—your terrible week just ended in first place!"
                        ),
                        new AdventureChoiceDto(
                                "share-credit-with-team",
                                "Responder Brasil e dividir o mérito com todos os amigos da mesa",
                                "It is Brazil! And thank you, Barnaby and Gemma — we did it together as a real London team!",
                                "DIPLOMATIC",
                                "we did it together",
                                "comedy-pub-friends-ending",
                                "Everyone raises their glasses and shouts 'Cheers!'—you just won the quiz and made three wonderful friends!"
                        ),
                        new AdventureChoiceDto(
                                "guess-jokingly-for-laughs",
                                "Fazer uma piada engraçada antes de responder para divertir o pub",
                                "Wait, let us just guess England so everyone in the pub claps! Just kidding — write Brazil!",
                                "CASUAL",
                                "let us just guess",
                                "comedy-exile-compromise",
                                "The whole pub laughs loudly—though the strict quiz host counts your joke answer first, putting your team in happy second place!"
                        ),
                        new AdventureChoiceDto(
                                "freeze-and-run-home",
                                "Ficar nervoso demais com todo mundo olhando e sair correndo para casa",
                                "Too many people are looking at me! Sorry, I want to go home right now!",
                                "ASSERTIVE",
                                "i want to go home",
                                "comedy-awkward-ending",
                                "You rush out into the rainy Soho night before the host finishes counting—missing the big celebration!"
                        )
                ),
                false, null, cover, gemma
        ));

        // ACT V-B (Climax B)
        n.put("soho-pub-quiz-chaos", new AdventureNodeDto(
                "soho-pub-quiz-chaos",
                "Act V: Pub Quiz Disaster—or Triumph?",
                "The Red Lion Pub, Soho",
                "New Boss Oliver",
                "Uh-oh! Barnaby dropped salty crisps onto the quiz sheet, and your team is sitting in last place—until the host rings a brass bell! 'Double-point bonus round: name the famous musical street in Rio de Janeiro AND the right way to make British tea!' Oliver grins wide and slides the pen across the table to you: 'Fancy saving our terrible week right now?'",
                "Double-point bonus round! Fancy saving our terrible week right now?",
                List.of(
                        new AdventureChoiceDto(
                                "nail-the-bonus-round",
                                "Acertar as duas perguntas juntas — Rio e o segredo do leite no chá",
                                "Yes! Ipanema in Rio, and milk goes in last for British tea — that is the right answer!",
                                "ANALYTICAL",
                                "that is the right answer",
                                "comedy-team-favorite-victory",
                                "BOOM! From last place to FIRST place in ten seconds! Oliver laughs so hard he nearly spills his tea!"
                        ),
                        new AdventureChoiceDto(
                                "turn-disaster-into-laughs",
                                "Responder com bom humor dizendo que já está amando a semana em Londres",
                                "Milk goes in last, and Rio is my home! Even if we lose, I am having a great time with you all!",
                                "EMPATHETIC",
                                "having a great time",
                                "comedy-pub-friends-ending",
                                "The pub host gives you bonus points for best team spirit—and Gemma orders extra fish and chips to celebrate!"
                        ),
                        new AdventureChoiceDto(
                                "buy-round-of-chips",
                                "Pedir batatas fritas para a mesa toda e rir do segundo lugar",
                                "Forget the points — let's order chips for everyone and laugh about my broken umbrella!",
                                "CASUAL",
                                "chips for everyone",
                                "comedy-exile-compromise",
                                "Everyone cheers for hot chips! You finish near the middle of the scoreboard, smiling from ear to ear."
                        ),
                        new AdventureChoiceDto(
                                "complain-about-london",
                                "Reclamar bravo da chuva, do ônibus e do pub quiz",
                                "I give up! Everything here is bad — the rain, the buses, and this crazy quiz!",
                                "ASSERTIVE",
                                "everything here is bad",
                                "comedy-awkward-ending",
                                "The table goes awkwardly quiet as Oliver smiles politely—complaining in a cozy pub takes all the fun out of Friday night."
                        )
                ),
                false, null, cover, oliver
        ));

        // ACT VI (4 Terminal Endings)
        n.put("comedy-team-favorite-victory", new AdventureNodeDto(
                "comedy-team-favorite-victory",
                "Resolution: Legend of the Soho Office",
                "Soho Corner Pub, Friday Night",
                "New Boss Oliver",
                "What started with an inside-out umbrella, a lost trip to London Zoo, and spilled coffee ended with a shiny pub quiz trophy! Oliver, Gemma, and Barnaby hand you a giant gift box—inside is a super-strong storm umbrella that never breaks. You officially survived your terrible first week in London and became an office legend!",
                "Cheers! Here is a super-strong umbrella for week two in London!",
                List.of(), true, "VICTORY_DEAL", cover, oliver
        ));

        n.put("comedy-pub-friends-ending", new AdventureNodeDto(
                "comedy-pub-friends-ending",
                "Resolution: Fish, Chips & British Slang",
                "The Red Lion Pub, Soho",
                "Colleague Gemma",
                "By Friday night, you understand 'blimey', 'cheers', 'no worries', and 'fancy a cuppa' like a true Londoner! Over hot fish and chips, everyone laughs about Bus 274 and Barnaby's musical toaster. Being warm, funny, and honest beats being perfect every single time!",
                "You fit right in — cheers, and see you Monday morning!",
                List.of(), true, "DIPLOMATIC_SUCCESS", cover, gemma
        ));

        n.put("comedy-exile-compromise", new AdventureNodeDto(
                "comedy-exile-compromise",
                "Resolution: Second Place & Spare Raincoat",
                "Camden High Street, Friday Night",
                "Flatmate Barnaby",
                "Your team didn't take home the trophy, and your cheap umbrella is still resting in a Soho bin—yet Barnaby lends you his bright yellow raincoat for the walk home. Your first week in London was messy and loud, but you made good friends and learned a lot of real English along the way!",
                "Not a bad first week, mate — next Friday we win that quiz!",
                List.of(), true, "EXILE_COMPROMISE", cover, barnaby
        ));

        n.put("comedy-awkward-ending", new AdventureNodeDto(
                "comedy-awkward-ending",
                "Resolution: The Longest Week Ever",
                "Camden Flat Desk",
                "New Boss Oliver",
                "Walking away from the quiz made the rainy trip back to Camden feel twice as chilly. In London, a quick smile, a warm 'Sorry!', and laughing at small mistakes fix almost every disaster. Good thing Monday morning is a brand-new start!",
                "Tip for London: a warm laugh and 'No worries!' fix almost every bad day!",
                List.of(), true, "DEAD_END", cover, oliver
        ));
        return n;
    }

    // =========================================================================
    // 10. CRIME & LEGAL DRAMA (C1) — BEYOND REASONABLE DOUBT
    // =========================================================================
    private static Map<String, AdventureNodeDto> buildCrimeLegalNodes() {
        String cover = "/images/adventures/covers/adv-beyond-reasonable-doubt.jpg";
        String vance = "/images/adventures/characters/julian-vance.jpg";
        String sterling = "/images/adventures/characters/inspector-sterling.jpg";
        String claraLin = "/images/adventures/characters/sarah-lin.jpg";
        String reid = "/images/adventures/characters/partner-marcus.jpg";
        String reynolds = "/images/adventures/characters/supervisor-reynolds.jpg";
        Map<String, AdventureNodeDto> n = new LinkedHashMap<>();

        // ACT I (Scene 1)
        n.put("old-bailey-cross-exam", new AdventureNodeDto(
                "old-bailey-cross-exam",
                "Act I: Cross-Examination at the Old Bailey",
                "Courtroom 4, Old Bailey",
                "Star Witness Mr. Vance",
                "Shafts of pale afternoon light cut across oak-paneled Courtroom 4 as twelve jurors sit motionless in the box. Prosecution star witness Mr. Vance has just testified under oath that he saw your client enter the corporate server vault at 9:15 PM—yet Exhibit C, the facility's badge audit log, records Vance's own keycard disabling the corridor camera at 9:10 PM. The Honorable Judge Sterling lowers his pen and looks over his spectacles: 'Counsel, your witness.'",
                "Counsel, you may begin your cross-examination.",
                List.of(
                        new AdventureChoiceDto(
                                "methodical-timeline-trap",
                                "Conduzir o interrogatório passo a passo até a contradição de horário ficar inegável",
                                "Mr. Vance, you swore the corridor was brightly lit at 9:15. Would you mind explaining to the jury why your own security badge deactivated that exact camera five minutes earlier?",
                                "ANALYTICAL",
                                "would you mind explaining",
                                "court-exhibit-challenge",
                                "An audible ripple passes through the jury box as Vance falters—prompting Crown Prosecutor Reid to leap to his feet with an objection!"
                        ),
                        new AdventureChoiceDto(
                                "polite-foundation-question",
                                "Firmar a base formal com o Juiz antes de confrontar Vance com o Anexo C",
                                "With the Court's permission, let us turn to Exhibit C together — Mr. Vance, do you stand by your sworn claim that nobody accessed that corridor before 9:15 PM?",
                                "DIPLOMATIC",
                                "with the court's permission",
                                "court-exhibit-challenge",
                                "Judge Sterling nods approvingly at your courtroom discipline as Vance locks himself into an irrefutable contradiction."
                        ),
                        new AdventureChoiceDto(
                                "aggressive-outburst",
                                "Acusar Vance em voz alta de fabricar o depoimento antes de apresentar a prova",
                                "Let's drop the theatre, Mr. Vance — you are fabricating this testimony to cover up your own sabotage!",
                                "ASSERTIVE",
                                "fabricating this testimony",
                                "judge-chambers-warning",
                                "Judge Sterling strikes the bench sharply: 'Sustained! Jury out for ten minutes — Counsel, see me in chambers immediately!'"
                        )
                ),
                false, null, cover, vance
        ));

        // ACT II-A
        n.put("court-exhibit-challenge", new AdventureNodeDto(
                "court-exhibit-challenge",
                "Act II: The Five-Minute Gap",
                "Old Bailey Counsel Benches",
                "Crown Prosecutor Marcus Reid",
                "Before Vance can stammer an explanation, Crown Prosecutor Marcus Reid rises smoothly in his silk gown. 'My Lord, the Defence is ambush-examining the witness with an uncertified raw log!' Reid declares firmly. 'Our corporate IT report attributes that 9:10 PM badge string to an automated software glitch—not human tampering.' Judge Sterling watches you calmly: 'How do you establish the provenance of Exhibit C, Counsel?'",
                "Our report attributes that 9:10 PM entry to a software glitch. How do you answer, Counsel?",
                List.of(
                        new AdventureChoiceDto(
                                "subpoena-systems-auditor",
                                "Convocar o auditor de sistemas Reynolds para comprovar a cadeia de custódia do log",
                                "If the Crown calls it a software glitch, My Lord, let us hear from the engineer who maintained the chain of custody — the Defence calls Systems Auditor Reynolds.",
                                "ANALYTICAL",
                                "chain of custody",
                                "auditor-anomaly-twist",
                                "Judge Sterling grants the motion immediately; Prosecutor Reid's jaw tightens as a visibly nervous Systems Auditor Reynolds approaches the witness box."
                        ),
                        new AdventureChoiceDto(
                                "press-vance-alibi-details",
                                "Pedir breve intervalo técnico para cruzar a localização de Vance e os metadados",
                                "My Lord, before we accept the Crown's glitch theory, I request a brief recess to examine the raw server metadata and corroborate his whereabouts at 9:10 PM.",
                                "DIPLOMATIC",
                                "corroborate his whereabouts",
                                "robing-room-revelation",
                                "Judge Sterling grants fifteen minutes; in the robing room, your junior associate Clara Lin arrives pale-faced with two explosive files."
                        )
                ),
                false, null, cover, reid
        ));

        // ACT II-B
        n.put("judge-chambers-warning", new AdventureNodeDto(
                "judge-chambers-warning",
                "Act II: Reprimand in Chambers",
                "Judge Sterling's Chambers",
                "The Honorable Judge Sterling",
                "Behind heavy mahogany doors, Judge Sterling removes his spectacles and speaks with razor-sharp restraint. 'Counsel, accusing a sworn witness of fabrication before laying an evidentiary foundation undermines both your client and the dignity of the Old Bailey,' he warns. 'You have ten minutes to satisfy me that Exhibit C carries verifiable provenance—or I will disallow this entire line of questioning.'",
                "You have ten minutes to show verifiable provenance for Exhibit C, or I disallow the line.",
                List.of(
                        new AdventureChoiceDto(
                                "apologize-present-log-hash",
                                "Pedir desculpas formais ao Juiz e apresentar a integridade criptográfica do registro",
                                "I apologize unreservedly to the Court, My Lord. Exhibit C carries a verified hash signed by Systems Auditor Reynolds — I ask leave to call him and lay an admissible evidentiary foundation.",
                                "DIPLOMATIC",
                                "admissible evidentiary foundation",
                                "auditor-anomaly-twist",
                                "Judge Sterling's stern gaze softens a fraction. 'Much better, Counsel. Call Mr. Reynolds when we reconvene—and keep your composure.'"
                        ),
                        new AdventureChoiceDto(
                                "consult-junior-associate",
                                "Solicitar dez minutos para validar os metadados com sua advogada júnior",
                                "Your rebuke is well taken, My Lord. Allow me ten minutes with my junior associate to verify the metadata and return with strictly admissible proof.",
                                "ANALYTICAL",
                                "verify the metadata",
                                "robing-room-revelation",
                                "Judge Sterling checks his pocket watch and nods once. Outside in the robing room, Clara Lin waits with an urgent forensic discovery."
                        )
                ),
                false, null, cover, sterling
        ));

        // ACT III-A
        n.put("auditor-anomaly-twist", new AdventureNodeDto(
                "auditor-anomaly-twist",
                "Act III: The Disabled Anomaly Alert",
                "Courtroom 4 Witness Box",
                "Systems Auditor Reynolds",
                "Under your measured questioning, Systems Auditor Reynolds wipes his damp palms and finally abandons the Crown's 'software glitch' cover story—dropping a courtroom bombshell. 'No, Counsel... the badge override at 9:10 PM was not an algorithmic error,' Reynolds admits quietly as the jury leans forward. 'Three minutes after Mr. Vance's keycard disabled that camera, a senior executive account manually silenced our automated anomaly alerts!'",
                "Three minutes after Mr. Vance's badge override, a senior executive silenced our anomaly alerts!",
                List.of(
                        new AdventureChoiceDto(
                                "lock-in-reynolds-admission",
                                "Fixar em ata que os alertas foram desligados manualmente por executivos",
                                "Let the record reflect that clearly, Mr. Reynolds — you are confirming under oath that the anomaly alerts were manually disabled to conceal Mr. Vance's badge override?",
                                "ANALYTICAL",
                                "manually disabled",
                                "counsel-ethical-dilemma",
                                "Reynolds nods grimly: 'Yes, Counsel.' As Judge Sterling calls a brief pre-closing recess, your junior associate flags one remaining ethical trap."
                        ),
                        new AdventureChoiceDto(
                                "confront-reid-disclosure",
                                "Questionar formalmente a Promotoria sobre a omissão desse relatório na instrução",
                                "My Lord, this revelation goes directly to the Crown's duty of disclosure — why was this anomaly-alert override withheld from the Defence until today?",
                                "DIPLOMATIC",
                                "duty of disclosure",
                                "vance-corridor-confrontation",
                                "Judge Sterling demands an immediate explanation from Prosecutor Reid; out in the marble corridor during recess, a cornered Mr. Vance approaches you in panic."
                        )
                ),
                false, null, cover, reynolds
        ));

        // ACT III-B
        n.put("robing-room-revelation", new AdventureNodeDto(
                "robing-room-revelation",
                "Act III: The Hidden Compliance Memo",
                "Old Bailey Robing Room",
                "Junior Associate Clara Lin",
                "In the quiet robing room, Junior Associate Clara Lin spreads two printouts across the oak desk—delivering a double twist. 'First, the forensic server logs prove corporate executives deliberately silenced the automated anomaly alerts right after Vance's 9:10 PM override!' she whispers excitedly. 'Second—we have a problem: buried in discovery is a minor compliance lapse by our own client from two years ago, totally unrelated to this sabotage. If Reid spots it, he'll use it to smear our client's character.'",
                "Executives silenced the anomaly alerts after Vance's override — but our client has a minor past lapse.",
                List.of(
                        new AdventureChoiceDto(
                                "prepare-transparent-strategy",
                                "Planejar enfrentar a falha antiga com transparência para neutralizar a Promotoria",
                                "Hiding a minor compliance warning would hand the Crown a weapon at the eleventh hour. Let's submit the tampered log first and prepare to address it candidly if raised.",
                                "DIPLOMATIC",
                                "address it candidly",
                                "counsel-ethical-dilemma",
                                "Clara nods admiringly and tabs both exhibits cleanly. 'Honesty plus airtight logs—the jury will trust us over Reid every time.'"
                        ),
                        new AdventureChoiceDto(
                                "leverage-metadata-first",
                                "Protocolar imediatamente os metadados forenses para derrubar o depoimento de Vance",
                                "Put the minor lapse aside for the moment and serve the Crown with this forensic metadata right now — once Reid sees the disabled alert logs, his entire case collapses.",
                                "ANALYTICAL",
                                "forensic metadata",
                                "vance-corridor-confrontation",
                                "You stride into the marble corridor and serve formal notice on Prosecutor Reid—sending Mr. Vance hurrying after you in visible dread."
                        )
                ),
                false, null, cover, claraLin
        ));

        // ACT IV-A
        n.put("counsel-ethical-dilemma", new AdventureNodeDto(
                "counsel-ethical-dilemma",
                "Act IV: Candor Before the Bench",
                "Courtroom 4 Defence Bench",
                "Junior Associate Clara Lin",
                "Five minutes before closing submissions, Prosecutor Reid passes a yellow slip across the aisle—signaling he plans to hint at your client's unrelated two-year-old compliance warning to muddy the waters. Clara leans close to your ear: 'If we ignore it, the jury may wonder why we stayed silent; if we bring it up ourselves, we give it oxygen. How should we frame our final address to Judge Sterling and the jury?'",
                "Reid plans to raise our client's old compliance lapse. How should we frame our final move?",
                List.of(
                        new AdventureChoiceDto(
                                "embrace-candor-distinction",
                                "Reconhecer imperfeições humanas separando-as com clareza da acusação de sabotagem",
                                "We meet it head-on in our closing speech: imperfection is not sabotage, and no two-year-old memo can erase Mr. Vance's tampered badge logs.",
                                "ANALYTICAL",
                                "imperfection is not sabotage",
                                "closing-argument-climax",
                                "Clara smiles in quiet relief as the usher calls the courtroom to order for your decisive closing address."
                        ),
                        new AdventureChoiceDto(
                                "exclude-irrelevant-prejudice",
                                "Pedir moção formal ao Juiz para excluir a folha antiga e encaminhar a fraude de Vance",
                                "Move immediately to bar the two-year-old warning as prejudicial and irrelevant — and invite Judge Sterling to address the falsified audit logs directly.",
                                "DIPLOMATIC",
                                "prejudicial and irrelevant",
                                "final-verdict-motion",
                                "Judge Sterling sustains your exclusion motion on the spot, clearing the floor for your final motion on Mr. Vance's tampered logs!"
                        )
                ),
                false, null, cover, claraLin
        ));

        // ACT IV-B
        n.put("vance-corridor-confrontation", new AdventureNodeDto(
                "vance-corridor-confrontation",
                "Act IV: Cracks in the Crown's Case",
                "Old Bailey Marble Hall",
                "Star Witness Mr. Vance",
                "Outside Courtroom 4, the polished swagger has drained completely from Mr. Vance's face. Checking that Prosecutor Reid is out of earshot, he steps beside your marble pillar and lowers his voice to a harsh hiss: 'You have no idea who signed off on disabling those anomaly alerts. Push my badge logs into a criminal referral, and the board's lawyers will tie you and your client up in appeals all the way to Westminster!'",
                "Push my badge logs into a criminal referral, and the board will tie you up all the way to Westminster!",
                List.of(
                        new AdventureChoiceDto(
                                "refuse-intimidation-gracefully",
                                "Recusar a intimidação com elegância e levar o caso direto ao júri",
                                "Save your threats for another venue, Mr. Vance. The record speaks for itself, and in five minutes the jury is going to hear every timestamp.",
                                "DIPLOMATIC",
                                "record speaks for itself",
                                "closing-argument-climax",
                                "Vance recoils from your calm certainty as the court usher announces the final session inside Courtroom 4."
                        ),
                        new AdventureChoiceDto(
                                "move-for-cps-referral",
                                "Retornar à sala e requerer encaminhamento formal dos registros adulterados ao Ministério Público",
                                "Then let the board explain their disabled anomaly alerts in Westminster. I am requesting a formal judicial referral of your falsified badge logs before the Court rises.",
                                "ASSERTIVE",
                                "formal judicial referral",
                                "final-verdict-motion",
                                "Vance goes dead silent; back inside Courtroom 4, Judge Sterling turns expectantly toward your lectern."
                        )
                ),
                false, null, cover, vance
        ));

        // ACT V-A (Climax A)
        n.put("closing-argument-climax", new AdventureNodeDto(
                "closing-argument-climax",
                "Act V: The Closing Address",
                "Old Bailey Jury Box",
                "The Honorable Judge Sterling",
                "Every cough and rustle of paper dies away inside Courtroom 4 as twelve jurors fix their eyes upon you. The prosecution's eyewitness timeline lies in tatters, yet the weight of final persuasion rests squarely on your voice and discipline. Judge Sterling inclines his head from the bench: 'Counsel, you have three minutes for your closing submission.'",
                "Counsel, you may deliver your closing submission to the jury.",
                List.of(
                        new AdventureChoiceDto(
                                "principled-reasonable-doubt",
                                "Ancorar a sustentação no ônus da prova e no padrão 'beyond a reasonable doubt'",
                                "Members of the jury, British justice demands proof beyond a reasonable doubt, never corporate convenience. The 9:10 PM badge override dismantles the sole eyewitness timeline — I invite you to return a verdict of Not Guilty.",
                                "DIPLOMATIC",
                                "beyond a reasonable doubt",
                                "legal-acquittal-victory",
                                "After just forty minutes of deliberation, the jury foreperson stands with quiet authority: 'Not Guilty on all counts!'"
                        ),
                        new AdventureChoiceDto(
                                "candor-and-scrutiny",
                                "Unir transparência intelectual e rigor probatório para inocentar e expor a fraude",
                                "My client is not infallible, yet a minor past lapse is not sabotage. Where the Crown's key witness and silenced anomaly alerts collapse under scrutiny, the law permits only one conscientious verdict: acquittal and full accountability.",
                                "ANALYTICAL",
                                "under scrutiny",
                                "legal-landmark-ending",
                                "The jury returns a swift acquittal—and Judge Sterling formally refers Mr. Vance's tampered audit logs to the Crown Prosecution Service!"
                        ),
                        new AdventureChoiceDto(
                                "seek-narrow-technical-dismissal",
                                "Pedir apenas absolvição por tecnicidade processual sem questionar o encobrimento",
                                "We needn't examine the board's motives today — I simply ask for acquittal on a narrow procedural ground regarding the five-minute camera gap.",
                                "CASUAL",
                                "narrow procedural ground",
                                "legal-exile-compromise",
                                "Your client walks free on the narrow technical gap, though the corporate cover-up over the silenced alerts remains sealed."
                        ),
                        new AdventureChoiceDto(
                                "attack-bench-and-prosecution",
                                "Atacar agressivamente a Promotoria e o sistema judicial no plenário",
                                "This entire trial has been corrupt from top to bottom — the Crown and this corporation conspired to frame an innocent person!",
                                "ASSERTIVE",
                                "corrupt from top to bottom",
                                "legal-mistrial-ending",
                                "Judge Sterling halts your address with a thunderous strike of the gavel—declaring a costly mistrial over improper courtroom conduct."
                        )
                ),
                false, null, cover, sterling
        ));

        // ACT V-B (Climax B)
        n.put("final-verdict-motion", new AdventureNodeDto(
                "final-verdict-motion",
                "Act V: Motion on the Falsified Logs",
                "Courtroom 4 Bench",
                "The Honorable Judge Sterling",
                "Confronted with Systems Auditor Reynolds's sworn admission, Crown Prosecutor Reid quietly abandons the sabotage count—yet urges the bench to treat the disabled anomaly alerts as an internal corporate compliance issue rather than criminal perjury. Judge Sterling locks his penetrating gaze upon you: 'What formal relief does the Defence seek before I direct the jury, Counsel?'",
                "What formal relief does the Defence seek regarding the disabled anomaly alerts, Counsel?",
                List.of(
                        new AdventureChoiceDto(
                                "acquittal-and-formal-referral",
                                "Requerer absolvição imediata e encaminhamento dos logs adulterados ao CPS",
                                "My Lord, we seek a directed acquittal on all counts—and formal referral of Mr. Vance's tampered audit logs and silenced anomaly alerts to the Crown Prosecution Service.",
                                "ANALYTICAL",
                                "tampered audit logs",
                                "legal-landmark-ending",
                                "Judge Sterling nods with grave approval. 'So ordered, Counsel. Algorithmic opacity will not shield deliberate concealment in my courtroom.'"
                        ),
                        new AdventureChoiceDto(
                                "clean-directed-acquittal",
                                "Pedir veredito imediato de inocência encerrando o sofrimento do cliente com dignidade",
                                "Our foremost duty is to the innocent person in the dock, My Lord. Given the collapse of the Crown's timeline, I respectfully invite the Court to direct a verdict of not guilty.",
                                "DIPLOMATIC",
                                "verdict of not guilty",
                                "legal-acquittal-victory",
                                "Judge Sterling directs the jury without hesitation; minutes later, your client is completely cleared of every charge!"
                        ),
                        new AdventureChoiceDto(
                                "sealed-settlement-stipulation",
                                "Aceitar encerramento sob sigilo corporativo para evitar recursos futuros",
                                "To spare my client years of appellate litigation, My Lord, we accept a directed acquittal and agree to seal the corporate file by mutual stipulation.",
                                "EMPATHETIC",
                                "seal the corporate file",
                                "legal-exile-compromise",
                                "Your client goes home safe tonight, though the executives who disabled the anomaly alerts escape scrutiny behind sealed court records."
                        ),
                        new AdventureChoiceDto(
                                "demand-immediate-arrest-floor",
                                "Exigir aos gritos a prisão imediata de Vance no meio do plenário",
                                "Forget procedures, My Lord — order the bailiffs to arrest Mr. Vance immediately before the board buys him out!",
                                "ASSERTIVE",
                                "order the bailiffs",
                                "legal-mistrial-ending",
                                "Judge Sterling frowns sharply at the breach of judicial protocol, adjourning the proceedings for contempt review and delaying your client's vindication."
                        )
                ),
                false, null, cover, sterling
        ));

        // ACT VI (4 Terminal Endings)
        n.put("legal-acquittal-victory", new AdventureNodeDto(
                "legal-acquittal-victory",
                "Resolution: Verdict — Not Guilty",
                "Old Bailey Marble Hall",
                "The Honorable Judge Sterling",
                "Courtroom 4 exhales in quiet triumph as the jury clears your client of every single count of corporate sabotage. Gathering your briefs beside the oak rail, you catch Judge Sterling's rare, approving nod from the bench. Mastery of formal legal register, forensic discipline, and unshakeable poise carried the day.",
                "Exemplary advocacy, Counsel. The defendant is discharged without stain.",
                List.of(), true, "VICTORY_DEAL", cover, sterling
        ));

        n.put("legal-landmark-ending", new AdventureNodeDto(
                "legal-landmark-ending",
                "Resolution: Acquittal & Counter-Investigation",
                "Temple Bar Law Chambers",
                "The Honorable Judge Sterling",
                "Not only was your client fully acquitted, but Judge Sterling also referred Mr. Vance's tampered badge logs and the executives' disabled anomaly alerts directly to the Crown Prosecution Service. Within days, corporate counsel files an unprecedented constitutional challenge on algorithmic liability—setting the stage for a historic showdown at the UK Supreme Court in Westminster!",
                "Justice served with remarkable clarity — and I suspect we shall meet again on appeal.",
                List.of(), true, "DIPLOMATIC_SUCCESS", cover, sterling
        ));

        n.put("legal-exile-compromise", new AdventureNodeDto(
                "legal-exile-compromise",
                "Resolution: Acquittal Under Seal",
                "Old Bailey Courtyard",
                "The Honorable Judge Sterling",
                "Your client walks down the stone steps of the Old Bailey a free person, spared the ruin of a wrongful conviction. Yet sealing the corporate anomaly-alert logs leaves the architects of Mr. Vance's override untouched inside their glass towers—a hard-won personal victory clouded by unanswered public accountability.",
                "Your client is free, though the deeper truth remains locked behind sealed files.",
                List.of(), true, "EXILE_COMPROMISE", cover, sterling
        ));

        n.put("legal-mistrial-ending", new AdventureNodeDto(
                "legal-mistrial-ending",
                "Resolution: Reprimand & Adjournment",
                "Old Bailey Corridor",
                "The Honorable Judge Sterling",
                "Surrendering composure before the bench handed opposing counsel the exact procedural opening needed to derail momentum and force a costly adjournment. In British courts, precision and restraint cut infinitely sharper than raised voices. Regroup, tighten your evidentiary architecture, and return ready to prevail.",
                "Let admissible evidence speak louder than anger next session, Counsel.",
                List.of(), true, "DEAD_END", cover, sterling
        ));
        return n;
    }
}
