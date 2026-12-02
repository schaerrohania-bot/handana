package com.handana.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.handana.TestData;
import com.handana.data.GameData;
import com.handana.data.factories.ArchetypeFactory;
import com.handana.endings.EndingId;
import com.handana.model.npcs.NPC;
import com.handana.model.places.WorldMap;
import com.handana.ui.assets.ArtCatalog;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Keeps the art file names in step with the checklist in assets/art/README.md. */
class ArtCatalogTest {
    private final GameData data = TestData.get();

    @Test
    void placeBackgroundsUseTheDocumentedNames() {
        WorldMap w = new WorldMap(data.getVendors());
        List<String> paths = w.getAllPlaces().stream().map(ArtCatalog::place).toList();
        assertEquals(
                List.of(
                        "art/places/home.png",
                        "art/places/town_plaza.png",
                        "art/places/church.png",
                        "art/places/grocery_store.png",
                        "art/places/public_market.png",
                        "art/places/deco_store_1.png",
                        "art/places/deco_store_2.png"),
                paths);
    }

    @Test
    void noTwoNpcsShareAPortraitFile() {
        List<NPC> everyone = new ArrayList<>(data.getLocals());
        everyone.addAll(data.getNonLocals());
        everyone.addAll(data.getVendors());
        everyone.addAll(data.getCelebrities());
        everyone.addAll(data.getLocalArtists());
        everyone.add(data.getPriest());
        Set<String> seen = new HashSet<>();
        for (NPC n : everyone)
            assertTrue(seen.add(ArtCatalog.npcPortrait(n)), "duplicate portrait: " + n.getName());
        assertEquals(20 + 25 + 5 + 3 + 2 + 1, seen.size());
    }

    @Test
    void itemIconNamesAreUniquePerItem() {
        Set<String> dishes = new HashSet<>();
        data.getDishes()
                .forEach(
                        d ->
                                assertTrue(
                                        dishes.add(ArtCatalog.item(d)),
                                        "duplicate icon: " + d.getName()));
        assertEquals(25, dishes.size());
    }

    @Test
    void archetypeAndEndingNames() {
        List<String> a =
                new ArchetypeFactory().createAll().stream().map(ArtCatalog::archetype).toList();
        assertEquals("art/archetypes/base_guy.png", a.get(0));
        assertEquals("art/archetypes/people_pleaser.png", a.get(4));
        assertEquals(
                "art/endings/ambulance_fiesta.png", ArtCatalog.ending(EndingId.AMBULANCE_FIESTA));
        assertEquals("art/story/panel_1.png", ArtCatalog.storyPanel(1));
    }
}
