package com.handana.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.handana.TestData;
import com.handana.data.content.EndingTexts;
import com.handana.endings.EndingId;

import org.junit.jupiter.api.Test;

import java.util.List;

class EndingTextsTest {
    private final EndingTexts texts = TestData.get().getEndingTexts();
    private static final List<String> KEYS =
            List.of(
                    "BASE_GUY",
                    "PROCRASTINATOR",
                    "PERFECTIONIST",
                    "EFFICIENT",
                    "PEOPLE_PLEASER",
                    "IDGAF");

    @Test
    void everyArchetypeHasAllFourNormalEndings() {
        for (String key : KEYS) {
            for (EndingId id : List.of(EndingId.BAD, EndingId.MEH, EndingId.GOOD, EndingId.BEST)) {
                List<String> lines = texts.textFor(id, key);
                assertEquals(
                        2, lines.size(), key + " " + id + " should have shared + personal text");
                assertFalse(lines.get(1).isBlank(), key + " " + id + " personal text is empty");
            }
        }
    }

    @Test
    void secretEndingsHaveTheirOwnTextOnly() {
        for (EndingId id :
                List.of(EndingId.AMBULANCE_FIESTA, EndingId.WALANG_FIESTA, EndingId.LECHON_LANG)) {
            List<String> lines = texts.textFor(id, "BASE_GUY");
            assertEquals(1, lines.size(), id.name());
            assertTrue(lines.get(0).length() > 20, id.name());
        }
    }

    @Test
    void unknownArchetypeFallsBackToSharedTextOnly() {
        List<String> lines = texts.textFor(EndingId.GOOD, "NOT_A_REAL_KEY");
        assertEquals(1, lines.size());
        assertTrue(lines.get(0).startsWith("Pagtaas ng araw"));
    }

    @Test
    void idgafLinesAreTheShortOnes() {
        assertEquals("Paldo.", texts.textFor(EndingId.BEST, "IDGAF").get(1));
    }

    @Test
    void readsTheMembersLayoutWithArchetypeNamesAsKeys() {
        // "People Pleaser" and "BaseGuy" are the file's keys; they reach PEOPLE_PLEASER and
        // BASE_GUY.
        assertTrue(
                texts.textFor(EndingId.GOOD, "PEOPLE_PLEASER")
                        .get(1)
                        .startsWith("Masaya ang mga tao"));
        assertTrue(
                texts.textFor(EndingId.MEH, "BASE_GUY")
                        .get(1)
                        .startsWith("Nairaos naman yung piyesta"));
        assertTrue(texts.textFor(EndingId.BAD, "EFFICIENT").get(1).startsWith("Ginawa ko lang"));
    }

    @Test
    void endingIdsAcceptLooseNames() {
        assertEquals(EndingId.AMBULANCE_FIESTA, EndingId.fromLooseName("Ambulance Fiesta"));
        assertEquals(EndingId.WALANG_FIESTA, EndingId.fromLooseName("WALANG_FIESTA"));
        assertEquals(EndingId.LECHON_LANG, EndingId.fromLooseName("lechon-lang"));
        assertEquals(EndingId.BEST, EndingId.fromLooseName("best"));
        org.junit.jupiter.api.Assertions.assertThrows(
                IllegalArgumentException.class, () -> EndingId.fromLooseName("Nope"));
    }
}
