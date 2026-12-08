package com.handana.actions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.handana.TestData;
import com.handana.archetypes.Archetype;
import com.handana.archetypes.BaseGuy;
import com.handana.archetypes.Perfectionist;
import com.handana.engine.core.GameContext;
import com.handana.engine.core.GameEngine;
import com.handana.engine.dice.FixedRoller;
import com.handana.model.plan.QualityStar;
import com.handana.model.plan.Tray;
import com.handana.model.player.Player;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;

class RerollTrayActionTest {
    @TempDir Path tmp;

    /** A started day for this archetype, with every roll fixed to {@code roll}. */
    private GameContext day(Archetype archetype, int roll) {
        GameContext c = GameContext.create(TestData.get(), new Player("T", archetype));
        c.useRoller(new FixedRoller(roll));
        c.getScheduler().startDay(c.getPlayer(), new FixedRoller(3)); // 50 AP, morning
        return c;
    }

    private Tray addTray(GameContext c, String dish, QualityStar star) {
        Tray t = new Tray(TestData.get().dish(dish), star, 1);
        c.getPlan().addTray(t);
        return t;
    }

    @Test
    void onlyThePerfectionistCanReroll() {
        GameContext perfectionist = day(new Perfectionist(), 20);
        GameContext baseGuy = day(new BaseGuy(), 20);
        assertTrue(
                new RerollTrayAction(addTray(perfectionist, "Spaghetti", QualityStar.NONE))
                        .canDo(perfectionist));
        assertFalse(
                new RerollTrayAction(addTray(baseGuy, "Spaghetti", QualityStar.NONE))
                        .canDo(baseGuy));
    }

    @Test
    void rerollReplacesTheStarForFreeAndUsesUpTheDay() throws Exception {
        GameContext c = day(new Perfectionist(), 20); // grocery roll 20 = gold
        Tray t = addTray(c, "Spaghetti", QualityStar.NONE);
        int ap = c.getPlayer().getAp();
        String message = new RerollTrayAction(t).perform(c);
        assertEquals(QualityStar.GOLD, t.getStar());
        assertEquals(ap, c.getPlayer().getAp(), "a reroll costs no AP");
        assertEquals(0, c.getTotalApSpent());
        assertTrue(c.isTrayRerollUsed());
        assertTrue(message.contains("NONE") && message.contains("GOLD"));
    }

    @Test
    void aSecondRerollOnTheSameDayIsRefused() throws Exception {
        GameContext c = day(new Perfectionist(), 20);
        Tray first = addTray(c, "Spaghetti", QualityStar.NONE);
        Tray second = addTray(c, "Pork Lumpia", QualityStar.NONE);
        new RerollTrayAction(first).perform(c);
        assertFalse(new RerollTrayAction(second).canDo(c));
        assertThrows(IllegalStateException.class, () -> new RerollTrayAction(second).perform(c));
        assertEquals(QualityStar.NONE, second.getStar());
    }

    @Test
    void aTrayThatIsNotInThePlanCannotBeRerolled() {
        GameContext c = day(new Perfectionist(), 20);
        Tray stranger = new Tray(TestData.get().dish("Spaghetti"), QualityStar.NONE, 1);
        assertFalse(new RerollTrayAction(stranger).canDo(c));
        assertFalse(new RerollTrayAction(null).canDo(c));
    }

    @Test
    void rerollIsAvailableAgainTheNextDay() throws Exception {
        GameEngine e = new GameEngine(TestData.get());
        e.startNewGame(new Perfectionist());
        e.getContext().useRoller(sides -> sides == 6 ? 3 : sides == 100 ? 100 : 20);
        e.beginDay();
        Tray t = addTray(e.getContext(), "Spaghetti", QualityStar.NONE);
        e.executeAction(new RerollTrayAction(t));
        assertFalse(new RerollTrayAction(t).canDo(e.getContext()));
        e.endDay();
        e.beginDay();
        assertTrue(new RerollTrayAction(t).canDo(e.getContext()));
    }

    @Test
    void publicMarketUsesTheMorningTableInTheMorningAndTheLaterOneAfterwards() throws Exception {
        GameContext morning = day(new Perfectionist(), 18); // PB morning 18-20 = prismatic
        Tray a = addTray(morning, "Puto", QualityStar.NONE);
        new RerollTrayAction(a).perform(morning);
        assertEquals(QualityStar.PRISMATIC, a.getStar());

        GameContext noon = day(new Perfectionist(), 18);
        noon.getPlayer().spendAp(20); // 20 of 50 AP spent = noon
        Tray b = addTray(noon, "Puto", QualityStar.NONE);
        new RerollTrayAction(b).perform(noon);
        assertEquals(QualityStar.GOLD, b.getStar()); // PB later 14-19 = gold
    }

    @Test
    void theUsedFlagSurvivesSavingAndOldSavesLoadAsNotUsed() throws Exception {
        GameEngine e = new GameEngine(TestData.get());
        e.startNewGame(new Perfectionist());
        e.getContext().useRoller(sides -> sides == 6 ? 3 : sides == 100 ? 100 : 20);
        e.beginDay();
        e.executeAction(
                new RerollTrayAction(addTray(e.getContext(), "Spaghetti", QualityStar.NONE)));
        File f = tmp.resolve("save.txt").toFile();
        e.save(f);

        GameEngine loaded = new GameEngine(TestData.get());
        loaded.loadOrFallback(f);
        assertTrue(loaded.getContext().isTrayRerollUsed());

        // a save from before this feature has no such key
        JsonObject old = new Gson().fromJson(e.getContext().toJson(), JsonObject.class);
        old.remove("trayRerollUsed");
        GameContext other = day(new Perfectionist(), 3);
        other.fromJson(old.toString());
        assertFalse(other.isTrayRerollUsed());
    }
}
