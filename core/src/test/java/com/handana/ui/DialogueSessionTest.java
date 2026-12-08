package com.handana.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.handana.TestData;
import com.handana.archetypes.Archetype;
import com.handana.archetypes.BaseGuy;
import com.handana.archetypes.Idgaf;
import com.handana.engine.core.GameContext;
import com.handana.engine.dice.FixedRoller;
import com.handana.model.npcs.NPC;
import com.handana.model.places.Place;
import com.handana.model.player.Player;
import com.handana.ui.scene.DialogueSession;
import com.handana.ui.scene.DialogueSession.Option;

import org.junit.jupiter.api.Test;

import java.util.List;

class DialogueSessionTest {
    private GameContext at(Archetype a, java.util.function.Function<GameContext, Place> place) {
        GameContext c = GameContext.create(TestData.get(), new Player("T", a));
        c.useRoller(new FixedRoller(1));
        c.getScheduler().startDay(c.getPlayer(), new FixedRoller(3));
        c.setCurrentPlace(place.apply(c));
        return c;
    }

    private NPC tomas() {
        return TestData.get()
                .getLocals()
                .get(0); // Mang Tomas: likes FreshFlowers/Puto, allergic to Shellfish
    }

    @Test
    void itStartsWithTheGreetingAndOffersAskAndClose() {
        GameContext c = at(new BaseGuy(), x -> x.getWorld().getPlaza());
        DialogueSession s = new DialogueSession(tomas(), c);
        assertEquals(tomas().getGreeting(), s.getText());
        assertEquals(List.of(Option.ASK, Option.CLOSE), s.getOptions());
        assertTrue(s.getLikes().isEmpty(), "nothing is shown until you ask");
    }

    @Test
    void askingShowsLikesDislikesAndAllergy() {
        GameContext c = at(new BaseGuy(), x -> x.getWorld().getPlaza());
        DialogueSession s = new DialogueSession(tomas(), c);
        s.choose(Option.ASK);
        assertEquals(tomas().getPreferences().getFavorites(), s.getLikes());
        assertEquals(tomas().getPreferences().getDislikes(), s.getDislikes());
        assertEquals("Allergic to: Shellfish", s.getAllergyNote());
        assertFalse(s.getOptions().contains(Option.ASK), "Ask is used up");
        assertFalse(s.getText().isEmpty());
    }

    @Test
    void idgafCannotSeePreferencesOrAllergies() {
        GameContext c = at(new Idgaf(), x -> x.getWorld().getPlaza());
        DialogueSession s = new DialogueSession(tomas(), c);
        s.choose(Option.ASK);
        assertTrue(s.getLikes().isEmpty());
        assertTrue(s.getDislikes().isEmpty());
        assertEquals("", s.getAllergyNote());
        assertEquals("Ayos lang ako sa kahit ano!", s.getText());
    }

    @Test
    void padreTheoCanArrangeTheProcessionOnce() {
        GameContext c = at(new BaseGuy(), x -> x.getWorld().getChurch());
        NPC padre = TestData.get().getPriest();
        DialogueSession s = new DialogueSession(padre, c);
        assertTrue(s.getOptions().contains(Option.ARRANGE_PROCESSION));
        s.choose(Option.ARRANGE_PROCESSION);
        assertTrue(c.getPlan().isChurchContacted());
        assertTrue(s.getText().contains("procession"));
        assertFalse(s.getOptions().contains(Option.ARRANGE_PROCESSION));
    }

    @Test
    void nobodyElseOffersTheProcession() {
        GameContext c = at(new BaseGuy(), x -> x.getWorld().getPlaza());
        assertFalse(
                new DialogueSession(tomas(), c).getOptions().contains(Option.ARRANGE_PROCESSION));
    }

    @Test
    void theProcessionIsRefusedWhenTheChurchHasClosedForTheNight() throws Exception {
        GameContext c = at(new BaseGuy(), x -> x.getWorld().getChurch());
        DialogueSession s = new DialogueSession(TestData.get().getPriest(), c);
        c.getPlayer().spendAp(45); // night
        s.choose(Option.ARRANGE_PROCESSION);
        assertFalse(c.getPlan().isChurchContacted());
        assertTrue(s.getText().contains("closed"));
    }

    @Test
    void aVendorOnlyHasAGreetingAndClose() {
        GameContext c = at(new BaseGuy(), x -> x.getWorld().getGrocery());
        NPC vendor = c.getWorld().getGrocery().getVendor();
        DialogueSession s = new DialogueSession(vendor, c);
        assertEquals(vendor.getGreeting(), s.getText());
        assertEquals(List.of(Option.CLOSE), s.getOptions());
    }

    @Test
    void closeEndsTheConversation() {
        GameContext c = at(new BaseGuy(), x -> x.getWorld().getPlaza());
        DialogueSession s = new DialogueSession(tomas(), c);
        assertFalse(s.isClosed());
        s.choose(Option.CLOSE);
        assertTrue(s.isClosed());
    }
}
