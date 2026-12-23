package com.englishplatform.intelligence.service.adventure;

import com.englishplatform.intelligence.dto.adventure.AdventureNodeDto;
import com.englishplatform.intelligence.dto.adventure.AdventureStoryDto;

import java.util.Map;

/**
 * Curated library of 10 distinct interactive fiction genres spanning CEFR A1 to C1.
 * Every story uses a cohesive 5-Act dramatic arc (11-13 interconnected nodes, 5-6 decisions per playthrough)
 * delegated cleanly to AdventureGenrePackACatalog and AdventureGenrePackBCatalog.
 */
public final class AdventureGenreCatalog {

    private AdventureGenreCatalog() {
    }

    public static void registerStories(Map<String, AdventureStoryDto> stories) {
        stories.put("adv-kingdom-of-ashes", new AdventureStoryDto(
                "adv-kingdom-of-ashes",
                "The Last Kingdom of Ashes",
                "An ancient dragon awakens above the obsidian Citadel of Valen. As a young royal messenger with no sword, only your wit and words can uncover a court betrayal and stop a war between rival empires.",
                "A2",
                "FANTASY",
                "Citadel of Valen, Ashen Realm",
                20,
                12,
                "citadel-war-council",
                "/images/adventures/covers/adv-kingdom-of-ashes.jpg"
        ));

        stories.put("adv-last-signal-earth", new AdventureStoryDto(
                "adv-last-signal-earth",
                "The Last Signal from Earth",
                "Forty years after Earth went silent, your deep-space relay station orbiting Jupiter's icy moon Europa intercepts an encrypted human transmission carrying a startling hidden payload.",
                "B2",
                "SCI_FI",
                "Europa Orbital Relay-9",
                22,
                12,
                "europa-signal-alert",
                "/images/adventures/covers/adv-last-signal-earth.jpg"
        ));

        stories.put("adv-thirty-days-fall", new AdventureStoryDto(
                "adv-thirty-days-fall",
                "30 Days After the Fall",
                "Thirty days after the continental power grid collapsed, supplies are running out in the flooded metro. Navigate rival convoys, a poisoned water cistern, and desperate alliances before nightfall.",
                "B1",
                "SURVIVAL",
                "East River Overpass, New Haven",
                20,
                12,
                "overpass-checkpoint",
                "/images/adventures/covers/adv-thirty-days-fall.jpg"
        ));

        stories.put("adv-rise-of-emperor", new AdventureStoryDto(
                "adv-rise-of-emperor",
                "The Rise of an Emperor",
                "The old Emperor died without naming an heir, and three legions march toward the capital. Unmask a forged imperial will, broker senate alliances, and outmaneuver conspirators before dawn.",
                "B2",
                "HISTORICAL",
                "Imperial Senate of Aurelia",
                22,
                12,
                "senate-marble-hall",
                "/images/adventures/covers/adv-rise-of-emperor.jpg"
        ));

        stories.put("adv-lost-city-eldoria", new AdventureStoryDto(
                "adv-lost-city-eldoria",
                "The Lost City of Eldoria",
                "Deep inside the misty Andean canopy, your archaeological team uncovers a hidden golden gate—just as a rival treasure syndicate arrives and a trusted guide reveals a secret agenda.",
                "A2",
                "ADVENTURE",
                "Eldoria Ridge, Andean Jungle",
                18,
                12,
                "jungle-temple-gate",
                "/images/adventures/covers/adv-lost-city-eldoria.jpg"
        ));

        stories.put("adv-operation-black-mirror", new AdventureStoryDto(
                "adv-operation-black-mirror",
                "Operation Black Mirror",
                "At a rain-slicked midnight summit in Geneva, a double agent slips you half of a cipher key. Track the mole through diplomatic backchannels without detonating an international crisis.",
                "C1",
                "ESPIONAGE",
                "Lake Geneva Diplomatic Quarter",
                24,
                12,
                "geneva-embassy-gala",
                "/images/adventures/covers/adv-operation-black-mirror.jpg"
        ));

        stories.put("adv-house-that-remembers", new AdventureStoryDto(
                "adv-house-that-remembers",
                "The House That Remembers",
                "You arrive at Blackwood Manor to catalogue your late aunt's estate—only to find an old cassette tape from 1984 that knows your name, a locked attic journal, and a haunting secret beneath the cellar.",
                "B1",
                "HORROR",
                "Blackwood Manor, Scottish Highlands",
                20,
                12,
                "manor-foyer-tape",
                "/images/adventures/covers/adv-house-that-remembers.jpg"
        ));

        stories.put("adv-letters-never-sent", new AdventureStoryDto(
                "adv-letters-never-sent",
                "Letters We Never Sent",
                "Five years after parting ways at a rainy Paris train station, you discover a ribbon-tied bundle of unsent letters inside a second-hand bookshop—sparking an evening walk across Paris that changes everything.",
                "A2",
                "ROMANCE_DRAMA",
                "Rue des Écoles Bookshop, Paris",
                18,
                12,
                "rainy-bookshop-reunion",
                "/images/adventures/covers/adv-letters-never-sent.jpg"
        ));

        stories.put("adv-terrible-week-london", new AdventureStoryDto(
                "adv-terrible-week-london",
                "My Terrible First Week in London",
                "Day one in London: your umbrella breaks, you board the wrong red bus, spill coffee on your new boss, meet an eccentric Camden flatmate, and somehow end up saving the Friday pub quiz!",
                "A1",
                "COMEDY_SLICE_OF_LIFE",
                "Camden & Soho, London",
                16,
                12,
                "london-umbrella-disaster",
                "/images/adventures/covers/adv-terrible-week-london.jpg"
        ));

        stories.put("adv-beyond-reasonable-doubt", new AdventureStoryDto(
                "adv-beyond-reasonable-doubt",
                "Beyond Reasonable Doubt",
                "Courtroom 4 at London's Old Bailey: your client is accused of corporate sabotage, the star witness just contradicted their own sworn timeline, and every cross-examination uncovers a deeper conspiracy.",
                "C1",
                "CRIME_LEGAL",
                "Old Bailey Courtroom 4, London",
                24,
                12,
                "old-bailey-cross-exam",
                "/images/adventures/covers/adv-beyond-reasonable-doubt.jpg"
        ));
    }

    public static void registerNodes(Map<String, Map<String, AdventureNodeDto>> catalog) {
        AdventureGenrePackACatalog.registerNodes(catalog);
        AdventureGenrePackBCatalog.registerNodes(catalog);
    }
}
