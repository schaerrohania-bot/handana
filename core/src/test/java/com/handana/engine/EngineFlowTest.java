package com.handana.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.handana.TestData;
import com.handana.actions.BuyAction;
import com.handana.actions.ContactChurchAction;
import com.handana.actions.InviteTalentAction;
import com.handana.actions.MoveAction;
import com.handana.actions.OrderAction;
import com.handana.actions.SleepAction;
import com.handana.actions.TalkAction;
import com.handana.archetypes.Efficient;
import com.handana.archetypes.PeoplePleaser;
import com.handana.archetypes.Procrastinator;
import com.handana.engine.core.GameEngine;
import com.handana.exceptions.InsufficientApException;
import com.handana.exceptions.NpcUnavailableException;
import com.handana.exceptions.PlaceClosedException;
import com.handana.scoring.core.ScoreResult;

import org.junit.jupiter.api.Test;

class EngineFlowTest {
    private GameEngine engine(com.handana.archetypes.Archetype a) {
        GameEngine e = new GameEngine(TestData.get());
        e.startNewGame(a);
        e.getContext().useRoller(QUIET);
        return e;
    }

    /** A roller that rolls 3 on a d6 and "never" on percentage dice, so no daily event fires. */
    private static final com.handana.engine.contracts.Roller QUIET =
            sides -> sides == 6 ? 3 : sides == 100 ? 100 : 1;

    @Test
    void aFullWeekRunsFromFirstWakeUpToEnding() throws Exception {
        GameEngine e = new GameEngine(TestData.get());
        e.getContext().useRoller(QUIET);
        var w = e.getContext().getWorld();
        int days = 0;
        while (!e.isFiestaDay()) {
            var start = e.beginDay();
            // Day 4 is Bagyo (QUIET picks the first guaranteed event): day 5 starts with -20 AP for
            // cleanup.
            assertEquals(start.day() == 5 ? 30 : 50, start.ap());
            if (start.day() == 4)
                assertTrue(start.event().isPresent(), "guaranteed event on day 4");
            if (start.day() == 1) {
                e.executeAction(new MoveAction(w.getPlaza()));
                e.executeAction(new MoveAction(w.getChurch()));
                e.executeAction(new ContactChurchAction());
                e.executeAction(new MoveAction(w.getPlaza()));
                e.executeAction(new MoveAction(w.getHome()));
            }
            e.executeAction(new SleepAction());
            assertTrue(e.isDayOver());
            e.endDay();
            days++;
        }
        assertEquals(7, days);
        ScoreResult r = e.resolveFiesta();
        // 0 AP was spent, but contacting the church counts as doing something: no Walang Fiesta.
        assertEquals("BAD", r.getEndingId());
        assertTrue(e.getEndingTracker().getUnlockedEndings().contains("BAD"));
    }

    @Test
    void aWeekOfDoingNothingGivesWalangFiesta() throws Exception {
        GameEngine e = new GameEngine(TestData.get());
        e.getContext().useRoller(QUIET);
        while (!e.isFiestaDay()) {
            e.beginDay();
            e.executeAction(new SleepAction());
            e.endDay();
        }
        assertEquals("WALANG_FIESTA", e.resolveFiesta().getEndingId());
    }

    @Test
    void procrastinatorGetsFiveDaysAndEfficientEight() {
        GameEngine p = new GameEngine(TestData.get());
        p.startNewGame(new Procrastinator());
        p.getContext().useRoller(QUIET);
        int n = 0;
        while (!p.isFiestaDay()) {
            p.beginDay();
            p.endDay();
            n++;
        }
        assertEquals(5, n);
        GameEngine f = new GameEngine(TestData.get());
        f.startNewGame(new Efficient());
        f.getContext().useRoller(QUIET);
        n = 0;
        while (!f.isFiestaDay()) {
            f.beginDay();
            f.endDay();
            n++;
        }
        assertEquals(8, n);
    }

    @Test
    void movingIsFreeButYouCannotSkipPanelsOrEnterClosedPlaces() throws Exception {
        GameEngine e = new GameEngine(TestData.get());
        e.getContext().useRoller(QUIET);
        e.beginDay();
        var w = e.getContext().getWorld();
        int ap = e.getContext().getPlayer().getAp();
        assertThrows(
                IllegalStateException.class, () -> e.executeAction(new MoveAction(w.getChurch())));
        e.executeAction(new MoveAction(w.getPlaza()));
        e.executeAction(new MoveAction(w.getGrocery()));
        e.executeAction(new MoveAction(w.getPublicMarket()));
        assertEquals(ap, e.getContext().getPlayer().getAp());
        // spend until night: the market and church are closed
        e.getContext().getPlayer().spendAp(40);
        e.executeAction(new MoveAction(w.getGrocery()));
        e.executeAction(new MoveAction(w.getPlaza()));
        assertThrows(
                PlaceClosedException.class, () -> e.executeAction(new MoveAction(w.getChurch())));
    }

    @Test
    void buyingNeedsApAndTheRightShop() throws Exception {
        GameEngine e = new GameEngine(TestData.get());
        e.getContext().useRoller(QUIET);
        e.beginDay();
        var w = e.getContext().getWorld();
        e.executeAction(new MoveAction(w.getPlaza()));
        e.executeAction(new MoveAction(w.getGrocery()));
        var spaghetti = TestData.get().dish("Spaghetti");
        e.executeAction(new BuyAction(spaghetti));
        assertEquals(43, e.getContext().getPlayer().getAp());
        assertEquals(1, e.getContext().getPlan().getTrays().size());
        assertFalse(
                new BuyAction(TestData.get().dish("Puto")).canDo(e.getContext()),
                "Puto is sold at the market");
        e.getContext().getPlayer().spendAp(40);
        InsufficientApException ex =
                assertThrows(
                        InsufficientApException.class,
                        () -> e.executeAction(new BuyAction(spaghetti)));
        assertEquals(4, ex.getMissingAp());
    }

    @Test
    void outsourcedOrdersArriveTwoDaysLater() throws Exception {
        GameEngine e = new GameEngine(TestData.get());
        e.getContext().useRoller(QUIET);
        e.beginDay();
        e.executeAction(new OrderAction(TestData.get().dish("Lechon")));
        assertTrue(e.getContext().getPlan().getTrays().isEmpty());
        e.endDay();
        e.beginDay();
        assertTrue(e.getContext().getPlan().getTrays().isEmpty());
        e.endDay();
        assertEquals(1, e.getContext().getPlan().getTrays().size(), "arrives on day 3");
    }

    @Test
    void talkingIsFreeAndRespectsAvailability() throws Exception {
        GameEngine e = new GameEngine(TestData.get());
        e.getContext().useRoller(QUIET);
        e.beginDay();
        e.executeAction(
                new MoveAction(e.getContext().getWorld().getPlaza())); // locals are at the Plaza
        var tomas = TestData.get().getLocals().get(0);
        int ap = e.getContext().getPlayer().getAp();
        String line = e.getContext().getData().getLocals().get(0).getGreeting();
        e.executeAction(new TalkAction(tomas, TalkAction.Topic.GREET));
        e.executeAction(new TalkAction(tomas, TalkAction.Topic.ASK_PREFERENCES));
        assertEquals(ap, e.getContext().getPlayer().getAp());
        assertTrue(line.startsWith("Umuwi"));
        e.getContext().getPlayer().spendAp(45); // night: Mang Tomas is away
        assertThrows(
                NpcUnavailableException.class,
                () -> e.executeAction(new TalkAction(tomas, TalkAction.Topic.GREET)));
    }

    @Test
    void talentIsBookedForItsFee() throws Exception {
        GameEngine e = new GameEngine(TestData.get());
        e.getContext().useRoller(QUIET);
        e.beginDay();
        e.executeAction(new InviteTalentAction(TestData.get().talent("Celebrity")));
        assertEquals(25, e.getContext().getTotalApSpent());
        assertFalse(
                new InviteTalentAction(TestData.get().talent("Celebrity")).canDo(e.getContext()));
    }

    @Test
    void peoplePleaserGetsADailyFavorAndLosesThreeWhenMissingIt() {
        GameEngine e = new GameEngine(TestData.get());
        e.startNewGame(new PeoplePleaser());
        e.getContext().useRoller(QUIET);
        e.beginDay();
        assertTrue(e.getContext().getPendingFavor().isPresent());
        e.endDay();
        assertEquals(1, e.getContext().getMissedFavors());
    }

    @Test
    void doingTheFavorSavesYouFromThePenalty() throws Exception {
        GameEngine e = new GameEngine(TestData.get());
        e.startNewGame(new PeoplePleaser());
        e.getContext().useRoller(QUIET);
        e.beginDay();
        var favor = e.getContext().getPendingFavor().get();
        e.executeAction(new com.handana.actions.FavorAction(favor));
        e.endDay();
        assertEquals(0, e.getContext().getMissedFavors());
        assertEquals(0, e.getContext().getStoryPoints(), "People Pleaser gets no favor bonus");
    }
}
