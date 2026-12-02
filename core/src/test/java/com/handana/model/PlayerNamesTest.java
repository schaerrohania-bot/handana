package com.handana.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.handana.model.player.PlayerNames;

import org.junit.jupiter.api.Test;

class PlayerNamesTest {

    @Test
    void lettersAndSpacesAreKept() {
        assertEquals("Juan Dela", PlayerNames.clean("Juan Dela"));
    }

    @Test
    void numbersSymbolsAndAccentsAreRemoved() {
        assertEquals("Juan", PlayerNames.clean("J1u@a#n"));
        assertEquals("Nia", PlayerNames.clean("Niña"));
    }

    @Test
    void extraSpacesAreSqueezedAndTrimmed() {
        assertEquals("Ana Lee", PlayerNames.clean("  Ana    Lee  "));
    }

    @Test
    void longNamesAreCutToTwelveCharacters() {
        assertEquals("Abcdefghijkl", PlayerNames.clean("Abcdefghijklmnopqrstuvwxyz"));
        assertEquals(12, PlayerNames.clean("Abcdefghijklmnopqrstuvwxyz").length());
    }

    @Test
    void emptyOrNullFallsBackToPlayer() {
        assertEquals("Player", PlayerNames.clean(""));
        assertEquals("Player", PlayerNames.clean("123 !!"));
        assertEquals("Player", PlayerNames.clean(null));
    }

    @Test
    void onlyTheBaseGuyAsksForAName() {
        var all = new com.handana.data.factories.ArchetypeFactory().createAll();
        assertTrue(all.get(0).asksForName());
        for (int i = 1; i < all.size(); i++) {
            assertFalse(all.get(i).asksForName());
        }
    }
}
