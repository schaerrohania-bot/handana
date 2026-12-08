package com.handana.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.handana.TestData;
import com.handana.archetypes.Archetype;
import com.handana.archetypes.BaseGuy;
import com.handana.archetypes.Procrastinator;
import com.handana.data.GameData;
import com.handana.engine.core.GameContext;
import com.handana.engine.dice.FixedRoller;
import com.handana.model.places.Place;
import com.handana.model.player.Player;
import com.handana.ui.layout.PlaceLayout;
import com.handana.ui.scene.Hotspot;
import com.handana.ui.scene.PlaceSceneBuilder;

import org.junit.jupiter.api.Test;

import java.util.List;

/** What shows up where, depending on the place and the time of day. */
class PlaceSceneBuilderTest {
    private final GameData data = TestData.get();

    /** A started day (50 AP, morning) standing in the chosen place. */
    private GameContext at(Archetype a, java.util.function.Function<GameContext, Place> place) {
        GameContext c = GameContext.create(data, new Player("T", a));
        c.useRoller(new FixedRoller(3));
        c.getScheduler().startDay(c.getPlayer(), new FixedRoller(3));
        c.setCurrentPlace(place.apply(c));
        return c;
    }

    private List<String> names(List<Hotspot> spots, Hotspot.Kind kind) {
        return spots.stream().filter(h -> h.kind() == kind).map(Hotspot::label).toList();
    }

    private void spend(GameContext c, int ap) throws Exception {
        c.getPlayer().spendAp(ap);
    }

    @Test
    void thePlazaShowsOnlyThePeopleAroundInTheMorning() {
        GameContext c = at(new BaseGuy(), x -> x.getWorld().getPlaza());
        List<String> people = names(PlaceSceneBuilder.build(c), Hotspot.Kind.NPC);
        assertTrue(people.contains("Mang Tomas"));
        assertFalse(people.contains("Mang Lito"), "Mang Lito only appears at night");
        assertFalse(people.contains("Aling Lisa"), "Aling Lisa (Mama) is at Home, not the plaza");
        assertFalse(people.contains("Padre Theo"));
    }

    @Test
    void differentPeopleAppearAtNight() throws Exception {
        GameContext c = at(new BaseGuy(), x -> x.getWorld().getPlaza());
        spend(c, 45); // night
        List<String> people = names(PlaceSceneBuilder.build(c), Hotspot.Kind.NPC);
        assertTrue(people.contains("Mang Lito"));
        assertFalse(people.contains("Mang Tomas"));
    }

    @Test
    void eachLocalAlwaysStandsInTheSameSpot() throws Exception {
        GameContext c = at(new BaseGuy(), x -> x.getWorld().getPlaza());
        Hotspot morning =
                PlaceSceneBuilder.build(c).stream()
                        .filter(h -> h.label().equals("Mang Tomas"))
                        .findFirst()
                        .get();
        spend(c, 20); // noon: Mang Tomas is still around
        Hotspot noon =
                PlaceSceneBuilder.build(c).stream()
                        .filter(h -> h.label().equals("Mang Tomas"))
                        .findFirst()
                        .get();
        assertEquals(morning.rect(), noon.rect());
        assertEquals(PlaceLayout.npcSlot(0), morning.rect());
    }

    @Test
    void mamaIsAtHomeFromNoonAndThereIsASleepButton() throws Exception {
        GameContext c = at(new BaseGuy(), x -> x.getWorld().getHome());
        assertTrue(
                names(PlaceSceneBuilder.build(c), Hotspot.Kind.NPC).isEmpty(),
                "not in the morning");
        assertEquals(List.of("Sleep"), names(PlaceSceneBuilder.build(c), Hotspot.Kind.SLEEP));
        spend(c, 20); // noon
        assertEquals(List.of("Aling Lisa"), names(PlaceSceneBuilder.build(c), Hotspot.Kind.NPC));
    }

    @Test
    void theChurchHasOnlyPadreTheoAndOnlyWhenItIsOpen() throws Exception {
        GameContext c = at(new BaseGuy(), x -> x.getWorld().getChurch());
        assertEquals(List.of("Padre Theo"), names(PlaceSceneBuilder.build(c), Hotspot.Kind.NPC));
        spend(c, 45); // night: church closed, Padre away
        assertTrue(names(PlaceSceneBuilder.build(c), Hotspot.Kind.NPC).isEmpty());
    }

    @Test
    void everyShopHasItsVendorOnTheRightAndAllItemsFitOnScreen() {
        for (var shopGetter :
                List.<java.util.function.Function<GameContext, Place>>of(
                        x -> x.getWorld().getGrocery(), x -> x.getWorld().getPublicMarket(),
                        x -> x.getWorld().getDecoStore1(), x -> x.getWorld().getDecoStore2())) {
            GameContext c = at(new BaseGuy(), shopGetter);
            List<Hotspot> spots = PlaceSceneBuilder.build(c);
            String code = ((com.handana.model.places.Shop) c.getCurrentPlace()).getSourceCode();
            int stock = data.itemsSoldAt(code).size();
            assertTrue(stock <= PlaceLayout.ITEMS_PER_SHOP, code + " sells " + stock);
            assertEquals(stock, names(spots, Hotspot.Kind.ITEM).size(), code);
            assertEquals(stock, names(spots, Hotspot.Kind.BUY).size(), code);
            Hotspot vendor =
                    spots.stream().filter(h -> h.kind() == Hotspot.Kind.NPC).findFirst().get();
            assertEquals(PlaceLayout.vendorSpot(), vendor.rect());
        }
    }

    @Test
    void itemsShowTheRealPriceForThisArchetype() {
        GameContext base = at(new BaseGuy(), x -> x.getWorld().getGrocery());
        GameContext proc = at(new Procrastinator(), x -> x.getWorld().getGrocery());
        Hotspot a =
                PlaceSceneBuilder.build(base).stream()
                        .filter(h -> h.kind() == Hotspot.Kind.BUY && h.label().equals("Buy"))
                        .findFirst()
                        .get();
        Hotspot b =
                PlaceSceneBuilder.build(proc).stream()
                        .filter(h -> h.kind() == Hotspot.Kind.BUY)
                        .findFirst()
                        .get();
        assertTrue(b.apCost() < a.apCost());
    }

    @Test
    void buyIsDisabledWhenThePlayerCannotAfford() throws Exception {
        GameContext c = at(new BaseGuy(), x -> x.getWorld().getGrocery());
        assertTrue(
                PlaceSceneBuilder.build(c).stream()
                        .filter(h -> h.kind() == Hotspot.Kind.BUY)
                        .allMatch(Hotspot::enabled));
        spend(c, 48); // 2 AP left
        assertTrue(
                PlaceSceneBuilder.build(c).stream()
                        .filter(h -> h.kind() == Hotspot.Kind.BUY)
                        .noneMatch(Hotspot::enabled));
    }

    @Test
    void nothingIsClickableInAShopWithoutAVendorOrItemsOutsideShops() {
        GameContext plaza = at(new BaseGuy(), x -> x.getWorld().getPlaza());
        assertTrue(names(PlaceSceneBuilder.build(plaza), Hotspot.Kind.ITEM).isEmpty());
        assertTrue(names(PlaceSceneBuilder.build(plaza), Hotspot.Kind.SLEEP).isEmpty());
    }
}
