package com.handana.data;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.handana.TestData;
import com.handana.model.items.Decoration;
import com.handana.model.npcs.AgeGroup;
import com.handana.model.places.Direction;
import com.handana.model.places.WorldMap;

import org.junit.jupiter.api.Test;

class DataLoadingTest {
    private final GameData data = TestData.get();

    @Test
    void contentCountsMatchTheDesignDoc() {
        assertEquals(25, data.getDishes().size());
        assertEquals(2, data.getTalents().size());
        assertEquals(20, data.getLocals().size());
        assertEquals(25, data.getNonLocals().size());
        assertEquals(5, data.getVendors().size());
        assertEquals(3, data.getCelebrities().size());
        assertEquals(2, data.getLocalArtists().size());
        assertEquals(3, data.getGuaranteedEvents().size());
        assertEquals(8, data.getDailyEvents().size());
        assertEquals(30, data.getDailyEventChancePercent());
    }

    @Test
    void thirteenDecorationsBecomeSeventeenStoreVariants() {
        // 13 rows, but plastic chairs, candelabras and wax candles are sold by both stores
        assertEquals(16, data.getDecorations().size());
        assertEquals(
                13, data.getDecorations().stream().map(Decoration::getName).distinct().count());
    }

    @Test
    void storeVariantsHaveTheirOwnPriceAndDurability() {
        Decoration d1 = data.decoration("Plastic Chair & Table Set", "D1");
        Decoration d2 = data.decoration("Plastic Chair & Table Set", "D2");
        assertEquals(8, d1.getBaseCost());
        assertEquals(10, d2.getBaseCost());
        assertEquals(Decoration.Durability.LOW, d1.getDurability());
        assertEquals(Decoration.Durability.MEDIUM, d2.getDurability());
        assertEquals(5, d1.getSeatCapacity());
    }

    @Test
    void lechonServesTenAndEveryoneLikesIt() {
        var lechon = data.dish("Lechon");
        assertEquals(10, lechon.getPortionsPerTray());
        assertTrue(lechon.isCrowdFavorite());
        assertEquals(5, data.dish("Puto").getPortionsPerTray());
    }

    @Test
    void dishAllergensAreLoaded() {
        assertTrue(
                data.dish("Carbonara")
                        .getAllergens()
                        .containsAll(java.util.List.of("Wheat", "Milk", "Egg")));
    }

    @Test
    void npcDetailsAreLoaded() {
        var tomas = data.getLocals().get(0);
        assertEquals(AgeGroup.ELDER, tomas.getAgeGroup());
        assertEquals("mang_tomas", tomas.getId());
        assertEquals(java.util.List.of("Shellfish"), tomas.getPreferences().getAllergies());
        assertEquals(2, tomas.getPreferences().getDislikes().size());
    }

    @Test
    void everyLikeAndDislikeNamesARealItem() {
        var names = new java.util.HashSet<String>();
        data.getDishes().forEach(d -> names.add(d.getName()));
        data.getDecorations().forEach(d -> names.add(d.getName()));
        data.getTalents().forEach(t -> names.add(t.getName()));
        var everyone = new java.util.ArrayList<com.handana.model.npcs.NPC>(data.getLocals());
        everyone.addAll(data.getNonLocals());
        everyone.add(data.getPriest());
        for (var npc : everyone) {
            for (String s : npc.getPreferences().getFavorites())
                assertTrue(names.contains(s), npc.getName() + ": " + s);
            for (String s : npc.getPreferences().getDislikes())
                assertTrue(names.contains(s), npc.getName() + ": " + s);
        }
    }

    @Test
    void townMapMatchesTheDiagram() {
        WorldMap w = new WorldMap(data.getVendors());
        assertEquals(w.getHome(), w.getPlaza().getExit(Direction.LEFT));
        assertEquals(w.getChurch(), w.getPlaza().getExit(Direction.UP));
        assertEquals(w.getGrocery(), w.getPlaza().getExit(Direction.RIGHT));
        assertEquals(w.getPublicMarket(), w.getGrocery().getExit(Direction.RIGHT));
        assertEquals(w.getDecoStore2(), w.getDecoStore1().getExit(Direction.DOWN));
        assertEquals(w.getPlaza(), w.getHome().getExit(Direction.RIGHT));
        assertNotNull(w.getPublicMarket().getVendor());
        assertTrue(!w.getPlaza().isAdjacentTo(w.getPublicMarket()));
    }
}
