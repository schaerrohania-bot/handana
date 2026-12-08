package com.handana.model;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.handana.TestData;
import com.handana.actions.TalkAction;
import com.handana.archetypes.BaseGuy;
import com.handana.engine.core.GameContext;
import com.handana.engine.dice.FixedRoller;
import com.handana.model.npcs.NPC;
import com.handana.model.places.WorldMap;
import com.handana.model.player.Player;

import org.junit.jupiter.api.Test;

import java.util.List;

/**
 * Townspeople at the Plaza, Padre Theo at the Church, vendors at their shops, the rest by phone.
 */
class NpcLocationTest {
    private final com.handana.data.GameData data = TestData.get();
    private final WorldMap world = new WorldMap(data.getVendors());

    private GameContext newGame() {
        GameContext c = GameContext.create(data, new Player("T", new BaseGuy()));
        c.useRoller(new FixedRoller(3));
        c.getScheduler().startDay(c.getPlayer(), new FixedRoller(3));
        return c;
    }

    private List<String> names(List<NPC> npcs) {
        return npcs.stream().map(NPC::getName).toList();
    }

    @Test
    void townspeopleAreOnlyAtThePlaza() {
        NPC tomas = data.getLocals().get(0);
        assertTrue(tomas.isFoundAt(world.getPlaza()));
        assertFalse(tomas.isFoundAt(world.getHome()));
        assertFalse(tomas.isFoundAt(world.getChurch()));
        assertFalse(tomas.isFoundAt(world.getGrocery()));
    }

    @Test
    void padreTheoIsOnlyAtTheChurch() {
        assertTrue(data.getPriest().isFoundAt(world.getChurch()));
        assertFalse(data.getPriest().isFoundAt(world.getPlaza()));
    }

    @Test
    void eachVendorIsOnlyAtTheirOwnShop() {
        var market =
                data.getVendors().stream()
                        .filter(v -> v.getName().equals("Aling Tina"))
                        .findFirst()
                        .get();
        assertTrue(market.isFoundAt(world.getPublicMarket()));
        assertFalse(market.isFoundAt(world.getGrocery()));
        assertFalse(market.isFoundAt(world.getPlaza()));
    }

    @Test
    void theOutsourcedCatererIsReachedByPhoneAnywhere() {
        var titaJo =
                data.getVendors().stream()
                        .filter(v -> v.getName().equals("Tita Jo"))
                        .findFirst()
                        .get();
        assertTrue(titaJo.isFoundAt(world.getHome()));
        assertTrue(titaJo.isFoundAt(world.getChurch()));
    }

    @Test
    void nonLocalsAndCelebritiesAreReachedByPhoneAnywhere() {
        assertTrue(data.getNonLocals().get(0).isFoundAt(world.getHome()));
        assertTrue(data.getCelebrities().get(0).isFoundAt(world.getChurch()));
    }

    @Test
    void localArtistsCanBeSeenAtThePlazaOnly() {
        var artist = data.getLocalArtists().get(0);
        assertTrue(artist.isFoundAt(world.getPlaza()));
        assertFalse(artist.isFoundAt(world.getHome()));
    }

    @Test
    void cannotTalkToATownspersonFromHome() {
        GameContext c = newGame(); // the player starts at Home
        NPC tomas = data.getLocals().get(0);
        assertFalse(new TalkAction(tomas, TalkAction.Topic.GREET).canDo(c));
        c.setCurrentPlace(c.getWorld().getPlaza());
        assertTrue(new TalkAction(tomas, TalkAction.Topic.GREET).canDo(c));
    }

    @Test
    void whoIsHereDependsOnPlaceAndTimeOfDay() throws Exception {
        GameContext c = newGame();
        assertTrue(c.getNpcsHere().isEmpty(), "nobody to talk to at Home");

        c.setCurrentPlace(c.getWorld().getPlaza());
        List<String> plaza = names(c.getNpcsHere());
        assertTrue(plaza.contains("Mang Tomas")); // available in the morning
        assertFalse(plaza.contains("Mang Lito")); // only around at night
        assertFalse(plaza.contains("Padre Theo"));
        assertFalse(
                plaza.contains(data.getLocalArtists().get(0).getName()),
                "local artists not offered yet");

        c.setCurrentPlace(c.getWorld().getChurch());
        assertTrue(names(c.getNpcsHere()).contains("Padre Theo"));

        c.setCurrentPlace(c.getWorld().getGrocery());
        assertTrue(names(c.getNpcsHere()).contains("Mang Jun-Jun"));

        c.setCurrentPlace(c.getWorld().getPlaza());
        c.getPlayer().spendAp(c.getPlayer().getAp() - 5); // night
        assertTrue(names(c.getNpcsHere()).contains("Mang Lito"));
        assertFalse(names(c.getNpcsHere()).contains("Mang Tomas"));
    }

    @Test
    void alingLisaMamaIsAtHomeNotThePlaza() {
        NPC lisa =
                data.getLocals().stream()
                        .filter(n -> n.getName().equals("Aling Lisa"))
                        .findFirst()
                        .get();
        assertTrue(lisa.isFoundAt(world.getHome()));
        assertFalse(lisa.isFoundAt(world.getPlaza()));
    }
}
